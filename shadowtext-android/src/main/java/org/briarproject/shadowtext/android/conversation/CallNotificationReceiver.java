package org.briarproject.shadowtext.android.conversation;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.RingtoneManager;
import android.media.ToneGenerator;
import android.net.Uri;
import android.os.Build;

import org.briarproject.shadowtext.R;

import androidx.core.app.NotificationCompat;
import androidx.preference.PreferenceManager;

public class CallNotificationReceiver extends BroadcastReceiver {

	public static final String ACTION_SIMULATE_CALL = "org.briarproject.shadowtext.android.ACTION_SIMULATE_CALL";
	public static final String ACTION_LIFT = "org.briarproject.shadowtext.android.ACTION_LIFT";
	public static final String ACTION_HANG_UP = "org.briarproject.shadowtext.android.ACTION_HANG_UP";

	private static final int NOTIFICATION_ID = 10087;

	@Override
	public void onReceive(Context context, Intent intent) {
		String action = intent.getAction();
		if (action == null) return;

		NotificationManager notificationManager =
				(NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
		if (notificationManager == null) return;

		if (ACTION_SIMULATE_CALL.equals(action)) {
			showIncomingCallNotification(context, notificationManager);
		} else if (ACTION_LIFT.equals(action)) {
			// Answer call
			notificationManager.cancel(NOTIFICATION_ID);

			Intent callIntent = new Intent(context, CallActivity.class);
			callIntent.putExtra("contact_name", "Alice");
			callIntent.putExtra("avatar_text", "A");
			callIntent.putExtra("EXTRA_AUTO_CONNECT", true);
			callIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
			context.startActivity(callIntent);
		} else if (ACTION_HANG_UP.equals(action)) {
			// Decline call
			notificationManager.cancel(NOTIFICATION_ID);
			CallManager.getInstance(context).endCall();

			// Play quick disconnect tone
			try {
				ToneGenerator toneGenerator = new ToneGenerator(AudioManager.STREAM_VOICE_CALL, 80);
				toneGenerator.startTone(ToneGenerator.TONE_PROP_PROMPT, 300);
				new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(toneGenerator::release, 400);
			} catch (Exception ignored) {
			}
		}
	}

	private void showIncomingCallNotification(Context context, NotificationManager notificationManager) {
		SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
		String ringtoneUriStr = prefs.getString("pref_key_call_ringtone", null);
		Uri ringtoneUri;
		if (ringtoneUriStr == null || ringtoneUriStr.isEmpty()) {
			ringtoneUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
		} else {
			ringtoneUri = Uri.parse(ringtoneUriStr);
		}

		// Dynamically generate channel ID to bypass sound caches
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

		// Intent for Lift (Answer) - Start CallActivity directly to bypass Android 12+ notification trampoline restrictions
		Intent liftIntent = new Intent(context, CallActivity.class);
		liftIntent.putExtra("contact_name", "Alice");
		liftIntent.putExtra("avatar_text", "A");
		liftIntent.putExtra("EXTRA_AUTO_CONNECT", true);
		liftIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
		PendingIntent pendingLift = PendingIntent.getActivity(context, 0, liftIntent,
				PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

		// Intent for Hang up (Decline)
		Intent hangupIntent = new Intent(context, CallNotificationReceiver.class);
		hangupIntent.setAction(ACTION_HANG_UP);
		PendingIntent pendingHangup = PendingIntent.getBroadcast(context, 1, hangupIntent,
				PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

		// Intent when clicking the notification body
		Intent contentIntent = new Intent(context, CallActivity.class);
		contentIntent.putExtra("contact_name", "Alice");
		contentIntent.putExtra("avatar_text", "A");
		contentIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		PendingIntent pendingContent = PendingIntent.getActivity(context, 2, contentIntent,
				PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M ? PendingIntent.FLAG_IMMUTABLE : 0));

		NotificationCompat.Builder builder = new NotificationCompat.Builder(context, channelId)
				.setSmallIcon(R.drawable.ic_call)
				.setContentTitle("Incoming Call")
				.setContentText("Alice is calling you...")
				.setPriority(NotificationCompat.PRIORITY_MAX)
				.setCategory(NotificationCompat.CATEGORY_CALL)
				.setSound(ringtoneUri)
				.setAutoCancel(true)
				.setOngoing(true)
				.setContentIntent(pendingContent)
				.setFullScreenIntent(pendingContent, true) // Makes it display as float heads-up banner
				.addAction(R.drawable.ic_call_lift_green, "Lift", pendingLift)
				.addAction(R.drawable.ic_call_hangup_red, "Hang up", pendingHangup);

		Notification notification = builder.build();
		notification.flags |= Notification.FLAG_INSISTENT;
		notificationManager.notify(NOTIFICATION_ID, notification);
	}
}
