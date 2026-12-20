package com.example.data

import com.example.data.model.CurriculumBundleJson
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class CurriculumAssetTest {
    @Test fun bundledPlansDecodeAndCoverAllSemesters() {
        val json = Json { ignoreUnknownKeys = true }
        val bundle = json.decodeFromString<CurriculumBundleJson>(
            File("src/main/assets/curriculum.json").readText()
        )
        assertTrue(bundle.curriculumData.size >= 25)
        assertEquals(bundle.curriculumData.keys, bundle.curriculumCodes.keys)
        assertEquals(bundle.curriculumData.size, bundle.curriculumCodes.values.map { it.specialtyCode }.distinct().size)
        for ((id, major) in bundle.curriculumData) {
            val terms = (1..8).map(major::semesterList)
            assertTrue(id, terms.all { it.isNotEmpty() })
            assertEquals(id, 240, terms.flatten().sumOf { it.credit })
        }
    }
}
