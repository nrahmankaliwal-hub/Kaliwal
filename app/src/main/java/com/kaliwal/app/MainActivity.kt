
package com.kaliwal.app

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

data class Product(
    val id: Long,
    val name: String,
    val buy: Double,
    val sell: Double,
    val qty: Int
)

data class Customer(
    val id: Long,
    val name: String,
    val phone: String
)

data class Sale(
    val id: Long,
    val product: String,
    val customer: String,
    val qty: Int,
    val total: Double,
    val paid: Double
) {
    val due: Double get() = total - paid
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KaliwalApp() }
    }
}

fun prefs(context: Context) =
    context.getSharedPreferences("kaliwal_data", Context.MODE_PRIVATE)

fun loadProducts(context: Context): List<Product> {
    val array = JSONArray(prefs(context).getString("products", "[]"))
    return (0 until array.length()).map {
        val o = array.getJSONObject(it)
        Product(
            o.getLong("id"), o.getString("name"),
            o.getDouble("buy"), o.getDouble("sell"),
            o.getInt("qty")
        )
    }
}

fun loadCustomers(context: Context): List<Customer> {
    val array = JSONArray(prefs(context).getString("customers", "[]"))
    return (0 until array.length()).map {
        val o = array.getJSONObject(it)
        Customer(
            o.getLong("id"), o.getString("name"),
            o.getString("phone")
        )
    }
}

fun loadSales(context: Context): List<Sale> {
    val array = JSONArray(prefs(context).getString("sales", "[]"))
    return (0 until array.length()).map {
        val o = array.getJSONObject(it)
        Sale(
            o.getLong("id"), o.getString("product"),
            o.getString("customer"), o.getInt("qty"),
            o.getDouble("total"), o.getDouble("paid")
        )
    }
}

fun saveProducts(context: Context, list: List<Product>) {
    val array = JSONArray()
    list.forEach {
        array.put(JSONObject().apply {
            put("id", it.id)
            put("name", it.name)
            put("buy", it.buy)
            put("sell", it.sell)
            put("qty", it.qty)
        })
    }
    prefs(context).edit().putString("products", array.toString()).apply()
}

fun saveCustomers(context: Context, list: List<Customer>) {
    val array = JSONArray()
    list.forEach {
        array.put(JSONObject().apply {
            put("id", it.id)
            put("name", it.name)
            put("phone", it.phone)
        })
    }
    prefs(context).edit().putString("customers", array.toString()).apply()
}

fun saveSales(context: Context, list: List<Sale>) {
    val array = JSONArray()
    list.forEach {
        array.put(JSONObject().apply {
            put("id", it.id)
            put("product", it.product)
            put("customer", it.customer)
            put("qty", it.qty)
            put("total", it.total)
            put("paid", it.paid)
        })
    }
    prefs(context).edit().putString("sales", array.toString()).apply()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaliwalApp() {
    val context = LocalContext.current

    val products = remember {
        mutableStateListOf<Product>().apply {
            addAll(loadProducts(context))
        }
    }

    val customers = remember {
        mutableStateListOf<Customer>().apply {
            addAll(loadCustomers(context))
        }
    }

    val sales = remember {
        mutableStateListOf<Sale>().apply {
            addAll(loadSales(context))
        }
    }

    var page by remember { mutableStateOf("کورپاڼه") }
    var addProduct by remember { mutableStateOf(false) }
    var addCustomer by remember { mutableStateOf(false) }
    var addSale by remember { mutableStateOf(false) }

    val totalSales = sales.sumOf { it.total }
    val totalPaid = sales.sumOf { it.paid }
    val totalDue = sales.sumOf { it.due }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = androidx.compose.ui.graphics.Color(0xFF176B45)
        )
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("کلیوال | د کاروبار مدیریت") }
                )
            },
            bottomBar = {
                NavigationBar {
                    val pages = listOf(
                        "کورپاڼه", "پېرودونکي",
                        "توکي", "پلور", "راپورونه"
                    )

                    pages.forEach { p ->
                        NavigationBarItem(
                            selected = page == p,
                            onClick = { page = p },
                            icon = {
                                Icon(
                                    when (p) {
                                        "کورپاڼه" -> Icons.Default.Home
                                        "پېرودونکي" -> Icons.Default.People
                                        "توکي" -> Icons.Default.Inventory
                                        "پلور" -> Icons.Default.ShoppingCart
                                        else -> Icons.Default.Assessment
                                    },
                                    contentDescription = p
                                )
                            },
                            label = { Text(p) }
                        )
                    }
                }
            }
        ) { padding ->

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (page) {

                    "کورپاڼه" -> {
                        item {
                            Text(
                                "ښه راغلاست کلیوال ته!",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }

                        item {
                            SummaryCard("ټول پلور", totalSales)
                        }
                        item {
                            SummaryCard("ترلاسه شوې پیسې", totalPaid)
                        }
                        item {
                            SummaryCard("پاتې پور", totalDue)
                        }
                        item {
                            Text("د دوکان لنډ معلومات")
                        }
                        item {
                            Text("د توکو شمېر: ${products.size}")
                            Text("د پېرودونکو شمېر: ${customers.size}")
                            Text("د پلور معاملې: ${sales.size}")
                        }
                    }

                    "توکي" -> {
                        item {
                            Button(
                                onClick = { addProduct = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("+ نوی توکی ثبت کړه")
                            }
                        }

                        items(products, key = { it.id }) { product ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        product.name,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text("د پېرود نرخ: ${product.buy}")
                                    Text("د پلور نرخ: ${product.sell}")
                                    Text("موجودي: ${product.qty}")
                                }
                            }
                        }
                    }

                    "پېرودونکي" -> {
                        item {
                            Button(
                                onClick = { addCustomer = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("+ نوی پېرودونکی")
                            }
                        }

                        items(customers, key = { it.id }) { customer ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        customer.name,
                                        style = MaterialTheme.typography.titleLarge
                                    )
                                    Text("شمېره: ${customer.phone}")
                                }
                            }
                        }
                    }

                    "پلور" -> {
                        item {
                            Button(
                                onClick = { addSale = true },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = products.any { it.qty > 0 }
                            ) {
                                Text("+ نوی پلور ثبت کړه")
                            }
                        }

                        items(sales.reversed(), key = { it.id }) { sale ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Text(
                                        sale.product,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text("پېرودونکی: ${sale.customer}")
                                    Text("مقدار: ${sale.qty}")
                                    Text("ټول قیمت: ${sale.total}")
                                    Text("ورکړل شوې: ${sale.paid}")
                                    Text("پاتې پور: ${sale.due}")
                                }
                            }
                        }
                    }

                    "راپورونه" -> {
                        item {
                            Text(
                                "د کاروبار راپور",
                                style = MaterialTheme.typography.headlineSmall
                            )
                        }
                        item { SummaryCard("ټول پلور", totalSales) }
                        item { SummaryCard("ټولې ترلاسه شوې پیسې", totalPaid) }
                        item { SummaryCard("ټول پاتې پور", totalDue) }
                        item {
                            Text("د پلور ټولې معاملې: ${sales.size}")
                        }
                    }
                }
            }
        }

        if (addProduct) {
            ProductDialog(
                onDismiss = { addProduct = false },
                onSave = { name, buy, sell, qty ->
                    if (name.isNotBlank() && buy >= 0 &&
                        sell >= 0 && qty >= 0
                    ) {
                        products.add(
                            Product(
                                System.currentTimeMillis(),
                                name, buy, sell, qty
                            )
                        )
                        saveProducts(context, products)
                        addProduct = false
                    }
                }
            )
        }

        if (addCustomer) {
            CustomerDialog(
                onDismiss = { addCustomer = false },
                onSave = { name, phone ->
                    if (name.isNotBlank()) {
                        customers.add(
                            Customer(
                                System.currentTimeMillis(),
                                name, phone
                            )
                        )
                        saveCustomers(context, customers)
                        addCustomer = false
                    }
                }
            )
        }

        if (addSale) {
            SaleDialog(
                products = products.toList(),
                customers = customers.toList(),
                onDismiss = { addSale = false },
                onSave = { productId, customer, qty, paid ->
                    val index = products.indexOfFirst {
                        it.id == productId
                    }

                    if (index >= 0 && qty > 0 &&
                        qty <= products[index].qty &&
                        paid >= 0
                    ) {
                        val product = products[index]
                        val total = product.sell * qty

                        if (paid <= total) {
                            products[index] = product.copy(
                                qty = product.qty - qty
                            )

                            sales.add(
                                Sale(
                                    System.currentTimeMillis(),
                                    product.name,
                                    customer,
                                    qty, total, paid
                                )
                            )

                            saveProducts(context, products)
                            saveSales(context, sales)
                            addSale = false
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun SummaryCard(title: String, amount: Double) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp)) {
            Text(title)
            Text(
                "%.2f AFN".format(amount),
                style = MaterialTheme.typography.headlineSmall
            )
        }
    }
}

@Composable
fun ProductDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, Double, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var buy by remember { mutableStateOf("") }
    var sell by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نوی توکی") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("د توکي نوم") })
                OutlinedTextField(buy, { buy = it }, label = { Text("د پېرود نرخ") })
                OutlinedTextField(sell, { sell = it }, label = { Text("د پلور نرخ") })
                OutlinedTextField(qty, { qty = it }, label = { Text("موجودي") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    name,
                    buy.toDoubleOrNull() ?: -1.0,
                    sell.toDoubleOrNull() ?: -1.0,
                    qty.toIntOrNull() ?: -1
                )
            }) { Text("ثبت کړه") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغوه") }
        }
    )
}

@Composable
fun CustomerDialog(
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نوی پېرودونکی") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("نوم") })
                OutlinedTextField(phone, { phone = it }, label = { Text("د موبایل شمېره") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, phone) }) {
                Text("ثبت کړه")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغوه") }
        }
    )
}

@Composable
fun SaleDialog(
    products: List<Product>,
    customers: List<Customer>,
    onDismiss: () -> Unit,
    onSave: (Long, String, Int, Double) -> Unit
) {
    var selectedId by remember {
        mutableLongStateOf(products.firstOrNull()?.id ?: -1L)
    }
    var customer by remember { mutableStateOf("عمومي پېرودونکی") }
    var qty by remember { mutableStateOf("1") }
    var paid by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var customerExpanded by remember { mutableStateOf(false) }

    val selectedProduct = products.find { it.id == selectedId }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("نوی پلور") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedProduct?.name ?: "توکی وټاکئ")
                    }
                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        products.filter { it.qty > 0 }.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name + " (${it.qty})") },
                                onClick = {
                                    selectedId = it.id
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Box {
                    OutlinedButton(
                        onClick = { customerExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(customer)
                    }
                    DropdownMenu(
                        expanded = customerExpanded,
                        onDismissRequest = { customerExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("عمومي پېرودونکی") },
                            onClick = {
                                customer = "عمومي پېرودونکی"
                                customerExpanded = false
                            }
                        )
                        customers.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name) },
                                onClick = {
                                    customer = it.name
                                    customerExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    qty, { qty = it },
                    label = { Text("د توکو شمېر") }
                )
                OutlinedTextField(
                    paid, { paid = it },
                    label = { Text("ورکړل شوې پیسې") }
                )

                Text(
                    "موجودي: ${selectedProduct?.qty ?: 0}"
                )
                Text(
                    "ټول قیمت: ${
                        (selectedProduct?.sell ?: 0.0) *
                            (qty.toIntOrNull() ?: 0)
                    } AFN"
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(
                    selectedId,
                    customer,
                    qty.toIntOrNull() ?: 0,
                    paid.toDoubleOrNull() ?: 0.0
                )
            }) { Text("پلور ثبت کړه") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("لغوه") }
        }
    )
}
