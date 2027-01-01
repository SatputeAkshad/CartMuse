package com.daytoday.cartmuse.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.daytoday.cartmuse.data.*
import com.daytoday.cartmuse.deletePhoto
import com.daytoday.cartmuse.importPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.Serializable

enum class Tab(val label: String) { WISHLIST("Wishlist"), PLAN("Plan"), ARCHIVE("Archive") }

/** What the add/edit form holds, as typed. */
data class Draft(
    val id: Long = 0,
    val name: String = "",
    val url: String = "",
    val photo: String? = null,
    val price: String = "",
    val category: String = "",
    val priority: Priority = Priority.SOON,
    val targetDay: Long? = null,
    val target: String = "",
    val saved: String = "",
    val notes: String = "",
) : Serializable

data class DraftErrors(val name: String?, val price: String?, val url: String?, val target: String?, val saved: String?) {
    val none get() = listOf(name, price, url, target, saved).all { it == null }
}

fun Draft.errors() = DraftErrors(
    name = if (name.isBlank()) "Give the item a name" else null,
    price = if ((parsePaise(price) ?: 0) <= 0) "Enter a price above 0, up to ₹10 crore" else null,
    url = if (cleanUrl(url) == null) "Use a web link, like amazon.in/item" else null,
    target = if (target.isNotBlank() && (parsePaise(target) ?: 0) <= 0) "Enter an amount above 0, or leave blank" else null,
    saved = if (saved.isNotBlank() && parsePaise(saved) == null) "Enter an amount, or leave blank" else null,
)

class CartViewModel(app: Application, private val state: SavedStateHandle) : AndroidViewModel(app) {
    private val dao = CartDb.get(app).dao()

    val items = dao.items().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val tab = state.getStateFlow("tab", Tab.WISHLIST)
    val openId = state.getStateFlow("open", 0L) // item detail on screen, 0 = none
    val draft = state.getStateFlow<Draft?>("draft", null) // form on screen
    val original = state.getStateFlow<Draft?>("original", null)
    val pendingShare = state.getStateFlow<Draft?>("share", null) // waiting for "replace?" answer
    val message = state.getStateFlow<String?>("message", null)

    private var saving = false

    fun prices(id: Long) = dao.prices(id)
    fun selectTab(tab: Tab) { state["tab"] = tab }
    fun open(id: Long) { state["open"] = id }
    fun say(text: String?) { state["message"] = text }

    private fun show(form: Draft?, base: Draft? = form) {
        state["draft"] = form
        state["original"] = base
    }

    fun add() = show(Draft())

    fun edit(item: WishItem) = show(
        Draft(
            item.id, item.name, item.url, item.photo, amountText(item.pricePaise), item.category, item.priority,
            item.targetDay, item.savingsTargetPaise?.let(::amountText).orEmpty(),
            if (item.savedPaise == 0L) "" else amountText(item.savedPaise), item.notes,
        )
    )

    fun change(form: Draft) { state["draft"] = form }

    val dirty get() = draft.value != original.value

    fun share(text: String, subject: String?) {
        val shared = parseShared(text, subject)
        val form = Draft(name = shared.name, url = shared.url)
        if (draft.value != null && dirty) state["share"] = form else show(form, Draft())
    }

    fun answerShare(replace: Boolean) {
        val form = pendingShare.value ?: return
        state["share"] = null
        if (!replace) return
        discard()
        show(form, Draft())
    }

    /** Closes the form, removing a photo that was picked but never saved. */
    fun discard() {
        val form = draft.value ?: return
        if (form.photo != original.value?.photo) deletePhoto(getApplication(), form.photo)
        show(null)
    }

    fun pickPhoto(uri: Uri) = viewModelScope.launch {
        val name = withContext(Dispatchers.IO) { importPhoto(getApplication(), uri) }
        val form = draft.value
        if (name == null) say("Couldn't add that photo")
        else if (form == null) deletePhoto(getApplication(), name)
        else setPhoto(name)
    }

    fun setPhoto(name: String?) {
        val form = draft.value ?: return
        if (form.photo != original.value?.photo) deletePhoto(getApplication(), form.photo)
        change(form.copy(photo = name))
    }

    fun save() {
        val form = draft.value ?: return
        if (saving || !form.errors().none) return
        saving = true
        val oldPhoto = original.value?.photo
        viewModelScope.launch {
            try {
                // Keep status and archive date: the form does not edit them.
                val base = dao.item(form.id) ?: WishItem(name = "", pricePaise = 0)
                val id = dao.save(
                    base.copy(
                        name = form.name.trim(), url = cleanUrl(form.url)!!, photo = form.photo,
                        pricePaise = parsePaise(form.price)!!, category = form.category.trim(), priority = form.priority,
                        targetDay = form.targetDay, savingsTargetPaise = parsePaise(form.target),
                        savedPaise = parsePaise(form.saved) ?: 0, notes = form.notes.trim(),
                    ),
                    System.currentTimeMillis(),
                )
                if (oldPhoto != form.photo) deletePhoto(getApplication(), oldPhoto)
                show(null)
                open(id)
            } finally {
                saving = false
            }
        }
    }

    fun setStatus(item: WishItem, status: Status) = viewModelScope.launch {
        val at = if (status == Status.CONSIDERING) null else System.currentTimeMillis()
        dao.update(item.copy(status = status, resolvedAt = at))
    }

    fun logPrice(item: WishItem, paise: Long) = viewModelScope.launch {
        dao.save(item.copy(pricePaise = paise), System.currentTimeMillis())
    }

    fun addSavings(item: WishItem, paise: Long) = viewModelScope.launch {
        dao.update(item.copy(savedPaise = (item.savedPaise + paise).coerceAtMost(MAX_PAISE)))
    }

    fun delete(item: WishItem) = viewModelScope.launch {
        open(0)
        dao.delete(item)
        deletePhoto(getApplication(), item.photo)
    }
}
