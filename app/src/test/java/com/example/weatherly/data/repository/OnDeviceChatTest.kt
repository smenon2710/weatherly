package com.example.weatherly.data.repository

import com.example.weatherly.data.model.ChatMessage
import com.example.weatherly.data.model.ChatRole
import com.google.mlkit.genai.common.FeatureStatus
import com.google.mlkit.genai.common.GenAiException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OnDeviceChatTest {

    // --- Which engine answers ---------------------------------------------------------------------

    @Test fun `on-device wins when ready, even with the user's own key`() {
        assertEquals(AiAvailability.ON_DEVICE, chooseAvailability(FeatureStatus.AVAILABLE, hasOwnKey = false))
        assertEquals(AiAvailability.ON_DEVICE, chooseAvailability(FeatureStatus.AVAILABLE, hasOwnKey = true))
    }

    @Test fun `own key is used when the phone has no on-device AI or it isn't ready yet`() {
        assertEquals(AiAvailability.OWN_KEY, chooseAvailability(FeatureStatus.UNAVAILABLE, hasOwnKey = true))
        assertEquals(AiAvailability.OWN_KEY, chooseAvailability(FeatureStatus.DOWNLOADING, hasOwnKey = true))
    }

    @Test fun `a phone fetching Gemini Nano reports preparing`() {
        assertEquals(AiAvailability.PREPARING, chooseAvailability(FeatureStatus.DOWNLOADABLE, hasOwnKey = false))
        assertEquals(AiAvailability.PREPARING, chooseAvailability(FeatureStatus.DOWNLOADING, hasOwnKey = false))
    }

    @Test fun `no on-device AI and no key means no AI answers`() {
        assertEquals(AiAvailability.NONE, chooseAvailability(FeatureStatus.UNAVAILABLE, hasOwnKey = false))
    }

    @Test fun `busy and quota errors count as rate limiting, others don't`() {
        assertTrue(isRateLimitCode(GenAiException.ErrorCode.BUSY))
        assertTrue(isRateLimitCode(GenAiException.ErrorCode.PER_APP_BATTERY_USE_QUOTA_EXCEEDED))
        assertFalse(isRateLimitCode(GenAiException.ErrorCode.NOT_AVAILABLE))
        assertFalse(isRateLimitCode(GenAiException.ErrorCode.REQUEST_TOO_LARGE))
    }

    // --- Streaming ------------------------------------------------------------------------------

    private fun streamAll(responses: List<String>): Pair<List<String>, String> {
        var sent = ""
        val shown = responses.map { r -> OnDeviceChat.nextPiece(sent, r).also { sent = it.second }.first }
        return shown to sent
    }

    @Test fun `streamed pieces that are only the new text are shown as they come`() {
        val (shown, total) = streamAll(listOf("Tomorrow", " will be", " warmest."))
        assertEquals(listOf("Tomorrow", " will be", " warmest."), shown)
        assertEquals("Tomorrow will be warmest.", total)
    }

    @Test fun `streamed responses that repeat everything so far show only what's new`() {
        val (shown, total) = streamAll(listOf("Tomorrow", "Tomorrow will be", "Tomorrow will be warmest."))
        assertEquals(listOf("Tomorrow", " will be", " warmest."), shown)
        assertEquals("Tomorrow will be warmest.", total)
    }

    @Test fun `an empty response shows nothing and keeps the total`() {
        assertEquals("" to "So far", OnDeviceChat.nextPiece("So far", ""))
    }

    // --- Conversation sent to the model -------------------------------------------------------------

    private fun user(t: String) = ChatMessage(ChatRole.USER, t)
    private fun bot(t: String) = ChatMessage(ChatRole.ASSISTANT, t)

    @Test fun `a first question is sent on its own`() {
        assertEquals("USER QUESTION: Will it rain?", OnDeviceChat.conversationText(listOf(user("Will it rain?"))))
    }

    @Test fun `earlier turns come first, labelled, and error bubbles are left out`() {
        val text = OnDeviceChat.conversationText(
            listOf(
                user("Will it rain tomorrow?"), bot("Yes, 100% overnight."),
                user("And Tuesday?"), ChatMessage(ChatRole.ASSISTANT, "Couldn't answer.", isError = true),
                user("What about Tuesday?")
            )
        )!!
        assertTrue(text, text.startsWith("EARLIER IN THIS CONVERSATION:\nUser: Will it rain tomorrow?\nYou: Yes, 100% overnight.\nUser: And Tuesday?\n"))
        assertFalse(text, "Couldn't answer." in text)
        assertTrue(text, text.endsWith("USER QUESTION: What about Tuesday?"))
    }

    @Test fun `only the six most recent earlier turns are kept`() {
        val history = (1..10).flatMap { listOf(user("q$it"), bot("a$it")) } + user("latest")
        val text = OnDeviceChat.conversationText(history)!!
        assertFalse(text, "q7\n" in text)
        assertTrue(text, "User: q8\nYou: a8\nUser: q9\nYou: a9\nUser: q10\nYou: a10\n" in text)
    }

    @Test fun `nothing to answer when the last turn isn't a question`() {
        assertNull(OnDeviceChat.conversationText(emptyList()))
        assertNull(OnDeviceChat.conversationText(listOf(user("Hi"), bot("Hello!"))))
    }
}
