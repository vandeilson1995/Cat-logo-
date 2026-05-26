package com.example.data.repository

import com.example.data.dao.LoloDao
import com.example.data.entity.Product
import com.example.data.entity.Sale
import kotlinx.coroutines.flow.Flow

class LoloRepository(private val loloDao: LoloDao) {

    // --- PRODUCTS ---
    val allProducts: Flow<List<Product>> = loloDao.getAllProducts()

    suspend fun getProductById(id: Long): Product? {
        return loloDao.getProductById(id)
    }

    suspend fun insertProduct(product: Product): Long {
        return loloDao.insertProduct(product)
    }

    suspend fun updateProduct(product: Product) {
        loloDao.updateProduct(product)
    }

    suspend fun deleteProduct(product: Product) {
        loloDao.deleteProduct(product)
    }

    // --- SALES & STOCK TRANSACTIONS ---
    val allSales: Flow<List<Sale>> = loloDao.getAllSales()

    /**
     * Records a sale of a product. Explictly updates product stock.
     */
    suspend fun sellProduct(
        product: Product,
        quantity: Int,
        unitType: String = "Unidade",
        unitsPerPackage: Int = 1,
        purchasePriceAtSale: Double = product.purchasePrice,
        sellingPriceAtSale: Double = product.sellingPrice,
        paymentMethod: String = "Dinheiro"
    ): Boolean {
        val totalUnitsToDeduct = quantity * unitsPerPackage

        // Deduct stock
        val updatedProduct = product.copy(stockQuantity = product.stockQuantity - totalUnitsToDeduct)
        loloDao.updateProduct(updatedProduct)

        // Record sale with CURRENT price and cost
        val sale = Sale(
            productId = product.id,
            productName = product.name,
            category = product.category,
            quantity = quantity,
            purchasePriceAtSale = purchasePriceAtSale,
            sellingPriceAtSale = sellingPriceAtSale,
            unitType = unitType,
            unitsPerPackage = unitsPerPackage,
            paymentMethod = paymentMethod,
            timestamp = System.currentTimeMillis()
        )
        loloDao.insertSale(sale)
        return true
    }

    /**
     * Records a manual sale (for example, items not registered optionally or custom items).
     */
    suspend fun recordManualSale(
        productName: String,
        category: String,
        quantity: Int,
        purchasePrice: Double,
        sellingPrice: Double,
        unitType: String = "Unidade",
        paymentMethod: String = "Dinheiro"
    ) {
        val sale = Sale(
            productId = -1L, // -1 means custom/unregistered item
            productName = productName,
            category = category,
            quantity = quantity,
            purchasePriceAtSale = purchasePrice,
            sellingPriceAtSale = sellingPrice,
            unitType = unitType,
            unitsPerPackage = 1,
            paymentMethod = paymentMethod,
            timestamp = System.currentTimeMillis()
        )
        loloDao.insertSale(sale)
    }

    suspend fun deleteSale(sale: Sale) {
        // Option to reverse stock update if it was an active product
        if (sale.productId != -1L) {
            val product = loloDao.getProductById(sale.productId)
            if (product != null) {
                val totalUnitsToRestore = sale.quantity * sale.unitsPerPackage
                val restoredProduct = product.copy(stockQuantity = product.stockQuantity + totalUnitsToRestore)
                loloDao.updateProduct(restoredProduct)
            }
        }
        loloDao.deleteSale(sale)
    }

    fun getSalesInPeriod(start: Long, end: Long): Flow<List<Sale>> {
        return loloDao.getSalesInPeriod(start, end)
    }
}
