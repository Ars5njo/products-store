package com.example.productsstore.data.remote

import android.net.Uri
import com.example.productsstore.data.remote.model.ProductDetailDto
import com.example.productsstore.data.remote.model.ProductSummaryDto
import com.example.productsstore.data.remote.model.ProductsPageDto
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

object DummyJsonApi : ProductRemoteDataSource {
    private const val BASE_URL = "https://dummyjson.com"
    private const val SUMMARY_FIELDS = "id,title,price,brand"

    override fun loadProducts(limit: Int, skip: Int): ProductsPageDto {
        val url = Uri.parse(BASE_URL)
            .buildUpon()
            .appendPath("products")
            .appendQueryParameter("limit", limit.toString())
            .appendQueryParameter("skip", skip.toString())
            .appendQueryParameter("select", SUMMARY_FIELDS)
            .build()
            .toString()

        val root = JSONObject(get(url))
        val productsJson = root.getJSONArray("products")
        val products = buildList {
            for (index in 0 until productsJson.length()) {
                val item = productsJson.getJSONObject(index)
                add(
                    ProductSummaryDto(
                        id = item.getInt("id"),
                        title = item.optString("title", "Без названия"),
                        price = item.optDouble("price", 0.0),
                        brand = item.optString("brand", "Не указан"),
                    ),
                )
            }
        }

        return ProductsPageDto(
            products = products,
            total = root.optInt("total", skip + products.size),
            skip = root.optInt("skip", skip),
            limit = root.optInt("limit", limit),
        )
    }

    override fun loadProduct(id: Int): ProductDetailDto {
        val url = Uri.parse(BASE_URL)
            .buildUpon()
            .appendPath("products")
            .appendPath(id.toString())
            .build()
            .toString()

        val item = JSONObject(get(url))
        return ProductDetailDto(
            id = item.getInt("id"),
            title = item.optString("title", "Без названия"),
            description = item.optString("description", "Описание отсутствует"),
            rating = item.optDouble("rating", 0.0),
            price = item.optDouble("price", 0.0),
            weight = item.opt("weight")?.toString() ?: "Не указан",
            availabilityStatus = item.optString("availabilityStatus", "Не указан"),
            warrantyInformation = item.optString("warrantyInformation", "Не указана"),
            imageUrl = item.optString("thumbnail").ifBlank { item.firstImageUrl() },
        )
    }

    private fun JSONObject.firstImageUrl(): String {
        val images = optJSONArray("images") ?: return ""
        return if (images.length() > 0) images.optString(0, "") else ""
    }

    private fun get(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 15_000
            setRequestProperty("Accept", "application/json")
        }

        return try {
            val responseCode = connection.responseCode
            val stream = if (responseCode in 200..299) {
                connection.inputStream
            } else {
                connection.errorStream
            }
            val body = stream.bufferedReader().use { it.readText() }

            if (responseCode !in 200..299) {
                throw IOException("HTTP $responseCode: $body")
            }

            body
        } finally {
            connection.disconnect()
        }
    }
}
