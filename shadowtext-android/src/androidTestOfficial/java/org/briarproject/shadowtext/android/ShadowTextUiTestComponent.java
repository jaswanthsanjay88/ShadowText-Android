package org.briarproject.shadowtext.android;

import org.briarproject.bramble.BrambleAndroidModule;
import org.briarproject.bramble.BrambleCoreModule;
import org.briarproject.bramble.account.ShadowTextAccountModule;
import org.briarproject.bramble.mailbox.ModularMailboxModule;
import org.briarproject.bramble.plugin.file.RemovableDriveModule;
import org.briarproject.bramble.system.ClockModule;
import org.briarproject.shadowtext.ShadowTextCoreModule;
import org.briarproject.shadowtext.android.account.SignInTestCreateAccount;
import org.briarproject.shadowtext.android.account.SignInTestSignIn;
import org.briarproject.shadowtext.android.attachment.AttachmentModule;
import org.briarproject.shadowtext.android.attachment.media.MediaModule;
import org.briarproject.shadowtext.android.navdrawer.NavDrawerActivityTest;

import javax.inject.Singleton;

import dagger.Component;

@Singleton
@Component(modules = {
		AppModule.class,
		AttachmentModule.class,
		ClockModule.class,
		MediaModule.class,
		RemovableDriveModule.class,
		ShadowTextCoreModule.class,
		BrambleAndroidModule.class,
		ShadowTextAccountModule.class,
		BrambleCoreModule.class,
		ModularMailboxModule.class
})
public interface ShadowTextUiTestComponent extends AndroidComponent {

	void inject(NavDrawerActivityTest test);

	void inject(SignInTestCreateAccount test);

	void inject(SignInTestSignIn test);

}
