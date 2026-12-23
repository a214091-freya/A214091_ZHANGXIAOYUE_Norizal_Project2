package com.example.a214091_norizal_project2
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
// ===== 页面 ②：Top Up 充值页 =====
@Composable
fun TopUpScreen(
    balance: Double, // 从 ViewModel 传进来的余额
    onConfirm: (Double, String) -> Unit, // 点确认时：告诉上层"充多少、用什么方式"
    onBack: () -> Unit // 点返回时：告诉上层"回主页"
) {
    var amountInput by remember { mutableStateOf("") } // 输入框文字（只有这页用）
    var errorMessage by remember { mutableStateOf("") } // 错误提示
    val methods = listOf("Online Banking", "Debit Card", "Credit Card")
    var selectedMethod by remember { mutableStateOf(methods[0]) } // 选中的付款方式
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        Text("Top Up", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(
            "Current balance: RM %.2f".format(balance),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 4.dp)
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            shape = MaterialTheme.shapes.large,
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount (RM)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Payment method",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
                // 每种付款方式一行：圆点 + 文字
                methods.forEach { method ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedMethod = method },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedMethod == method,
                            onClick = { selectedMethod = method }
                        )
                        Text(method, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                if (errorMessage.isNotEmpty()) {
                    Text(errorMessage, color = MaterialTheme.colorScheme.error)
                }
            }
        }
        Button(
            onClick = {
                val amount = amountInput.toDoubleOrNull()
                if (amount != null && amount > 0) {
                    onConfirm(amount, selectedMethod) // 有效：交给上层处理
                } else {
                    errorMessage = "Please enter a valid amount"
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
            Text("Confirm Top Up")
        }
        OutlinedButton(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Back")
        }
    }
}

