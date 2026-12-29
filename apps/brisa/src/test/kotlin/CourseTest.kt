package com.risinghq.brisa

import org.junit.Assert.*
import org.junit.Test

class CourseTest {
    @Test fun everyTurnIsPlayable() {
        assertEquals(288, course.size)
        episodes.forEachIndexed { index, tasks ->
            assertEquals(tasks, course.subList(starts[index], starts[index + 1]))
            tasks.forEach { task ->
                assertEquals(1, task.choices().count(task::accepts))
                assertTrue(task.accepts(task.answer.uppercase()))
                assertFalse(task.accepts(""))
            }
        }
    }

    @Test fun writingAllowsPunctuationDifferencesButKeepsMeaningfulAccents() {
        val task = Task(0, 2, Mode.Write)
        assertTrue(task.accepts("trabajas en la radio"))
        assertFalse(task.accepts("trabaja en la radio"))
        assertFalse(Task(0, 3, Mode.Write).accepts("Si, grabo los sonidos de Lima."))
    }
}
