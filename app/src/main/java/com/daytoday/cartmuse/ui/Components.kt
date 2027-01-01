@file:OptIn(ExperimentalLayoutApi::class)

package com.daytoday.cartmuse.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.daytoday.cartmuse.data.*
import com.daytoday.cartmuse.photoFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val dateFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

fun dateText(epochDay: Long): String = LocalDate.ofEpochDay(epochDay).format(dateFormat)

fun targetText(epochDay: Long): String {
    val days = epochDay - LocalDate.now().toEpochDay()
    return when {
        days < 0 -> "Target date passed, ${dateText(epochDay)}"
        days == 0L -> "Planned for today"
        days == 1L -> "Planned for tomorrow"
        else -> "Wait $days more days, until ${dateText(epochDay)}"
    }
}

@Composable
fun Photo(name: String, modifier: Modifier, description: String?) {
    val context = LocalContext.current
    val image by produceState<androidx.compose.ui.graphics.ImageBitmap?>(null, name) {
        value = withContext(Dispatchers.IO) { BitmapFactory.decodeFile(photoFile(context, name).path)?.asImageBitmap() }
    }
    Box(modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant)) {
        image?.let { Image(it, description, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}

/** The signature: a thin gold line showing how much is set aside. */
@Composable
fun SavingsLine(item: WishItem, modifier: Modifier = Modifier) {
    val text = "${rupees(item.savedPaise)} of ${rupees(item.targetPaise)} saved"
    Box(modifier.height(2.dp).background(MaterialTheme.colorScheme.outlineVariant).clearAndSetSemantics { contentDescription = text }) {
        Box(Modifier.fillMaxWidth(item.progress()).fillMaxHeight().background(MaterialTheme.colorScheme.outline))
    }
}

@Composable
fun ItemRow(item: WishItem, detail: String, onClick: () -> Unit) {
    val largeText = LocalDensity.current.fontScale > 1.3f
    Column(Modifier.clickable(onClick = onClick).padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            item.photo?.let {
                Photo(it, Modifier.size(56.dp), null)
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium)
                if (detail.isNotEmpty()) {
                    Text(detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (largeText) Price(item, Modifier.padding(top = 4.dp), Alignment.Start)
            }
            if (!largeText) {
                Spacer(Modifier.width(12.dp))
                Price(item, Modifier, Alignment.End)
            }
        }
        HorizontalDivider()
    }
}

@Composable
private fun Price(item: WishItem, modifier: Modifier, align: Alignment.Horizontal) {
    Column(modifier.width(IntrinsicSize.Max), horizontalAlignment = align) {
        Text(rupees(item.pricePaise), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.End, maxLines = 1)
        if (item.savedPaise > 0 && item.status == Status.CONSIDERING) {
            SavingsLine(item, Modifier.fillMaxWidth().padding(top = 4.dp))
        }
    }
}

@Composable
fun <T> Choices(options: List<T>, selected: T, label: (T) -> String, onPick: (T) -> Unit, modifier: Modifier = Modifier) {
    FlowRow(modifier, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach {
            FilterChip(selected = it == selected, onClick = { onPick(it) }, label = { Text(label(it)) })
        }
    }
}

@Composable
fun Empty(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 48.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(8.dp))
        Text(body, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun Confirm(title: String, body: String, action: String, onConfirm: () -> Unit, onDismiss: () -> Unit, dismiss: String = "Cancel") {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(body) },
        confirmButton = { TextButton(onConfirm) { Text(action) } },
        dismissButton = { TextButton(onDismiss) { Text(dismiss) } },
    )
}

@Composable
fun AmountDialog(title: String, label: String, action: String, onConfirm: (Long) -> Unit, onDismiss: () -> Unit) {
    var text by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    val paise = parsePaise(text)?.takeIf { it > 0 }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                text, { text = it }, label = { Text(label) }, prefix = { Text("₹") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
        },
        confirmButton = { TextButton({ onConfirm(paise!!) }, enabled = paise != null) { Text(action) } },
        dismissButton = { TextButton(onDismiss) { Text("Cancel") } },
    )
}
