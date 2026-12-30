package com.risinghq.brisa

import org.junit.Assert.*
import org.junit.Test

class StoriesTest {
    @Test fun listeningFollowsTheSpeakerAndSeeksBack() {
        val turns = readTurns(listOf("100\t900\tgreen\tHi", "1000\t2600\twhite\tHello"))
        assertEquals(0, turns.atTime(0))
        assertEquals("white", turns[turns.atTime(1000)].speaker)
        assertEquals("Hi", turns[turns.atTime(200)].text)
    }

    @Test fun guideOnlyPausesOnCrossingAClue() {
        for (item in mysteries) {
            val (first, second) = item.prompts
            assertEquals(first, nextPrompt(item.prompts, first.time - 11, first.time + 25))
            assertNull(nextPrompt(item.prompts, first.time, first.time + 500))
            assertEquals(second, nextPrompt(item.prompts, first.time, second.time))
            assertNull(nextPrompt(item.prompts, second.time, 600000))
        }
    }

    @Test fun successfulReviewsSpaceOutAndStopAtAMonth() {
        assertEquals(101L, nextReview(100, 0))
        assertEquals(107L, nextReview(100, 2))
        assertEquals(130L, nextReview(100, 15))
    }

    @Test fun spotlightResumesThenAdvancesAndAllowsReplay() {
        val previous = mysteries[2]
        assertEquals(previous, mysteries.nextStory(previous.id) { false })
        assertEquals(mysteries[1], mysteries.nextStory(previous.id) { it != mysteries[1] })
        assertEquals(previous, mysteries.nextStory(previous.id) { true })
        assertEquals(mysteries.first(), mysteries.nextStory("removed") { false })
    }

    @Test fun gradualPlaybackFollowsTheRecordingAndRespectsFixedSpeed() {
        assertEquals(.90f, listeningRate(0, null))
        assertEquals(.90f, listeningRate(11999, null))
        assertEquals(.91f, listeningRate(12000, null))
        assertEquals(.95f, listeningRate(60000, null))
        assertEquals(1f, listeningRate(120000, null))
        assertEquals(1f, listeningRate(500000, null))
        assertEquals(.85f, listeningRate(500000, .85f))
    }
}
