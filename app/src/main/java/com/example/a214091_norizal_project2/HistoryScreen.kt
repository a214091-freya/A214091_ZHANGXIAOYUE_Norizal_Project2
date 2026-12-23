package com.example.a214091_norizal_project2

// ===== Project1：整个文件都是 Project 1 新增的 =====
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a214091_norizal_project2.ui.theme.DaunPayTheme

// ===== Project1：页面 ④ 交易记录（参照 TNG 的 Transactions 页）=====
// Column：上面绿色标题栏，下面交易列表
@Composable
fun HistoryScreen(
    transactions: List<TopUpTransaction>, // 从 ViewModel 传进来的列表
    onItemClick: (TopUpTransaction) -> Unit, // 点了某一笔：把那一笔交上去
    onBack: () -> Unit, // 按返回
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 顶部绿色标题栏：Row 让「< Back」和标题左右并排
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "< Back",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onBack() } // 点击返回
            )
            Text(
                text = "Transactions",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        // 还没有交易：显示提示文字；有交易：显示列表
        if (transactions.isEmpty()) {
            Text(
                text = "No transactions yet. Try a top up!",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            // LazyColumn：会滚动的列表，只画屏幕上看得到的那几项（比 Column 省资源）
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp) // 每项之间隔 12dp
            ) {
                // items：列表里有几笔，就画几张卡片
                items(transactions) { transaction ->
                    TransactionItem(
                        transaction = transaction,
                        onClick = { onItemClick(transaction) }
                    )
                }
            }
        }
    }
}

// ===== Project1：单笔交易卡片 =====
// Row：左边 Column（方式 + 时间），右边金额
@Composable
fun TransactionItem(transaction: TopUpTransaction, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, // 整张卡片可以点
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) { // 占满左边剩下的宽度
                Text(
                    text = "${transaction.typeLabel} - ${transaction.method}", // Project 2：按类型显示
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = transaction.time,
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
            // Project 2：进账显示绿色 +，支出显示红色 -
            Text(
                text = (if (transaction.isIncome) "+" else "-") + "RM %.2f".format(transaction.amount),
                color = if (transaction.isIncome) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.error,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        }
    }
}

// ===== Project1：预览（只给 Android Studio 预览窗格用）=====
@Preview(showBackground = true)
@Composable
fun HistoryScreenPreview() {
    DaunPayTheme {
        HistoryScreen(
            // 【已修改】Entity 的参数顺序变成 (id, amount, method, time)，所以改用具名参数
            transactions = listOf(
                TopUpTransaction(id = 3, amount = 12.50, method = "Kedai Ali", time = "13 Dec 2026, 18:40", type = TxType.PAYMENT),
                TopUpTransaction(id = 2, amount = 50.0, method = "Online Banking", time = "22 Nov 2026, 21:30"),
                TopUpTransaction(id = 1, amount = 10.0, method = "Quick Top Up", time = "22 Nov 2026, 21:10")
            ),
            onItemClick = {},
            onBack = {}
        )
    }
}
