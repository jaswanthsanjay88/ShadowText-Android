package org.briarproject.bramble.identity

import org.briarproject.bramble.api.identity.Author
import org.briarproject.shadowtext.api.identity.AuthorInfo
import org.briarproject.shadowtext.headless.json.JsonDict
import java.util.Locale

fun Author.output() = JsonDict(
    "formatVersion" to formatVersion,
    "id" to id.bytes,
    "name" to name,
    "publicKey" to publicKey.encoded
)

fun AuthorInfo.Status.output() = name.lowercase(Locale.US)
