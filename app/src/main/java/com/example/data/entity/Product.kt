package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val category: String, // Cervejas, Destilados, Refrigerantes, Sucos / Águas, Outros
    val purchasePrice: Double, // Preço de Custo / Compra da Unidade
    val sellingPrice: Double,  // Preço de Venda da Unidade
    val stockQuantity: Int,    // Quantidade em estoque (medida em unidades individuais)
    val barcode: String = "",  // Opcional
    val unit: String = "un",   // un, fardo, caixa, etc.

    // Fardo (fardo de cerveja, refrigerante, etc)
    val hasFardo: Boolean = false,
    val fardoUnits: Int = 12, // Qtd de unidades no fardo
    val fardoPurchasePrice: Double = 0.0, // Preço de custo do fardo
    val fardoSellingPrice: Double = 0.0,  // Preço de venda do fardo

    // Caixa (caixa de garrafas, latas, etc)
    val hasCaixa: Boolean = false,
    val caixaUnits: Int = 24, // Qtd de unidades na caixa
    val caixaPurchasePrice: Double = 0.0, // Preço de custo da caixa
    val caixaSellingPrice: Double = 0.0   // Preço de venda da caixa
) {
    val profitPerUnit: Double
        get() = sellingPrice - purchasePrice

    val expectedProfitMargin: Double
        get() = if (sellingPrice > 0) (profitPerUnit / sellingPrice) * 100.0 else 0.0
}
