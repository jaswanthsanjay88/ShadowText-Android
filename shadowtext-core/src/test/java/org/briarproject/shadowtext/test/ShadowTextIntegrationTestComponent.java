package org.briarproject.shadowtext.test;

import org.briarproject.bramble.BrambleCoreIntegrationTestEagerSingletons;
import org.briarproject.bramble.BrambleCoreModule;
import org.briarproject.bramble.api.contact.ContactManager;
import org.briarproject.bramble.api.db.DatabaseComponent;
import org.briarproject.bramble.api.identity.AuthorFactory;
import org.briarproject.bramble.api.lifecycle.LifecycleManager;
import org.briarproject.bramble.api.properties.TransportPropertyManager;
import org.briarproject.bramble.api.system.Clock;
import org.briarproject.bramble.mailbox.ModularMailboxModule;
import org.briarproject.bramble.test.BrambleCoreIntegrationTestModule;
import org.briarproject.bramble.test.BrambleIntegrationTestComponent;
import org.briarproject.bramble.test.TestDnsModule;
import org.briarproject.bramble.test.TestPluginConfigModule;
import org.briarproject.bramble.test.TestSocksModule;
import org.briarproject.bramble.test.TimeTravel;
import org.briarproject.shadowtext.api.attachment.AttachmentReader;
import org.briarproject.shadowtext.api.autodelete.AutoDeleteManager;
import org.briarproject.shadowtext.api.avatar.AvatarManager;
import org.briarproject.shadowtext.api.blog.BlogFactory;
import org.briarproject.shadowtext.api.blog.BlogManager;
import org.briarproject.shadowtext.api.blog.BlogSharingManager;
import org.briarproject.shadowtext.api.client.MessageTracker;
import org.briarproject.shadowtext.api.conversation.ConversationManager;
import org.briarproject.shadowtext.api.forum.ForumManager;
import org.briarproject.shadowtext.api.forum.ForumSharingManager;
import org.briarproject.shadowtext.api.introduction.IntroductionManager;
import org.briarproject.shadowtext.api.messaging.MessagingManager;
import org.briarproject.shadowtext.api.messaging.PrivateMessageFactory;
import org.briarproject.shadowtext.api.privategroup.PrivateGroupManager;
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationFactory;
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationManager;
import org.briarproject.shadowtext.attachment.AttachmentModule;
import org.briarproject.shadowtext.autodelete.AutoDeleteModule;
import org.briarproject.shadowtext.avatar.AvatarModule;
import org.briarproject.shadowtext.blog.BlogModule;
import org.briarproject.shadowtext.client.ShadowTextClientModule;
import org.briarproject.shadowtext.conversation.ConversationModule;
import org.briarproject.shadowtext.forum.ForumModule;
import org.briarproject.shadowtext.identity.IdentityModule;
import org.briarproject.shadowtext.introduction.IntroductionModule;
import org.briarproject.shadowtext.messaging.MessagingModule;
import org.briarproject.shadowtext.privategroup.PrivateGroupModule;
import org.briarproject.shadowtext.privategroup.invitation.GroupInvitationModule;
import org.briarproject.shadowtext.sharing.SharingModule;

import javax.inject.Singleton;

import dagger.Component;

@Singleton
@Component(modules = {
		BrambleCoreIntegrationTestModule.class,
		BrambleCoreModule.class,
		AttachmentModule.class,
		AutoDeleteModule.class,
		AvatarModule.class,
		BlogModule.class,
		ShadowTextClientModule.class,
		ConversationModule.class,
		ForumModule.class,
		GroupInvitationModule.class,
		IdentityModule.class,
		IntroductionModule.class,
		MessagingModule.class,
		PrivateGroupModule.class,
		SharingModule.class,
		ModularMailboxModule.class,
		TestDnsModule.class,
		TestSocksModule.class,
		TestPluginConfigModule.class,
})
public interface ShadowTextIntegrationTestComponent
		extends BrambleIntegrationTestComponent {

	void inject(ShadowTextIntegrationTest<ShadowTextIntegrationTestComponent> init);

	void inject(AutoDeleteModule.EagerSingletons init);

	void inject(AvatarModule.EagerSingletons init);

	void inject(BlogModule.EagerSingletons init);

	void inject(ConversationModule.EagerSingletons init);

	void inject(ForumModule.EagerSingletons init);

	void inject(GroupInvitationModule.EagerSingletons init);

	void inject(IdentityModule.EagerSingletons init);

	void inject(IntroductionModule.EagerSingletons init);

	void inject(MessagingModule.EagerSingletons init);

	void inject(PrivateGroupModule.EagerSingletons init);

	void inject(SharingModule.EagerSingletons init);

	LifecycleManager getLifecycleManager();

	AttachmentReader getAttachmentReader();

	AvatarManager getAvatarManager();

	ContactManager getContactManager();

	ConversationManager getConversationManager();

	DatabaseComponent getDatabaseComponent();

	BlogManager getBlogManager();

	BlogSharingManager getBlogSharingManager();

	ForumSharingManager getForumSharingManager();

	ForumManager getForumManager();

	GroupInvitationManager getGroupInvitationManager();

	GroupInvitationFactory getGroupInvitationFactory();

	IntroductionManager getIntroductionManager();

	MessageTracker getMessageTracker();

	MessagingManager getMessagingManager();

	PrivateGroupManager getPrivateGroupManager();

	PrivateMessageFactory getPrivateMessageFactory();

	TransportPropertyManager getTransportPropertyManager();

	AuthorFactory getAuthorFactory();

	BlogFactory getBlogFactory();

	AutoDeleteManager getAutoDeleteManager();

	Clock getClock();

	TimeTravel getTimeTravel();

	class Helper {

		public static void injectEagerSingletons(
				ShadowTextIntegrationTestComponent c) {
			BrambleCoreIntegrationTestEagerSingletons.Helper
					.injectEagerSingletons(c);
			c.inject(new AutoDeleteModule.EagerSingletons());
			c.inject(new AvatarModule.EagerSingletons());
			c.inject(new BlogModule.EagerSingletons());
			c.inject(new ConversationModule.EagerSingletons());
			c.inject(new ForumModule.EagerSingletons());
			c.inject(new GroupInvitationModule.EagerSingletons());
			c.inject(new IdentityModule.EagerSingletons());
			c.inject(new IntroductionModule.EagerSingletons());
			c.inject(new MessagingModule.EagerSingletons());
			c.inject(new PrivateGroupModule.EagerSingletons());
			c.inject(new SharingModule.EagerSingletons());
		}
	}
}
