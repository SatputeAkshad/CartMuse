package com.daytoday.cartmuse.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.daytoday.cartmuse.data.*

@Composable
fun CartMuseApp(vm: CartViewModel) {
    val items by vm.items.collectAsStateWithLifecycle()
    val draft by vm.draft.collectAsStateWithLifecycle()
    val openId by vm.openId.collectAsStateWithLifecycle()
    val tab by vm.tab.collectAsStateWithLifecycle()
    val share by vm.pendingShare.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.say(null) }
    }

    Surface(Modifier.fillMaxSize()) {
        Box {
            val all = items
            val open = all?.find { it.id == openId }
            when {
                draft != null -> EditScreen(vm, draft!!)
                all == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                open != null -> {
                    BackHandler { vm.open(0) }
                    DetailScreen(vm, open)
                }
                else -> Home(vm, all, tab)
            }
            SnackbarHost(snackbar, Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 80.dp))
        }
    }

    if (share != null) {
        Confirm(
            title = "Replace what you're editing?",
            body = "You shared a new item. Your unsaved changes will be lost.",
            action = "Replace",
            onConfirm = { vm.answerShare(true) },
            onDismiss = { vm.answerShare(false) },
            dismiss = "Keep editing",
        )
    }
}

@Composable
private fun Home(vm: CartViewModel, items: List<WishItem>, tab: Tab) {
    BackHandler(tab != Tab.WISHLIST) { vm.selectTab(Tab.WISHLIST) }
    Scaffold(
        bottomBar = {
            NavigationBar {
                Tab.entries.forEach {
                    val icon = when (it) {
                        Tab.WISHLIST -> Icons.Outlined.FavoriteBorder
                        Tab.PLAN -> Icons.Outlined.Savings
                        Tab.ARCHIVE -> Icons.Outlined.Inventory2
                    }
                    NavigationBarItem(it == tab, { vm.selectTab(it) }, icon = { Icon(icon, null) }, label = { Text(it.label) })
                }
            }
        },
        floatingActionButton = {
            if (tab == Tab.WISHLIST) {
                ExtendedFloatingActionButton(
                    text = { Text("Add item") },
                    icon = { Icon(Icons.Outlined.Add, null) },
                    onClick = vm::add,
                )
            }
        },
    ) { padding ->
        val modifier = Modifier.fillMaxSize().padding(padding)
        when (tab) {
            Tab.WISHLIST -> Wishlist(vm, items.considering(), modifier)
            Tab.PLAN -> Plan(vm, items.considering(), modifier)
            Tab.ARCHIVE -> Archive(vm, items, modifier)
        }
    }
}

@Composable
private fun Header(title: String, figure: String?, caption: String) {
    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        if (figure != null) {
            Spacer(Modifier.height(16.dp))
            Text(figure, style = MaterialTheme.typography.displaySmall)
        }
        Text(caption, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun count(n: Int) = if (n == 1) "1 item" else "$n items"

private fun subtitle(item: WishItem) = listOfNotNull(
    item.category.takeIf { it.isNotEmpty() },
    item.targetDay?.let { "by ${dateText(it)}" },
).joinToString(", ")

@Composable
private fun Wishlist(vm: CartViewModel, items: List<WishItem>, modifier: Modifier) {
    var filter by rememberSaveable { mutableStateOf<Priority?>(null) }
    val shown = items.filter { filter == null || it.priority == filter }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 96.dp)) {
        item { Header("CartMuse", rupees(shown.total()), "${count(shown.size)} you're still considering") }
        item {
            Choices(
                listOf(null) + Priority.entries, filter, { it?.label ?: "All" }, { filter = it },
                Modifier.padding(horizontal = 20.dp),
            )
        }
        if (items.isEmpty()) {
            item { Empty("Nothing on your list", "Add something you want, or share a product link to CartMuse from a shop.") }
        } else if (shown.isEmpty()) {
            item { Empty("Nothing marked ${filter?.label?.lowercase()}", "Choose All to see the rest of your list.") }
        }
        items(shown, key = { it.id }) { ItemRow(it, subtitle(it)) { vm.open(it.id) } }
    }
}

@Composable
private fun Plan(vm: CartViewModel, items: List<WishItem>, modifier: Modifier) {
    val saved = items.sumOf { minOf(it.savedPaise, it.targetPaise) }
    val target = items.sumOf { it.targetPaise }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        item { Header("Savings plan", rupees(saved), "set aside toward ${rupees(target)}") }
        if (items.isEmpty()) item { Empty("No plan yet", "Items on your wishlist appear here, grouped by priority.") }
        Priority.entries.forEach { priority ->
            val group = items.filter { it.priority == priority }
            if (group.isNotEmpty()) {
                item(key = priority.name) {
                    Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 24.dp)) {
                        Text(priority.label, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${count(group.size)}, ${rupees(group.total())} total, ${rupees(group.sumOf { it.savedPaise })} saved",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(group, key = { it.id }) { ItemRow(it, it.targetDay?.let(::targetText).orEmpty()) { vm.open(it.id) } }
            }
        }
    }
}

@Composable
private fun Archive(vm: CartViewModel, items: List<WishItem>, modifier: Modifier) {
    val done = items.filter { it.status != Status.CONSIDERING }.sortedByDescending { it.resolvedAt }
    val skipped = done.filter { it.status == Status.SKIPPED }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 24.dp)) {
        item { Header("Archive", rupees(skipped.total()), "not spent on ${count(skipped.size)} you skipped") }
        if (done.isEmpty()) item { Empty("Nothing here yet", "Items you mark as bought or skipped move here.") }
        items(done, key = { it.id }) { ItemRow(it, it.status.label) { vm.open(it.id) } }
    }
}
