package org.briarproject.shadowtext.headless.forums

import org.briarproject.shadowtext.api.forum.Forum
import org.briarproject.shadowtext.headless.json.JsonDict

internal fun Forum.output() = JsonDict(
    "name" to name,
    "id" to id.bytes
)

internal fun Collection<Forum>.output() = map { it.output() }
