package com.example.productsstore.data.local

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.productsstore.data.local.dao.CartDao
import com.example.productsstore.data.local.dao.ProductDetailDao
import com.example.productsstore.data.local.model.CartItemEntity
import com.example.productsstore.data.local.model.ProductDetailEntity

class ProductsDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $PRODUCT_DETAILS_TABLE (
                id INTEGER PRIMARY KEY,
                title TEXT NOT NULL,
                description TEXT NOT NULL,
                rating REAL NOT NULL,
                price REAL NOT NULL,
                weight TEXT NOT NULL,
                availability_status TEXT NOT NULL,
                warranty_information TEXT NOT NULL,
                image_url TEXT NOT NULL,
                loaded_at_millis INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL(
            """
            CREATE TABLE $CART_TABLE (
                product_id INTEGER PRIMARY KEY,
                title TEXT NOT NULL,
                price REAL NOT NULL,
                quantity INTEGER NOT NULL
            )
            """.trimIndent(),
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $PRODUCT_DETAILS_TABLE")
        db.execSQL("DROP TABLE IF EXISTS $CART_TABLE")
        onCreate(db)
    }

    fun productDetailDao(): ProductDetailDao = SqliteProductDetailDao(this)

    fun cartDao(): CartDao = SqliteCartDao(this)

    companion object {
        private const val DATABASE_NAME = "products_store.db"
        private const val DATABASE_VERSION = 1
        private const val PRODUCT_DETAILS_TABLE = "product_details"
        private const val CART_TABLE = "cart_items"

        @Volatile
        private var instance: ProductsDatabase? = null

        fun getInstance(context: Context): ProductsDatabase {
            return instance ?: synchronized(this) {
                instance ?: ProductsDatabase(context.applicationContext).also { instance = it }
            }
        }
    }

    private class SqliteProductDetailDao(
        private val database: ProductsDatabase,
    ) : ProductDetailDao {
        override fun getById(id: Int): ProductDetailEntity? {
            val cursor = database.readableDatabase.query(
                PRODUCT_DETAILS_TABLE,
                null,
                "id = ?",
                arrayOf(id.toString()),
                null,
                null,
                null,
            )

            return cursor.use {
                if (!it.moveToFirst()) return@use null

                ProductDetailEntity(
                    id = it.int("id"),
                    title = it.string("title"),
                    description = it.string("description"),
                    rating = it.double("rating"),
                    price = it.double("price"),
                    weight = it.string("weight"),
                    availabilityStatus = it.string("availability_status"),
                    warrantyInformation = it.string("warranty_information"),
                    imageUrl = it.string("image_url"),
                    loadedAtMillis = it.long("loaded_at_millis"),
                )
            }
        }

        override fun upsert(product: ProductDetailEntity) {
            val values = ContentValues().apply {
                put("id", product.id)
                put("title", product.title)
                put("description", product.description)
                put("rating", product.rating)
                put("price", product.price)
                put("weight", product.weight)
                put("availability_status", product.availabilityStatus)
                put("warranty_information", product.warrantyInformation)
                put("image_url", product.imageUrl)
                put("loaded_at_millis", product.loadedAtMillis)
            }

            database.writableDatabase.insertWithOnConflict(
                PRODUCT_DETAILS_TABLE,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE,
            )
        }
    }

    private class SqliteCartDao(
        private val database: ProductsDatabase,
    ) : CartDao {
        override fun getAll(): List<CartItemEntity> {
            val cursor = database.readableDatabase.query(
                CART_TABLE,
                null,
                null,
                null,
                null,
                null,
                "title COLLATE NOCASE ASC",
            )

            return cursor.use {
                buildList {
                    while (it.moveToNext()) {
                        add(it.toCartItemEntity())
                    }
                }
            }
        }

        override fun getByProductId(productId: Int): CartItemEntity? {
            val cursor = database.readableDatabase.query(
                CART_TABLE,
                null,
                "product_id = ?",
                arrayOf(productId.toString()),
                null,
                null,
                null,
            )

            return cursor.use {
                if (!it.moveToFirst()) return@use null
                it.toCartItemEntity()
            }
        }

        override fun upsert(item: CartItemEntity) {
            val values = ContentValues().apply {
                put("product_id", item.productId)
                put("title", item.title)
                put("price", item.price)
                put("quantity", item.quantity)
            }

            database.writableDatabase.insertWithOnConflict(
                CART_TABLE,
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE,
            )
        }

        override fun clear() {
            database.writableDatabase.delete(CART_TABLE, null, null)
        }

        private fun Cursor.toCartItemEntity(): CartItemEntity {
            return CartItemEntity(
                productId = int("product_id"),
                title = string("title"),
                price = double("price"),
                quantity = int("quantity"),
            )
        }
    }
}

private fun Cursor.string(column: String): String = getString(getColumnIndexOrThrow(column))

private fun Cursor.int(column: String): Int = getInt(getColumnIndexOrThrow(column))

private fun Cursor.long(column: String): Long = getLong(getColumnIndexOrThrow(column))

private fun Cursor.double(column: String): Double = getDouble(getColumnIndexOrThrow(column))
