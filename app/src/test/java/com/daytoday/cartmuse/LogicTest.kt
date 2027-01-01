package com.daytoday.cartmuse

import com.daytoday.cartmuse.data.*
import com.daytoday.cartmuse.ui.Draft
import com.daytoday.cartmuse.ui.errors
import org.junit.Assert.*
import org.junit.Test

class LogicTest {
    @Test fun parsesRupees() {
        assertEquals(12999900L, parsePaise("₹1,29,999"))
        assertEquals(49950L, parsePaise("Rs. 499.5"))
        assertEquals(100L, parsePaise("INR 1"))
        assertEquals(0L, parsePaise("0"))
        assertEquals(MAX_PAISE, parsePaise("100000000"))
        for (bad in listOf("", "-5", "1.234", "abc", "1e3", "100000001", "9999999999999999999"))
            assertNull(bad, parsePaise(bad))
    }

    @Test fun formatsRupees() {
        assertEquals("₹0", rupees(0))
        assertEquals("₹999", rupees(99900))
        assertEquals("₹1,000", rupees(100000))
        assertEquals("₹1,29,999", rupees(12999900))
        assertEquals("₹10,00,00,000", rupees(MAX_PAISE))
        assertEquals("₹5.05", rupees(505))
        assertEquals("129999.50", amountText(12999950))
    }

    @Test fun cleansLinks() {
        assertEquals("", cleanUrl("  "))
        assertEquals("https://amazon.in/x", cleanUrl("amazon.in/x"))
        assertEquals("HTTP://a.co/b?c=1", cleanUrl("HTTP://a.co/b?c=1"))
        for (bad in listOf("javascript:alert(1)", "file:///sdcard/a", "intent://x.y", "hello", "a b.com", "https://"))
            assertNull(bad, cleanUrl(bad))
    }

    @Test fun readsSharedText() {
        assertEquals(Shared("Check out this lamp", "https://a.co/d/1"), parseShared("Check out this lamp: https://a.co/d/1."))
        assertEquals(Shared("", "https://a.co/d/1"), parseShared("https://a.co/d/1"))
        assertEquals(Shared("Desk lamp", ""), parseShared("Desk lamp"))
        assertEquals(Shared("Subject wins", "https://a.co"), parseShared("x https://a.co", "Subject wins"))
    }

    @Test fun totalsProgressAndOrder() {
        val a = WishItem(id = 1, name = "a", pricePaise = 1000, savedPaise = 500)
        val b = WishItem(id = 2, name = "b", pricePaise = 2000, savingsTargetPaise = 100, savedPaise = 900, targetDay = 5)
        val c = WishItem(id = 3, name = "c", pricePaise = 4000, status = Status.SKIPPED)
        assertEquals(0.5f, a.progress())
        assertEquals(1f, b.progress())
        assertEquals(listOf(b, a), listOf(a, b, c).considering())
        assertEquals(3000L, listOf(a, b, c).considering().total())
        assertEquals(0L, emptyList<WishItem>().total())
    }

    @Test fun validatesForm() {
        assertTrue(Draft(name = "Lamp", price = "499").errors().none)
        assertFalse(Draft(name = " ", price = "499").errors().none)
        assertFalse(Draft(name = "Lamp", price = "0").errors().none)
        assertFalse(Draft(name = "Lamp", price = "1", url = "ftp://a.b").errors().none)
        assertFalse(Draft(name = "Lamp", price = "1", target = "0").errors().none)
        assertFalse(Draft(name = "Lamp", price = "1", saved = "x").errors().none)
    }
}
