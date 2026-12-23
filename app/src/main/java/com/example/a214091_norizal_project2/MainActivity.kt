package com.example.a214091_norizal_project2
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a214091_norizal_project2.ui.theme.DaunPayTheme
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val database = DaunPayDatabase.getDatabase(applicationContext)
        val repository = TransactionRepository(database.transactionDao()) // Room
        val currencyRepository = CurrencyRepository()                      // Project 2：Web API
        val fundRepository = FundRepository()                              // Project 2：Firestore
        setContent {
            DaunPayTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    DaunPayApp(
                        repository = repository,
                        currencyRepository = currencyRepository,
                        fundRepository = fundRepository,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
// ===== 整个主页面 =====
@Composable
fun DaunPayHome(
    balance: Double,
    onTopUpClick: () -> Unit,
    onQuickTopUp: (Double) -> Unit,
    onHistoryClick: () -> Unit,
    onScanClick: () -> Unit = {},   // Project 2：扫码付款
    onGlobalClick: () -> Unit = {}, // Project 2：汇率
    onFundClick: () -> Unit = {},   // Project 2：社区基金
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        HeaderSection(
            balance = balance,
            onTopUpClick = onTopUpClick,
            onHistoryClick = onHistoryClick
        )
        TopUpCard(onTopUp = onQuickTopUp)
        QuickActions(onScanClick = onScanClick, onGlobalClick = onGlobalClick, onFundClick = onFundClick)
        SmallCards()
        Banner(onFundClick = onFundClick)
        RecommendedServices()
        MyServices(onGlobalClick = onGlobalClick, onFundClick = onFundClick)
    }
}
// ===== ① 顶部区 =====
@Composable
fun HeaderSection(
    balance: Double,
    onTopUpClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "DaunPay",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Search services",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        Row(
            modifier = Modifier.padding(top = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Hi, A214091", color = MaterialTheme.colorScheme.onPrimary, fontSize = 14.sp)
                Text(text = "Total Balance", color = MaterialTheme.colorScheme.onPrimary, fontSize = 14.sp)
                Text(
                    text = "RM %.2f".format(balance),
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Top Up >",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .clickable { onTopUpClick() }
                        .border(1.dp, MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
                Text(
                    text = "Transactions >",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { onHistoryClick() }
                        .border(1.dp, MaterialTheme.colorScheme.onPrimary, RoundedCornerShape(50))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
// ===== Lab 2：充值卡片 =====
@Composable
fun TopUpCard(onTopUp: (Double) -> Unit) {
    var amountInput by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Quick Top Up",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount (RM)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val amount = amountInput.toDoubleOrNull()
                        if (amount != null && amount > 0) {
                            onTopUp(amount)
                            message = "Top up RM %.2f successful!".format(amount)
                            amountInput = ""
                        } else {
                            message = "Please enter a valid amount"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text("Top Up")
                }
            }
            if (message.isNotEmpty()) {
                Text(
                    message,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}
@Composable
fun ServiceItem(
    icon: Int,
    label: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null // Project 2：有传 onClick 的图标才可以点
) {
    Column(
        modifier = modifier.then(
            if (onClick != null) Modifier.clickable { onClick() } else Modifier
        ),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = label,
                colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
@Composable
fun QuickActions(
    onScanClick: () -> Unit,
    onGlobalClick: () -> Unit,
    onFundClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.padding(vertical = 16.dp)) {
            // Project 2：前三个换成新功能，最常用的放最上面
            ServiceItem(R.drawable.ic_scan, "Scan & Pay", Modifier.weight(1f), onClick = onScanClick)
            ServiceItem(R.drawable.ic_global, "Global", Modifier.weight(1f), onClick = onGlobalClick)
            ServiceItem(R.drawable.ic_donate, "Fund", Modifier.weight(1f), onClick = onFundClick)
            ServiceItem(R.drawable.ic_bill, "Bills", Modifier.weight(1f))
        }
    }
}
@Composable
fun SmallCards() {
    Row(modifier = Modifier.padding(horizontal = 16.dp)) {
        SmallCard(
            R.drawable.ic_eco, "Grow Wealth", "From RM10",
            Modifier
                .weight(1f)
                .padding(end = 6.dp)
        )
        SmallCard(
            R.drawable.ic_gift, "DaunPoints", "2,300 pts",
            Modifier
                .weight(1f)
                .padding(start = 6.dp)
        )
    }
}
@Composable
fun SmallCard(icon: Int, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = null,
            colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.primary),
            modifier = Modifier.size(32.dp)
        )
        Column(modifier = Modifier.padding(start = 10.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, fontSize = 12.sp, color = Color.Gray)
        }
    }
}
@Composable
fun Banner(onFundClick: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .animateContentSize(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Grow your savings,", color = MaterialTheme.colorScheme.onPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("one leaf at a time", color = MaterialTheme.colorScheme.onPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (expanded) "Show less ^" else "Start now >",
                        color = MaterialTheme.colorScheme.inversePrimary,
                        fontSize = 14.sp,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
                Image(
                    painter = painterResource(R.drawable.ic_eco),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.inversePrimary),
                    modifier = Modifier.size(90.dp)
                )
            }
            if (expanded) {
                Text(
                    text = "Start saving from RM10 a month. Earn up to 3.5% p.a. and withdraw anytime. Small savings today build a secure future (SDG 8).",
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 12.dp)
                )
                // Project 2：Banner 展开后可以直接去社区基金
                Text(
                    text = "Support local micro-businesses: Community Fund >",
                    color = MaterialTheme.colorScheme.inversePrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clickable { onFundClick() }
                )
            }
        }
    }
}
@Composable
fun RecommendedServices() {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            "Recommended",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row {
            ServiceItem(R.drawable.ic_send, "Transfer", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_card, "Debit Card", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_phone, "Reload", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_car, "Insurance", Modifier.weight(1f))
        }
    }
}
@Composable
fun MyServices(onGlobalClick: () -> Unit, onFundClick: () -> Unit) {
    Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 20.dp)) {
        Text(
            "My Services",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row {
            ServiceItem(R.drawable.ic_refer, "Refer", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_gold, "e-Gold", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_movie, "Movies", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_global, "Global", Modifier.weight(1f), onClick = onGlobalClick)
        }
        Row(modifier = Modifier.padding(top = 12.dp)) {
            ServiceItem(R.drawable.ic_deals, "Deals", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_shop, "Shopping", Modifier.weight(1f))
            ServiceItem(R.drawable.ic_donate, "Donate", Modifier.weight(1f), onClick = onFundClick)
            ServiceItem(R.drawable.ic_more, "More", Modifier.weight(1f))
        }
    }
}
@Preview(showBackground = true)
@Composable
fun DaunPayPreview() {
    DaunPayTheme {
        DaunPayHome(balance = 143.26, onTopUpClick = {}, onQuickTopUp = {}, onHistoryClick = {})
    }
}

