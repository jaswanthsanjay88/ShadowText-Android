package org.briarproject.shadowtext.api.forum.event;

import org.briarproject.bramble.api.contact.ContactId;
import org.briarproject.shadowtext.api.conversation.ConversationRequest;
import org.briarproject.shadowtext.api.conversation.event.ConversationMessageReceivedEvent;
import org.briarproject.shadowtext.api.forum.Forum;
import org.briarproject.nullsafety.NotNullByDefault;

import javax.annotation.concurrent.Immutable;

@Immutable
@NotNullByDefault
public class ForumInvitationRequestReceivedEvent extends
		ConversationMessageReceivedEvent<ConversationRequest<Forum>> {

	public ForumInvitationRequestReceivedEvent(ConversationRequest<Forum> request,
			ContactId contactId) {
		super(request, contactId);
	}

}
