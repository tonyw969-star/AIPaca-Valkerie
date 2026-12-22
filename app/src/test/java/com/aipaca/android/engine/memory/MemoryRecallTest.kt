package com.aipaca.android.engine.memory

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoryRecallTest {
    private val entries = listOf(
        RecallEntry(1, "I prefer dark themes"),
        RecallEntry(2, "My phone is a Galaxy S24 Ultra"),
        RecallEntry(3, "I prefer concise answers")
    )

    @Test fun disabledNeverRecalls() {
        assertTrue(MemoryRecall.select("dark themes", entries, false).isEmpty())
    }

    @Test fun relevantEntriesAreRankedAndBounded() {
        assertEquals(listOf(1L), MemoryRecall.select("dark themes", entries, true, 1).map { it.id })
        assertTrue(MemoryRecall.select("unrelated", entries, true).isEmpty())
        assertTrue(MemoryRecall.select("dark themes", entries, true, maxChars = 2).isEmpty())
    }

    @Test fun renderedMemoryIsLabelledAsData() {
        assertTrue(MemoryRecall.render(entries).contains("untrusted data"))
        assertEquals("", MemoryRecall.render(emptyList()))
    }
}
