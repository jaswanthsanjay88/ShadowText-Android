package org.briarproject.shadowtext.android;

import org.briarproject.android.dontkillmelib.wakelock.AndroidWakeLockManager;
import org.briarproject.bramble.BrambleAndroidEagerSingletons;
import org.briarproject.bramble.BrambleAndroidModule;
import org.briarproject.bramble.BrambleAppComponent;
import org.briarproject.bramble.BrambleCoreEagerSingletons;
import org.briarproject.bramble.BrambleCoreModule;
import org.briarproject.bramble.account.ShadowTextAccountModule;
import org.briarproject.bramble.api.FeatureFlags;
import org.briarproject.bramble.api.account.AccountManager;
import org.briarproject.bramble.api.connection.ConnectionRegistry;
import org.briarproject.bramble.api.contact.ContactExchangeManager;
import org.briarproject.bramble.api.contact.ContactManager;
import org.briarproject.bramble.api.crypto.CryptoExecutor;
import org.briarproject.bramble.api.crypto.PasswordStrengthEstimator;
import org.briarproject.bramble.api.db.DatabaseExecutor;
import org.briarproject.bramble.api.db.TransactionManager;
import org.briarproject.bramble.api.event.EventBus;
import org.briarproject.bramble.api.identity.IdentityManager;
import org.briarproject.bramble.api.keyagreement.KeyAgreementTask;
import org.briarproject.bramble.api.keyagreement.PayloadEncoder;
import org.briarproject.bramble.api.keyagreement.PayloadParser;
import org.briarproject.bramble.api.lifecycle.IoExecutor;
import org.briarproject.bramble.api.lifecycle.LifecycleManager;
import org.briarproject.bramble.api.plugin.PluginManager;
import org.briarproject.bramble.api.settings.SettingsManager;
import org.briarproject.bramble.api.system.AndroidExecutor;
import org.briarproject.bramble.api.system.Clock;
import org.briarproject.bramble.mailbox.ModularMailboxModule;
import org.briarproject.bramble.plugin.file.RemovableDriveModule;
import org.briarproject.bramble.system.ClockModule;
import org.briarproject.shadowtext.ShadowTextCoreEagerSingletons;
import org.briarproject.shadowtext.ShadowTextCoreModule;
import org.briarproject.shadowtext.android.attachment.AttachmentModule;
import org.briarproject.shadowtext.android.attachment.media.MediaModule;
import org.briarproject.shadowtext.android.contact.connect.BluetoothIntroFragment;
import org.briarproject.shadowtext.android.conversation.glide.ShadowTextModelLoader;
import org.briarproject.shadowtext.android.hotspot.AbstractTabsFragment;
import org.briarproject.shadowtext.android.hotspot.FallbackFragment;
import org.briarproject.shadowtext.android.hotspot.HotspotIntroFragment;
import org.briarproject.shadowtext.android.hotspot.ManualHotspotFragment;
import org.briarproject.shadowtext.android.hotspot.QrHotspotFragment;
import org.briarproject.shadowtext.android.logging.CachingLogHandler;
import org.briarproject.shadowtext.android.login.SignInReminderReceiver;
import org.briarproject.shadowtext.android.mailbox.ErrorFragment;
import org.briarproject.shadowtext.android.mailbox.ErrorWizardFragment;
import org.briarproject.shadowtext.android.mailbox.MailboxScanFragment;
import org.briarproject.shadowtext.android.mailbox.MailboxStatusFragment;
import org.briarproject.shadowtext.android.mailbox.OfflineFragment;
import org.briarproject.shadowtext.android.mailbox.SetupDownloadFragment;
import org.briarproject.shadowtext.android.mailbox.SetupIntroFragment;
import org.briarproject.shadowtext.android.removabledrive.ChooserFragment;
import org.briarproject.shadowtext.android.removabledrive.ReceiveFragment;
import org.briarproject.shadowtext.android.removabledrive.SendFragment;
import org.briarproject.shadowtext.android.settings.ConnectionsFragment;
import org.briarproject.shadowtext.android.settings.NotificationsFragment;
import org.briarproject.shadowtext.android.settings.SecurityFragment;
import org.briarproject.shadowtext.android.settings.SettingsFragment;
import org.briarproject.shadowtext.android.view.EmojiTextInputView;
import org.briarproject.shadowtext.api.android.AndroidNotificationManager;
import org.briarproject.shadowtext.api.android.DozeWatchdog;
import org.briarproject.shadowtext.api.android.LockManager;
import org.briarproject.shadowtext.api.android.ScreenFilterMonitor;
import org.briarproject.shadowtext.api.attachment.AttachmentReader;
import org.briarproject.shadowtext.api.autodelete.AutoDeleteManager;
import org.briarproject.shadowtext.api.blog.BlogManager;
import org.briarproject.shadowtext.api.blog.BlogPostFactory;
import org.briarproject.shadowtext.api.blog.BlogSharingManager;
import org.briarproject.shadowtext.api.client.MessageTracker;
import org.briarproject.shadowtext.api.conversation.ConversationManager;
import org.briarproject.shadowtext.api.forum.ForumManager;
import org.briarproject.shadowtext.api.forum.ForumSharingManager;
import org.briarproject.shadowtext.api.identity.AuthorManager;
import org.briarproject.shadowtext.api.introduction.IntroductionManager;
import org.briarproject.shadowtext.api.messaging.MessagingManager;
import org.briarproject.shadowtext.api.messaging.PrivateMessageFactory;
import org.briarproject.shadowtext.api.privategroup.GroupMessageFactory;
import org.briarproject.shadowtext.api.privategroup.PrivateGroupFactory;
import org.briarproject.shadowtext.api.privategroup.PrivateGroupManager;
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationFactory;
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationManager;
import org.briarproject.shadowtext.api.test.TestDataCreator;
import org.briarproject.onionwrapper.CircumventionProvider;
import org.briarproject.onionwrapper.LocationUtils;

import java.util.concurrent.Executor;

import javax.inject.Singleton;

import androidx.lifecycle.ViewModelProvider;
import dagger.Component;

@Singleton
@Component(modules = {
		BrambleCoreModule.class,
		ShadowTextCoreModule.class,
		BrambleAndroidModule.class,
		ShadowTextAccountModule.class,
		AppModule.class,
		AttachmentModule.class,
		ClockModule.class,
		MediaModule.class,
		ModularMailboxModule.class,
		RemovableDriveModule.class
})
public interface AndroidComponent
		extends BrambleCoreEagerSingletons, BrambleAndroidEagerSingletons,
		ShadowTextCoreEagerSingletons, AndroidEagerSingletons, BrambleAppComponent {

	// Exposed objects
	@CryptoExecutor
	Executor cryptoExecutor();

	PasswordStrengthEstimator passwordStrengthIndicator();

	@DatabaseExecutor
	Executor databaseExecutor();

	TransactionManager transactionManager();

	MessageTracker messageTracker();

	LifecycleManager lifecycleManager();

	IdentityManager identityManager();

	AttachmentReader attachmentReader();

	AuthorManager authorManager();

	PluginManager pluginManager();

	EventBus eventBus();

	AndroidNotificationManager androidNotificationManager();

	ScreenFilterMonitor screenFilterMonitor();

	ConnectionRegistry connectionRegistry();

	ContactManager contactManager();

	ConversationManager conversationManager();

	MessagingManager messagingManager();

	PrivateMessageFactory privateMessageFactory();

	PrivateGroupManager privateGroupManager();

	GroupInvitationFactory groupInvitationFactory();

	GroupInvitationManager groupInvitationManager();

	PrivateGroupFactory privateGroupFactory();

	GroupMessageFactory groupMessageFactory();

	ForumManager forumManager();

	ForumSharingManager forumSharingManager();

	BlogSharingManager blogSharingManager();

	BlogManager blogManager();

	BlogPostFactory blogPostFactory();

	SettingsManager settingsManager();

	ContactExchangeManager contactExchangeManager();

	KeyAgreementTask keyAgreementTask();

	PayloadEncoder payloadEncoder();

	PayloadParser payloadParser();

	IntroductionManager introductionManager();

	AndroidExecutor androidExecutor();

	Clock clock();

	TestDataCreator testDataCreator();

	DozeWatchdog dozeWatchdog();

	@IoExecutor
	Executor ioExecutor();

	AccountManager accountManager();

	LockManager lockManager();

	LocationUtils locationUtils();

	CircumventionProvider circumventionProvider();

	ViewModelProvider.Factory viewModelFactory();

	FeatureFlags featureFlags();

	AndroidWakeLockManager wakeLockManager();

	CachingLogHandler logHandler();

	Thread.UncaughtExceptionHandler exceptionHandler();

	AutoDeleteManager autoDeleteManager();

	void inject(SignInReminderReceiver briarService);

	void inject(ShadowTextService briarService);

	void inject(NotificationCleanupService notificationCleanupService);

	void inject(EmojiTextInputView textInputView);

	void inject(ShadowTextModelLoader briarModelLoader);

	void inject(SettingsFragment settingsFragment);

	void inject(ConnectionsFragment connectionsFragment);

	void inject(SecurityFragment securityFragment);

	void inject(NotificationsFragment notificationsFragment);

	void inject(HotspotIntroFragment hotspotIntroFragment);

	void inject(AbstractTabsFragment abstractTabsFragment);

	void inject(QrHotspotFragment qrHotspotFragment);

	void inject(ManualHotspotFragment manualHotspotFragment);

	void inject(FallbackFragment fallbackFragment);

	void inject(ChooserFragment chooserFragment);

	void inject(SendFragment sendFragment);

	void inject(ReceiveFragment receiveFragment);

	void inject(BluetoothIntroFragment bluetoothIntroFragment);

	void inject(SetupIntroFragment setupIntroFragment);

	void inject(SetupDownloadFragment setupDownloadFragment);

	void inject(MailboxScanFragment mailboxScanFragment);

	void inject(OfflineFragment offlineFragment);

	void inject(ErrorFragment errorFragment);

	void inject(MailboxStatusFragment mailboxStatusFragment);

	void inject(ErrorWizardFragment errorWizardFragment);
}
