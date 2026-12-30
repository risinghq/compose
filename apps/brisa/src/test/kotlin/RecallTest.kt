package com.risinghq.brisa

import org.junit.Assert.*
import org.junit.Test

class RecallTest {
    @Test fun immediateRetriesDoNotEraseMisses() {
        val missed = Recall().after(false, 0)
        assertEquals(missed, missed.after(true, 10))
        val records = mapOf(5 to missed, 8 to Recall().after(true, 0))
        assertTrue(dueTurns(records, 599999).isEmpty())
        assertArrayEquals(intArrayOf(5), dueTurns(records, 600000))
        assertEquals(Recall(1, 87000000), missed.after(true, 600000))
    }

    @Test fun intervalsGrowAndResetAfterAnError() {
        val tomorrow = Recall().after(true, 0)
        val later = tomorrow.after(true, tomorrow.due)
        assertEquals(4 * 86400000L, later.due)
        assertEquals(0, later.after(false, later.due).stage)
    }
}
