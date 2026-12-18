package com.digisaiter.forexjournal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

data class Trade(val symbol: String, val side: String, val result: String, val note: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("forex_journal", MODE_PRIVATE)
        setContent {
            var language by remember { mutableStateOf(prefs.getString("language", "fa") ?: "fa") }
            var trades by remember { mutableStateOf(listOf(
                Trade("EURUSD", "BUY", "+1.8R", "Sample trade — replace with your own"),
                Trade("GBPUSD", "SELL", "-1R", "Sample trade — replace with your own")
            )) }
            var symbol by remember { mutableStateOf("") }
            var side by remember { mutableStateOf("BUY") }
            var result by remember { mutableStateOf("") }
            val fa = language == "fa"
            CompositionLocalProvider(LocalLayoutDirection provides if (fa) LayoutDirection.Rtl else LayoutDirection.Ltr) {
                MaterialTheme {
                    Scaffold { padding ->
                        LazyColumn(
                            modifier = Modifier.fillMaxSize().padding(padding).padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(if (fa) "ژورنال معاملات" else "Forex Journal", style = MaterialTheme.typography.headlineMedium)
                                    TextButton(onClick = {
                                        language = if (fa) "en" else "fa"
                                        prefs.edit().putString("language", language).apply()
                                    }) { Text(if (fa) "English" else "فارسی") }
                                }
                                Text(if (fa) "مدیریت و تحلیل معاملات MT5" else "MT5 trade management & analytics")
                            }
                            item {
                                Card(Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(16.dp)) {
                                        Text(if (fa) "وضعیت حساب" else "Account overview", style = MaterialTheme.typography.titleLarge)
                                        Text(if (fa) "هنوز معامله‌ای همگام‌سازی نشده" else "No trades synced yet")
                                        Text(if (fa) "اتصال MT5 در نسخه بعدی اضافه می‌شود." else "MT5 connection will be added in a later build.")
                                    }
                                }
                            }
                            item {
                                Text(if (fa) "ثبت دستی معامله" else "Add trade", style = MaterialTheme.typography.titleLarge)
                                OutlinedTextField(symbol, { symbol = it }, label = { Text(if (fa) "نماد (مثلاً EURUSD)" else "Symbol (e.g. EURUSD)") }, modifier = Modifier.fillMaxWidth())
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = side == "BUY", onClick = { side = "BUY" }, label = { Text(if (fa) "خرید" else "Buy") })
                                    FilterChip(selected = side == "SELL", onClick = { side = "SELL" }, label = { Text(if (fa) "فروش" else "Sell") })
                                }
                                OutlinedTextField(result, { result = it }, label = { Text(if (fa) "نتیجه (مثلاً +2R یا -1R)" else "Result (e.g. +2R or -1R)") }, modifier = Modifier.fillMaxWidth())
                                Button(onClick = {
                                    if (symbol.isNotBlank()) {
                                        trades = listOf(Trade(symbol.trim().uppercase(), side, result.ifBlank { "—" }, "")) + trades
                                        symbol = ""; result = ""
                                    }
                                }, modifier = Modifier.fillMaxWidth()) { Text(if (fa) "ذخیره معامله" else "Save trade") }
                            }
                            item { Text(if (fa) "معاملات اخیر" else "Recent trades", style = MaterialTheme.typography.titleLarge) }
                            items(trades) { trade ->
                                Card(Modifier.fillMaxWidth()) {
                                    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text(trade.symbol, style = MaterialTheme.typography.titleMedium)
                                            Text(trade.side)
                                        }
                                        Text(trade.result, style = MaterialTheme.typography.titleMedium)
                                    }
                                }
                            }
                            item {
                                Text(
                                    if (fa) "توجه: این نسخه اولیه است؛ اتصال واقعی به MT5، همگام‌سازی ویندوز/اندروید، ذخیره‌سازی کامل ژورنال و تحلیل‌ها هنوز پیاده‌سازی نشده‌اند."
                                    else "Note: This is an initial build. Live MT5 integration, Windows/Android sync, full journal persistence and analytics are not implemented yet.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
