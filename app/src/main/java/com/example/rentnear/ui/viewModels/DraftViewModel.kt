package com.example.rentnear.ui.viewModels
import com.example.rentnear.data.locals.library.draft.DraftEntity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rentnear.data.auth.SessionManager
import com.example.rentnear.data.locals.library.drafts.DraftRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DraftViewModel @Inject constructor(
    private val draftRepository: DraftRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _error =
        MutableStateFlow<String?>(null)

    val error = _error.asStateFlow()

    private val _deletingDraftId =
        MutableStateFlow<String?>(null)

    val deletingDraftId =
        _deletingDraftId.asStateFlow()

    val drafts = sessionManager.currentSession
        .flatMapLatest { session ->

            val email = session?.email

            if (email.isNullOrBlank()) {

                flowOf(emptyList<DraftEntity>())

            } else {

                flow {
                    emit(emptyList<DraftEntity>())

                    emitAll(
                        draftRepository.observeDrafts(email)
                    )
                }.catch { e ->

                    _error.value =
                        e.message ?: "Unable to load drafts"

                    emit(emptyList())
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    fun deleteDraft(
        draftId: String,
    ) {
        if (_deletingDraftId.value != null) return

        val email = sessionManager.currentSession
            .value
            ?.email

        if (email.isNullOrBlank()) {
            _error.value = "Please sign in"
            return
        }

        _deletingDraftId.value = draftId
        _error.value = null

        viewModelScope.launch {
            try {
                draftRepository.deleteDraft(
                    draftId = draftId,
                    email = email,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value =
                    e.message ?: "Unable to delete draft"
            } finally {
                _deletingDraftId.value = null
            }
        }
    }

    fun clearError() {
        _error.value = null
    }
}