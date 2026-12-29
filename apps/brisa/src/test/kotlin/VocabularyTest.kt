package com.risinghq.brisa

import org.junit.Assert.*
import org.junit.Test

class VocabularyTest {
    @Test fun allPicturesAreTaughtAndHaveOneAnswer() {
        courses.forEach { verifyPictures(it) }
    }

    private fun verifyPictures(course: Course) = with(course) {
        assertEquals(spanishWords.map { it.english }, vocabulary.map { it.english })
        assertEquals(vocabulary.size, vocabulary.map { it.target }.distinct().size)
        assertEquals(vocabulary.indices.toSet(), soundChecks.flatten().toSet())
        episodes.indices.forEach { index ->
            val queue = (starts[index] until starts[index + 1]).toList().toIntArray()
            assertEquals(soundChecks[index], openingWords(queue))
            assertTrue(openingWords(queue.drop(1).toIntArray()).isEmpty())
            assertTrue(openingWords(queue.reversedArray()).isEmpty())
        }
        vocabulary.indices.forEach { word ->
            val choices = pictureChoices(word)
            assertEquals(4, choices.toSet().size)
            assertEquals(1, choices.count { it == word })
        }
    }
}
