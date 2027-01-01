@file:OptIn(ExperimentalMaterial3Api::class)

package com.daytoday.cartmuse.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.daytoday.cartmuse.data.Priority

private const val DAY = 86_400_000L

@Composable
fun EditScreen(vm: CartViewModel, form: Draft) {
    var tried by rememberSaveable { mutableStateOf(false) }
    var askDiscard by rememberSaveable { mutableStateOf(false) }
    var pickDate by rememberSaveable { mutableStateOf(false) }
    val errors = form.errors()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { vm.pickPhoto(it) }
    }
    val leave = { if (vm.dirty) askDiscard = true else vm.discard() }
    BackHandler(onBack = leave)

    @Composable
    fun Field(
        value: String, label: String, change: (String) -> Draft, error: String? = null,
        money: Boolean = false, type: KeyboardType = KeyboardType.Text, lines: Int = 1,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = { vm.change(change(it)) },
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = lines == 1,
            minLines = lines,
            prefix = if (money) ({ Text("₹") }) else null,
            isError = tried && error != null,
            supportingText = if (tried && error != null) ({ Text(error) }) else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (money) KeyboardType.Decimal else type,
                capitalization = if (money || type != KeyboardType.Text) KeyboardCapitalization.None else KeyboardCapitalization.Sentences,
            ),
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (form.id == 0L) "Add item" else "Edit item", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = { IconButton(leave) { Icon(Icons.Outlined.Close, "Close") } },
                actions = { TextButton({ tried = true; vm.save() }) { Text("Save") } },
            )
        },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding()
                .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Field(form.name, "Name", { form.copy(name = it) }, errors.name)
            Field(form.price, "Expected price", { form.copy(price = it) }, errors.price, money = true)
            Field(form.url, "Link (optional)", { form.copy(url = it) }, errors.url, type = KeyboardType.Uri)
            Field(form.category, "Category (optional)", { form.copy(category = it) })

            Text("Priority", style = MaterialTheme.typography.titleMedium)
            Choices(Priority.entries, form.priority, { it.label }, { vm.change(form.copy(priority = it)) })

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton({ pickDate = true }) { Text(form.targetDay?.let { "Buy by ${dateText(it)}" } ?: "Set target date") }
                if (form.targetDay != null) TextButton({ vm.change(form.copy(targetDay = null)) }) { Text("Clear date") }
            }

            Field(form.target, "Savings target (blank means the price)", { form.copy(target = it) }, errors.target, money = true)
            Field(form.saved, "Saved so far", { form.copy(saved = it) }, errors.saved, money = true)
            Field(form.notes, "Notes (optional)", { form.copy(notes = it) }, lines = 3)

            form.photo?.let { Photo(it, Modifier.fillMaxWidth().height(200.dp), "Chosen photo") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton({ picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                    Text(if (form.photo == null) "Add photo" else "Change photo")
                }
                if (form.photo != null) TextButton({ vm.setPhoto(null) }) { Text("Remove photo") }
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (pickDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = form.targetDay?.times(DAY))
        DatePickerDialog(
            onDismissRequest = { pickDate = false },
            confirmButton = {
                TextButton({
                    pickDate = false
                    state.selectedDateMillis?.let { vm.change(form.copy(targetDay = it / DAY)) }
                }) { Text("Set date") }
            },
            dismissButton = { TextButton({ pickDate = false }) { Text("Cancel") } },
        ) { DatePicker(state) }
    }
    if (askDiscard) {
        Confirm(
            "Discard changes?", "What you typed won't be saved.", "Discard",
            { askDiscard = false; vm.discard() }, { askDiscard = false }, dismiss = "Keep editing",
        )
    }
}
