package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest

/**
 * Test double for [com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPClient] for code that depends on the client (services, extensions).
 *
 * Records every request and replies with the queued [Outcome]s in order.
 * Throws [UnexpectedRequestException] when a request arrives and no outcomes remain.
 */
class HTTPClientSpy(
    outcomes: List<Outcome> = emptyList(),
) : HTTPClient {
    sealed class Outcome {
        data class Success(
            val body: String,
        ) : Outcome()

        data class Failure(
            val error: Throwable,
        ) : Outcome()
    }

    class UnexpectedRequestException(
        method: String,
        url: String,
    ) : Exception("HTTPClientSpy received an unexpected $method request to $url: no outcomes remain.")

    private val lock = Any()
    private val outcomes = ArrayDeque(outcomes)
    private val recorded = mutableListOf<HTTPRequest>()

    val requests: List<HTTPRequest>
        get() = synchronized(lock) { recorded.toList() }

    val requestCount: Int
        get() = synchronized(lock) { recorded.size }

    override suspend fun request(request: HTTPRequest): String {
        val outcome = synchronized(lock) {
            recorded += request
            outcomes.removeFirstOrNull()
        } ?: throw UnexpectedRequestException(request.method.value, request.url.toString())

        return when (outcome) {
            is Outcome.Success -> outcome.body
            is Outcome.Failure -> throw outcome.error
        }
    }
}
