@file:OptIn(ExperimentalMaterial3Api::class)

package com.daytoday.cartmuse.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daytoday.cartmuse.data.*
import java.time.Instant
import java.time.ZoneId

private enum class Ask { PRICE, SAVINGS, DELETE }

@Composable
fun DetailScreen(vm: CartViewModel, item: WishItem) {
    val context = LocalContext.current
    val prices by remember(item.id) { vm.prices(item.id) }.collectAsStateWithLifecycle(emptyList())
    var ask by rememberSaveable { mutableStateOf<Ask?>(null) }
    val muted = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = { IconButton({ vm.open(0) }) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Back") } },
                actions = {
                    IconButton({ vm.edit(item) }) { Icon(Icons.Outlined.Edit, "Edit item") }
                    IconButton({ ask = Ask.DELETE }) { Icon(Icons.Outlined.DeleteOutline, "Delete item") }
                },
            )
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            item.photo?.let {
                Photo(it, Modifier.fillMaxWidth().height(240.dp), "Photo of ${item.name}")
                Spacer(Modifier.height(24.dp))
            }
            Text(item.name, style = MaterialTheme.typography.headlineMedium)
            Text(
                listOf(item.priority.label, item.category).filter { it.isNotEmpty() }.joinToString(", "),
                style = MaterialTheme.typography.bodyMedium, color = muted,
            )
            Spacer(Modifier.height(24.dp))
            Text(rupees(item.pricePaise), style = MaterialTheme.typography.displaySmall)
            SavingsLine(item, Modifier.fillMaxWidth().padding(top = 8.dp))
            Text(
                "${rupees(item.savedPaise)} of ${rupees(item.targetPaise)} saved",
                style = MaterialTheme.typography.bodyMedium, color = muted, modifier = Modifier.padding(top = 8.dp),
            )
            item.targetDay?.let {
                if (item.status == Status.CONSIDERING) {
                    Text(targetText(it), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(top = 8.dp))
                }
            }

            Spacer(Modifier.height(24.dp))
            if (item.url.isNotEmpty()) {
                Button(
                    onClick = {
                        try {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.url)))
                        } catch (e: android.content.ActivityNotFoundException) {
                            vm.say("No app can open this link")
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Open link") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton({ ask = Ask.PRICE }, Modifier.weight(1f)) { Text("Log price") }
                OutlinedButton({ ask = Ask.SAVINGS }, Modifier.weight(1f)) { Text("Add savings") }
            }

            Spacer(Modifier.height(24.dp))
            Text("Status", style = MaterialTheme.typography.titleLarge)
            Choices(Status.entries, item.status, { it.label }, { if (it != item.status) vm.setStatus(item, it) })

            if (item.notes.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("Notes", style = MaterialTheme.typography.titleLarge)
                Text(item.notes, style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(Modifier.height(24.dp))
            Text("Price history", style = MaterialTheme.typography.titleLarge)
            prices.forEach {
                val day = Instant.ofEpochMilli(it.checkedAt).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()
                Row(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                    Text(dateText(day), Modifier.weight(1f), color = muted)
                    Text(rupees(it.pricePaise))
                }
                HorizontalDivider()
            }
            Spacer(Modifier.height(24.dp))
        }
    }

    val close = { ask = null }
    when (ask) {
        Ask.PRICE -> AmountDialog("Log today's price", "Price", "Save price", { vm.logPrice(item, it); close() }, close)
        Ask.SAVINGS -> AmountDialog("Add savings", "Amount set aside", "Add", { vm.addSavings(item, it); close() }, close)
        Ask.DELETE -> Confirm(
            "Delete ${item.name}?", "This removes the item, its photo and its price history. It can't be undone.",
            "Delete", { close(); vm.delete(item) }, close,
        )
        null -> {}
    }
}
