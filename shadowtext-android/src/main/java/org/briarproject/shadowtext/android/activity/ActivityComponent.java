package org.briarproject.shadowtext.android.activity;

import android.app.Activity;

import org.briarproject.shadowtext.android.AndroidComponent;
import org.briarproject.shadowtext.android.StartupFailureActivity;
import org.briarproject.shadowtext.android.account.SetupActivity;
import org.briarproject.shadowtext.android.account.SetupFragment;
import org.briarproject.shadowtext.android.account.UnlockActivity;
import org.briarproject.shadowtext.android.blog.BlogActivity;
import org.briarproject.shadowtext.android.blog.BlogFragment;
import org.briarproject.shadowtext.android.blog.BlogPostFragment;
import org.briarproject.shadowtext.android.blog.FeedFragment;
import org.briarproject.shadowtext.android.blog.ReblogActivity;
import org.briarproject.shadowtext.android.blog.ReblogFragment;
import org.briarproject.shadowtext.android.blog.WriteBlogPostActivity;
import org.briarproject.shadowtext.android.contact.ContactListFragment;
import org.briarproject.shadowtext.android.contact.add.nearby.AddNearbyContactActivity;
import org.briarproject.shadowtext.android.contact.add.nearby.AddNearbyContactErrorFragment;
import org.briarproject.shadowtext.android.contact.add.nearby.AddNearbyContactFragment;
import org.briarproject.shadowtext.android.contact.add.nearby.AddNearbyContactIntroFragment;
import org.briarproject.shadowtext.android.contact.add.remote.AddContactActivity;
import org.briarproject.shadowtext.android.contact.add.remote.LinkExchangeFragment;
import org.briarproject.shadowtext.android.contact.add.remote.NicknameFragment;
import org.briarproject.shadowtext.android.contact.add.remote.PendingContactListActivity;
import org.briarproject.shadowtext.android.contact.connect.ConnectViaBluetoothActivity;
import org.briarproject.shadowtext.android.conversation.AliasDialogFragment;
import org.briarproject.shadowtext.android.conversation.CallActivity;
import org.briarproject.shadowtext.android.conversation.ConversationActivity;
import org.briarproject.shadowtext.android.conversation.ConversationSettingsDialog;
import org.briarproject.shadowtext.android.conversation.ImageActivity;
import org.briarproject.shadowtext.android.conversation.ImageFragment;
import org.briarproject.shadowtext.android.forum.CreateForumActivity;
import org.briarproject.shadowtext.android.forum.ForumActivity;
import org.briarproject.shadowtext.android.forum.ForumListFragment;
import org.briarproject.shadowtext.android.fragment.ScreenFilterDialogFragment;
import org.briarproject.shadowtext.android.hotspot.HotspotActivity;
import org.briarproject.shadowtext.android.introduction.ContactChooserFragment;
import org.briarproject.shadowtext.android.introduction.IntroductionActivity;
import org.briarproject.shadowtext.android.introduction.IntroductionMessageFragment;
import org.briarproject.shadowtext.android.login.ChangePasswordActivity;
import org.briarproject.shadowtext.android.login.OpenDatabaseFragment;
import org.briarproject.shadowtext.android.login.PasswordFragment;
import org.briarproject.shadowtext.android.login.StartupActivity;
import org.briarproject.shadowtext.android.mailbox.MailboxActivity;
import org.briarproject.shadowtext.android.navdrawer.NavDrawerActivity;
import org.briarproject.shadowtext.android.navdrawer.TransportsActivity;
import org.briarproject.shadowtext.android.panic.PanicPreferencesActivity;
import org.briarproject.shadowtext.android.panic.PanicResponderActivity;
import org.briarproject.shadowtext.android.privategroup.conversation.GroupActivity;
import org.briarproject.shadowtext.android.privategroup.creation.CreateGroupActivity;
import org.briarproject.shadowtext.android.privategroup.creation.CreateGroupFragment;
import org.briarproject.shadowtext.android.privategroup.creation.CreateGroupModule;
import org.briarproject.shadowtext.android.privategroup.creation.GroupInviteActivity;
import org.briarproject.shadowtext.android.privategroup.creation.GroupInviteFragment;
import org.briarproject.shadowtext.android.privategroup.invitation.GroupInvitationActivity;
import org.briarproject.shadowtext.android.privategroup.invitation.GroupInvitationModule;
import org.briarproject.shadowtext.android.privategroup.list.GroupListFragment;
import org.briarproject.shadowtext.android.privategroup.memberlist.GroupMemberListActivity;
import org.briarproject.shadowtext.android.privategroup.memberlist.GroupMemberModule;
import org.briarproject.shadowtext.android.privategroup.reveal.GroupRevealModule;
import org.briarproject.shadowtext.android.privategroup.reveal.RevealContactsActivity;
import org.briarproject.shadowtext.android.privategroup.reveal.RevealContactsFragment;
import org.briarproject.shadowtext.android.removabledrive.RemovableDriveActivity;
import org.briarproject.shadowtext.android.reporting.CrashFragment;
import org.briarproject.shadowtext.android.reporting.CrashReportActivity;
import org.briarproject.shadowtext.android.reporting.ReportFormFragment;
import org.briarproject.shadowtext.android.settings.ConfirmAvatarDialogFragment;
import org.briarproject.shadowtext.android.settings.SettingsActivity;
import org.briarproject.shadowtext.android.settings.SettingsFragment;
import org.briarproject.shadowtext.android.sharing.BlogInvitationActivity;
import org.briarproject.shadowtext.android.sharing.BlogSharingStatusActivity;
import org.briarproject.shadowtext.android.sharing.ForumInvitationActivity;
import org.briarproject.shadowtext.android.sharing.ForumSharingStatusActivity;
import org.briarproject.shadowtext.android.sharing.ShareBlogActivity;
import org.briarproject.shadowtext.android.sharing.ShareBlogFragment;
import org.briarproject.shadowtext.android.sharing.ShareForumActivity;
import org.briarproject.shadowtext.android.sharing.ShareForumFragment;
import org.briarproject.shadowtext.android.sharing.SharingModule;
import org.briarproject.shadowtext.android.splash.SplashScreenActivity;
import org.briarproject.shadowtext.android.test.TestDataActivity;

import dagger.Component;

@ActivityScope
@Component(modules = {
		ActivityModule.class,
		CreateGroupModule.class,
		GroupInvitationModule.class,
		GroupMemberModule.class,
		GroupRevealModule.class,
		SharingModule.SharingLegacyModule.class
}, dependencies = AndroidComponent.class)
public interface ActivityComponent {

	Activity activity();

	void inject(SplashScreenActivity activity);

	void inject(StartupActivity activity);

	void inject(SetupActivity activity);

	void inject(NavDrawerActivity activity);

	void inject(PanicResponderActivity activity);

	void inject(PanicPreferencesActivity activity);

	void inject(AddNearbyContactActivity activity);

	void inject(ConversationActivity activity);

	void inject(CallActivity activity);

	void inject(ImageActivity activity);

	void inject(ForumInvitationActivity activity);

	void inject(BlogInvitationActivity activity);

	void inject(CreateGroupActivity activity);

	void inject(GroupActivity activity);

	void inject(GroupInviteActivity activity);

	void inject(GroupInvitationActivity activity);

	void inject(GroupMemberListActivity activity);

	void inject(RevealContactsActivity activity);

	void inject(CreateForumActivity activity);

	void inject(ShareForumActivity activity);

	void inject(ShareBlogActivity activity);

	void inject(ForumSharingStatusActivity activity);

	void inject(BlogSharingStatusActivity activity);

	void inject(ForumActivity activity);

	void inject(BlogActivity activity);

	void inject(WriteBlogPostActivity activity);

	void inject(BlogFragment fragment);

	void inject(BlogPostFragment fragment);

	void inject(ReblogFragment fragment);

	void inject(ReblogActivity activity);

	void inject(SettingsActivity activity);

	void inject(TransportsActivity activity);

	void inject(TestDataActivity activity);

	void inject(ChangePasswordActivity activity);

	void inject(IntroductionActivity activity);

	void inject(StartupFailureActivity activity);

	void inject(UnlockActivity activity);

	void inject(AddContactActivity activity);

	void inject(PendingContactListActivity activity);

	void inject(CrashReportActivity crashReportActivity);

	void inject(HotspotActivity hotspotActivity);

	void inject(RemovableDriveActivity activity);

	// Fragments

	void inject(SetupFragment fragment);

	void inject(PasswordFragment imageFragment);

	void inject(OpenDatabaseFragment activity);

	void inject(ContactListFragment fragment);

	void inject(CreateGroupFragment fragment);

	void inject(GroupListFragment fragment);

	void inject(GroupInviteFragment fragment);

	void inject(RevealContactsFragment activity);

	void inject(ForumListFragment fragment);

	void inject(FeedFragment fragment);

	void inject(AddNearbyContactIntroFragment fragment);

	void inject(AddNearbyContactFragment fragment);

	void inject(LinkExchangeFragment fragment);

	void inject(NicknameFragment fragment);

	void inject(ContactChooserFragment fragment);

	void inject(ShareForumFragment fragment);

	void inject(ShareBlogFragment fragment);

	void inject(IntroductionMessageFragment fragment);

	void inject(SettingsFragment fragment);

	void inject(ScreenFilterDialogFragment fragment);

	void inject(AddNearbyContactErrorFragment fragment);

	void inject(AliasDialogFragment aliasDialogFragment);

	void inject(ImageFragment imageFragment);

	void inject(ReportFormFragment reportFormFragment);

	void inject(CrashFragment crashFragment);

	void inject(ConfirmAvatarDialogFragment fragment);

	void inject(ConversationSettingsDialog dialog);

	void inject(ConnectViaBluetoothActivity connectViaBluetoothActivity);

	void inject(MailboxActivity mailboxActivity);
}
