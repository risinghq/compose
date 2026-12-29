package com.risinghq.brisa

import org.junit.Assert.*
import org.junit.Test

class CourseTest {
    @Test fun chankaAlternativesAreForWritingOnly() {
        val introduction = quechua.tasks.filter { it.line.english == "My name is Inés." }
        assertEquals(4, introduction.size)
        introduction.forEach { task ->
            assertEquals(task.mode == Mode.Write, task.accepts("inésmi kani"))
            assertFalse(task.accepts("Inésmi kanki."))
        }
        val thanks = quechua.tasks.single { it.mode == Mode.Write && it.line.english == "Thank you, Inés." }
        assertTrue(thanks.accepts("Yusulpayki Inés"))
        assertTrue(thanks.accepts("Añay, Inés."))
        assertFalse(thanks.accepts("Yusulpayki, Leo."))
        assertTrue(thanks.feedbackDetail().contains("Yusulpayki, Inés."))
    }

    @Test fun everyTurnIsPlayable() {
        assertEquals(courses.size, courses.map { it.progressFile("guest") }.distinct().size)
        assertEquals("radio-guest", spanish.progressFile("guest"))
        courses.forEach { course ->
            assertEquals(288, course.tasks.size)
            course.episodes.forEachIndexed { index, tasks ->
                assertEquals(tasks, course.tasks.subList(course.starts[index], course.starts[index + 1]))
                tasks.forEach { task ->
                    assertEquals(1, task.choices().count(task::accepts))
                    assertTrue(task.accepts(task.answer.uppercase()))
                    assertFalse(task.accepts(""))
                    if (task.mode == Mode.Build) {
                        assertTrue(task.line.tiles.size > 1)
                        assertTrue(task.accepts(task.line.tiles.joinToString(" ")))
                    }
                }
            }
        }
    }

    @Test fun writingAllowsPunctuationDifferencesButKeepsMeaningfulAccents() {
        val task = spanish.episodes.first().first { it.mode == Mode.Write && it.turn == 2 }
        assertTrue(task.accepts("trabajas en la radio"))
        assertFalse(task.accepts("trabaja en la radio"))
        assertFalse(spanish.episodes.first().first { it.mode == Mode.Write && it.turn == 3 }.accepts("Si, grabo los sonidos de Lima."))
    }
}
