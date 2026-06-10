package org.briarproject.shadowtext.android.conversation;

import android.content.Context;

public class CallViewModel {

	private final CallManager callManager;

	public CallViewModel(Context context) {
		this.callManager = CallManager.getInstance(context);
	}

	public void addListener(CallManager.CallListener listener) {
		callManager.addListener(listener);
	}

	public void removeListener(CallManager.CallListener listener) {
		callManager.removeListener(listener);
	}

	public CallState getCallState() {
		return callManager.getCallState();
	}

	public String getContactName() {
		return callManager.getContactName();
	}

	public String getSasCode() {
		return callManager.getSasCode();
	}

	public boolean isMuted() {
		return callManager.isMuted();
	}

	public boolean isSpeakerOn() {
		return callManager.isSpeakerOn();
	}

	public String getActiveDeviceName() {
		return callManager.getActiveDeviceName();
	}

	public void startOutgoingCall(String contactName) {
		callManager.startOutgoingCall(contactName);
	}

	public void receiveIncomingCall(String contactName) {
		callManager.receiveIncomingCall(contactName);
	}

	public void answerCall() {
		callManager.answerIncomingCall();
	}

	public void hangUp() {
		callManager.endCall();
	}

	public void toggleMute() {
		callManager.toggleMute();
	}

	public void toggleSpeakerphone() {
		callManager.toggleSpeakerphone();
	}
}
