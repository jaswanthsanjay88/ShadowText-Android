package org.briarproject.shadowtext.android.conversation;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import org.briarproject.shadowtext.R;
import org.briarproject.shadowtext.android.activity.ActivityComponent;
import org.briarproject.shadowtext.android.activity.ShadowTextActivity;
import org.briarproject.shadowtext.android.view.TextAvatarView;
import org.briarproject.nullsafety.MethodsNotNullByDefault;
import org.briarproject.nullsafety.ParametersNotNullByDefault;


import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.annotation.Nullable;

@MethodsNotNullByDefault
@ParametersNotNullByDefault
public class CallActivity extends ShadowTextActivity implements CallManager.CallListener {

	public static final String EXTRA_CONTACT_NAME = "contact_name";
	public static final String EXTRA_AVATAR_TEXT = "avatar_text";
	public static final String EXTRA_AVATAR_BYTES = "avatar_bytes";

	private TextView callerNameText;
	private TextView callStatusText;
	private TextView callTimerText;
	private TextAvatarView avatarView;

	private View groupMute;
	private View groupEndCall;
	private View groupSpeaker;
	private View groupAnswer;
	private View groupDecline;

	private View space1;
	private View space2;
	private View spaceIncoming;

	private View btnMute;
	private ImageView imgMute;
	private View btnSpeaker;
	private ImageView imgSpeaker;
	private View btnEndCall;
	private View btnAnswer;
	private View btnDecline;

	private TextView lblSpeaker;

	private View spectrumContainer;



	private final List<ValueAnimator> spectrumAnimators = new ArrayList<>();
	private final Handler handler = new Handler(Looper.getMainLooper());
	private AnimatorSet answerPulseSet;

	private CallViewModel viewModel;

	@Override
	public void injectActivity(ActivityComponent component) {
		component.inject(this);
	}

	@Override
	public void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_call);

		if (getSupportActionBar() != null) {
			getSupportActionBar().hide();
		}

		// Cancel incoming notification
		android.app.NotificationManager notificationManager =
				(android.app.NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
		if (notificationManager != null) {
			notificationManager.cancel(10087);
		}

		viewModel = new CallViewModel(this);

		int contactIdInt = getIntent().getIntExtra("contact_id", -1);
		if (contactIdInt != -1) {
			CallManager.getInstance(this).setContactId(new org.briarproject.bramble.api.contact.ContactId(contactIdInt));
		}

		bindViews();
		populateContactData();
		setupClickListeners();

		viewModel.addListener(this);

		// Start call flow simulation based on intent
		boolean isAutoConnect = getIntent().getBooleanExtra("EXTRA_AUTO_CONNECT", false);
		boolean isOutgoing = getIntent().getBooleanExtra("EXTRA_IS_OUTGOING", false);
		String contactName = getIntent().getStringExtra(EXTRA_CONTACT_NAME);
		if (contactName == null) contactName = "Alice";

		if (isAutoConnect) {
			viewModel.receiveIncomingCall(contactName);
			viewModel.answerCall();
		} else if (isOutgoing) {
			viewModel.startOutgoingCall(contactName);
		} else {
			viewModel.receiveIncomingCall(contactName);
		}
	}

	private void bindViews() {
		callerNameText = findViewById(R.id.callerName);
		callStatusText = findViewById(R.id.callStatus);
		callTimerText = findViewById(R.id.callTimer);
		avatarView = findViewById(R.id.callAvatar);

		groupMute = findViewById(R.id.groupMute);
		groupEndCall = findViewById(R.id.groupEndCall);
		groupSpeaker = findViewById(R.id.groupSpeaker);
		groupAnswer = findViewById(R.id.groupAnswer);
		groupDecline = findViewById(R.id.groupDecline);

		space1 = findViewById(R.id.space1);
		space2 = findViewById(R.id.space2);
		spaceIncoming = findViewById(R.id.spaceIncoming);

		btnMute = findViewById(R.id.btnMuteContainer);
		imgMute = findViewById(R.id.imgMute);
		btnSpeaker = findViewById(R.id.btnSpeakerContainer);
		imgSpeaker = findViewById(R.id.imgSpeaker);
		btnEndCall = findViewById(R.id.btnEndCall);

		btnAnswer = findViewById(R.id.btnAnswerContainer);
		btnDecline = findViewById(R.id.btnDeclineContainer);

		lblSpeaker = findViewById(R.id.lblSpeaker);

		spectrumContainer = findViewById(R.id.spectrumContainer);


	}

	private void populateContactData() {
		String contactName = getIntent().getStringExtra(EXTRA_CONTACT_NAME);
		String avatarText = getIntent().getStringExtra(EXTRA_AVATAR_TEXT);
		byte[] avatarBytes = getIntent().getByteArrayExtra(EXTRA_AVATAR_BYTES);

		if (contactName != null) {
			callerNameText.setText(contactName);
		}
		if (avatarView != null) {
			if (avatarBytes != null) {
				avatarView.setBackgroundBytes(avatarBytes);
			} else if (avatarText != null) {
				avatarView.setText(avatarText);
			} else if (contactName != null) {
				avatarView.setText(contactName.substring(0, Math.min(contactName.length(), 2)));
			}
		}
	}

	private void setupClickListeners() {
		btnMute.setOnClickListener(v -> viewModel.toggleMute());
		btnSpeaker.setOnClickListener(v -> viewModel.toggleSpeakerphone());
		btnEndCall.setOnClickListener(v -> viewModel.hangUp());
		btnAnswer.setOnClickListener(v -> viewModel.answerCall());
		btnDecline.setOnClickListener(v -> viewModel.hangUp());
	}

	private void updateControlsVisibility(CallState state) {
		if (state == CallState.DIALING || state == CallState.SECURING || state == CallState.CONNECTED) {
			groupMute.setVisibility(View.VISIBLE);
			groupEndCall.setVisibility(View.VISIBLE);
			groupSpeaker.setVisibility(View.VISIBLE);
			space1.setVisibility(View.VISIBLE);
			space2.setVisibility(View.VISIBLE);

			groupAnswer.setVisibility(View.GONE);
			groupDecline.setVisibility(View.GONE);
			spaceIncoming.setVisibility(View.GONE);

			stopAnswerPulse();
		} else if (state == CallState.RINGING) {
			groupMute.setVisibility(View.GONE);
			groupEndCall.setVisibility(View.GONE);
			groupSpeaker.setVisibility(View.GONE);
			space1.setVisibility(View.GONE);
			space2.setVisibility(View.GONE);

			groupAnswer.setVisibility(View.VISIBLE);
			groupDecline.setVisibility(View.VISIBLE);
			spaceIncoming.setVisibility(View.VISIBLE);

			startAnswerPulse();
		}
	}

	private void startAnswerPulse() {
		if (answerPulseSet == null && btnAnswer != null) {
			ObjectAnimator scaleX = ObjectAnimator.ofFloat(btnAnswer, "scaleX", 1.0f, 1.12f);
			ObjectAnimator scaleY = ObjectAnimator.ofFloat(btnAnswer, "scaleY", 1.0f, 1.12f);
			scaleX.setRepeatCount(ValueAnimator.INFINITE);
			scaleY.setRepeatCount(ValueAnimator.INFINITE);
			scaleX.setRepeatMode(ValueAnimator.REVERSE);
			scaleY.setRepeatMode(ValueAnimator.REVERSE);

			answerPulseSet = new AnimatorSet();
			answerPulseSet.playTogether(scaleX, scaleY);
			answerPulseSet.setDuration(800);
			answerPulseSet.start();
		}
	}

	private void stopAnswerPulse() {
		if (answerPulseSet != null) {
			answerPulseSet.cancel();
			answerPulseSet = null;
		}
		if (btnAnswer != null) {
			btnAnswer.setScaleX(1.0f);
			btnAnswer.setScaleY(1.0f);
		}
	}

	private void startSpectrumAnimation() {
		for (ValueAnimator animator : spectrumAnimators) {
			animator.cancel();
		}
		spectrumAnimators.clear();

		animateBar(findViewById(R.id.spectrumBar1), 12, 36, 400);
		animateBar(findViewById(R.id.spectrumBar2), 16, 44, 550);
		animateBar(findViewById(R.id.spectrumBar3), 10, 40, 480);
		animateBar(findViewById(R.id.spectrumBar4), 18, 46, 600);
		animateBar(findViewById(R.id.spectrumBar5), 8, 32, 450);
	}

	private void animateBar(View bar, int minHeightDp, int maxHeightDp, int duration) {
		if (bar == null) return;
		int minHeightPx = (int) android.util.TypedValue.applyDimension(
				android.util.TypedValue.COMPLEX_UNIT_DIP, minHeightDp, getResources().getDisplayMetrics());
		int maxHeightPx = (int) android.util.TypedValue.applyDimension(
				android.util.TypedValue.COMPLEX_UNIT_DIP, maxHeightDp, getResources().getDisplayMetrics());

		ValueAnimator animator = ValueAnimator.ofInt(minHeightPx, maxHeightPx);
		animator.addUpdateListener(animation -> {
			if (viewModel.getCallState() == CallState.ENDED) return;
			android.view.ViewGroup.LayoutParams params = bar.getLayoutParams();
			if (params != null) {
				params.height = (int) animation.getAnimatedValue();
				bar.setLayoutParams(params);
			}
		});
		animator.setDuration(duration);
		animator.setRepeatMode(ValueAnimator.REVERSE);
		animator.setRepeatCount(ValueAnimator.INFINITE);
		animator.start();
		spectrumAnimators.add(animator);
	}

	private void updateSpectrumFromMic(int amplitude) {
		int baseAmp = viewModel.isMuted() ? 0 : amplitude;
		int[][] ranges = {
			{12, 36},
			{16, 44},
			{10, 40},
			{18, 46},
			{8, 32}
		};

		View[] bars = {
			findViewById(R.id.spectrumBar1),
			findViewById(R.id.spectrumBar2),
			findViewById(R.id.spectrumBar3),
			findViewById(R.id.spectrumBar4),
			findViewById(R.id.spectrumBar5)
		};

		double time = System.currentTimeMillis() / 200.0;

		for (int i = 0; i < 5; i++) {
			View bar = bars[i];
			if (bar == null) continue;

			int min = ranges[i][0];
			int max = ranges[i][1];

			double factor = baseAmp / 100.0;
			if (baseAmp < 5) {
				factor = 0.05 + 0.15 * Math.abs(Math.sin(time + i));
			} else {
				double sine = 0.5 + 0.5 * Math.sin(time * 1.5 + i * 2.0);
				factor = Math.min(1.0, factor * (0.4 + 0.6 * sine));
			}

			int heightDp = min + (int) ((max - min) * factor);
			int heightPx = (int) android.util.TypedValue.applyDimension(
					android.util.TypedValue.COMPLEX_UNIT_DIP, heightDp, getResources().getDisplayMetrics());

			android.view.ViewGroup.LayoutParams params = bar.getLayoutParams();
			params.height = heightPx;
			bar.setLayoutParams(params);
		}
	}

	@Override
	public void onCallStateChanged(CallState state) {
		runOnUiThread(() -> {
			updateControlsVisibility(state);

			switch (state) {
				case IDLE:
					break;
				case DIALING:
					callStatusText.setText("Dialing...");
					callStatusText.setTextColor(Color.parseColor("#E5E7EB"));
					break;
				case RINGING:
					boolean isOutgoing = getIntent().getBooleanExtra("EXTRA_IS_OUTGOING", false);
					if (isOutgoing) {
						callStatusText.setText(R.string.calling_ringing);
					} else {
						callStatusText.setText("Incoming Secure Call...");
					}
					callStatusText.setTextColor(Color.parseColor("#E5E7EB"));
					break;
				case SECURING:
					callStatusText.setText("Securing onion tunnel...");
					callStatusText.setTextColor(Color.parseColor("#E5E7EB"));
					break;
				case CONNECTED:
					callStatusText.setText(R.string.calling_connected);
					callStatusText.setTextColor(Color.parseColor("#E5E7EB"));
					callTimerText.setVisibility(View.VISIBLE);

					if (spectrumContainer != null) {
						spectrumContainer.setVisibility(View.VISIBLE);
					}



					if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) !=
							android.content.pm.PackageManager.PERMISSION_GRANTED) {
						startSpectrumAnimation();
					}
					break;
				case ENDED:
					stopAnswerPulse();
					callStatusText.setText(R.string.calling_ended);
					callStatusText.setTextColor(Color.parseColor("#A0A0A0"));
					callTimerText.setTextColor(Color.GRAY);

					groupMute.animate().alpha(0f).setDuration(400).start();
					groupSpeaker.animate().alpha(0f).setDuration(400).start();
					if (spectrumContainer != null) {
						spectrumContainer.animate().alpha(0f).setDuration(400).start();
					}




					avatarView.animate().scaleX(0.8f).scaleY(0.8f).alpha(0.5f).setDuration(500)
							.setListener(new AnimatorListenerAdapter() {
								@Override
								public void onAnimationEnd(Animator animation) {
									finish();
									overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
								}
							}).start();
					break;
			}
		});
	}

	@Override
	public void onTimerUpdated(int seconds) {
		runOnUiThread(() -> {
			int minutes = seconds / 60;
			int secs = seconds % 60;
			callTimerText.setText(String.format(Locale.US, "%02d:%02d", minutes, secs));
		});
	}

	@Override
	public void onMuteStateChanged(boolean isMuted) {
		runOnUiThread(() -> {
			btnMute.setSelected(isMuted);
			if (isMuted) {
				imgMute.setImageResource(R.drawable.ic_mic_muted_custom);
				imgMute.setColorFilter(Color.BLACK);
				Toast.makeText(this, R.string.calling_mic_muted, Toast.LENGTH_SHORT).show();
			} else {
				imgMute.setImageResource(R.drawable.ic_mic_custom);
				imgMute.setColorFilter(Color.WHITE);
				Toast.makeText(this, R.string.calling_mic_unmuted, Toast.LENGTH_SHORT).show();
			}
		});
	}

	@Override
	public void onSpeakerStateChanged(boolean isSpeakerOn, String activeDeviceName) {
		runOnUiThread(() -> {
			btnSpeaker.setSelected(isSpeakerOn);
			imgSpeaker.setColorFilter(isSpeakerOn ? Color.BLACK : Color.WHITE);
			lblSpeaker.setText(activeDeviceName);
			Toast.makeText(this, isSpeakerOn ? "Speakerphone On" : "Speakerphone Off", Toast.LENGTH_SHORT).show();
		});
	}

	@Override
	public void onAudioAmplitude(int amplitude) {
		runOnUiThread(() -> updateSpectrumFromMic(amplitude));
	}

	@Override
	public void onDestroy() {
		viewModel.removeListener(this);
		stopAnswerPulse();
		for (ValueAnimator animator : spectrumAnimators) {
			animator.cancel();
		}
		spectrumAnimators.clear();

		super.onDestroy();
	}

	@Override
	public void onBackPressed() {
		viewModel.hangUp();
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == 101) {
			if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
				Toast.makeText(this, "Microphone permission granted.", Toast.LENGTH_SHORT).show();
			} else {
				Toast.makeText(this, "Microphone permission is required for voice calls.", Toast.LENGTH_LONG).show();
				viewModel.hangUp();
			}
		}
	}
}
