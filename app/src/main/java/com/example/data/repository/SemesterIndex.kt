package com.example.data.repository

import com.example.data.model.CurriculumBundleJson

/** Build once per catalog snapshot. Name matches take precedence over codes per major. */
internal class SemesterIndex(bundle: CurriculumBundleJson, normalize: (String) -> String) {
    private class Major {
        val names = mutableMapOf<String, MutableSet<Int>>()
        val codes = mutableMapOf<String, MutableSet<Int>>()
    }

    private val majors: Map<String, Major>

    init {
        val normalized = mutableMapOf<String, String>()
        majors = (bundle.curriculumData.keys + bundle.curriculumCodes.keys).associateWith { key ->
            val index = Major()
            fun add(name: String, codes: List<String>, semester: Int) {
                val canonical = normalized.getOrPut(name) { normalize(name) }
                index.names.getOrPut(canonical) { mutableSetOf() }.add(semester)
                for (code in codes) {
                    if (code.isNotBlank()) index.codes.getOrPut(code) { mutableSetOf() }.add(semester)
                }
            }
            bundle.curriculumData[key]?.let { plan ->
                for (semester in 1..8) {
                    for (row in plan.semesterList(semester)) {
                        add(row.name, listOfNotNull(row.code) + row.codes, semester)
                    }
                }
            }
            bundle.curriculumCodes[key]?.let { catalog ->
                for (row in catalog.general + catalog.major + catalog.practice) {
                    add(row.name, listOf(row.code), row.semester)
                }
                for (block in catalog.generalElectives + catalog.majorElectives) {
                    for (row in block.subjects) add(row.name, listOf(row.code), block.semester)
                }
            }
            index
        }
    }

    fun match(major: String, canonicalName: String, codes: Set<String>): Set<Int> {
        val index = majors[major] ?: return emptySet()
        return index.names[canonicalName] ?: codes.flatMapTo(mutableSetOf()) { index.codes[it].orEmpty() }
    }
}
