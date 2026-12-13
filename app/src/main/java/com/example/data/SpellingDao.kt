package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SpellingDao {
    @Transaction
    @Query("SELECT * FROM spelling_lists ORDER BY updatedAt DESC")
    fun observeAllListsWithWords(): Flow<List<SpellingListWithWords>>

    @Transaction
    @Query("SELECT * FROM spelling_lists WHERE id = :listId")
    suspend fun getListWithWords(listId: Long): SpellingListWithWords?

    @Query("SELECT * FROM spelling_lists WHERE id = :listId")
    suspend fun getListById(listId: Long): SpellingListEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertList(list: SpellingListEntity): Long

    @Update
    suspend fun updateList(list: SpellingListEntity)

    @Query("DELETE FROM spelling_lists WHERE id = :listId")
    suspend fun deleteListById(listId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWords(words: List<SpellingWordEntity>)

    @Query("DELETE FROM spelling_words WHERE listId = :listId")
    suspend fun deleteWordsForList(listId: Long)

    @Query(
        """
        UPDATE spelling_lists
        SET bestStars = CASE WHEN :stars > bestStars THEN :stars ELSE bestStars END,
            totalStarsEarned = totalStarsEarned + :stars,
            practiceCount = practiceCount + 1,
            updatedAt = :timestamp
        WHERE id = :listId
        """
    )
    suspend fun recordPracticeStars(listId: Long, stars: Int, timestamp: Long)

    @Query("SELECT COUNT(*) FROM spelling_lists")
    suspend fun countLists(): Int

    @Transaction
    suspend fun saveListWithWords(
        existingListId: Long?,
        title: String,
        words: List<WordDraft>,
        now: Long = System.currentTimeMillis()
    ): Long {
        val cleanedTitle = title.trim()
        val listId = if (existingListId != null && existingListId > 0L) {
            val current = getListById(existingListId)
            if (current != null) {
                updateList(current.copy(title = cleanedTitle, updatedAt = now))
                existingListId
            } else {
                insertList(SpellingListEntity(title = cleanedTitle, createdAt = now, updatedAt = now))
            }
        } else {
            insertList(SpellingListEntity(title = cleanedTitle, createdAt = now, updatedAt = now))
        }

        deleteWordsForList(listId)
        val wordEntities = words
            .mapNotNull { draft ->
                val trimmed = draft.word.trim()
                if (trimmed.isEmpty()) null else draft.copy(
                    word = trimmed,
                    exampleSentence = draft.exampleSentence.trim()
                )
            }
            .mapIndexed { index, draft ->
                SpellingWordEntity(
                    listId = listId,
                    word = draft.word,
                    exampleSentence = draft.exampleSentence,
                    position = index
                )
            }
        if (wordEntities.isNotEmpty()) {
            insertWords(wordEntities)
        }
        return listId
    }
}
