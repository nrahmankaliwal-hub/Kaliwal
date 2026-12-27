package com.kaliwal.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KaliwalApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KaliwalApp() {
    val dark = isSystemInDarkTheme()

    MaterialTheme(
        colorScheme = if (dark) darkColorScheme() else lightColorScheme()
    ) {
        var selected by remember { mutableStateOf("کورپاڼه") }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("کلیوال") }
                )
            },
            bottomBar = {
                NavigationBar {
                    val pages = listOf(
                        "کورپاڼه",
                        "پېرودونکي",
                        "توکي",
                        "لټون",
                        "راپورونه"
                    )

                    pages.forEach { page ->
                        NavigationBarItem(
                            selected = selected == page,
                            onClick = { selected = page },
                            icon = {
                                Icon(
                                    imageVector = when (page) {
                                        "کورپاڼه" -> Icons.Default.Home
                                        "پېرودونکي" -> Icons.Default.People
                                        "توکي" -> Icons.Default.Inventory
                                        "لټون" -> Icons.Default.Search
                                        else -> Icons.Default.Assessment
                                    },
                                    contentDescription = page
                                )
                            },
                            label = { Text(page) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selected) {
                    "کورپاڼه" -> {
                        Text(
                            "ښه راغلاست",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text("ستاسو د کاروبار مدیریت")

                        listOf(
                            "پېرودونکي",
                            "توکي",
                            "پلور",
                            "راپورونه"
                        ).forEach { title ->
                            ElevatedCard(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    title,
                                    modifier = Modifier.padding(20.dp),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }

                    "پېرودونکي" -> PlaceholderPage(
                        "د پېرودونکو برخه",
                        "دلته به د پېرودونکو ثبت او معلومات وي."
                    )

                    "توکي" -> PlaceholderPage(
                        "د توکو برخه",
                        "دلته به د محصولاتو نومونه، نرخونه او موجودي وي."
                    )

                    "لټون" -> PlaceholderPage(
                        "د محصول پلور لټون",
                        "د محصول نوم ولیکئ، څو د پلور تاریخچه ښکاره شي."
                    )

                    "راپورونه" -> PlaceholderPage(
                        "راپورونه",
                        "د پلور، پورونو او پیسو راپورونه."
                    )
                }
            }
        }
    }
}

@Composable
fun PlaceholderPage(title: String, description: String) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall)
        Text(description, style = MaterialTheme.typography.bodyLarge)
        Text("دا لومړنۍ نمونه ده؛ اصلي ځانګړتیاوې لا نه دي بشپړې شوې.")
    }
}
