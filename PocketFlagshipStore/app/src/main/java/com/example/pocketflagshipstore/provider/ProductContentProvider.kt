package com.example.pocketflagshipstore.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri

class ProductContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.pocketflagshipstore.provider"
        val CONTENT_URI_PRODUCTS: Uri = Uri.parse("content://$AUTHORITY/products")
        val CONTENT_URI_FOOTPRINTS: Uri = Uri.parse("content://$AUTHORITY/footprints")

        private const val CODE_PRODUCTS = 1
        private const val CODE_FOOTPRINTS = 2

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "products", CODE_PRODUCTS)
            addURI(AUTHORITY, "footprints", CODE_FOOTPRINTS)
        }
    }

    override fun onCreate(): Boolean {
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        return when (uriMatcher.match(uri)) {
            CODE_PRODUCTS -> {
                val cursor = MatrixCursor(arrayOf("id", "brand", "modelName", "price"))
                cursor.addRow(arrayOf("sam_s24u", "Samsung", "Galaxy S24 Ultra", 43900))
                cursor.addRow(arrayOf("app_16promax", "Apple", "iPhone 16 Pro Max", 44900))
                cursor.addRow(arrayOf("mi_14u", "Xiaomi", "Xiaomi 14 Ultra", 34999))
                cursor
            }
            CODE_FOOTPRINTS -> {
                val cursor = MatrixCursor(arrayOf("id", "pageTitle", "timeSpent"))
                cursor.addRow(arrayOf(1, "Product Details: Galaxy S24 Ultra", "15s"))
                cursor
            }
            else -> null
        }
    }

    override fun getType(uri: Uri): String? {
        return when (uriMatcher.match(uri)) {
            CODE_PRODUCTS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.products"
            CODE_FOOTPRINTS -> "vnd.android.cursor.dir/vnd.$AUTHORITY.footprints"
            else -> null
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}
