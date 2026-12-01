package com.sendbird.calls.quickstart.compose.calls

import com.sendbird.calls.DirectCallLog
import com.sendbird.calls.DirectCallLogListQuery
import com.sendbird.calls.DirectCallUser
import com.sendbird.calls.DirectCallUserRole
import com.sendbird.calls.SendBirdCall
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Loads the signed-in user's call history page by page with [DirectCallLogListQuery].
 */
class CallHistory(pageSize: Int = 20) {
    // [Calls] Create a query for the direct call logs of the current user, newest first.
    private val query: DirectCallLogListQuery =
        SendBirdCall.createDirectCallLogListQuery(DirectCallLogListQuery.Params().setLimit(pageSize))

    /** Whether there are older call logs to load. */
    val hasNext: Boolean get() = query.hasNext() // [Calls]

    /** Loads the next page of call logs. */
    suspend fun next(): List<DirectCallLog> = suspendCancellableCoroutine { continuation ->
        // [Calls] Each call to next() returns the following page.
        query.next { callLogs, e ->
            if (e != null) continuation.resumeWithException(e) else continuation.resume(callLogs.orEmpty())
        }
    }
}

/** The other user of the call. */
val DirectCallLog.remoteUser: DirectCallUser?
    get() = if (myRole == DirectCallUserRole.CALLER) callee else caller

val DirectCallLog.isOutgoing: Boolean
    get() = myRole == DirectCallUserRole.CALLER
