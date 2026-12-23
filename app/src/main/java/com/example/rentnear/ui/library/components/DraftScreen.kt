package com.example.rentnear.ui.library.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rentnear.data.locals.library.draft.DraftEntity

@Composable
fun DraftScreen(
    drafts: List<DraftEntity>,
    deletingDraftId: String?,
    onCreateDraft: () -> Unit,
    onContinueDraft: (String) -> Unit,
    onDeleteDraft: (String) -> Unit,
) {
    var pendingDelete by rememberSaveable { mutableStateOf<String?>(null) }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        if (drafts.size == 1) "1 saved draft" else "${drafts.size} saved drafts",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text("Saved on this device", style = MaterialTheme.typography.bodySmall)
                }
                FilledTonalButton(onClick = onCreateDraft, contentPadding = PaddingValues(12.dp)) {
                    Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Create Draft")
                }
            }
        }
        if (drafts.isEmpty()) {
            item {
                Text("Use Save as Draft on the Add screen to keep an unfinished listing here.")
            }
        }
        items(drafts, key = { it.id }) { draft ->
            DraftCard(
                draft = draft,
                deleting = deletingDraftId == draft.id,
                canDelete = deletingDraftId == null,
                onContinue = { onContinueDraft(draft.id) },
                onDelete = { pendingDelete = draft.id },
            )
        }
    }

    drafts.find { it.id == pendingDelete }?.let { draft ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete draft?") },
            text = { Text("Delete “${draft.title.ifBlank { "Untitled property" }}”? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    enabled = deletingDraftId == null,
                    onClick = {
                        pendingDelete = null
                        onDeleteDraft(draft.id)
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}
