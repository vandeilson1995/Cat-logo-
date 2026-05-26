package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entity.Product
import com.example.data.entity.Sale
import com.example.ui.viewmodel.LoloViewModel
import com.example.ui.viewmodel.CartItem
import com.example.ui.viewmodel.MonthlyReport
import com.example.ui.theme.SuccessGreen
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

enum class DashboardTab(val title: String) {
    CAIXA("PDV / Caixa"),
    ESTOQUE("Catálogo / Estoque"),
    RELATORIOS("Desempenho / Lucros")
}

val BEVERAGE_CATEGORIES = listOf(
    "Cervejas",
    "Destilados / Coquetéis",
    "Refrigerantes",
    "Sucos e Águas",
    "Energéticos / Outros"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainDashboardScreen(
    viewModel: LoloViewModel,
    modifier: Modifier = Modifier
) {
    var currentTab by remember { mutableStateOf(DashboardTab.CAIXA) }
    
    // Dialog state controllers
    var showAddProductDialog by remember { mutableStateOf(false) }
    var showEditProductDialog by remember { mutableStateOf<Product?>(null) }
    var showManualSaleDialog by remember { mutableStateOf(false) }
    var showCartBottomSheet by remember { mutableStateOf(false) }

    val products by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val rawProducts by viewModel.products.collectAsStateWithLifecycle()
    val sales by viewModel.sales.collectAsStateWithLifecycle()
    val cart by viewModel.cart.collectAsStateWithLifecycle()
    val monthlyReports by viewModel.monthlyReports.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()

    val currencyFormat = remember { NumberFormat.getCurrencyInstance(Locale("pt", "BR")) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Depósito de Bebidas o Lolo",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        )
                        Text(
                            text = "Controle de Estoque e Lucros",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                },
                actions = {
                    // Quick Action: record custom sale anytime
                    IconButton(
                        onClick = { showManualSaleDialog = true },
                        modifier = Modifier.testTag("action_quick_sale")
                    ) {
                        Icon(
                            imageVector = Icons.Default.MonetizationOn,
                            contentDescription = "Venda Rápida sem Estoque",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    
                    if (currentTab == DashboardTab.ESTOQUE) {
                        Button(
                            onClick = { showAddProductDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("btn_new_product")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Novo Produto", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp),
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(3.dp)
            ) {
                NavigationBarItem(
                    selected = currentTab == DashboardTab.CAIXA,
                    onClick = { currentTab = DashboardTab.CAIXA },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (cart.isNotEmpty()) {
                                    Badge(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ) {
                                        Text("${cart.values.sum()}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (currentTab == DashboardTab.CAIXA) Icons.Filled.PointOfSale else Icons.Outlined.PointOfSale,
                                contentDescription = "Vendas / Caixa"
                            )
                        }
                    },
                    label = { Text("Caixa (PDV)") },
                    modifier = Modifier.testTag("nav_caixa")
                )
                
                NavigationBarItem(
                    selected = currentTab == DashboardTab.ESTOQUE,
                    onClick = { currentTab = DashboardTab.ESTOQUE },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == DashboardTab.ESTOQUE) Icons.Filled.Inventory else Icons.Outlined.Inventory,
                            contentDescription = "Estoque / Catálogo"
                        )
                    },
                    label = { Text("Estoque") },
                    modifier = Modifier.testTag("nav_estoque")
                )

                NavigationBarItem(
                    selected = currentTab == DashboardTab.RELATORIOS,
                    onClick = { currentTab = DashboardTab.RELATORIOS },
                    icon = {
                        Icon(
                            imageVector = if (currentTab == DashboardTab.RELATORIOS) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                            contentDescription = "Relatórios de Desempenho"
                        )
                    },
                    label = { Text("Desempenho") },
                    modifier = Modifier.testTag("nav_desempenho")
                )
            }
        },
        floatingActionButton = {
            if (currentTab == DashboardTab.CAIXA && cart.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    text = { Text("Ver Sacola (${cart.values.sum()})", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Default.ShoppingBag, contentDescription = null) },
                    onClick = { showCartBottomSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_sacola")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            when (currentTab) {
                DashboardTab.CAIXA -> CaixaTabContent(
                    products = products,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                    selectedCategory = selectedCategory,
                    onCategorySelect = { viewModel.selectCategory(it) },
                    cart = cart,
                    onAddToCart = { prod, unitType -> viewModel.addToCart(prod, unitType) },
                    onRemoveFromCart = { prod, unitType -> viewModel.removeFromCart(prod, unitType) },
                    currencyFormat = currencyFormat
                )
                DashboardTab.ESTOQUE -> EstoqueTabContent(
                    products = products,
                    rawProducts = rawProducts,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                    selectedCategory = selectedCategory,
                    onCategorySelect = { viewModel.selectCategory(it) },
                    onEditProduct = { showEditProductDialog = it },
                    currencyFormat = currencyFormat
                )
                DashboardTab.RELATORIOS -> RelatoriosTabContent(
                    sales = sales,
                    monthlyReports = monthlyReports,
                    viewModel = viewModel,
                    currencyFormat = currencyFormat
                )
            }
        }
    }

    // BOTTOM SHEETS & DIALOGS
    if (showCartBottomSheet) {
        CartBottomSheet(
            cart = cart,
            onAddToCart = { prod, unitType -> viewModel.addToCart(prod, unitType) },
            onRemoveFromCart = { prod, unitType -> viewModel.removeFromCart(prod, unitType) },
            onClearCart = { viewModel.clearCart() },
            onCheckout = { paymentMethod ->
                viewModel.checkoutCart(paymentMethod)
                showCartBottomSheet = false
            },
            onDismiss = { showCartBottomSheet = false },
            currencyFormat = currencyFormat
        )
    }

    if (showAddProductDialog) {
        AddEditProductDialog(
            product = null,
            onDismiss = { showAddProductDialog = false },
            onSave = { name, category, purchase, selling, stock, barcode, unit,
                       hasFardo, fardoUnits, fardoPurchase, fardoSelling,
                       hasCaixa, caixaUnits, caixaPurchase, caixaSelling ->
                viewModel.addProduct(
                    Product(
                        name = name,
                        category = category,
                        purchasePrice = purchase,
                        sellingPrice = selling,
                        stockQuantity = stock,
                        barcode = barcode,
                        unit = unit,
                        hasFardo = hasFardo,
                        fardoUnits = fardoUnits,
                        fardoPurchasePrice = fardoPurchase,
                        fardoSellingPrice = fardoSelling,
                        hasCaixa = hasCaixa,
                        caixaUnits = caixaUnits,
                        caixaPurchasePrice = caixaPurchase,
                        caixaSellingPrice = caixaSelling
                    )
                )
                showAddProductDialog = false
            }
        )
    }

    showEditProductDialog?.let { product ->
        AddEditProductDialog(
            product = product,
            onDismiss = { showEditProductDialog = null },
            onSave = { name, category, purchase, selling, stock, barcode, unit,
                       hasFardo, fardoUnits, fardoPurchase, fardoSelling,
                       hasCaixa, caixaUnits, caixaPurchase, caixaSelling ->
                viewModel.updateProduct(
                    product.copy(
                        name = name,
                        category = category,
                        purchasePrice = purchase,
                        sellingPrice = selling,
                        stockQuantity = stock,
                        barcode = barcode,
                        unit = unit,
                        hasFardo = hasFardo,
                        fardoUnits = fardoUnits,
                        fardoPurchasePrice = fardoPurchase,
                        fardoSellingPrice = fardoSelling,
                        hasCaixa = hasCaixa,
                        caixaUnits = caixaUnits,
                        caixaPurchasePrice = caixaPurchase,
                        caixaSellingPrice = caixaSelling
                    )
                )
                showEditProductDialog = null
            },
            onDelete = {
                viewModel.deleteProduct(product)
                showEditProductDialog = null
            }
        )
    }

    if (showManualSaleDialog) {
        ManualSaleDialog(
            onDismiss = { showManualSaleDialog = false },
            onSave = { name, category, qty, purchase, selling, paymentMethod ->
                viewModel.recordManualSale(name, category, qty, purchase, selling, paymentMethod)
                showManualSaleDialog = false
            }
        )
    }
}

// --- TAB CONTENT 1: CAIXA (PDV ENHANCED) ---
@Composable
fun CaixaTabContent(
    products: List<Product>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    cart: Map<CartItem, Int>,
    onAddToCart: (Product, String) -> Unit,
    onRemoveFromCart: (Product, String) -> Unit,
    currencyFormat: NumberFormat
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Search and Filter Bar
        FilterHeaderSection(
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            selectedCategory = selectedCategory,
            onCategorySelect = onCategorySelect,
            placeholderText = "Buscar bebida por nome ou código..."
        )

        if (products.isEmpty()) {
            EmptyStateSection(
                icon = Icons.Outlined.LocalDrink,
                title = "Nenhuma bebida encontrada",
                subtitle = "Cadastre bebidas na aba \"Estoque\" para poder realizar vendas."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(180.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                contentPadding = PaddingValues(bottom = 80.dp, top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products, key = { product -> product.id ?: 0L }) { product ->
                    ProductCaixaCard(
                        product = product,
                        cart = cart,
                        onAdd = { unitType -> onAddToCart(product, unitType) },
                        onRemove = { unitType -> onRemoveFromCart(product, unitType) },
                        currencyFormat = currencyFormat
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCaixaCard(
    product: Product,
    cart: Map<CartItem, Int>,
    onAdd: (String) -> Unit,
    onRemove: (String) -> Unit,
    currencyFormat: NumberFormat
) {
    // Retrieve counts for each unit type specifically for this product
    val unCount = cart.entries.firstOrNull { it.key.product.id == product.id && it.key.unitType == "Unidade" }?.value ?: 0
    val fardoCount = cart.entries.firstOrNull { it.key.product.id == product.id && it.key.unitType == "Fardo" }?.value ?: 0
    val caixaCount = cart.entries.firstOrNull { it.key.product.id == product.id && it.key.unitType == "Caixa" }?.value ?: 0

    // Compute total units of this product already in cart
    val unitsInCart = unCount + 
                      (fardoCount * if (product.hasFardo) product.fardoUnits else 0) + 
                      (caixaCount * if (product.hasCaixa) product.caixaUnits else 0)

    val remainingStock = product.stockQuantity - unitsInCart
    val outOfStock = product.stockQuantity <= 0
    val warningStock = remainingStock in 1..4
    val hasItemsInCart = (unCount + fardoCount + caixaCount) > 0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_caixa_card_${product.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (hasItemsInCart) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            // Category Badge
            Box(
                modifier = Modifier
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(4.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = product.category,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Name
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Stock Information
            val stockText = when {
                outOfStock -> "Sem estoque!"
                remainingStock <= 0 -> "Reservado na sacola!"
                else -> "$remainingStock ${product.unit} disp. (de ${product.stockQuantity})"
            }
            val stockColor = when {
                outOfStock || remainingStock <= 0 -> MaterialTheme.colorScheme.error
                warningStock -> MaterialTheme.colorScheme.tertiary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }

            Text(
                text = stockText,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = if (outOfStock || warningStock) FontWeight.Bold else FontWeight.Normal,
                    color = stockColor
                )
            )

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            // Unit option (always available)
            PackagingRow(
                label = "Unidade",
                priceStr = currencyFormat.format(product.sellingPrice),
                count = unCount,
                canAdd = remainingStock >= 1,
                onAdd = { onAdd("Unidade") },
                onRemove = { onRemove("Unidade") }
            )

            // Fardo option (if configured)
            if (product.hasFardo) {
                Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                PackagingRow(
                    label = "Fardo (${product.fardoUnits} un)",
                    priceStr = currencyFormat.format(product.fardoSellingPrice),
                    count = fardoCount,
                    canAdd = remainingStock >= product.fardoUnits,
                    onAdd = { onAdd("Fardo") },
                    onRemove = { onRemove("Fardo") }
                )
            }

            // Caixa option (if configured)
            if (product.hasCaixa) {
                Divider(modifier = Modifier.padding(vertical = 4.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                PackagingRow(
                    label = "Caixa (${product.caixaUnits} un)",
                    priceStr = currencyFormat.format(product.caixaSellingPrice),
                    count = caixaCount,
                    canAdd = remainingStock >= product.caixaUnits,
                    onAdd = { onAdd("Caixa") },
                    onRemove = { onRemove("Caixa") }
                )
            }
        }
    }
}

@Composable
fun PackagingRow(
    label: String,
    priceStr: String,
    count: Int,
    canAdd: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
            Text(priceStr, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary))
        }
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IconButton(
                onClick = onRemove,
                enabled = count > 0,
                modifier = Modifier
                    .background(
                        color = if (count > 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        shape = CircleShape
                    )
                    .size(28.dp)
            ) {
                Icon(Icons.Default.Remove, contentDescription = "Remover", modifier = Modifier.size(12.dp))
            }
            
            Text(
                text = "$count",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.widthIn(min = 16.dp),
                textAlign = TextAlign.Center
            )
            
            IconButton(
                onClick = onAdd,
                enabled = canAdd,
                modifier = Modifier
                    .background(
                        color = if (canAdd) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
                    .size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Adicionar",
                    tint = if (canAdd) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

// --- TAB CONTENT 2: ESTOQUE (PRODUTOS) ---
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EstoqueTabContent(
    products: List<Product>,
    rawProducts: List<Product>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    onEditProduct: (Product) -> Unit,
    currencyFormat: NumberFormat
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Quick statistics about inventory
        val totalAssetsCost = rawProducts.sumOf { it.purchasePrice * it.stockQuantity }
        val totalAssetRevenue = rawProducts.sumOf { it.sellingPrice * it.stockQuantity }
        val totalFutureProfit = totalAssetRevenue - totalAssetsCost

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Valor em Estoque (Custo)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(totalAssetsCost),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
                
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Lucro Realizável Estimado",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = currencyFormat.format(totalFutureProfit),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        FilterHeaderSection(
            searchQuery = searchQuery,
            onSearchQueryChange = onSearchQueryChange,
            selectedCategory = selectedCategory,
            onCategorySelect = onCategorySelect,
            placeholderText = "Buscar produto ou código de barras..."
        )

        if (products.isEmpty()) {
            EmptyStateSection(
                icon = Icons.Outlined.Inventory2,
                title = "Estoque vazio!",
                subtitle = "Toque no botão \"Novo Produto\" acima ou limpe os filtros para visualizar os dados."
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products, key = { it.id }) { product ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .combinedClickable(
                                onClick = { onEditProduct(product) },
                                onLongClick = { onEditProduct(product) }
                            )
                            .testTag("product_stock_item_${product.id}"),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Category circle
                            val categoryIcon = when (product.category) {
                                "Cervejas" -> Icons.Default.LocalDrink
                                "Destilados / Coquetéis" -> Icons.Default.LocalBar
                                "Refrigerantes" -> Icons.Default.LocalCafe
                                "Sucos e Águas" -> Icons.Default.LocalDrink
                                else -> Icons.Default.Category
                            }
                            
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                                        shape = CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = categoryIcon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Basic text details
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = product.name,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${product.category} • ${product.unit}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (product.barcode.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Icon(
                                            Icons.Default.QrCode,
                                            contentDescription = null,
                                            modifier = Modifier.size(12.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                
                                Spacer(modifier = Modifier.height(4.dp))

                                // Cost vs Sale price showing estimated unit margin
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Custo: ${currencyFormat.format(product.purchasePrice)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Venda: ${currencyFormat.format(product.sellingPrice)}",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Stock status pill
                            Column(horizontalAlignment = Alignment.End) {
                                val isLow = product.stockQuantity <= 4
                                val isZero = product.stockQuantity == 0
                                
                                Box(
                                    modifier = Modifier
                                        .background(
                                            color = when {
                                                isZero -> MaterialTheme.colorScheme.errorContainer
                                                isLow -> MaterialTheme.colorScheme.tertiaryContainer
                                                else -> MaterialTheme.colorScheme.primaryContainer
                                            },
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${product.stockQuantity} un",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = when {
                                                isZero -> MaterialTheme.colorScheme.onErrorContainer
                                                isLow -> MaterialTheme.colorScheme.onTertiaryContainer
                                                else -> MaterialTheme.colorScheme.onPrimaryContainer
                                            }
                                        )
                                    )
                                }
                                
                                Text(
                                    text = "Margem: %.1f%%".format(product.expectedProfitMargin),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- TAB CONTENT 3: DESEMPENHO E RELATÓRIO MENSAL DE LUCRO ---
@Composable
fun RelatoriosTabContent(
    sales: List<Sale>,
    monthlyReports: List<MonthlyReport>,
    viewModel: LoloViewModel,
    currencyFormat: NumberFormat
) {
    var selectedReportTab by remember { mutableStateOf(0) } // 0: Relatórios de Lucro, 1: Histórico de Vendas

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(
            selectedTabIndex = selectedReportTab,
            containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp)
        ) {
            Tab(
                selected = selectedReportTab == 0,
                onClick = { selectedReportTab = 0 },
                text = { Text("Fechamento Mensal", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.Assessment, contentDescription = null) }
            )
            Tab(
                selected = selectedReportTab == 1,
                onClick = { selectedReportTab = 1 },
                text = { Text("Registros de Vendas", fontWeight = FontWeight.Bold) },
                icon = { Icon(Icons.Default.History, contentDescription = null) }
            )
        }

        if (selectedReportTab == 0) {
            // MONTHLY REPORT: PROFIT MARGINS
            if (monthlyReports.isEmpty()) {
                EmptyStateSection(
                    icon = Icons.Outlined.QueryStats,
                    title = "Nenhum relatório este mês",
                    subtitle = "Realize vendas para preencher o gráfico de fechamento e lucros do depósito."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        // Quick overall financial performance summary
                        val totalAllTimeRevenue = monthlyReports.sumOf { it.totalRevenue }
                        val totalAllTimeCost = monthlyReports.sumOf { it.totalCost }
                        val totalAllTimeProfit = totalAllTimeRevenue - totalAllTimeCost
                        val allTimeMargin = if (totalAllTimeRevenue > 0) (totalAllTimeProfit / totalAllTimeRevenue) * 100.0 else 0.0

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "Desempenho Geral Acumulado",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            "Faturamento",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            currencyFormat.format(totalAllTimeRevenue),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Column {
                                        Text(
                                            "Lucro Total Líquido",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Text(
                                            currencyFormat.format(totalAllTimeProfit),
                                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            "Margem Total",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    color = MaterialTheme.colorScheme.primary,
                                                    shape = RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                "%.1f%%".format(allTimeMargin),
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onPrimary
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Histórico de Fechamento por Mês",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }

                    items(monthlyReports, key = { it.monthId }) { report ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("monthly_report_row_${report.monthId}"),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                // Month and Year top header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = report.displayMonth,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.2f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Margem de Lucro: %.1f%%".format(report.profitMarginPercentage),
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Black
                                            )
                                        )
                                    }
                                }

                                Divider(modifier = Modifier.padding(vertical = 12.dp))

                                // Key summary statistics in 3 column grid
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text("Entradas (Vendas)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(currencyFormat.format(report.totalRevenue), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("${report.totalSalesCount} un vendidas", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Column {
                                        Text("Custos (Compras)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(currencyFormat.format(report.totalCost), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                        Text("Custo da mercadoria", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Margem Líquida", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            currencyFormat.format(report.profit),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Black,
                                                color = SuccessGreen
                                            )
                                        )
                                        Text("Lucro do mês", style = MaterialTheme.typography.labelSmall, color = SuccessGreen, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // SALES HISTORY: DETAILS AND DELETIONS
            if (sales.isEmpty()) {
                EmptyStateSection(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "Nenhuma venda registrada",
                    subtitle = "Registre vendas adicionando bebidas na sacola pelo PDV ou clicando no cifrão."
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(sales, key = { it.id }) { sale ->
                        var showConfirmDelete by remember { mutableStateOf(false) }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("sale_log_item_${sale.id}"),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = sale.productName,
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Categoria: ${sale.category}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    // Action to delete/reverse transaction
                                    IconButton(
                                        onClick = { showConfirmDelete = true },
                                        modifier = Modifier.testTag("btn_delete_sale_${sale.id}")
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Estornar Venda",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column {
                                        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(sale.timestamp))
                                        Text(
                                            text = dateStr,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${sale.quantity} unidade(s) x ${currencyFormat.format(sale.sellingPriceAtSale)}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            val currentPaymentMethod = sale.paymentMethod ?: "Dinheiro"
                                            val payIcon = when (currentPaymentMethod) {
                                                "Pix" -> Icons.Default.QrCode
                                                "Crédito", "Débito" -> Icons.Default.CreditCard
                                                else -> Icons.Default.Payments
                                            }
                                            Icon(
                                                imageVector = payIcon,
                                                contentDescription = currentPaymentMethod,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = currentPaymentMethod,
                                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Lucro: ${currencyFormat.format(sale.profit)}",
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                            color = SuccessGreen
                                        )
                                        Text(
                                            text = currencyFormat.format(sale.totalRevenue),
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black)
                                        )
                                    }
                                }
                            }
                        }

                        if (showConfirmDelete) {
                            AlertDialog(
                                onDismissRequest = { showConfirmDelete = false },
                                title = { Text("Estornar venda?") },
                                text = { Text("Esta ação irá excluir o registro e restaurar as ${sale.quantity} unidades deste item ao estoque do produto.") },
                                confirmButton = {
                                    TextButton(
                                        onClick = {
                                            viewModel.deleteSale(sale)
                                            showConfirmDelete = false
                                        }
                                    ) {
                                        Text("Sim, confirmar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showConfirmDelete = false }) {
                                        Text("Cancelar")
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// --- SHARED COMPONENT: FILTER HEADER & CATEGORIES ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterHeaderSection(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String?,
    onCategorySelect: (String?) -> Unit,
    placeholderText: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(bottom = 8.dp)
    ) {
        // Search bar
        TextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("search_field"),
            placeholder = { Text(placeholderText, fontSize = 14.sp) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Limpar busca")
                    }
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                disabledContainerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Horizontal Category Row Scroll
        ScrollableTabRow(
            selectedTabIndex = if (selectedCategory == null) 0 else BEVERAGE_CATEGORIES.indexOf(selectedCategory) + 1,
            edgePadding = 12.dp,
            divider = {},
            indicator = {},
            containerColor = Color.Transparent
        ) {
            val isAllSelected = selectedCategory == null
            Tab(
                selected = isAllSelected,
                onClick = { onCategorySelect(null) },
                modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
                content = {
                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isAllSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Todas as bebidas",
                            color = if (isAllSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            )

            BEVERAGE_CATEGORIES.forEach { category ->
                val isSelected = selectedCategory == category
                Tab(
                    selected = isSelected,
                    onClick = { onCategorySelect(category) },
                    modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
                    content = {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(16.dp)
                               )
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = category,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                )
            }
        }
    }
}

// --- COMPONENT: EMPTY STATE ---
@Composable
fun EmptyStateSection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

// --- BOTTOM SHEET COMPONENT: CART ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartBottomSheet(
    cart: Map<CartItem, Int>,
    onAddToCart: (Product, String) -> Unit,
    onRemoveFromCart: (Product, String) -> Unit,
    onClearCart: () -> Unit,
    onCheckout: (paymentMethod: String) -> Unit,
    onDismiss: () -> Unit,
    currencyFormat: NumberFormat
) {
    var selectedPaymentMethod by remember { mutableStateOf("Dinheiro") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sacola de Venda",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                )
                
                TextButton(onClick = onClearCart) {
                    Text("Limpar Tudo", color = MaterialTheme.colorScheme.error)
                }
            }

            Divider(modifier = Modifier.padding(vertical = 8.dp))

            if (cart.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Sacola vazia", style = MaterialTheme.typography.bodyLarge)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(max = 300.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cart.keys.toList()) { cartItem ->
                        val qty = cart[cartItem] ?: 0
                        val product = cartItem.product
                        val unitType = cartItem.unitType
                        
                        val itemSellingPrice = when (unitType) {
                            "Fardo" -> product.fardoSellingPrice
                            "Caixa" -> product.caixaSellingPrice
                            else -> product.sellingPrice
                        }
                        
                        val displayUnit = when (unitType) {
                            "Fardo" -> "fardo (${product.fardoUnits} un)"
                            "Caixa" -> "caixa (${product.caixaUnits} un)"
                            else -> product.unit
                        }

                        // Compute remaining stock after accounting for all items of this product in cart
                        val totalUnitsInCartOfThisProduct = cart.entries
                            .filter { it.key.product.id == product.id }
                            .sumOf { entry ->
                                val packUnits = when (entry.key.unitType) {
                                    "Fardo" -> entry.key.product.fardoUnits
                                    "Caixa" -> entry.key.product.caixaUnits
                                    else -> 1
                                }
                                entry.value * packUnits
                            }
                        
                        val itemUnitsNeeded = when (unitType) {
                            "Fardo" -> product.fardoUnits
                            "Caixa" -> product.caixaUnits
                            else -> 1
                        }
                        
                        val canIncrement = (product.stockQuantity - totalUnitsInCartOfThisProduct) >= itemUnitsNeeded

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${product.name} (${unitType})",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${currencyFormat.format(itemSellingPrice)} / $displayUnit",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                IconButton(
                                    onClick = { onRemoveFromCart(product, unitType) },
                                    modifier = Modifier
                                        .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                        .size(32.dp)
                                ) {
                                    Icon(Icons.Default.Remove, contentDescription = null, modifier = Modifier.size(14.dp))
                                }

                                Text(
                                    text = "$qty",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold)
                                )

                                IconButton(
                                    onClick = { if (canIncrement) onAddToCart(product, unitType) },
                                    enabled = canIncrement,
                                    modifier = Modifier
                                        .background(
                                            color = if (canIncrement) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                            shape = CircleShape
                                        )
                                        .size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null,
                                        tint = if (canIncrement) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Divider(modifier = Modifier.padding(vertical = 12.dp))

                // Calculations
                val totalPrice = cart.entries.sumOf { (cartItem, qty) ->
                    val selPrice = when (cartItem.unitType) {
                        "Fardo" -> cartItem.product.fardoSellingPrice
                        "Caixa" -> cartItem.product.caixaSellingPrice
                        else -> cartItem.product.sellingPrice
                    }
                    selPrice * qty
                }
                val totalCost = cart.entries.sumOf { (cartItem, qty) ->
                    val purPrice = when (cartItem.unitType) {
                        "Fardo" -> cartItem.product.fardoPurchasePrice
                        "Caixa" -> cartItem.product.caixaPurchasePrice
                        else -> cartItem.product.purchasePrice
                    }
                    purPrice * qty
                }
                val estimatedProfit = totalPrice - totalCost
                val profitMargin = if (totalPrice > 0) (estimatedProfit / totalPrice) * 100.0 else 0.0

                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Lucro Líquido Estimado",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${currencyFormat.format(estimatedProfit)} (%.1f%%)".format(profitMargin),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = SuccessGreen
                            )
                        )
                    }
                    
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Valor Total",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = currencyFormat.format(totalPrice),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black)
                        )
                    }
                }

                PaymentMethodSelector(
                    selectedMethod = selectedPaymentMethod,
                    onMethodSelected = { selectedPaymentMethod = it },
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Button(
                    onClick = { onCheckout(selectedPaymentMethod) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("btn_checkout"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Confirmar Venda", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- DIALOG: ADD OR EDIT PRODUCT ---
@Composable
fun AddEditProductDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        category: String,
        purchasePrice: Double,
        sellingPrice: Double,
        stock: Int,
        barcode: String,
        unit: String,
        hasFardo: Boolean,
        fardoUnits: Int,
        fardoPurchasePrice: Double,
        fardoSellingPrice: Double,
        hasCaixa: Boolean,
        caixaUnits: Int,
        caixaPurchasePrice: Double,
        caixaSellingPrice: Double
    ) -> Unit,
    onDelete: (() -> Unit)? = null
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var selectedCategory by remember { mutableStateOf(product?.category ?: BEVERAGE_CATEGORIES.first()) }
    var purchasePriceStr by remember { mutableStateOf(product?.purchasePrice?.toString() ?: "") }
    var sellingPriceStr by remember { mutableStateOf(product?.sellingPrice?.toString() ?: "") }
    var stockStr by remember { mutableStateOf(product?.stockQuantity?.toString() ?: "") }
    var barcode by remember { mutableStateOf(product?.barcode ?: "") }
    var unit by remember { mutableStateOf(product?.unit ?: "un") }

    // Fardo state
    var hasFardo by remember { mutableStateOf(product?.hasFardo ?: false) }
    var fardoUnitsStr by remember { mutableStateOf(product?.fardoUnits?.toString() ?: "12") }
    var fardoPurchasePriceStr by remember { mutableStateOf(product?.fardoPurchasePrice?.toString() ?: "") }
    var fardoSellingPriceStr by remember { mutableStateOf(product?.fardoSellingPrice?.toString() ?: "") }

    // Caixa state
    var hasCaixa by remember { mutableStateOf(product?.hasCaixa ?: false) }
    var caixaUnitsStr by remember { mutableStateOf(product?.caixaUnits?.toString() ?: "24") }
    var caixaPurchasePriceStr by remember { mutableStateOf(product?.caixaPurchasePrice?.toString() ?: "") }
    var caixaSellingPriceStr by remember { mutableStateOf(product?.caixaSellingPrice?.toString() ?: "") }

    // Manual edits tracking flags - initially set to true if product is existing and has non-zero values
    var isFardoPurchaseManuallyEdited by remember { mutableStateOf((product?.fardoPurchasePrice ?: 0.0) > 0.0) }
    var isFardoSellingManuallyEdited by remember { mutableStateOf((product?.fardoSellingPrice ?: 0.0) > 0.0) }
    var isCaixaPurchaseManuallyEdited by remember { mutableStateOf((product?.caixaPurchasePrice ?: 0.0) > 0.0) }
    var isCaixaSellingManuallyEdited by remember { mutableStateOf((product?.caixaSellingPrice ?: 0.0) > 0.0) }

    // Helper functions to auto-compute fardo and caixa prices based on unit prices
    fun updateCalculatedFardo(
        unitsStr: String = fardoUnitsStr,
        pPriceStr: String = purchasePriceStr,
        sPriceStr: String = sellingPriceStr,
        forceCalculate: Boolean = false
    ) {
        if (hasFardo || forceCalculate) {
            val fUnits = unitsStr.toIntOrNull() ?: 12
            if (!isFardoPurchaseManuallyEdited || forceCalculate) {
                val uPur = pPriceStr.toDoubleOrNull() ?: 0.0
                fardoPurchasePriceStr = if (uPur > 0.0) String.format(Locale.US, "%.2f", uPur * fUnits) else ""
            }
            if (!isFardoSellingManuallyEdited || forceCalculate) {
                val uSel = sPriceStr.toDoubleOrNull() ?: 0.0
                fardoSellingPriceStr = if (uSel > 0.0) String.format(Locale.US, "%.2f", uSel * fUnits) else ""
            }
        }
    }

    fun updateCalculatedCaixa(
        unitsStr: String = caixaUnitsStr,
        pPriceStr: String = purchasePriceStr,
        sPriceStr: String = sellingPriceStr,
        forceCalculate: Boolean = false
    ) {
        if (hasCaixa || forceCalculate) {
            val cUnits = unitsStr.toIntOrNull() ?: 24
            if (!isCaixaPurchaseManuallyEdited || forceCalculate) {
                val uPur = pPriceStr.toDoubleOrNull() ?: 0.0
                caixaPurchasePriceStr = if (uPur > 0.0) String.format(Locale.US, "%.2f", uPur * cUnits) else ""
            }
            if (!isCaixaSellingManuallyEdited || forceCalculate) {
                val uSel = sPriceStr.toDoubleOrNull() ?: 0.0
                caixaSellingPriceStr = if (uSel > 0.0) String.format(Locale.US, "%.2f", uSel * cUnits) else ""
            }
        }
    }

    var expandedDropdown by remember { mutableStateOf(false) }

    // Error messages
    var nameError by remember { mutableStateOf(false) }
    var purchaseError by remember { mutableStateOf(false) }
    var sellingError by remember { mutableStateOf(false) }
    var stockError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (product == null) "Novo Produto de Bebida" else "Editar Bebida") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = it.isBlank()
                        },
                        label = { Text("Nome da Bebida (ex: Heineken Long Neck)") },
                        modifier = Modifier.fillMaxWidth().testTag("add_product_name"),
                        isError = nameError,
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                item {
                    // Category drop down menu
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoria") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDropdown = true },
                            trailingIcon = {
                                IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            BEVERAGE_CATEGORIES.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category) },
                                    onClick = {
                                        selectedCategory = category
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = purchasePriceStr,
                            onValueChange = {
                                purchasePriceStr = it
                                purchaseError = it.toDoubleOrNull() == null
                                updateCalculatedFardo(pPriceStr = it)
                                updateCalculatedCaixa(pPriceStr = it)
                            },
                            label = { Text("Custo Unidade (R$)") },
                            isError = purchaseError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("add_product_purchase"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = sellingPriceStr,
                            onValueChange = {
                                sellingPriceStr = it
                                sellingError = it.toDoubleOrNull() == null
                                updateCalculatedFardo(sPriceStr = it)
                                updateCalculatedCaixa(sPriceStr = it)
                            },
                            label = { Text("Venda Unidade (R$)") },
                            isError = sellingError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("add_product_selling"),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = stockStr,
                            onValueChange = {
                                stockStr = it
                                stockError = it.toIntOrNull() == null
                            },
                            label = { Text("Qtd Estoque (un)") },
                            isError = stockError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f).testTag("add_product_stock"),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = unit,
                            onValueChange = { unit = it },
                            label = { Text("Unidade de medida") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = barcode,
                        onValueChange = { barcode = it },
                        label = { Text("Código de Barras / SKU (Opcional)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // --- CONFIGURAÇÃO DE FARDO ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Opção de FARDO",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Checkbox(
                                checked = hasFardo,
                                onCheckedChange = { checked ->
                                    hasFardo = checked
                                    if (checked) {
                                        updateCalculatedFardo(forceCalculate = true)
                                    }
                                }
                            )
                        }
                        
                        if (hasFardo) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = fardoUnitsStr,
                                onValueChange = {
                                    fardoUnitsStr = it
                                    updateCalculatedFardo(unitsStr = it)
                                },
                                label = { Text("Unidades por Fardo (ex: 12)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = fardoPurchasePriceStr,
                                    onValueChange = {
                                        fardoPurchasePriceStr = it
                                        isFardoPurchaseManuallyEdited = true
                                    },
                                    label = { Text("Custo Fardo (R$)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                OutlinedTextField(
                                    value = fardoSellingPriceStr,
                                    onValueChange = {
                                        fardoSellingPriceStr = it
                                        isFardoSellingManuallyEdited = true
                                    },
                                    label = { Text("Venda Fardo (R$)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }
                    }
                }

                // --- CONFIGURAÇÃO DE CAIXA ---
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Opção de CAIXA",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            Checkbox(
                                checked = hasCaixa,
                                onCheckedChange = { checked ->
                                    hasCaixa = checked
                                    if (checked) {
                                        updateCalculatedCaixa(forceCalculate = true)
                                    }
                                }
                            )
                        }
                        
                        if (hasCaixa) {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = caixaUnitsStr,
                                onValueChange = {
                                    caixaUnitsStr = it
                                    updateCalculatedCaixa(unitsStr = it)
                                },
                                label = { Text("Unidades por Caixa (ex: 24)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = caixaPurchasePriceStr,
                                    onValueChange = {
                                        caixaPurchasePriceStr = it
                                        isCaixaPurchaseManuallyEdited = true
                                    },
                                    label = { Text("Custo Caixa (R$)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                OutlinedTextField(
                                    value = caixaSellingPriceStr,
                                    onValueChange = {
                                        caixaSellingPriceStr = it
                                        isCaixaSellingManuallyEdited = true
                                    },
                                    label = { Text("Venda Caixa (R$)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pField = purchasePriceStr.toDoubleOrNull()
                    val sField = sellingPriceStr.toDoubleOrNull()
                    val qField = stockStr.toIntOrNull()

                    nameError = name.isBlank()
                    purchaseError = pField == null
                    sellingError = sField == null
                    stockError = qField == null

                    if (!nameError && !purchaseError && !sellingError && !stockError) {
                        val fUnits = fardoUnitsStr.toIntOrNull() ?: 12
                        val fPurchase = fardoPurchasePriceStr.toDoubleOrNull() ?: 0.0
                        val fSelling = fardoSellingPriceStr.toDoubleOrNull() ?: 0.0

                        val cUnits = caixaUnitsStr.toIntOrNull() ?: 24
                        val cPurchase = caixaPurchasePriceStr.toDoubleOrNull() ?: 0.0
                        val cSelling = caixaSellingPriceStr.toDoubleOrNull() ?: 0.0

                        onSave(
                            name, selectedCategory, pField!!, sField!!, qField!!, barcode, unit,
                            hasFardo, fUnits, fPurchase, fSelling,
                            hasCaixa, cUnits, cPurchase, cSelling
                        )
                    }
                },
                modifier = Modifier.testTag("btn_save_product")
            ) {
                Text("Salvar")
            }
        },
        dismissButton = {
            Row {
                if (product != null && onDelete != null) {
                    var confirmDel by remember { mutableStateOf(false) }
                    TextButton(
                        onClick = { confirmDel = true },
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Excluir")
                    }
                    if (confirmDel) {
                        AlertDialog(
                            onDismissRequest = { confirmDel = false },
                            title = { Text("Excluir produto?") },
                            text = { Text("Isso removerá permanently a bebida \"${product.name}\" do catálogo.") },
                            confirmButton = {
                                TextButton(onClick = {
                                    confirmDel = false
                                    onDelete()
                                }) {
                                    Text("Sim, excluir", color = MaterialTheme.colorScheme.error)
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { confirmDel = false }) {
                                    Text("Cancelar")
                                }
                            }
                        )
                    }
                }
                
                TextButton(onClick = onDismiss) {
                    Text("Cancelar")
                }
            }
        }
    )
}

// --- DIALOG: RECORD MANUAL / DIRECT SALE WITHOUT FORMAL STOCK ---
@Composable
fun ManualSaleDialog(
    onDismiss: () -> Unit,
    onSave: (name: String, category: String, qty: Int, purchase: Double, selling: Double, paymentMethod: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedPaymentMethod by remember { mutableStateOf("Dinheiro") }
    var selectedCategory by remember { mutableStateOf(BEVERAGE_CATEGORIES.first()) }
    var qtyStr by remember { mutableStateOf("1") }
    var purchasePriceStr by remember { mutableStateOf("") }
    var sellingPriceStr by remember { mutableStateOf("") }

    var expandedDropdown by remember { mutableStateOf(false) }

    var nameError by remember { mutableStateOf(false) }
    var qtyError by remember { mutableStateOf(false) }
    var purchaseError by remember { mutableStateOf(false) }
    var sellingError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Venda Rápida (Sem Estoque)") },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = it.isBlank()
                        },
                        label = { Text("Nome do Item Vendido") },
                        modifier = Modifier.fillMaxWidth(),
                        isError = nameError,
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                item {
                    // Category Drop down
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedTextField(
                            value = selectedCategory,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoria") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedDropdown = true },
                            trailingIcon = {
                                IconButton(onClick = { expandedDropdown = !expandedDropdown }) {
                                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                }
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                        DropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.8f)
                        ) {
                            BEVERAGE_CATEGORIES.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category) },
                                    onClick = {
                                        selectedCategory = category
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = qtyStr,
                            onValueChange = {
                                qtyStr = it
                                qtyError = it.toIntOrNull() == null
                            },
                            label = { Text("Qtd Venda") },
                            isError = qtyError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        
                        Spacer(modifier = Modifier.weight(1f)) // formatting space spacer
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = purchasePriceStr,
                            onValueChange = {
                                purchasePriceStr = it
                                purchaseError = it.toDoubleOrNull() == null
                            },
                            label = { Text("Custo p/ Un (R$)") },
                            isError = purchaseError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )

                        OutlinedTextField(
                            value = sellingPriceStr,
                            onValueChange = {
                                sellingPriceStr = it
                                sellingError = it.toDoubleOrNull() == null
                            },
                            label = { Text("Preço Venda p/ Un (R$)") },
                            isError = sellingError,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    PaymentMethodSelector(
                        selectedMethod = selectedPaymentMethod,
                        onMethodSelected = { selectedPaymentMethod = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pField = purchasePriceStr.toDoubleOrNull()
                    val sField = sellingPriceStr.toDoubleOrNull()
                    val qField = qtyStr.toIntOrNull()

                    nameError = name.isBlank()
                    purchaseError = pField == null
                    sellingError = sField == null
                    qtyError = qField == null

                    if (!nameError && !purchaseError && !sellingError && !qtyError) {
                        onSave(name, selectedCategory, qField!!, pField!!, sField!!, selectedPaymentMethod)
                    }
                }
            ) {
                Text("Registrar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
fun PaymentMethodSelector(
    selectedMethod: String,
    onMethodSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val methods = listOf(
        "Dinheiro" to Icons.Default.Payments,
        "Pix" to Icons.Default.QrCode,
        "Crédito" to Icons.Default.CreditCard,
        "Débito" to Icons.Default.CreditCard
    )

    Column(modifier = modifier) {
        Text(
            text = "Forma de Pagamento",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            methods.forEach { (name, icon) ->
                val isSelected = selectedMethod == name
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                        .clickable { onMethodSelected(name) }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = name,
                            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp
                            ),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
