package org.briarproject.shadowtext.headless.event

import io.javalin.websocket.WsContext
import org.briarproject.bramble.api.lifecycle.IoExecutor
import org.briarproject.shadowtext.headless.json.JsonDict
import javax.annotation.concurrent.ThreadSafe

@ThreadSafe
interface WebSocketController {

    val sessions: MutableSet<WsContext>

    /**
     * Sends an event to all open sessions using the [IoExecutor].
     */
    fun sendEvent(name: String, obj: JsonDict)

}
