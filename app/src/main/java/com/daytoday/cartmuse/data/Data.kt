package com.daytoday.cartmuse.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

enum class Priority(val label: String) { NEEDED("Needed"), SOON("Soon"), SOMEDAY("Someday") }

enum class Status(val label: String) { CONSIDERING("Considering"), PURCHASED("Bought"), SKIPPED("Skipped") }

@Entity
data class WishItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val url: String = "",
    val photo: String? = null,
    val pricePaise: Long,
    val category: String = "",
    val priority: Priority = Priority.SOON,
    val targetDay: Long? = null,
    val savingsTargetPaise: Long? = null,
    val savedPaise: Long = 0,
    val status: Status = Status.CONSIDERING,
    val notes: String = "",
    val resolvedAt: Long? = null,
)

@Entity(
    foreignKeys = [ForeignKey(WishItem::class, ["id"], ["wishItemId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("wishItemId")],
)
data class PriceEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wishItemId: Long,
    val pricePaise: Long,
    val checkedAt: Long,
)

@Dao
abstract class WishDao {
    @Query("SELECT * FROM WishItem ORDER BY id DESC")
    abstract fun items(): Flow<List<WishItem>>

    @Query("SELECT * FROM PriceEntry WHERE wishItemId = :id ORDER BY checkedAt DESC, id DESC")
    abstract fun prices(id: Long): Flow<List<PriceEntry>>

    @Query("SELECT * FROM WishItem WHERE id = :id")
    abstract suspend fun item(id: Long): WishItem?

    @Insert abstract suspend fun insert(item: WishItem): Long
    @Update abstract suspend fun update(item: WishItem)
    @Insert abstract suspend fun insert(entry: PriceEntry)
    @Delete abstract suspend fun delete(item: WishItem)

    /** Saves the item and records its price whenever it is new or changed. */
    @Transaction
    open suspend fun save(item: WishItem, now: Long): Long {
        val old = if (item.id == 0L) null else item(item.id)
        val id = if (old == null) insert(item.copy(id = 0)) else item.id.also { update(item) }
        if (old?.pricePaise != item.pricePaise) insert(PriceEntry(wishItemId = id, pricePaise = item.pricePaise, checkedAt = now))
        return id
    }
}

@Database(entities = [WishItem::class, PriceEntry::class], version = 1, exportSchema = false)
abstract class CartDb : RoomDatabase() {
    abstract fun dao(): WishDao

    companion object {
        @Volatile private var instance: CartDb? = null

        fun get(context: Context): CartDb = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, CartDb::class.java, "cartmuse.db")
                .build().also { instance = it }
        }
    }
}
