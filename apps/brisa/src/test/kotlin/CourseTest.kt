package com.risinghq.brisa

import org.junit.Assert.assertEquals
import org.junit.Test

class CourseTest {
    @Test fun eachPhraseHasOneAnswerInBothDirections() {
        for (lesson in course) {
            val questions = (0 until lesson.size).map(lesson::question)
            for (question in questions) {
                assertEquals(1, question.choices.count { it == question.answer })
            }
            for ((spanish, english) in lesson.phrases) {
                assertEquals(english, questions.single { it.prompt == spanish }.answer)
                assertEquals(spanish, questions.single { it.prompt == english }.answer)
            }
        }
    }
}
