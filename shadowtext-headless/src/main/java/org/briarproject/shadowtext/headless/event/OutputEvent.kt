package org.briarproject.shadowtext.headless.event

import org.briarproject.shadowtext.api.blog.BlogInvitationRequest
import org.briarproject.shadowtext.api.blog.BlogInvitationResponse
import org.briarproject.shadowtext.api.conversation.event.ConversationMessageReceivedEvent
import org.briarproject.shadowtext.api.forum.ForumInvitationRequest
import org.briarproject.shadowtext.api.forum.ForumInvitationResponse
import org.briarproject.shadowtext.api.introduction.IntroductionRequest
import org.briarproject.shadowtext.api.introduction.IntroductionResponse
import org.briarproject.shadowtext.api.messaging.PrivateMessageHeader
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationRequest
import org.briarproject.shadowtext.api.privategroup.invitation.GroupInvitationResponse
import org.briarproject.shadowtext.headless.json.JsonDict
import org.briarproject.shadowtext.headless.messaging.output
import javax.annotation.concurrent.Immutable

@Immutable
@Suppress("unused")
internal class OutputEvent(val name: String, val data: JsonDict) {
    val type = "event"
}

internal fun ConversationMessageReceivedEvent<*>.output(text: String?): JsonDict {
    check(messageHeader is PrivateMessageHeader)
    return (messageHeader as PrivateMessageHeader).output(contactId, text)
}

internal fun ConversationMessageReceivedEvent<*>.output() = when (messageHeader) {
    // requests
    is ForumInvitationRequest -> (messageHeader as ForumInvitationRequest).output(contactId)
    is BlogInvitationRequest -> (messageHeader as BlogInvitationRequest).output(contactId)
    is GroupInvitationRequest -> (messageHeader as GroupInvitationRequest).output(contactId)
    is IntroductionRequest -> (messageHeader as IntroductionRequest).output(contactId)
    // responses
    is ForumInvitationResponse -> (messageHeader as ForumInvitationResponse).output(contactId)
    is BlogInvitationResponse -> (messageHeader as BlogInvitationResponse).output(contactId)
    is GroupInvitationResponse -> (messageHeader as GroupInvitationResponse).output(contactId)
    is IntroductionResponse -> (messageHeader as IntroductionResponse).output(contactId)
    // unknown
    else -> throw IllegalStateException()
}
