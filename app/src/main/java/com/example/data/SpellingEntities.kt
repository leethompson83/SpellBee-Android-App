package com.example.data

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "spelling_lists")
data class SpellingListEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val bestStars: Int = 0,
    val totalStarsEarned: Int = 0,
    val practiceCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "spelling_words",
    foreignKeys = [
        ForeignKey(
            entity = SpellingListEntity::class,
            parentColumns = ["id"],
            childColumns = ["listId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["listId"])]
)
data class SpellingWordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val listId: Long,
    val word: String,
    val exampleSentence: String = "",
    val position: Int = 0
)

data class SpellingListWithWords(
    @Embedded val list: SpellingListEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "listId"
    )
    val words: List<SpellingWordEntity>
) {
    val orderedWords: List<SpellingWordEntity>
        get() = words.sortedBy { it.position }
}

data class WordDraft(
    val localId: String,
    val word: String,
    val exampleSentence: String = ""
)

@Entity(tableName = "placed_stickers")
data class PlacedStickerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val stickerId: String,
    val xFraction: Float,
    val yFraction: Float,
    val scale: Float = 1.0f,
    val rotationDeg: Float = 0f,
    val zOrder: Long = System.currentTimeMillis()
)
