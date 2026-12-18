package com.beka.notes.editor.store

import com.beka.notes.editor.edit.Document

internal data class EditorState(
    val document: Document? = null,
    val undo: List<Document> = emptyList(),
    val redo: List<Document> = emptyList(),
    val updatedAt: Long? = null,
    val revision: Long = 0,
    val saving: Boolean = false,
    val closing: Boolean = false,
    val groupingInput: Boolean = false,
)
