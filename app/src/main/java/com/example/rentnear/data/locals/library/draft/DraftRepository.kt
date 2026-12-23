package com.example.rentnear.data.locals.library.drafts

import androidx.room.withTransaction
import com.example.rentnear.data.locals.RentNearDataBase
import com.example.rentnear.data.locals.account.AccountDao
import com.example.rentnear.data.locals.library.draft.DraftDao
import com.example.rentnear.data.locals.library.draft.DraftEntity
import com.example.rentnear.data.locals.property.PropertyDao
import com.example.rentnear.data.locals.property.PropertyEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DraftRepository @Inject constructor(
    private val draftDao: DraftDao,
    private val accountDao: AccountDao,
    private val propertyDao: PropertyDao,
    private val database: RentNearDataBase,
) {

    private suspend fun getOwnerId(
        email: String,
    ): Int {
        return accountDao.findByEmail(email)?.id
            ?: throw IllegalStateException("Account not found")
    }

    // Observe current user's drafts
    suspend fun observeDrafts(
        email: String,
    ): Flow<List<DraftEntity>> {

        val ownerId = getOwnerId(email)

        return draftDao.observeDrafts(ownerId)
    }

    // Load an existing draft
    suspend fun getDraft(
        draftId: String,
        email: String,
    ): DraftEntity {

        val ownerId = getOwnerId(email)

        return draftDao.getDraft(
            draftId = draftId,
            ownerId = ownerId,
        ) ?: throw IllegalStateException(
            "Draft not found"
        )
    }

    // Save a new draft or update an existing draft
    suspend fun saveDraft(
        draft: DraftEntity,
        email: String,
        isExistingDraft: Boolean,
    ) {
        val ownerId = getOwnerId(email)

        val ownedDraft = draft.copy(
            ownerId = ownerId,
            updatedAt = System.currentTimeMillis(),
        )

        if (isExistingDraft) {

            val updatedRows =
                draftDao.updateOwnedDraft(ownedDraft)

            check(updatedRows == 1) {
                "Unable to update draft"
            }

        } else {
            draftDao.insertDraft(ownedDraft)
        }
    }

    // Delete draft
    suspend fun deleteDraft(
        draftId: String,
        email: String,
    ) {
        val ownerId = getOwnerId(email)

        val deletedRows = draftDao.deleteDraft(
            draftId = draftId,
            ownerId = ownerId,
        )

        check(deletedRows == 1) {
            "Unable to delete draft"
        }
    }

    // Publish a completed draft
    suspend fun publishDraft(
        draftId: String,
        property: PropertyEntity,
        email: String,
    ) {
        database.withTransaction {

            val ownerId = getOwnerId(email)

            val draft = draftDao.getDraft(
                draftId = draftId,
                ownerId = ownerId,
            )

            checkNotNull(draft) {
                "Draft not found"
            }

            propertyDao.insertProperty(
                property.copy(
                    ownerId = ownerId,
                )
            )

            val deletedRows = draftDao.deleteDraft(
                draftId = draftId,
                ownerId = ownerId,
            )

            check(deletedRows == 1) {
                "Unable to finish publishing draft"
            }
        }
    }
}