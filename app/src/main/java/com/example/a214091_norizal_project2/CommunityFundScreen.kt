package com.example.a214091_norizal_project2

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a214091_norizal_project2.ui.theme.DaunPayTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FUND_GOAL = 1000.0 // 社区基金目标：RM 1,000

// ===== Project 2：页面 ⑧ Community Fund（Firebase Firestore）=====
// 大家的捐款都存在云端，任何手机打开都能看到同一份实时列表（SDG 8：支持本地小商家）
@Composable
fun CommunityFundScreen(
    donations: List<Donation>,       // 来自 Firestore（实时）
    balance: Double,                 // 来自 Room
    isDonating: Boolean,
    donationMessage: String?,
    fundError: String?,
    onDonate: (Double, String, String) -> Unit, // 金额、名字、留言
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var amountInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("A214091") }
    var messageInput by remember { mutableStateOf("") }
    var inputError by remember { mutableStateOf("") }

    val totalRaised = donations.sumOf { it.amount }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        GreenTopBar(title = "Community Fund", onBack = onBack)

        // LazyColumn：上面是总额和表单，下面是会滚动的捐款列表
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ① 总额卡片
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Micro-Business Recovery Fund",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            "Helping local hawkers and small shops grow (SDG 8)",
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 13.sp
                        )
                        Text(
                            "RM %.2f".format(totalRaised),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                        Text(
                            "raised of RM %.0f · %d donations".format(FUND_GOAL, donations.size),
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontSize = 13.sp
                        )
                        LinearProgressIndicator(
                            progress = { (totalRaised / FUND_GOAL).toFloat().coerceIn(0f, 1f) },
                            color = MaterialTheme.colorScheme.inversePrimary,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        )
                    }
                }
            }

            // ② 捐款表单
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Make a Donation",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Your balance: RM %.2f".format(balance),
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = amountInput,
                            onValueChange = { amountInput = it; inputError = "" },
                            label = { Text("Amount (RM)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Display name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        OutlinedTextField(
                            value = messageInput,
                            onValueChange = { messageInput = it },
                            label = { Text("Message (optional)") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp)
                        )
                        Button(
                            onClick = {
                                val amount = amountInput.toDoubleOrNull()
                                if (amount == null || amount <= 0) {
                                    inputError = "Please enter a valid amount"
                                } else {
                                    onDonate(amount, nameInput.trim(), messageInput.trim())
                                    amountInput = ""
                                    messageInput = ""
                                }
                            },
                            enabled = !isDonating, // 上传中不能再按
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Text(if (isDonating) "Sending..." else "Donate")
                        }
                        // 提示文字：输入错误 / 捐款结果
                        val status = inputError.ifEmpty { donationMessage ?: "" }
                        if (status.isNotEmpty()) {
                            Text(
                                status,
                                fontSize = 13.sp,
                                color = if (status.startsWith("Thank")) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }
                    }
                }
            }

            // ③ 列表标题
            item {
                Column {
                    Text(
                        "Recent Donations (live)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (fundError != null) {
                        Text(fundError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    } else if (donations.isEmpty()) {
                        Text("No donations yet. Be the first!", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            }

            // ④ 每一笔捐款
            items(donations) { donation ->
                DonationItem(donation)
            }
        }
    }
}

// 单笔捐款卡片
@Composable
fun DonationItem(donation: Donation) {
    val time = SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(Date(donation.timestamp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    donation.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (donation.message.isNotBlank()) {
                    Text("\"${donation.message}\"", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                Text(time, fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                "RM %.2f".format(donation.amount),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CommunityFundScreenPreview() {
    DaunPayTheme {
        CommunityFundScreen(
            donations = listOf(
                Donation("A214091", 20.0, "Support local!", 1765620000000),
                Donation("Aisyah", 10.0, "", 1765610000000)
            ),
            balance = 143.26,
            isDonating = false,
            donationMessage = null,
            fundError = null,
            onDonate = { _, _, _ -> },
            onBack = {}
        )
    }
}
