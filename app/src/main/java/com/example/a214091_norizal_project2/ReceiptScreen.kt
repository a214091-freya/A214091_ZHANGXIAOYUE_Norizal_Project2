package com.example.a214091_norizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// ===== 页面 ③：Receipt 结果页（Project 2：充值和付款共用）=====
@Composable
fun ReceiptScreen(
    transaction: TopUpTransaction?, // 从 ViewModel 拿到的最近一笔交易
    balance: Double,                // 从 ViewModel 拿到的新余额
    onDone: () -> Unit              // 点按钮时：告诉上层"回主页"
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            // Project 2：标题跟着交易类型变，例如 "Payment Successful"
            text = if (transaction != null) "${transaction.typeLabel} Successful" else "Processing...",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 32.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                if (transaction != null) {
                    ReceiptRow("Amount", "RM %.2f".format(transaction.amount))
                    ReceiptRow(
                        if (transaction.isIncome) "Method" else "Paid To", // Project 2
                        transaction.method
                    )
                    ReceiptRow("Date & Time", transaction.time)
                    ReceiptRow("New Balance", "RM %.2f".format(balance))
                } else {
                    // 数据库还在写入（通常不到 1 秒）
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
        }
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            Text("Back to Home")
        }
    }
}

// 一行：左边标题，右边数值
@Composable
fun ReceiptRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        Text(value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
    }
}
