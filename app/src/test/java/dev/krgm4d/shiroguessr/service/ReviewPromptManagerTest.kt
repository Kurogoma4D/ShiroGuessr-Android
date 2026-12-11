package dev.krgm4d.shiroguessr.service

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewPromptManagerTest {

    @Test
    fun `does not request review below 4000 points`() {
        assertFalse(ReviewPromptManager.shouldRequestReview(3999, "1.2.1", null))
    }

    @Test
    fun `requests review at 4000 points or more`() {
        assertTrue(ReviewPromptManager.shouldRequestReview(4000, "1.2.1", null))
        assertTrue(ReviewPromptManager.shouldRequestReview(5000, "1.2.1", null))
    }

    @Test
    fun `does not request review twice on the same version`() {
        assertFalse(ReviewPromptManager.shouldRequestReview(5000, "1.2.1", "1.2.1"))
    }

    @Test
    fun `requests review again on a new version`() {
        assertTrue(ReviewPromptManager.shouldRequestReview(5000, "1.2.2", "1.2.1"))
    }
}
