package org.briarproject.shadowtext.api.privategroup.event;

import org.briarproject.bramble.api.contact.ContactId;
import org.briarproject.shadowtext.api.conversation.event.ConversationMessageReceivedEvent;
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationRequest;
import org.briarproject.nullsafety.NotNullByDefault;

import javax.annotation.concurrent.Immutable;

@Immutable
@NotNullByDefault
public class GroupInvitationRequestReceivedEvent extends
		ConversationMessageReceivedEvent<GroupInvitationRequest> {

	public GroupInvitationRequestReceivedEvent(GroupInvitationRequest request,
			ContactId contactId) {
		super(request, contactId);
	}

}
