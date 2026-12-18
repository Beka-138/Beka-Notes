package com.beka.notes.editor.store

internal sealed interface EditorEffect {
    data class Focus(val id: Long) : EditorEffect
    data object Close : EditorEffect
}
