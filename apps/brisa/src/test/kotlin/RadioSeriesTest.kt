package com.risinghq.brisa

import org.junit.Assert.*
import org.junit.Test

class RadioSeriesTest {
    @Test fun captionsFollowTheReplayCue() {
        val interview = radioSeries.first()
        assertEquals("¿Qué te pasa?", interview.captionAt(11900))
        assertEquals("Yo grabé en vivo, querido.", interview.captionAt(12940))
        radioSeries.forEach { recording ->
            assertEquals(0, recording.captions.first().first)
            assertTrue(recording.captions.zipWithNext().all { (a, b) -> a.first < b.first })
            recording.prompts.forEach {
                assertTrue(recording.captionAt(it.cue).isNotBlank())
                assertTrue(it.correct in it.answers.indices)
            }
        }
    }
}
