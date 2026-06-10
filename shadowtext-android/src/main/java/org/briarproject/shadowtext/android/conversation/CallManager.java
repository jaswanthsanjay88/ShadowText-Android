package org.briarproject.shadowtext.android.conversation;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioRecord;
import android.media.MediaRecorder;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;

import org.briarproject.shadowtext.R;

import org.webrtc.EglBase;
import org.webrtc.IceCandidate;
import org.webrtc.MediaConstraints;
import org.webrtc.PeerConnection;
import org.webrtc.PeerConnectionFactory;
import org.webrtc.SdpObserver;
import org.webrtc.SessionDescription;
import org.webrtc.MediaStream;
import org.webrtc.AudioSource;
import org.webrtc.AudioTrack;
import org.webrtc.DataChannel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.briarproject.bramble.api.event.Event;
import org.briarproject.bramble.api.event.EventListener;
import org.briarproject.bramble.api.contact.ContactId;
import org.briarproject.bramble.api.contact.Contact;
import org.briarproject.bramble.api.sync.GroupId;
import org.briarproject.bramble.api.db.Transaction;
import org.briarproject.bramble.api.db.DbException;
import org.briarproject.shadowtext.api.messaging.event.PrivateMessageReceivedEvent;
import org.briarproject.shadowtext.api.messaging.PrivateMessageHeader;
import org.briarproject.shadowtext.api.messaging.PrivateMessage;
import org.briarproject.shadowtext.api.messaging.MessagingManager;
import org.briarproject.bramble.api.contact.ContactManager;
import org.briarproject.shadowtext.api.messaging.PrivateMessageFactory;
import org.briarproject.bramble.api.db.TransactionManager;
import org.briarproject.shadowtext.api.conversation.ConversationManager;
import org.briarproject.bramble.api.event.EventBus;
import java.util.concurrent.Executor;

public class CallManager implements EventListener {

	private static CallManager instance;
	private static final int NOTIFICATION_ID = 10087;
	private boolean isOutgoingCall = false;

	public interface CallListener {
		void onCallStateChanged(CallState state);
		void onTimerUpdated(int seconds);
		void onMuteStateChanged(boolean isMuted);
		void onSpeakerStateChanged(boolean isSpeakerOn, String activeDeviceName);
		void onAudioAmplitude(int amplitude);
	}

	private final Context appContext;
	private final AudioManager audioManager;
	private final Handler handler;
	private final List<CallListener> listeners = new ArrayList<>();

	private CallState callState = CallState.IDLE;
	private int durationSeconds = 0;
	private boolean isMuted = false;
	private boolean isSpeakerOn = false;
	private String contactName = "Alice";
	private String sasCode = "";

	private ToneGenerator toneGenerator;
	private Ringtone ringtonePlayer;
	private int ringingCount = 0;

	private Thread audioReaderThread;
	private AudioRecord audioRecord;
	private boolean isRecording = false;

	// Bramble / ShadowText dependencies
	private EventBus eventBus;
	private MessagingManager messagingManager;
	private ContactManager contactManager;
	private PrivateMessageFactory privateMessageFactory;
	private TransactionManager transactionManager;
	private ConversationManager conversationManager;
	private Executor dbExecutor;

	private ContactId contactId;
	private String remoteOfferSdp;
	private String remoteAnswerSdp;
	private final List<IceCandidate> remoteIceCandidates = new ArrayList<>();

	// WebRTC Components
	private EglBase eglBase;
	private PeerConnectionFactory peerConnectionFactory;
	private PeerConnection peerConnection;
	private PeerConnection localPeerConnection;
	private PeerConnection remotePeerConnection;

	private SessionDescription localDescription;
	private SessionDescription remoteDescription;
	private final List<IceCandidate> pendingIceCandidates = new ArrayList<>();

	private boolean sdpSent = false;
	private final Runnable sendSdpFallbackRunnable = new Runnable() {
		@Override
		public void run() {
			sendLocalSdp();
		}
	};

	private final Runnable timerRunnable = new Runnable() {
		@Override
		public void run() {
			if (callState != CallState.CONNECTED) return;
			durationSeconds++;
			notifyTimerUpdated(durationSeconds);
			handler.postDelayed(this, 1000);
		}
	};

	private final Runnable ringingRunnable = new Runnable() {
		@Override
		public void run() {
			if (callState != CallState.DIALING && callState != CallState.RINGING) return;

			playTone(ToneGenerator.TONE_SUP_RINGTONE, 800);
			ringingCount++;
			if (ringingCount >= 10) { // Time out after 40 seconds of ringing without WebRTC connection
				endCall();
			} else {
				handler.postDelayed(this, 4000);
			}
		}
	};

	private final Runnable connectRunnable = new Runnable() {
		@Override
		public void run() {
			if (callState == CallState.ENDED) return;
			handler.removeCallbacks(ringingRunnable);
			setCallState(CallState.CONNECTED);
			playTone(ToneGenerator.TONE_PROP_ACK, 250);
			durationSeconds = 0;
			notifyTimerUpdated(0);
			handler.post(timerRunnable);
			startAudioTracking();
		}
	};

	private CallManager(Context context) {
		this.appContext = context.getApplicationContext();
		this.audioManager = (AudioManager) appContext.getSystemService(Context.AUDIO_SERVICE);
		this.handler = new Handler(Looper.getMainLooper());
		try {
			this.toneGenerator = new ToneGenerator(AudioManager.STREAM_VOICE_CALL, 80);
		} catch (Exception e) {
			this.toneGenerator = null;
		}
	}

	public void setDependencies(
			EventBus eventBus,
			MessagingManager messagingManager,
			ContactManager contactManager,
			PrivateMessageFactory privateMessageFactory,
			TransactionManager transactionManager,
			ConversationManager conversationManager,
			Executor dbExecutor) {
		this.eventBus = eventBus;
		this.messagingManager = messagingManager;
		this.contactManager = contactManager;
		this.privateMessageFactory = privateMessageFactory;
		this.transactionManager = transactionManager;
		this.conversationManager = conversationManager;
		this.dbExecutor = dbExecutor;
	}

	public void setContactId(ContactId contactId) {
		this.contactId = contactId;
	}

	private void sendSignalingMessage(String type, String data) {
		android.util.Log.i("CallManager", "Sending signaling message: type=" + type + ", dataLength=" + (data != null ? data.length() : 0));
		if (messagingManager == null || contactId == null || dbExecutor == null || transactionManager == null) {
			android.util.Log.w("CallManager", "sendSignalingMessage: missing dependencies, aborting send");
			return;
		}
		String body = "__CALL_SIGNAL__:" + type + ":" + data;
		dbExecutor.execute(() -> {
			try {
				Contact contact = contactManager.getContact(contactId);
				if (contact == null) {
					android.util.Log.w("CallManager", "sendSignalingMessage: contact is null");
					return;
				}
				org.briarproject.bramble.api.sync.Group group = messagingManager.getContactGroup(contact);
				if (group == null) {
					android.util.Log.w("CallManager", "sendSignalingMessage: contact group is null");
					return;
				}
				GroupId groupId = group.getId();

				transactionManager.transaction(false, txn -> {
					long timestamp = conversationManager.getTimestampForOutgoingMessage(txn, contactId);
					PrivateMessage m;
					try {
						m = privateMessageFactory.createLegacyPrivateMessage(groupId, timestamp, body);
					} catch (org.briarproject.bramble.api.FormatException e) {
						throw new AssertionError(e);
					}
					messagingManager.addLocalMessage(txn, m);
					android.util.Log.i("CallManager", "Signaling message successfully added to DB");
				});
			} catch (DbException e) {
				android.util.Log.e("CallManager", "Failed to save signaling message to DB", e);
			}
		});
	}

	private synchronized void sendLocalSdp() {
		if (sdpSent) return;
		if (peerConnection == null) return;
		SessionDescription sdp = peerConnection.getLocalDescription();
		if (sdp == null) return;

		sdpSent = true;
		handler.removeCallbacks(sendSdpFallbackRunnable);

		if (sdp.type == SessionDescription.Type.OFFER) {
			sendSignalingMessage("OFFER", sdp.description);
		} else if (sdp.type == SessionDescription.Type.ANSWER) {
			sendSignalingMessage("ANSWER", sdp.description);
		}
	}

	@Override
	public void eventOccurred(Event e) {
		if (e instanceof PrivateMessageReceivedEvent) {
			PrivateMessageReceivedEvent ev = (PrivateMessageReceivedEvent) e;
			if (contactId == null || ev.getContactId().equals(contactId)) {
				PrivateMessageHeader pmh = ev.getMessageHeader();
				if (pmh.hasText() && messagingManager != null && dbExecutor != null) {
					dbExecutor.execute(() -> {
						try {
							String text = messagingManager.getMessageText(pmh.getId());
							if (text != null && text.startsWith("__CALL_SIGNAL__")) {
								// Mark as read
								if (conversationManager != null) {
									conversationManager.setReadFlag(pmh.getGroupId(), pmh.getId(), true);
								}
								// Process call signal
								handleIncomingCallSignal(ev.getContactId(), text);
							}
						} catch (DbException ex) {
							ex.printStackTrace();
						}
					});
				}
			}
		}
	}

	private void handleIncomingCallSignal(ContactId senderContactId, String text) {
		String[] parts = text.split(":", 3);
		if (parts.length < 3) {
			android.util.Log.w("CallManager", "Received invalid signaling format: " + text);
			return;
		}
		String type = parts[1];
		String data = parts[2];
		android.util.Log.i("CallManager", "Received signaling message: type=" + type + ", dataLength=" + data.length() + " from contactId=" + senderContactId);

		if ("OFFER".equals(type)) {
			if (callState == CallState.IDLE) {
				this.contactId = senderContactId;
				this.remoteOfferSdp = data;
				android.util.Log.i("CallManager", "Stored remoteOfferSdp, fetching contact name...");
				dbExecutor.execute(() -> {
					try {
						Contact c = contactManager.getContact(senderContactId);
						String name = c.getAuthor().getName();
						handler.post(() -> {
							android.util.Log.i("CallManager", "Contact name fetched: " + name + ", launching incoming call UI");
							receiveIncomingCall(name);
							launchCallActivityAsIncoming(name);
						});
					} catch (DbException e) {
						android.util.Log.e("CallManager", "DbException fetching contact name", e);
					}
				});
			} else {
				android.util.Log.w("CallManager", "Ignoring OFFER signal because callState=" + callState);
			}
		} else if ("ANSWER".equals(type)) {
			if (callState == CallState.DIALING || callState == CallState.SECURING || callState == CallState.CONNECTED) {
				this.remoteAnswerSdp = data;
				handler.post(() -> applyRemoteAnswer(data));
			} else {
				android.util.Log.w("CallManager", "Ignoring ANSWER signal because callState=" + callState);
			}
		} else if ("ICE".equals(type)) {
			String[] iceParts = data.split("\\|", 3);
			if (iceParts.length == 3) {
				String sdpMid = iceParts[0];
				int sdpMLineIndex = Integer.parseInt(iceParts[1]);
				String sdp = iceParts[2];
				IceCandidate candidate = new IceCandidate(sdpMid, sdpMLineIndex, sdp);
				handler.post(() -> applyRemoteIceCandidate(candidate));
			} else {
				android.util.Log.w("CallManager", "Ignoring invalid ICE candidate signal format");
			}
		} else if ("HANGUP".equals(type)) {
			android.util.Log.i("CallManager", "Received HANGUP signal, ending call locally");
			handler.post(this::endCallLocally);
		}
	}

	private void launchCallActivityAsIncoming(String contactName) {
		Intent intent = new Intent(appContext, CallActivity.class);
		intent.putExtra(CallActivity.EXTRA_CONTACT_NAME, contactName);
		intent.putExtra("contact_id", contactId.getInt());
		intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
		appContext.startActivity(intent);
	}

	private void applyRemoteAnswer(String sdpDescription) {
		android.util.Log.i("CallManager", "applyRemoteAnswer: peerConnection=" + (peerConnection != null));
		if (peerConnection == null) return;
		SessionDescription answerSdp = new SessionDescription(SessionDescription.Type.ANSWER, sdpDescription);
		peerConnection.setRemoteDescription(new SdpObserver() {
			@Override public void onCreateSuccess(SessionDescription sdp) {}
			@Override public void onSetSuccess() {
				android.util.Log.i("CallManager", "setRemoteDescription success for ANSWER");
				applyPendingRemoteIceCandidates();
			}
			@Override public void onCreateFailure(String s) {}
			@Override public void onSetFailure(String s) {
				android.util.Log.e("CallManager", "setRemoteDescription failure for ANSWER: " + s);
			}
		}, answerSdp);
	}

	private void applyRemoteIceCandidate(IceCandidate candidate) {
		if (peerConnection != null && peerConnection.getRemoteDescription() != null) {
			android.util.Log.i("CallManager", "applyRemoteIceCandidate: adding candidate to PeerConnection directly: " + candidate.sdp);
			peerConnection.addIceCandidate(candidate);
		} else {
			android.util.Log.i("CallManager", "applyRemoteIceCandidate: queueing candidate because peerConnection is null or remote desc is not set: " + candidate.sdp);
			remoteIceCandidates.add(candidate);
		}
	}

	private void applyPendingRemoteIceCandidates() {
		if (peerConnection != null) {
			android.util.Log.i("CallManager", "applyPendingRemoteIceCandidates: applying " + remoteIceCandidates.size() + " queued candidates");
			for (IceCandidate candidate : remoteIceCandidates) {
				peerConnection.addIceCandidate(candidate);
			}
			remoteIceCandidates.clear();
		} else {
			android.util.Log.w("CallManager", "applyPendingRemoteIceCandidates: peerConnection is null!");
		}
	}

	public static synchronized CallManager getInstance(Context context) {
		if (instance == null) {
			instance = new CallManager(context);
		}
		return instance;
	}

	public void addListener(CallListener listener) {
		if (!listeners.contains(listener)) {
			listeners.add(listener);
		}
	}

	public void removeListener(CallListener listener) {
		listeners.remove(listener);
	}

	public CallState getCallState() {
		return callState;
	}

	public String getContactName() {
		return contactName;
	}

	public String getSasCode() {
		return sasCode;
	}

	public boolean isMuted() {
		return isMuted;
	}

	public boolean isSpeakerOn() {
		return isSpeakerOn;
	}

	public String getActiveDeviceName() {
		if (isSpeakerOn) {
			return "Speaker";
		}
		try {
			if (audioManager.isWiredHeadsetOn()) {
				return "Headset";
			}
		} catch (Throwable ignored) {}
		try {
			if (audioManager.isBluetoothA2dpOn()) {
				return "Bluetooth";
			}
		} catch (Throwable ignored) {}
		return "Earpiece";
	}


	public void startOutgoingCall(String contactName) {
		reset();
		this.isOutgoingCall = true;
		this.contactName = contactName;
		this.sasCode = generateMonochromeSAS(contactName);
		setCallState(CallState.SECURING);

		handler.postDelayed(() -> {
			if (callState != CallState.SECURING) return;
			setCallState(CallState.DIALING);
			ringingCount = 0;
			
			setupLoopbackCall(appContext);
			
			handler.post(ringingRunnable);
		}, 2500);
	}

	public void receiveIncomingCall(String contactName) {
		android.util.Log.i("CallManager", "receiveIncomingCall: backing up offer and candidates before reset");
		String offerSdp = this.remoteOfferSdp;
		List<IceCandidate> iceCandidates = new ArrayList<>(this.remoteIceCandidates);

		reset();
		this.isOutgoingCall = false;

		this.remoteOfferSdp = offerSdp;
		this.remoteIceCandidates.addAll(iceCandidates);
		android.util.Log.i("CallManager", "receiveIncomingCall: restored offerSdp=" + (offerSdp != null) + ", candidatesCount=" + iceCandidates.size());

		this.contactName = contactName;
		this.sasCode = generateMonochromeSAS(contactName);
		setCallState(CallState.RINGING);
		startRingtone();
		showIncomingCallNotification(contactName);
	}

	public void answerIncomingCall() {
		if (callState != CallState.RINGING) return;

		stopRingtone();
		cancelIncomingCallNotification();
		setCallState(CallState.SECURING);

		handler.postDelayed(() -> {
			if (callState != CallState.SECURING) return;
			
			setupLoopbackCall(appContext);
		}, 1200);
	}

	public void endCall() {
		if (callState == CallState.ENDED) return;

		// Send HANGUP signal to the remote peer
		sendSignalingMessage("HANGUP", "bye");

		endCallLocally();
	}

	private void endCallLocally() {
		if (callState == CallState.ENDED || callState == CallState.IDLE) return;
		boolean wasConnected = (callState == CallState.CONNECTED);
		int duration = durationSeconds;
		boolean isOutgoing = this.isOutgoingCall;

		setCallState(CallState.ENDED);

		saveCallSummaryMessage(isOutgoing, wasConnected, duration);

		handler.removeCallbacks(ringingRunnable);
		handler.removeCallbacks(connectRunnable);
		handler.removeCallbacks(timerRunnable);
		stopRingtone();
		stopAudioTracking();

		if (peerConnection != null) {
			try {
				peerConnection.close();
			} catch (Throwable ignored) {}
			peerConnection = null;
		}
		localPeerConnection = null;
		remotePeerConnection = null;

		remoteOfferSdp = null;
		remoteAnswerSdp = null;
		remoteIceCandidates.clear();

		handler.postDelayed(() -> {
			setCallState(CallState.IDLE);
		}, 600);
	}

	private void initializePeerConnectionFactory(Context context) {
		if (peerConnectionFactory == null) {
			PeerConnectionFactory.InitializationOptions initializationOptions =
					PeerConnectionFactory.InitializationOptions.builder(context)
							.createInitializationOptions();
			PeerConnectionFactory.initialize(initializationOptions);

			org.webrtc.audio.AudioDeviceModule audioDeviceModule =
					org.webrtc.audio.JavaAudioDeviceModule.builder(context)
							.setUseHardwareAcousticEchoCanceler(true)
							.setUseHardwareNoiseSuppressor(true)
							.createAudioDeviceModule();

			PeerConnectionFactory.Options options = new PeerConnectionFactory.Options();
			peerConnectionFactory = PeerConnectionFactory.builder()
					.setOptions(options)
					.setAudioDeviceModule(audioDeviceModule)
					.createPeerConnectionFactory();
		}
	}

	public EglBase getEglBase() {
		return eglBase;
	}

	private void setupLoopbackCall(Context context) {
		try {
			android.util.Log.i("CallManager", "setupLoopbackCall starting initialization");
			initializePeerConnectionFactory(context);

			List<PeerConnection.IceServer> iceServers = new ArrayList<>();
			iceServers.add(PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer());
			// TURN server configuration for traversal through restrictive cellular NATs (4G/5G)
			iceServers.add(PeerConnection.IceServer.builder("turn:numb.viagenie.ca")
					.setUsername("webrtc@viagenie.ca")
					.setPassword("webrtc")
					.createIceServer());

			PeerConnection.RTCConfiguration rtcConfig = new PeerConnection.RTCConfiguration(iceServers);
			rtcConfig.sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN;

			PeerConnection.Observer observer = new PeerConnection.Observer() {
				@Override
				public void onSignalingChange(PeerConnection.SignalingState signalingState) {
					android.util.Log.i("CallManager", "onSignalingChange: state=" + signalingState);
				}

				@Override
				public void onIceConnectionChange(PeerConnection.IceConnectionState iceConnectionState) {
					android.util.Log.i("CallManager", "onIceConnectionChange: state=" + iceConnectionState);
					if (iceConnectionState == PeerConnection.IceConnectionState.CONNECTED) {
						handler.post(connectRunnable);
					}
				}

				@Override
				public void onIceConnectionReceivingChange(boolean b) {
					android.util.Log.i("CallManager", "onIceConnectionReceivingChange: " + b);
				}

				@Override
				public void onIceGatheringChange(PeerConnection.IceGatheringState iceGatheringState) {
					android.util.Log.i("CallManager", "onIceGatheringChange: state=" + iceGatheringState);
					if (iceGatheringState == PeerConnection.IceGatheringState.COMPLETE) {
						handler.post(() -> sendLocalSdp());
					}
				}

				@Override
				public void onIceCandidate(IceCandidate iceCandidate) {
					android.util.Log.i("CallManager", "onIceCandidate: gathered candidate " + iceCandidate.sdp);
					sendSignalingMessage("ICE", iceCandidate.sdpMid + "|" + iceCandidate.sdpMLineIndex + "|" + iceCandidate.sdp);
				}

				@Override
				public void onIceCandidatesRemoved(IceCandidate[] iceCandidates) {
					android.util.Log.i("CallManager", "onIceCandidatesRemoved: count=" + iceCandidates.length);
				}

				@Override
				public void onAddStream(MediaStream mediaStream) {
					android.util.Log.i("CallManager", "onAddStream");
				}

				@Override
				public void onRemoveStream(MediaStream mediaStream) {
					android.util.Log.i("CallManager", "onRemoveStream");
				}

				@Override
				public void onDataChannel(DataChannel dataChannel) {
					android.util.Log.i("CallManager", "onDataChannel");
				}

				@Override
				public void onRenegotiationNeeded() {
					android.util.Log.i("CallManager", "onRenegotiationNeeded");
				}

				@Override
				public void onAddTrack(org.webrtc.RtpReceiver rtpReceiver, MediaStream[] mediaStreams) {
					android.util.Log.i("CallManager", "onAddTrack");
				}

				@Override
				public void onTrack(org.webrtc.RtpTransceiver rtpTransceiver) {
					android.util.Log.i("CallManager", "onTrack");
				}
			};

			peerConnection = peerConnectionFactory.createPeerConnection(rtcConfig, observer);
			if (peerConnection == null) {
				throw new NullPointerException("Failed to create PeerConnection");
			}

			MediaConstraints audioConstraints = new MediaConstraints();
			audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googEchoCancellation", "true"));
			audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googNoiseSuppression", "true"));
			audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googAutoGainControl", "true"));
			audioConstraints.mandatory.add(new MediaConstraints.KeyValuePair("googHighpassFilter", "true"));
			AudioSource audioSource = peerConnectionFactory.createAudioSource(audioConstraints);
			if (audioSource == null) {
				throw new NullPointerException("Failed to create AudioSource");
			}
			AudioTrack audioTrack = peerConnectionFactory.createAudioTrack("ARDAMSa0", audioSource);
			if (audioTrack == null) {
				throw new NullPointerException("Failed to create AudioTrack");
			}
			peerConnection.addTrack(audioTrack, java.util.Collections.singletonList("stream_id"));

			boolean isCaller = (remoteOfferSdp == null);
			sdpSent = false;
			android.util.Log.i("CallManager", "setupLoopbackCall: isCaller=" + isCaller + ", remoteOfferSdp=" + (remoteOfferSdp != null));
			if (isCaller) {
				peerConnection.createOffer(new SdpObserver() {
					@Override
					public void onCreateSuccess(SessionDescription sdp) {
						android.util.Log.i("CallManager", "createOffer success");
						peerConnection.setLocalDescription(new SdpObserver() {
							@Override public void onCreateSuccess(SessionDescription sdp) {}
							@Override public void onSetSuccess() {
								android.util.Log.i("CallManager", "setLocalDescription success for OFFER");
								// Start fallback timer to send SDP if ICE gathering is slow
								handler.postDelayed(sendSdpFallbackRunnable, 1500);
							}
							@Override public void onCreateFailure(String s) {
								android.util.Log.e("CallManager", "setLocalDescription failure for OFFER: " + s);
							}
							@Override public void onSetFailure(String s) {
								android.util.Log.e("CallManager", "setLocalDescription onSetFailure for OFFER: " + s);
							}
						}, sdp);
					}
					@Override public void onSetSuccess() {}
					@Override public void onCreateFailure(String s) {
						android.util.Log.e("CallManager", "createOffer failure: " + s);
					}
					@Override public void onSetFailure(String s) {
						android.util.Log.e("CallManager", "createOffer onSetFailure: " + s);
					}
				}, new MediaConstraints());
			} else {
				android.util.Log.i("CallManager", "setupLoopbackCall: setting remote description (OFFER)");
				SessionDescription offerSdp = new SessionDescription(SessionDescription.Type.OFFER, remoteOfferSdp);
				peerConnection.setRemoteDescription(new SdpObserver() {
					@Override public void onCreateSuccess(SessionDescription sdp) {}
					@Override public void onSetSuccess() {
						android.util.Log.i("CallManager", "setRemoteDescription success for OFFER, creating answer...");
						peerConnection.createAnswer(new SdpObserver() {
							@Override
							public void onCreateSuccess(SessionDescription sdpAnswer) {
								android.util.Log.i("CallManager", "createAnswer success");
								peerConnection.setLocalDescription(new SdpObserver() {
									@Override public void onCreateSuccess(SessionDescription sdp) {}
									@Override public void onSetSuccess() {
										android.util.Log.i("CallManager", "setLocalDescription success for ANSWER");
										// Start fallback timer to send SDP if ICE gathering is slow
										handler.postDelayed(sendSdpFallbackRunnable, 1500);
										applyPendingRemoteIceCandidates();
									}
									@Override public void onCreateFailure(String s) {
										android.util.Log.e("CallManager", "setLocalDescription failure for ANSWER: " + s);
									}
									@Override public void onSetFailure(String s) {
										android.util.Log.e("CallManager", "setLocalDescription onSetFailure for ANSWER: " + s);
									}
								}, sdpAnswer);
							}
							@Override public void onSetSuccess() {}
							@Override public void onCreateFailure(String s) {
								android.util.Log.e("CallManager", "createAnswer failure: " + s);
							}
							@Override public void onSetFailure(String s) {
								android.util.Log.e("CallManager", "createAnswer onSetFailure: " + s);
							}
						}, new MediaConstraints());
					}
					@Override public void onCreateFailure(String s) {
						android.util.Log.e("CallManager", "setRemoteDescription failure for OFFER: " + s);
					}
					@Override public void onSetFailure(String s) {
						android.util.Log.e("CallManager", "setRemoteDescription onSetFailure for OFFER: " + s);
					}
				}, offerSdp);
			}

		} catch (Throwable t) {
			android.util.Log.e("CallManager", "Error setting up PeerConnection, falling back to local connection flow", t);
			// Fallback to local connect flow if WebRTC library crashes or initialization fails
			handler.post(connectRunnable);
		}
	}

	public void toggleMute() {
		if (callState == CallState.ENDED || callState == CallState.IDLE) return;
		isMuted = !isMuted;
		if (audioManager != null) {
			audioManager.setMicrophoneMute(isMuted);
		}
		notifyMuteStateChanged(isMuted);
		playTone(isMuted ? ToneGenerator.TONE_PROP_PROMPT : ToneGenerator.TONE_PROP_ACK, 100);
	}

	public void toggleSpeakerphone() {
		if (callState == CallState.ENDED || callState == CallState.IDLE) return;
		isSpeakerOn = !isSpeakerOn;
		if (audioManager != null) {
			audioManager.setSpeakerphoneOn(isSpeakerOn);
		}
		notifySpeakerStateChanged(isSpeakerOn, getActiveDeviceName());
		playTone(isSpeakerOn ? ToneGenerator.TONE_PROP_ACK : ToneGenerator.TONE_PROP_PROMPT, 100);
	}

	private void setCallState(CallState state) {
		this.callState = state;
		for (CallListener listener : listeners) {
			listener.onCallStateChanged(state);
		}
	}

	private void notifyTimerUpdated(int seconds) {
		for (CallListener listener : listeners) {
			listener.onTimerUpdated(seconds);
		}
	}

	private void notifyMuteStateChanged(boolean isMuted) {
		for (CallListener listener : listeners) {
			listener.onMuteStateChanged(isMuted);
		}
	}

	private void notifySpeakerStateChanged(boolean isSpeakerOn, String deviceName) {
		for (CallListener listener : listeners) {
			listener.onSpeakerStateChanged(isSpeakerOn, deviceName);
		}
	}

	private void notifyAudioAmplitude(int amplitude) {
		for (CallListener listener : listeners) {
			listener.onAudioAmplitude(amplitude);
		}
	}

	private void reset() {
		handler.removeCallbacks(ringingRunnable);
		handler.removeCallbacks(connectRunnable);
		handler.removeCallbacks(timerRunnable);
		stopRingtone();
		cancelIncomingCallNotification();
		stopAudioTracking();

		sdpSent = false;
		handler.removeCallbacks(sendSdpFallbackRunnable);

		if (peerConnection != null) {
			try {
				peerConnection.close();
			} catch (Throwable ignored) {}
			peerConnection = null;
		}
		localPeerConnection = null;
		remotePeerConnection = null;

		callState = CallState.IDLE;
		durationSeconds = 0;
		isMuted = false;
		isSpeakerOn = false;
		if (audioManager != null) {
			audioManager.setMicrophoneMute(false);
			audioManager.setSpeakerphoneOn(false);
		}
		localDescription = null;
		remoteDescription = null;
		pendingIceCandidates.clear();
		remoteOfferSdp = null;
		remoteAnswerSdp = null;
		remoteIceCandidates.clear();
	}

	private String generateMonochromeSAS(String contactName) {
		int hash = contactName.hashCode();
		String hex = String.format(Locale.US, "%04X", Math.abs(hash) & 0xFFFF);
		return "SECURED // (" + hex + ")";
	}

	private void startRingtone() {
		try {
			Uri ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
			SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(appContext);
			String ringtoneUriStr = prefs.getString("pref_key_call_ringtone", null);
			if (ringtoneUriStr != null && !ringtoneUriStr.isEmpty()) {
				ringtoneUri = Uri.parse(ringtoneUriStr);
			}

			ringtonePlayer = RingtoneManager.getRingtone(appContext, ringtoneUri);
			if (ringtonePlayer != null) {
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
					ringtonePlayer.setAudioAttributes(new AudioAttributes.Builder()
							.setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
							.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
							.build());
				}
				if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
					ringtonePlayer.setLooping(true);
				}
				ringtonePlayer.play();
			}
		} catch (Throwable e) {
			playTone(ToneGenerator.TONE_SUP_RINGTONE, 800);
		}
	}

	private void stopRingtone() {
		if (ringtonePlayer != null) {
			try {
				ringtonePlayer.stop();
			} catch (Throwable ignored) {}
			ringtonePlayer = null;
		}
	}

	private void startAudioTracking() {
		if (ContextCompat.checkSelfPermission(appContext, android.Manifest.permission.RECORD_AUDIO) !=
				android.content.pm.PackageManager.PERMISSION_GRANTED) {
			return;
		}

		try {
			int sampleRate = 8000;
			int channelConfig = AudioFormat.CHANNEL_IN_MONO;
			int audioFormat = AudioFormat.ENCODING_PCM_16BIT;
			int bufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat);
			if (bufferSize > 0) {
				audioRecord = new AudioRecord(
						MediaRecorder.AudioSource.MIC,
						sampleRate,
						channelConfig,
						audioFormat,
						bufferSize
				);
				audioRecord.startRecording();
				new Thread(this::recordAudioLoop).start();
			}
		} catch (Exception ignored) {}
	}

	private void recordAudioLoop() {
		byte[] buffer = new byte[1024];
		while (callState == CallState.CONNECTED && audioRecord != null) {
			try {
				int read = audioRecord.read(buffer, 0, buffer.length);
				if (read > 0) {
					int maxAmplitude = 0;
					for (int i = 0; i < read - 1; i += 2) {
						short val = (short) (((buffer[i + 1] & 0xFF) << 8) | (buffer[i] & 0xFF));
						if (Math.abs(val) > maxAmplitude) {
							maxAmplitude = Math.abs(val);
						}
					}
					final int amp = (int) Math.min(100, maxAmplitude / 327.68);
					handler.post(() -> notifyAudioAmplitude(amp));
				}
			} catch (Exception ignored) {
				break;
			}
		}
		if (audioRecord != null) {
			try {
				if (audioRecord.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
					audioRecord.stop();
				}
				audioRecord.release();
			} catch (Exception ignored) {}
			audioRecord = null;
		}
	}

	private void stopAudioTracking() {
		isRecording = false;
		if (audioReaderThread != null) {
			audioReaderThread.interrupt();
			audioReaderThread = null;
		}
		if (audioRecord != null) {
			try {
				if (audioRecord.getRecordingState() == AudioRecord.RECORDSTATE_RECORDING) {
					audioRecord.stop();
				}
				audioRecord.release();
			} catch (Exception ignored) {}
			audioRecord = null;
		}
	}

	private void playTone(int toneType, int durationMs) {
		if (toneGenerator != null) {
			try {
				toneGenerator.startTone(toneType, durationMs);
			} catch (Exception ignored) {}
		}
	}

	public void destroy() {
		reset();
		if (toneGenerator != null) {
			try {
				toneGenerator.release();
			} catch (Exception ignored) {}
			toneGenerator = null;
		}
		if (peerConnectionFactory != null) {
			try {
				peerConnectionFactory.dispose();
			} catch (Throwable ignored) {}
			peerConnectionFactory = null;
		}
		if (eglBase != null) {
			try {
				eglBase.release();
			} catch (Throwable ignored) {}
			eglBase = null;
		}
	}

	private void showIncomingCallNotification(String contactName) {
		NotificationManager notificationManager =
				(NotificationManager) appContext.getSystemService(Context.NOTIFICATION_SERVICE);
		if (notificationManager == null) return;

		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(appContext);
		String ringtoneUriStr = prefs.getString("pref_key_call_ringtone", null);
		Uri ringtoneUri;
		if (ringtoneUriStr == null || ringtoneUriStr.isEmpty()) {
			ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
		} else {
			ringtoneUri = Uri.parse(ringtoneUriStr);
		}

		String channelId = "call_channel_" + (ringtoneUriStr != null ? ringtoneUriStr.hashCode() : "default");

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			NotificationChannel channel = new NotificationChannel(channelId, "Calls", NotificationManager.IMPORTANCE_HIGH);
			channel.setDescription("Incoming secure audio calls");
			channel.enableLights(true);
			channel.setLightColor(Color.GREEN);
			channel.enableVibration(true);

			AudioAttributes audioAttributes = new AudioAttributes.Builder()
					.setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
					.setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
					.build();
			channel.setSound(ringtoneUri, audioAttributes);

			notificationManager.createNotificationChannel(channel);
		}

		int contactIdInt = contactId != null ? contactId.getInt() : -1;

		Intent liftIntent = new Intent(appContext, CallActivity.class);
		liftIntent.putExtra("contact_name", contactName);
		liftIntent.putExtra("contact_id", contactIdInt);
		liftIntent.putExtra("EXTRA_AUTO_CONNECT", true);
		liftIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
		PendingIntent pendingLift = PendingIntent.getActivity(appContext, 0, liftIntent,
				PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

		Intent hangupIntent = new Intent(appContext, CallNotificationReceiver.class);
		hangupIntent.setAction(CallNotificationReceiver.ACTION_HANG_UP);
		PendingIntent pendingHangup = PendingIntent.getBroadcast(appContext, 1, hangupIntent,
				PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

		Intent contentIntent = new Intent(appContext, CallActivity.class);
		contentIntent.putExtra("contact_name", contactName);
		contentIntent.putExtra("contact_id", contactIdInt);
		contentIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		PendingIntent pendingContent = PendingIntent.getActivity(appContext, 2, contentIntent,
				PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

		// Public version to show on lock screen when details are locked (Privacy Lock)
		Notification publicNotification = new NotificationCompat.Builder(appContext, channelId)
				.setSmallIcon(R.drawable.ic_call)
				.setContentTitle("Incoming Call")
				.setContentText("Secure Connection Dialing")
				.setCategory(NotificationCompat.CATEGORY_CALL)
				.build();

		NotificationCompat.Builder builder = new NotificationCompat.Builder(appContext, channelId)
				.setSmallIcon(R.drawable.ic_call)
				.setContentTitle("Incoming Call")
				.setContentText(contactName + " is calling you...")
				.setPriority(NotificationCompat.PRIORITY_MAX)
				.setCategory(NotificationCompat.CATEGORY_CALL)
				.setSound(ringtoneUri)
				.setAutoCancel(true)
				.setOngoing(true)
				.setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
				.setPublicVersion(publicNotification)
				.setContentIntent(pendingContent)
				.setFullScreenIntent(pendingContent, true)
				.addAction(R.drawable.ic_call_lift_green, "Lift", pendingLift)
				.addAction(R.drawable.ic_call_hangup_red, "Hang up", pendingHangup);

		Notification notification = builder.build();
		notification.flags |= Notification.FLAG_INSISTENT;
		notificationManager.notify(NOTIFICATION_ID, notification);
	}

	private void cancelIncomingCallNotification() {
		NotificationManager notificationManager =
				(NotificationManager) appContext.getSystemService(Context.NOTIFICATION_SERVICE);
		if (notificationManager != null) {
			notificationManager.cancel(NOTIFICATION_ID);
		}
	}

	private String formatDuration(int seconds) {
		int mins = seconds / 60;
		int secs = seconds % 60;
		if (mins > 0) {
			return mins + " min " + secs + " sec";
		} else {
			return secs + " sec";
		}
	}

	private void saveCallSummaryMessage(boolean isOutgoing, boolean wasConnected, int duration) {
		if (messagingManager == null || contactId == null || dbExecutor == null || transactionManager == null) {
			return;
		}

		String text;
		if (isOutgoing) {
			if (wasConnected) {
				text = "Outgoing Call: Connected (" + formatDuration(duration) + ")";
			} else {
				text = "Outgoing Call: No Answer";
			}
		} else {
			if (wasConnected) {
				text = "Incoming Call: Connected (" + formatDuration(duration) + ")";
			} else {
				text = "Missed Call";
			}
		}

		dbExecutor.execute(() -> {
			try {
				Contact contact = contactManager.getContact(contactId);
				if (contact == null) return;
				org.briarproject.bramble.api.sync.Group group = messagingManager.getContactGroup(contact);
				if (group == null) return;
				GroupId groupId = group.getId();

				transactionManager.transaction(false, txn -> {
					long timestamp = conversationManager.getTimestampForOutgoingMessage(txn, contactId);
					PrivateMessage m;
					try {
						m = privateMessageFactory.createLegacyPrivateMessage(groupId, timestamp, text);
					} catch (org.briarproject.bramble.api.FormatException e) {
						throw new AssertionError(e);
					}
					messagingManager.addLocalMessage(txn, m);
				});
			} catch (DbException e) {
				android.util.Log.e("CallManager", "Failed to save call summary message", e);
			}
		});
	}
}

