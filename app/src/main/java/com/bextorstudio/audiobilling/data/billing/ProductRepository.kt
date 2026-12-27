package com.bextorstudio.audiobilling.data.billing

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

class ProductRepository(context: Context) {
    private val file = File(context.filesDir, "products.json")
    private val gson = Gson()
    private val listType = object : TypeToken<List<Product>>() {}.type

    private val _products = MutableStateFlow(load())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    fun add(product: Product) {
        persist(_products.value + product)
    }

    fun update(product: Product) {
        persist(_products.value.map { if (it.id == product.id) product else it })
    }

    fun delete(productId: String) {
        persist(_products.value.filterNot { it.id == productId })
    }

    private fun persist(items: List<Product>) {
        val sorted = items.sortedBy { it.name.lowercase() }
        _products.value = sorted
        file.writeText(gson.toJson(sorted))
    }

    private fun load(): List<Product> {
        val seed = seedProducts().sortedBy { it.name.lowercase() }
        if (!file.exists()) {
            file.writeText(gson.toJson(seed))
            return seed
        }
        return runCatching {
            gson.fromJson<List<Product>>(file.readText(), listType).orEmpty()
        }.getOrDefault(seed).sortedBy { it.name.lowercase() }
    }

    private fun seedProducts(): List<Product> = listOf(
        Product(name = "Basmati Rice", unitPrice = 95.0, quantityType = QuantityType.KILO),
        Product(name = "Wheat Flour", unitPrice = 42.0, quantityType = QuantityType.KILO),
        Product(name = "Farm Eggs", unitPrice = 84.0, quantityType = QuantityType.DOZEN),
        Product(name = "Tomato", unitPrice = 36.0, quantityType = QuantityType.KILO),
        Product(name = "Milk Packet", unitPrice = 58.0, quantityType = QuantityType.UNIT),
        Product(name = "Bread Loaf", unitPrice = 45.0, quantityType = QuantityType.UNIT)
    )
}
