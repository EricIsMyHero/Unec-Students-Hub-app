package com.example.domain

import com.example.data.repository.CatalogRepository

/** One instance per immutable catalog snapshot. Delay indexing until a non-empty search. */
internal class CatalogSearch<T>(private val rows: List<T>, alreadyNormalized: Boolean = false, text: (T) -> String) {
    private val documents by lazy { if (alreadyNormalized) rows.map(text) else rows.map { CatalogRepository.normAz(text(it)) } }
    private val encoded by lazy {
        if (documents.any { '\u0000' in it } || documents.sumOf { it.length.toLong() } > 1_000_000) null
        else documents.joinToString("\u0000").encodeToByteArray()
    }

    fun find(query: String): List<T> {
        val normalized = CatalogRepository.normAz(query)
        if (normalized.isBlank() || rows.isEmpty()) return rows
        if (normalized.length <= 512 && normalized.none { it.isSurrogate() } && NativeSearch.available) {
            val mask = encoded?.let { NativeSearch.matchRows(it, normalized.encodeToByteArray()) }
            if (mask != null && mask.size == rows.size) {
                return rows.filterIndexed { i, _ -> mask[i].toInt() != 0 }
            }
        }
        val terms = normalized.split(' ').filter(String::isNotBlank)
        return rows.filterIndexed { i, _ -> terms.all { it in documents[i] } }
    }
}

internal object NativeSearch {
    val available = try {
        System.loadLibrary("unec_search")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    external fun matchRows(rows: ByteArray, query: ByteArray): ByteArray?
}
