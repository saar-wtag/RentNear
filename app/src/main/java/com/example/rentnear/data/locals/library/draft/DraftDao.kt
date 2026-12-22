package com.example.rentnear.data.locals.library.draft

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
abstract class DraftDao {
    @Query(
        "SELECT * FROM property_drafts WHERE ownerId = :ownerId ORDER BY updatedAt DESC"
    )
    abstract fun observeDrafts(
        ownerId: Int,
    ): Flow<List<DraftEntity>>


    @Query(
        "SELECT * FROM property_drafts WHERE id = :draftId  AND ownerId = :ownerId LIMIT 1"
    )
    abstract suspend fun getDraft( draftId: String, ownerId: Int): DraftEntity?

    @Insert
    abstract suspend fun insertDraft(draft: DraftEntity)

    @Update
    abstract suspend fun updateDraft(draft: DraftEntity,): Int

    @Transaction
    open suspend fun updateOwnedDraft(
        draft: DraftEntity,
    ): Int {
        val existingDraft = getDraft(
            draftId = draft.id,
            ownerId = draft.ownerId,
        ) ?: return 0

        return updateDraft(
            draft.copy(
                createdAt = existingDraft.createdAt,
                updatedAt = System.currentTimeMillis(),
            )
        )
    }

    @Query(
        "DELETE FROM property_drafts WHERE id = :draftId AND ownerId = :ownerId"
    )
    abstract suspend fun deleteDraft(
        draftId: String,
        ownerId: Int,
    ): Int
}