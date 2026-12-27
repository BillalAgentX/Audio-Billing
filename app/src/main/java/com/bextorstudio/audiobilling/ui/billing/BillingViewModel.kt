package com.bextorstudio.audiobilling.ui.billing

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.bextorstudio.audiobilling.data.billing.BillItem
import com.bextorstudio.audiobilling.data.billing.Product
import com.bextorstudio.audiobilling.data.billing.ProductRepository
import com.bextorstudio.audiobilling.data.billing.QuantityType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.max

data class BillingUiState(
    val products: List<Product> = emptyList(),
    val billItems: List<BillItem> = emptyList(),
    val grandTotal: Double = 0.0,
    val itemCount: Int = 0
)

class BillingViewModel(
    private val repository: ProductRepository
) : ViewModel() {

    private val _billItems = MutableStateFlow<List<BillItem>>(emptyList())
    val billItems: StateFlow<List<BillItem>> = _billItems.asStateFlow()

    val uiState: StateFlow<BillingUiState> = combine(
        repository.products,
        _billItems
    ) { products, items ->
        BillingUiState(
            products = products,
            billItems = items,
            grandTotal = items.sumOf { it.lineTotal },
            itemCount = items.size
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BillingUiState())

    fun saveProduct(id: String?, name: String, price: Double, type: QuantityType) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || price < 0) return
        if (id == null) {
            repository.add(Product(name = trimmed, unitPrice = price, quantityType = type))
        } else {
            val updated = Product(id = id, name = trimmed, unitPrice = price, quantityType = type)
            repository.update(updated)
            _billItems.value = _billItems.value.map { item ->
                if (item.productId == id) {
                    item.copy(name = trimmed, unitPrice = price, quantityType = type)
                } else {
                    item
                }
            }
        }
    }

    fun deleteProduct(productId: String) {
        repository.delete(productId)
        _billItems.value = _billItems.value.filterNot { it.productId == productId }
    }

    fun addToBill(product: Product) {
        val existing = _billItems.value.find { it.productId == product.id }
        if (existing != null) {
            setQuantity(existing.id, existing.quantity + product.quantityType.step)
            return
        }
        _billItems.value = _billItems.value + BillItem(
            productId = product.id,
            name = product.name,
            unitPrice = product.unitPrice,
            quantityType = product.quantityType,
            quantity = product.quantityType.step
        )
    }

    fun setQuantity(billItemId: String, quantity: Double) {
        val clamped = max(0.0, quantity)
        _billItems.value = _billItems.value.mapNotNull { item ->
            if (item.id != billItemId) item
            else if (clamped == 0.0) null
            else item.copy(quantity = clamped)
        }
    }

    fun removeFromBill(billItemId: String) {
        _billItems.value = _billItems.value.filterNot { it.id == billItemId }
    }

    fun clearBill() {
        _billItems.value = emptyList()
    }
}

class BillingViewModelFactory(
    private val repository: ProductRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BillingViewModel::class.java)) {
            return BillingViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel: ${modelClass.name}")
    }
}
