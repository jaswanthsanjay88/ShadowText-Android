package org.briarproject.shadowtext;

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
import org.briarproject.shadowtext.test.TestModule;

import dagger.Module;

@Module(includes = {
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
		TestModule.class
})
public class ShadowTextCoreModule {
}
