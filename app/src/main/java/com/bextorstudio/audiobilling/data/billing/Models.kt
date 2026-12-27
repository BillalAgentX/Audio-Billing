package com.bextorstudio.audiobilling.data.billing

import java.util.UUID

enum class QuantityType(val label: String, val shortLabel: String, val step: Double) {
    KILO("Kilo", "kg", 0.25),
    DOZEN("Dozen", "dz", 1.0),
    UNIT("Unit", "pcs", 1.0)
}

data class Product(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val unitPrice: Double,
    val quantityType: QuantityType
)

data class BillItem(
    val id: String = UUID.randomUUID().toString(),
    val productId: String,
    val name: String,
    val unitPrice: Double,
    val quantityType: QuantityType,
    val quantity: Double
) {
    val lineTotal: Double get() = unitPrice * quantity
}
