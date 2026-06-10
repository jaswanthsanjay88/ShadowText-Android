package org.briarproject.shadowtext.android.settings;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.briarproject.shadowtext.R;
import org.briarproject.nullsafety.MethodsNotNullByDefault;
import org.briarproject.nullsafety.ParametersNotNullByDefault;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;

@MethodsNotNullByDefault
@ParametersNotNullByDefault
public class CallsFragment extends PreferenceFragmentCompat {

	private static final int REQUEST_CODE_RINGTONE_PICKER = 1999;

	private Preference ringtonePreference;
	private Preference simulateCallPreference;

	@Override
	public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
		addPreferencesFromResource(R.xml.settings_calls);

		ringtonePreference = findPreference("pref_key_call_ringtone");
		simulateCallPreference = findPreference("pref_key_call_simulate");

		updateRingtoneSummary();

		ringtonePreference.setOnPreferenceClickListener(preference -> {
			pickRingtone();
			return true;
		});

		simulateCallPreference.setOnPreferenceClickListener(preference -> {
			simulateIncomingCall();
			return true;
		});
	}

	private void updateRingtoneSummary() {
		if (ringtonePreference == null) return;
		SharedPreferences prefs = getPreferenceManager().getSharedPreferences();
		String name = prefs.getString("pref_key_call_ringtone_name", null);
		if (name == null || name.isEmpty()) {
			ringtonePreference.setSummary("Default Ringtone");
		} else {
			ringtonePreference.setSummary(name);
		}
	}

	private void pickRingtone() {
		Intent intent = new Intent(RingtoneManager.ACTION_RINGTONE_PICKER);
		intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_RINGTONE);
		intent.putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Call Ringtone");
		intent.putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true);
		intent.putExtra(RingtoneManager.EXTRA_RINGTONE_DEFAULT_URI, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE));

		SharedPreferences prefs = getPreferenceManager().getSharedPreferences();
		String existingUriStr = prefs.getString("pref_key_call_ringtone", null);
		if (existingUriStr != null && !existingUriStr.isEmpty()) {
			intent.putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, Uri.parse(existingUriStr));
		}

		if (intent.resolveActivity(requireActivity().getPackageManager()) != null) {
			startActivityForResult(intent, REQUEST_CODE_RINGTONE_PICKER);
		} else {
			Toast.makeText(getContext(), "Cannot open ringtone picker", Toast.LENGTH_SHORT).show();
		}
	}

	private void simulateIncomingCall() {
		// For Android 13+ (API 33+), check for POST_NOTIFICATIONS permission
		if (android.os.Build.VERSION.SDK_INT >= 33) {
			if (androidx.core.content.ContextCompat.checkSelfPermission(requireContext(),
					"android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED) {
				requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 102);
				return;
			}
		}

		Toast.makeText(getContext(), "Simulating incoming call in 2 seconds...", Toast.LENGTH_SHORT).show();
		new Handler(Looper.getMainLooper()).postDelayed(() -> {
			if (isAdded() && getContext() != null) {
				Intent intent = new Intent("org.briarproject.shadowtext.android.ACTION_SIMULATE_CALL");
				intent.setPackage(getContext().getPackageName());
				getContext().sendBroadcast(intent);
			}
		}, 2000);
	}

	@Override
	public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
		super.onRequestPermissionsResult(requestCode, permissions, grantResults);
		if (requestCode == 102) {
			if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
				simulateIncomingCall();
			} else {
				Toast.makeText(getContext(), "Notification permission is required to simulate calls.", Toast.LENGTH_LONG).show();
			}
		}
	}

	@Override
	public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
		super.onActivityResult(requestCode, resultCode, data);
		if (requestCode == REQUEST_CODE_RINGTONE_PICKER && resultCode == Activity.RESULT_OK && data != null) {
			Uri uri = data.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
			SharedPreferences.Editor editor = getPreferenceManager().getSharedPreferences().edit();
			if (uri != null) {
				editor.putString("pref_key_call_ringtone", uri.toString());
				try {
					Ringtone ringtone = RingtoneManager.getRingtone(getContext(), uri);
					if (ringtone != null) {
						editor.putString("pref_key_call_ringtone_name", ringtone.getTitle(getContext()));
					} else {
						editor.putString("pref_key_call_ringtone_name", "Selected Ringtone");
					}
				} catch (Exception e) {
					editor.putString("pref_key_call_ringtone_name", "Selected Ringtone");
				}
			} else {
				editor.putString("pref_key_call_ringtone", "");
				editor.putString("pref_key_call_ringtone_name", "Silent");
			}
			editor.apply();
			updateRingtoneSummary();
		}
	}

	@Override
	public void onStart() {
		super.onStart();
		requireActivity().setTitle("Call Settings");
	}
}
