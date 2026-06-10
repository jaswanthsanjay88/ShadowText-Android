package org.briarproject.shadowtext.introduction;

import org.briarproject.bramble.BrambleCoreModule;
import org.briarproject.bramble.mailbox.ModularMailboxModule;
import org.briarproject.bramble.test.BrambleCoreIntegrationTestModule;
import org.briarproject.bramble.test.TestDnsModule;
import org.briarproject.bramble.test.TestPluginConfigModule;
import org.briarproject.bramble.test.TestSocksModule;
import org.briarproject.shadowtext.attachment.AttachmentModule;
import org.briarproject.shadowtext.autodelete.AutoDeleteModule;
import org.briarproject.shadowtext.avatar.AvatarModule;
import org.briarproject.shadowtext.blog.BlogModule;
import org.briarproject.shadowtext.client.ShadowTextClientModule;
import org.briarproject.shadowtext.conversation.ConversationModule;
import org.briarproject.shadowtext.forum.ForumModule;
import org.briarproject.shadowtext.identity.IdentityModule;
import org.briarproject.shadowtext.messaging.MessagingModule;
import org.briarproject.shadowtext.privategroup.PrivateGroupModule;
import org.briarproject.shadowtext.privategroup.invitation.GroupInvitationModule;
import org.briarproject.shadowtext.sharing.SharingModule;
import org.briarproject.shadowtext.test.ShadowTextIntegrationTestComponent;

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
interface IntroductionIntegrationTestComponent
		extends ShadowTextIntegrationTestComponent {

	void inject(IntroductionIntegrationTest init);

	void inject(MessageEncoderParserIntegrationTest init);

	void inject(SessionEncoderParserIntegrationTest init);

	void inject(IntroductionCryptoIntegrationTest init);

	void inject(AutoDeleteIntegrationTest init);

	MessageEncoder getMessageEncoder();

	MessageParser getMessageParser();

	SessionParser getSessionParser();

	IntroductionCrypto getIntroductionCrypto();

}
