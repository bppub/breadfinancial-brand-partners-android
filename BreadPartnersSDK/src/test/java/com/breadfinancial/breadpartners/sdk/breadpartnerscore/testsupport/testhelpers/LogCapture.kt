package com.breadfinancial.breadpartners.sdk.breadpartnerscore.testsupport.testhelpers

/**
 * Thread-safe recorder of ordered messages, used to assert call ordering in tests.
 */
class LogCapture {
    private val lock = Any()
    private val messages = mutableListOf<String>()

    val recordedMessages: List<String>
        get() = synchronized(lock) { messages.toList() }

    fun record(message: String) {
        synchronized(lock) { messages += message }
    }
}
