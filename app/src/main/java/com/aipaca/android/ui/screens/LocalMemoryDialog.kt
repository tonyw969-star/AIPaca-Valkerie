package com.aipaca.android.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.aipaca.android.engine.memory.LocalMemoryStore
import com.aipaca.android.engine.memory.RecallEntry

@Composable
fun LocalMemoryDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val store = remember(context) { LocalMemoryStore(context) }
    var enabled by remember { mutableStateOf(store.enabled()) }
    var entries by remember { mutableStateOf(store.entries()) }
    var editing by remember { mutableStateOf<RecallEntry?>(null) }
    var draft by remember { mutableStateOf("") }
    var editor by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<RecallEntry?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    fun change(action: () -> Unit) {
        try { action(); entries = store.entries(); enabled = store.enabled(); error = null }
        catch (_: Exception) { error = "Could not save local memory." }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Local memory") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Only entries you approve are saved. No automatic learning.")
                Row {
                    Text("Use memory in chat and agent", Modifier.weight(1f))
                    Switch(checked = enabled, onCheckedChange = { value -> change { store.setEnabled(value) } })
                }
                Button(onClick = { editing = null; draft = ""; editor = true }) { Text("Add memory") }
                entries.forEach { entry ->
                    Text(entry.text)
                    Row {
                        TextButton(onClick = { editing = entry; draft = entry.text; editor = true }) { Text("Edit") }
                        TextButton(onClick = { deleting = entry }) { Text("Delete") }
                    }
                    HorizontalDivider()
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
    if (editor) {
        AlertDialog(
            onDismissRequest = { editor = false },
            title = { Text("Approve memory") },
            text = { OutlinedTextField(value = draft, onValueChange = { if (it.length <= 1200) draft = it }, label = { Text("Memory text") }) },
            confirmButton = {
                TextButton(enabled = draft.isNotBlank(), onClick = {
                    change { store.save(editing?.id, draft) }
                    if (error == null) editor = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editor = false }) { Text("Cancel") } }
        )
    }
    deleting?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("Delete memory?") },
            text = { Text(entry.text) },
            confirmButton = { TextButton(onClick = { change { store.delete(entry.id) }; deleting = null }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Cancel") } }
        )
    }
}
