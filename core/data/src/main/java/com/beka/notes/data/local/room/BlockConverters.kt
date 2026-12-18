package com.beka.notes.data.local.room

import androidx.room.TypeConverter
import com.beka.notes.domain.NoteBlock
import kotlinx.serialization.json.Json

internal class BlockConverters {
    @TypeConverter
    fun encode(blocks: List<NoteBlock>): String = Json.encodeToString(blocks)

    @TypeConverter
    fun decode(value: String): List<NoteBlock> = Json.decodeFromString(value)
}
