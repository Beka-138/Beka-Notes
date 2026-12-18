package com.beka.notes.domain

import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val id: String,
    val blocks: List<NoteBlock>,
    /** Unix time in milliseconds. */
    val updatedAt: Long,
)

@Serializable
data class NoteBlock(
    val id: Long,
    val text: String = "",
    val kind: BlockKind = BlockKind.Text,
    val checked: Boolean = false,
    val spans: List<StyleSpan> = emptyList(),
)

@Serializable
enum class BlockKind { Title, Heading, Text, Checklist }

/** Half-open UTF-16 range [start, end) within a single block. */
@Serializable
data class StyleSpan(
    val start: Int,
    val end: Int,
    val style: TextStyle,
)

@Serializable
enum class TextStyle { Bold, Italic }
