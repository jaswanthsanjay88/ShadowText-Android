package org.briarproject.shadowtext.android;

import org.briarproject.bramble.BrambleAndroidModule;
import org.briarproject.bramble.BrambleCoreModule;
import org.briarproject.bramble.account.ShadowTextAccountModule;
import org.briarproject.bramble.mailbox.ModularMailboxModule;
import org.briarproject.bramble.plugin.file.RemovableDriveModule;
import org.briarproject.bramble.system.ClockModule;
import org.briarproject.shadowtext.ShadowTextCoreModule;
import org.briarproject.shadowtext.android.attachment.AttachmentModule;
import org.briarproject.shadowtext.android.attachment.media.MediaModule;
import org.briarproject.shadowtext.android.conversation.ConversationActivityScreenshotTest;
import org.briarproject.shadowtext.android.settings.SettingsActivityScreenshotTest;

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

	void inject(SetupDataTest test);

	void inject(ConversationActivityScreenshotTest test);

	void inject(SettingsActivityScreenshotTest test);

	void inject(PromoVideoTest test);

}
