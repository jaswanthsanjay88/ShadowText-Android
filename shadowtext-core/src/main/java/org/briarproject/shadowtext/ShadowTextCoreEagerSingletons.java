package org.briarproject.shadowtext;

import org.briarproject.shadowtext.autodelete.AutoDeleteModule;
import org.briarproject.shadowtext.avatar.AvatarModule;
import org.briarproject.shadowtext.blog.BlogModule;
import org.briarproject.shadowtext.conversation.ConversationModule;
import org.briarproject.shadowtext.forum.ForumModule;
import org.briarproject.shadowtext.identity.IdentityModule;
import org.briarproject.shadowtext.introduction.IntroductionModule;
import org.briarproject.shadowtext.messaging.MessagingModule;
import org.briarproject.shadowtext.privategroup.PrivateGroupModule;
import org.briarproject.shadowtext.privategroup.invitation.GroupInvitationModule;
import org.briarproject.shadowtext.sharing.SharingModule;

public interface ShadowTextCoreEagerSingletons {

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

	class Helper {

		public static void injectEagerSingletons(ShadowTextCoreEagerSingletons c) {
			c.inject(new AutoDeleteModule.EagerSingletons());
			c.inject(new AvatarModule.EagerSingletons());
			c.inject(new BlogModule.EagerSingletons());
			c.inject(new ConversationModule.EagerSingletons());
			c.inject(new ForumModule.EagerSingletons());
			c.inject(new GroupInvitationModule.EagerSingletons());
			c.inject(new MessagingModule.EagerSingletons());
			c.inject(new PrivateGroupModule.EagerSingletons());
			c.inject(new SharingModule.EagerSingletons());
			c.inject(new IdentityModule.EagerSingletons());
			c.inject(new IntroductionModule.EagerSingletons());
		}
	}
}
