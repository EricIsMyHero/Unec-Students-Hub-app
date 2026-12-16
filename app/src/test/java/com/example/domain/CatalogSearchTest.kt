package com.example.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class CatalogSearchTest {
    @Test fun jniMatchesKotlinWhenHostLibraryIsProvided() {
        if (System.getenv("UNEC_TEST_JNI") != "1") return
        assertEquals(true, NativeSearch.available)
        val mask = NativeSearch.matchRows("ikt q26\u0000q25\u0000q26 ikt".encodeToByteArray(), "q26 ikt".encodeToByteArray())
        assertEquals(listOf<Byte>(1, 0, 1), mask?.toList())
    }

    @Test fun multiWordAzSearchPreservesOrderAndCachesText() {
        val rows = listOf("Təqaüd 160 AZN", "Maliyyə", "160 təqaüd")
        var calls = 0
        val index = CatalogSearch(rows) { calls++; it }
        assertSame(rows, index.find("  "))
        assertEquals(0, calls)
        assertEquals(listOf(rows.first(), rows.last()), index.find("160   TEQAUD"))
        assertEquals(listOf(rows[1]), index.find("maliyyə"))
        assertEquals(rows.size, calls)
    }

    @Test fun embeddedSeparatorsAndEmptyRowsKeepTheirIdentities() {
        val rows = listOf("İKT\u0000Q26", "", "İKT Q25", "🌐")
        val index = CatalogSearch(rows) { it }
        assertEquals(listOf(rows.first()), index.find("ikt q26"))
        assertEquals(listOf("🌐"), index.find("🌐"))
        assertEquals(emptyList<String>(), index.find("q26 ikt q25"))
    }
}
