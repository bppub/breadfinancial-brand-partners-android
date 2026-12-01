package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers

import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPDataLoading
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPRequest
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPResponse
import com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.makeHTTPResponse

/**
 * Test double for [com.breadfinancial.breadpartners.sdk.breadpartnerscore.networking.httpclient.HTTPDataLoading].
 *
 * Records the last [request] it receives, then either returns [response] or throws
 * [failure] unchanged. [response] can be replaced between calls.
 */
class HTTPDataLoadingSpy(
    @Volatile var response: HTTPResponse = makeHTTPResponse(),
    private val failure: Throwable? = null,
) : HTTPDataLoading {
    @Volatile
    var request: HTTPRequest? = null
        private set

    override suspend fun data(request: HTTPRequest): HTTPResponse {
        this.request = request
        failure?.let { throw it }
        return response
    }
}
