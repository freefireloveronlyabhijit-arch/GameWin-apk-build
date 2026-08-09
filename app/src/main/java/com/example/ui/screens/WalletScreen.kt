package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.EsportsViewModel
import com.example.ui.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletScreen(
    viewModel: EsportsViewModel,
    onNavigateBack: () -> Unit
) {
    val userState by viewModel.user.collectAsState()
    val user = (userState as? UiState.Success)?.data
    
    var selectedTab by remember { mutableStateOf(0) } // 0 = Add, 1 = Withdraw
    
    // Add State
    var addAmount by remember { mutableStateOf("") }
    val context = LocalContext.current
    
    // Withdraw State
    var withdrawAmount by remember { mutableStateOf("") }
    var withdrawUpiId by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Wallet", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Balance Cards
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                BalanceCard("Total Balance", "🪙 ${user?.wallet_coins ?: "0.00"}", modifier = Modifier.weight(1f))
                BalanceCard("Win Coins", "🪙 ${user?.win_coins ?: "0.00"}", modifier = Modifier.weight(1f))
            }
            
            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("ADD COINS") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("WITHDRAW") }
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            if (selectedTab == 0) {
                // ADD COINS UI
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Enter Amount to Add:", color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = addAmount,
                        onValueChange = { addAmount = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        prefix = { Text("🪙 ") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            val amount = addAmount.toDoubleOrNull()
                            if (amount != null && amount > 0) {
                                // Simulate UPI Deep-Link
                                val upiUrl = "upi://pay?pa=YOUR_UPI_ID&pn=GameWin&am=$amount&cu=INR"
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    data = Uri.parse(upiUrl)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    Toast.makeText(context, "No UPI App found", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("PAY NOW", fontWeight = FontWeight.Bold)
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Text("Transaction Rules:", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                    Text("1. Minimum add amount is 🪙 10.\n2. Coins will be credited within 5 minutes.\n3. Keep screenshot of payment for support.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                // WITHDRAW UI
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Withdraw Amount:", color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = withdrawAmount,
                        onValueChange = { withdrawAmount = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        prefix = { Text("🪙 ") },
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("UPI ID:", color = MaterialTheme.colorScheme.onBackground)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = withdrawUpiId,
                        onValueChange = { withdrawUpiId = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Note: You can only withdraw win money.",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            val amount = withdrawAmount.toDoubleOrNull()
                            if (amount != null && amount > 0 && withdrawUpiId.isNotBlank()) {
                                viewModel.requestWithdrawal(withdrawUpiId, amount) { success, message ->
                                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                                    if (success) {
                                        withdrawAmount = ""
                                        withdrawUpiId = ""
                                    }
                                }
                            } else {
                                Toast.makeText(context, "Invalid input", Toast.LENGTH_SHORT).show()
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("WITHDRAW NOW", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun BalanceCard(title: String, amount: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(100.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(amount, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
    }
}
