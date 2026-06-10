package org.briarproject.shadowtext.android.panic;

import android.os.Bundle;
import android.view.MenuItem;

import org.briarproject.shadowtext.R;
import org.briarproject.shadowtext.android.activity.ActivityComponent;
import org.briarproject.shadowtext.android.activity.ShadowTextActivity;

import androidx.appcompat.app.ActionBar;

public class PanicPreferencesActivity extends ShadowTextActivity {

	@Override
	public void onCreate(Bundle bundle) {
		super.onCreate(bundle);

		ActionBar actionBar = getSupportActionBar();
		if (actionBar != null) {
			actionBar.setHomeButtonEnabled(true);
			actionBar.setDisplayHomeAsUpEnabled(true);
		}

		setContentView(R.layout.activity_panic_preferences);
	}

	@Override
	public void injectActivity(ActivityComponent component) {
		component.inject(this);
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (item.getItemId() == android.R.id.home) {
			onBackPressed();
			return true;
		}
		return false;
	}
}
