package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales")
data class Sale(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val productId: Long,
    val productName: String,
    val category: String,
    val quantity: Int,
    val purchasePriceAtSale: Double, // Preço de compra histórico (custo) por embalagem
    val sellingPriceAtSale: Double,  // Preço de venda histórico por embalagem
    val unitType: String = "Unidade", // "Unidade", "Fardo", "Caixa"
    val unitsPerPackage: Int = 1, // Quantidade de unidades correspondente
    val paymentMethod: String? = "Dinheiro", // "Dinheiro", "Pix", "Crédito", "Débito"
    val timestamp: Long = System.currentTimeMillis() // Data/Hora da venda
) {
    val totalRevenue: Double
        get() = quantity * sellingPriceAtSale

    val totalCost: Double
        get() = quantity * purchasePriceAtSale

    val profit: Double
        get() = totalRevenue - totalCost

    val profitMarginPercentage: Double
        get() = if (totalRevenue > 0) (profit / totalRevenue) * 100.0 else 0.0
}
