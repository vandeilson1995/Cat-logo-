package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.db.LoloDatabase
import com.example.data.entity.Product
import com.example.data.entity.Sale
import com.example.data.repository.LoloRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class LoloViewModel(private val repository: LoloRepository) : ViewModel() {

    // --- PRODUCTS ---
    val products: StateFlow<List<Product>> = repository.allProducts
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // --- SALES ---
    val sales: StateFlow<List<Sale>> = repository.allSales
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // UI state for filter context
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory: StateFlow<String?> = _selectedCategory.asStateFlow()

    val filteredProducts: StateFlow<List<Product>> = combine(
        products,
        searchQuery,
        selectedCategory
    ) { productList, query, category ->
        productList.filter { product ->
            val matchesQuery = product.name.contains(query, ignoreCase = true) || 
                               product.barcode.contains(query, ignoreCase = true)
            val matchesCategory = category == null || product.category == category
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- CURRENT CART (FOR BASKET SELLING) ---
    private val _cart = MutableStateFlow<Map<CartItem, Int>>(emptyMap())
    val cart: StateFlow<Map<CartItem, Int>> = _cart.asStateFlow()

    fun addToCart(product: Product, unitType: String = "Unidade") {
        val current = _cart.value.toMutableMap()
        val item = CartItem(product, unitType)
        val count = current[item] ?: 0
        current[item] = count + 1
        _cart.value = current
    }

    fun removeFromCart(product: Product, unitType: String = "Unidade") {
        val current = _cart.value.toMutableMap()
        val item = CartItem(product, unitType)
        val count = current[item] ?: 0
        if (count > 1) {
            current[item] = count - 1
        } else {
            current.remove(item)
        }
        _cart.value = current
    }

    fun clearCart() {
        _cart.value = emptyMap()
    }

    fun checkoutCart(paymentMethod: String = "Dinheiro") {
        viewModelScope.launch {
            _cart.value.forEach { (cartItem, qty) ->
                val product = cartItem.product
                val (purchase, selling, unitsPerPack) = when (cartItem.unitType) {
                    "Fardo" -> Triple(product.fardoPurchasePrice, product.fardoSellingPrice, product.fardoUnits)
                    "Caixa" -> Triple(product.caixaPurchasePrice, product.caixaSellingPrice, product.caixaUnits)
                    else -> Triple(product.purchasePrice, product.sellingPrice, 1)
                }
                repository.sellProduct(
                    product = product,
                    quantity = qty,
                    unitType = cartItem.unitType,
                    unitsPerPackage = unitsPerPack,
                    purchasePriceAtSale = purchase,
                    sellingPriceAtSale = selling,
                    paymentMethod = paymentMethod
                )
            }
            clearCart()
        }
    }

    // --- OPERATIONS ---
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String?) {
        _selectedCategory.value = category
    }

    fun addProduct(product: Product) {
        viewModelScope.launch {
            repository.insertProduct(product)
        }
    }

    fun updateProduct(product: Product) {
        viewModelScope.launch {
            repository.updateProduct(product)
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    fun sellProductDirect(product: Product, quantity: Int, paymentMethod: String = "Dinheiro") {
        viewModelScope.launch {
            repository.sellProduct(product, quantity, paymentMethod = paymentMethod)
        }
    }

    fun recordManualSale(productName: String, category: String, quantity: Int, purchasePrice: Double, sellingPrice: Double, paymentMethod: String = "Dinheiro") {
        viewModelScope.launch {
            repository.recordManualSale(productName, category, quantity, purchasePrice, sellingPrice, paymentMethod = paymentMethod)
        }
    }

    fun deleteSale(sale: Sale) {
        viewModelScope.launch {
            repository.deleteSale(sale)
        }
    }

    // --- REVENUE & PROFIT REPORT COMPUTATIONS ---
    // Generates monthly profit and revenue dynamics reactively from allSales!
    val monthlyReports: StateFlow<List<MonthlyReport>> = sales.map { saleList ->
        val sdf = SimpleDateFormat("yyyy-MM", Locale.getDefault())
        val grouped = saleList.groupBy { sdf.format(Date(it.timestamp)) }
        
        grouped.map { (monthYear, salesInMonth) ->
            val totalRevenue = salesInMonth.sumOf { it.totalRevenue }
            val totalCost = salesInMonth.sumOf { it.totalCost }
            val profit = totalRevenue - totalCost
            val margin = if (totalRevenue > 0) (profit / totalRevenue) * 100.0 else 0.0
            
            // Format to friendly view and sort keys
            val displayDate = try {
                val inputFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
                val outputFormat = SimpleDateFormat("MMMM/yyyy", Locale("pt", "BR"))
                val date = inputFormat.parse(monthYear)
                date?.let { outputFormat.format(it).replaceFirstChar { char -> char.uppercase() } } ?: monthYear
            } catch (e: Exception) {
                monthYear
            }

            MonthlyReport(
                monthId = monthYear,
                displayMonth = displayDate,
                totalRevenue = totalRevenue,
                totalCost = totalCost,
                profit = profit,
                profitMarginPercentage = margin,
                totalSalesCount = salesInMonth.sumOf { it.quantity }
            )
        }.sortedByDescending { it.monthId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Factory Class for Simple Dependency Injection
    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val database = LoloDatabase.getDatabase(context)
            val repository = LoloRepository(database.loloDao())
            return LoloViewModel(repository) as T
        }
    }
}

// Simple immutable class to hold report calculations
data class MonthlyReport(
    val monthId: String,
    val displayMonth: String,
    val totalRevenue: Double,
    val totalCost: Double,
    val profit: Double,
    val profitMarginPercentage: Double,
    val totalSalesCount: Int
)

data class CartItem(
    val product: Product,
    val unitType: String = "Unidade" // "Unidade", "Fardo", "Caixa"
)
