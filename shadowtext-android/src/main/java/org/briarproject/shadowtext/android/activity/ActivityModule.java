package org.briarproject.shadowtext.android.activity;

import android.app.Activity;

import org.briarproject.shadowtext.android.controller.ShadowTextController;
import org.briarproject.shadowtext.android.controller.ShadowTextControllerImpl;
import org.briarproject.shadowtext.android.controller.DbController;
import org.briarproject.shadowtext.android.controller.DbControllerImpl;

import dagger.Module;
import dagger.Provides;

import static org.briarproject.shadowtext.android.ShadowTextService.ShadowTextServiceConnection;

@Module
public class ActivityModule {

	private final BaseActivity activity;

	public ActivityModule(BaseActivity activity) {
		this.activity = activity;
	}

	@ActivityScope
	@Provides
	BaseActivity provideBaseActivity() {
		return activity;
	}

	@ActivityScope
	@Provides
	Activity provideActivity() {
		return activity;
	}

	@ActivityScope
	@Provides
	protected ShadowTextController provideShadowTextController(
			ShadowTextControllerImpl briarController) {
		activity.addLifecycleController(briarController);
		return briarController;
	}

	@ActivityScope
	@Provides
	DbController provideDBController(DbControllerImpl dbController) {
		return dbController;
	}

	@ActivityScope
	@Provides
	ShadowTextServiceConnection provideShadowTextServiceConnection() {
		return new ShadowTextServiceConnection();
	}
}
