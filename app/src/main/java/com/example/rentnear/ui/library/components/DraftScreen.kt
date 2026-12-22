package com.example.rentnear.ui.library.components

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.rentnear.data.locals.library.draft.DraftEntity
import java.text.NumberFormat

// Group the two address inputs together to match the five progress steps.
internal fun DraftEntity.missingFields() = buildList {
    if (title.isBlank()) add("Property title")
    if ((monthlyRent.toIntOrNull() ?: 0) <= 0) add("Monthly rent")
    if ((floorAreaSqFt.toIntOrNull() ?: 0) <= 0) add("Floor area")
    if (area.isBlank() || address.isBlank()) add("Area and address")
    if (latitude == null || longitude == null) add("Pin on map")
}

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

@Composable
private fun DraftCard(
    draft: DraftEntity,
    deleting: Boolean,
    canDelete: Boolean,
    onContinue: () -> Unit,
    onDelete: () -> Unit,
) {
    val missing = draft.missingFields()
    val completed = 5 - missing.size
    val rent = draft.monthlyRent.toIntOrNull()?.takeIf { it > 0 }?.let {
        "৳${NumberFormat.getIntegerInstance().format(it)}/mo"
    } ?: "Rent not specified"
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(88.dp).clip(RoundedCornerShape(12.dp)).background(colors.surfaceVariant),
                    contentAlignment = Alignment.Center,
                ) {
                    if (draft.images.isEmpty()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.AddAPhoto, null)
                            Text("No photos", style = type.labelSmall)
                        }
                    } else {
                        AsyncImage(
                            model = draft.images.first(),
                            contentDescription = "Draft thumbnail",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                        Text(
                            "${draft.images.size} photo" + if (draft.images.size == 1) "" else "s",
                            modifier = Modifier.align(Alignment.BottomEnd)
                                .background(Color.Black.copy(alpha = 0.65f)).padding(4.dp),
                            style = type.labelSmall,
                            color = Color.White,
                        )
                    }
                }
                Column(Modifier.weight(1f)) {
                    Text(
                        draft.title.ifBlank { "Untitled Property Listing" },
                        style = type.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        listOf(rent, draft.area).filter { it.isNotBlank() }.joinToString(" • "),
                        style = type.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(14.dp))
                    Row {
                        Text("${completed * 20}% complete", Modifier.weight(1f), colors.primary, style = type.labelMedium)
                        Text("$completed/5", style = type.labelMedium)
                    }
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { completed / 5f }, modifier = Modifier.fillMaxWidth())
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = colors.surfaceVariant.copy(alpha = 0.45f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text(
                    if (missing.isEmpty()) "Ready to publish" else "Missing required: ${missing.joinToString()}",
                    modifier = Modifier.padding(10.dp),
                    style = type.bodySmall,
                    color = if (missing.isEmpty()) colors.primary else colors.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                val saved = DateUtils.getRelativeTimeSpanString(
                    draft.updatedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS,
                )
                Text("Last saved $saved", Modifier.weight(1f), style = type.bodySmall)
                IconButton(onClick = onDelete, enabled = canDelete) {
                    if (deleting) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.DeleteOutline, "Delete draft")
                    }
                }
                Button(onClick = onContinue, enabled = !deleting, contentPadding = PaddingValues(12.dp)) {
                    Text("Continue Editing", style = type.labelMedium)
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Default.Edit, null, Modifier.size(16.dp))
                }
            }
        }
    }
}
