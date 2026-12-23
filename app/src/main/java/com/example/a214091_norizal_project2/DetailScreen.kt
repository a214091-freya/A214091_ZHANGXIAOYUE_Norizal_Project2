package com.example.a214091_norizal_project2

// ===== Project1：整个文件都是 Project 1 新增的 =====
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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

// ===== Project1：页面 ⑤ 交易详情（参照 TNG 点进单笔交易后的页面）=====
// Column：标题栏 → 详情卡片 → 返回按钮
@Composable
fun DetailScreen(
    transaction: TopUpTransaction?, // 可能是 null（还没选任何一笔）
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 顶部绿色标题栏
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
                modifier = Modifier.clickable { onBack() }
            )
            Text(
                text = "Transaction Details",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 16.dp)
            )
        }

        if (transaction == null) {
            // 防呆：没有选中的交易
            Text(
                text = "No transaction selected.",
                color = Color.Gray,
                modifier = Modifier.padding(16.dp)
            )
        } else {
            // 详情卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = MaterialTheme.shapes.large,
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally // 里面的东西水平居中
                ) {
                    Text(transaction.typeLabel, fontSize = 14.sp, color = Color.Gray) // Project 2
                    Text(
                        text = (if (transaction.isIncome) "+" else "-") + "RM %.2f".format(transaction.amount),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (transaction.isIncome) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = "Successful",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                    )

                    // 每一行都用同一个模板 DetailRow：左边标签，右边内容
                    DetailRow(label = "Transaction ID", value = "#%04d".format(transaction.id)) // %04d = 补 0 到 4 位，例如 #0001
                    DetailRow(
                        label = if (transaction.isIncome) "Payment Method" else "Paid To", // Project 2
                        value = transaction.method
                    )
                    DetailRow(label = "Date & Time", value = transaction.time)
                }
            }

            // 返回按钮
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text("Back to Transactions")
            }
        }
    }
}

// ===== Project1：可重复使用的一行「标签 + 内容」=====
// Row：标签在左，内容在右
@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = label,
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.weight(1f) // 标签占满左边，内容就被推到最右边
        )
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

// ===== Project1：预览 =====
@Preview(showBackground = true)
@Composable
fun DetailScreenPreview() {
    DaunPayTheme {
        DetailScreen(
            // 【已修改】Entity 的参数顺序变成 (id, amount, method, time)，所以改用具名参数
            transaction = TopUpTransaction(
                id = 1,
                amount = 50.0,
                method = "Online Banking",
                time = "22 Nov 2026, 21:30"
            ),
            onBack = {}
        )
    }
}
