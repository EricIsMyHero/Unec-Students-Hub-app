package com.example.data

import com.example.data.model.CodeEntryJson
import com.example.data.model.CurriculumBundleJson
import com.example.data.model.CurriculumCodesJson
import com.example.data.model.CurriculumMajorJson
import com.example.data.model.CurriculumSubjectJson
import com.example.data.model.ElectiveBlockJson
import com.example.data.repository.SemesterIndex
import org.junit.Assert.assertEquals
import org.junit.Test

class SemesterIndexTest {
    @Test fun normalizesOnceAndPrefersExactNamesWithinEachMajor() {
        val plan = CurriculumMajorJson(
            name = "A",
            semester1 = listOf(CurriculumSubjectJson("Other", codes = listOf("01", "02"))),
            semester3 = listOf(CurriculumSubjectJson("Finance", code = "03"))
        )
        val bundle = CurriculumBundleJson(
            curriculumData = mapOf("a" to plan, "b" to plan.copy(semester3 = emptyList())),
            curriculumCodes = mapOf("a" to CurriculumCodesJson(
                general = listOf(CodeEntryJson(3, "Finance", "03")),
                majorElectives = listOf(ElectiveBlockJson(6, listOf(CodeEntryJson(0, "Finance", "04"))))
            ))
        )
        val calls = mutableListOf<String>()
        val index = SemesterIndex(bundle) { calls.add(it); it.lowercase() }
        repeat(10) {
            assertEquals(setOf(3, 6), index.match("a", "finance", setOf("02")))
            assertEquals(setOf(1), index.match("b", "finance", setOf("02")))
            assertEquals(setOf(3, 6), index.match("a", "unknown", setOf("03", "04")))
            assertEquals(emptySet<Int>(), index.match("missing", "finance", setOf("03")))
        }
        assertEquals(listOf("Finance", "Other"), calls.sorted())
    }
}
