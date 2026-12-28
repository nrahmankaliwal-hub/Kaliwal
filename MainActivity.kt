package com.kaliwal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF17212B)
private val Muted = Color(0xFF687787)
private val White = Color(0xFFFFFFFF)

private enum class Page(
    val title: String,
    val subtitle: String,
    val accent: Color,
    val soft: Color
) {
    HOME("Dashboard", "Your business at a glance", Color(0xFF00A85A), Color(0xFFE2F5ED)),
    REPORTS("Reports", "Track business performance", Color(0xFF1677F2), Color(0xFFE8EEFF)),
    PRODUCTS("Products", "Manage your inventory", Color(0xFF8739D6), Color(0xFFF1EAFE)),
    SALES("Sales", "Record and review sales", Color(0xFFFF6B00), Color(0xFFFFEFE1)),
    CUSTOMERS("Customers", "Manage customer details", Color(0xFF00A9B7), Color(0xFFE1F6F7))
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { KaliwalTheme { KaliwalApp() } }
    }
}

@Composable
private fun KaliwalTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF087F5B),
            onPrimary = White,
            background = Color(0xFFF5F7FA),
            surface = White,
            onSurface = Ink,
            surfaceVariant = Color(0xFFF0F3F6)
        ),
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KaliwalApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    var search by remember { mutableStateOf("") }
    val accent = page.accent

    Scaffold(
        containerColor = Color(0xFFF5F7FA),
        topBar = {
            Surface(color = White, shadowElevation = 2.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("KALIWAL", color = Color(0xFF087F5B), fontSize = 22.sp,
                            fontWeight = FontWeight.ExtraBold, letterSpacing = 1.7.sp)
                        Text("Smart Business Manager", color = Muted, fontSize = 11.sp)
                    }
                    Surface(color = page.soft, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Default.Storefront, contentDescription = "Store",
                            tint = accent, modifier = Modifier.padding(10.dp).size(25.dp))
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(containerColor = White, tonalElevation = 8.dp) {
                Page.values().forEach { item ->
                    NavigationBarItem(
                        selected = page == item,
                        onClick = { page = item; search = "" },
                        icon = { Icon(pageIcon(item), contentDescription = item.title) },
                        label = { Text(item.title, fontSize = 10.sp, maxLines = 1) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = item.accent,
                            selectedTextColor = item.accent,
                            indicatorColor = item.soft,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted
                        )
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 17.dp),
            contentPadding = PaddingValues(top = 18.dp, bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (page == Page.HOME) "Welcome back 👋" else page.title,
                            fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Ink)
                        Text(page.subtitle, color = Muted, fontSize = 13.sp)
                    }
                    Surface(color = page.soft, shape = RoundedCornerShape(13.dp)) {
                        Icon(pageIcon(page), null, tint = accent,
                            modifier = Modifier.padding(12.dp).size(23.dp))
                    }
                }
            }
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(if (page == Page.CUSTOMERS) "Search customer name..." else "Search products or records...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = accent) },
                    trailingIcon = {
                        if (search.isNotEmpty()) IconButton(onClick = { search = "" }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = White,
                        focusedContainerColor = White,
                        unfocusedBorderColor = Color(0xFFE1E7ED),
                        focusedBorderColor = accent
                    )
                )
            }
            if (page == Page.HOME) {
                item {
                    Surface(color = Page.HOME.accent, shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.fillMaxWidth()
                                .background(Brush.linearGradient(listOf(Color(0xFF00B85C), Color(0xFF006B3C))))
                                .padding(21.dp),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Today's sales overview", color = White.copy(alpha = .88f),
                                    modifier = Modifier.weight(1f), fontSize = 13.sp)
                                Icon(Icons.Default.TrendingUp, null, tint = White)
                            }
                            Text("؋ 0", color = White, fontSize = 35.sp, fontWeight = FontWeight.ExtraBold)
                            Text("AFN · Afghan Afghani", color = White.copy(alpha = .85f), fontSize = 12.sp)
                            HorizontalDivider(color = White.copy(alpha = .22f))
                            Text("No transactions recorded yet", color = White, fontSize = 12.sp)
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        StatTile("Total Sales", "؋ 0", Icons.Default.Payments, Page.SALES, Modifier.weight(1f))
                        StatTile("Outstanding", "؋ 0", Icons.Default.AccountBalanceWallet, Page.CUSTOMERS, Modifier.weight(1f))
                    }
                }
                item { Text("Quick access", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink) }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        MenuTile("Reports", "View business results", Icons.Default.Assessment, Page.REPORTS, Modifier.weight(1f)) { page = Page.REPORTS }
                        MenuTile("Products", "Manage inventory", Icons.Default.Inventory2, Page.PRODUCTS, Modifier.weight(1f)) { page = Page.PRODUCTS }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(11.dp)) {
                        MenuTile("Sales", "Add a new sale", Icons.Default.PointOfSale, Page.SALES, Modifier.weight(1f)) { page = Page.SALES }
                        MenuTile("Customers", "View customer list", Icons.Default.People, Page.CUSTOMERS, Modifier.weight(1f)) { page = Page.CUSTOMERS }
                    }
                }
                item {
                    Surface(color = White, shape = RoundedCornerShape(17.dp)) {
                        Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Lightbulb, null, tint = Page.HOME.accent)
                            Spacer(Modifier.width(10.dp))
                            Text("Keep your shop records organised with Kaliwal.", color = Muted, fontSize = 12.sp)
                        }
                    }
                }
            } else {
                item {
                    Surface(
                        color = page.accent,
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            Modifier.fillMaxWidth()
                                .background(Brush.linearGradient(listOf(page.accent, page.accent.copy(alpha = .72f))))
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(color = White.copy(alpha = .20f), shape = RoundedCornerShape(15.dp)) {
                                Icon(pageIcon(page), null, tint = White, modifier = Modifier.padding(14.dp).size(30.dp))
                            }
                            Text(page.title, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = White)
                            Text(pageDescription(page), color = White.copy(alpha = .92f), fontSize = 13.sp)
                        }
                    }
                }
                item {
                    Surface(color = White, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("Getting started", fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                            Text("This page is ready for its business tools and records.", color = Muted, fontSize = 12.sp)
                            Text("All amounts are displayed in AFN (؋).", color = accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
                     page: Page, modifier: Modifier = Modifier) {
    Surface(modifier, color = White, shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Surface(color = page.soft, shape = RoundedCornerShape(10.dp)) {
                Icon(icon, null, tint = page.accent, modifier = Modifier.padding(8.dp).size(20.dp))
            }
            Text(title, color = Muted, fontSize = 12.sp)
            Text(value, fontSize = 21.sp, fontWeight = FontWeight.Bold, color = Ink)
        }
    }
}

@Composable
private fun MenuTile(title: String, subtitle: String,
                     icon: androidx.compose.ui.graphics.vector.ImageVector,
                     page: Page, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(color = page.soft, shape = RoundedCornerShape(13.dp)) {
                Icon(icon, null, tint = page.accent, modifier = Modifier.padding(11.dp).size(24.dp))
            }
            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Ink)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}

private fun pageDescription(page: Page): String = when (page) {
    Page.REPORTS -> "Review sales, purchases, expenses and business performance reports."
    Page.PRODUCTS -> "Add products, update prices and keep track of available stock."
    Page.SALES -> "Record new sales and review your previous transactions."
    Page.CUSTOMERS -> "Find customers by name and manage their contact and account details."
    Page.HOME -> "Your business at a glance."
}

private fun pageIcon(page: Page) = when (page) {
    Page.HOME -> Icons.Default.Home
    Page.REPORTS -> Icons.Default.Assessment
    Page.PRODUCTS -> Icons.Default.Inventory2
    Page.SALES -> Icons.Default.PointOfSale
    Page.CUSTOMERS -> Icons.Default.People
}
