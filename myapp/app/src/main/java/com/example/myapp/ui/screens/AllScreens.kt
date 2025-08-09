package com.example.myapp.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapp.data.AuthViewModel
import com.example.myapp.data.Transaction
import com.example.myapp.data.TransactionViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

val GreenColor = Color(0xFF4CAF50)
val RedColor = Color(0xFFF44336)
val laoLocale = Locale("lo", "LA")

// --- ໜ້າ Dashboard ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: TransactionViewModel = viewModel(), authViewModel: AuthViewModel = viewModel()) {
    val summary by viewModel.monthlySummary.collectAsState(initial = Triple(0.0, 0.0, 0.0))
    val recentTransactions by viewModel.recentTransactions.collectAsState(initial = emptyList())

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("ກະເປົາເງິນຂອງຂ້ອຍ") },
                actions = {
                    IconButton(onClick = {
                        authViewModel.logout()
                        navController.navigate("auth") { popUpTo("main") { inclusive = true } }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "ອອກຈາກລະບົບ")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                navController.currentBackStackEntry?.savedStateHandle?.set<Transaction?>("transactionToEdit", null)
                navController.navigate("add_transaction")
            }) {
                Icon(Icons.Filled.Add, contentDescription = "ເພີ່ມລາຍການ")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            SummaryCard(summary.first, summary.second, summary.third)
            Spacer(modifier = Modifier.height(24.dp))
            Text("ລາຍການຫຼ້າສຸດ", style = MaterialTheme.typography.titleLarge)
            Spacer(modifier = Modifier.height(8.dp))
            if (recentTransactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text("ຍັງບໍ່ມີລາຍການເທື່ອ. ກົດປຸ່ມ '+' ເພື່ອເລີ່ມບັນທຶກ.", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn {
                    items(recentTransactions, key = { it.id }) { transaction ->
                        TransactionItem(transaction = transaction, navController = navController)
                    }
                }
            }
        }
    }
}

// --- ໜ້າເພີ່ມ/ແກ້ໄຂລາຍການ (Add/Edit Transaction) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(navController: NavController, viewModel: TransactionViewModel = viewModel()) {
    val transactionToEdit = navController.previousBackStackEntry?.savedStateHandle?.get<Transaction>("transactionToEdit")
    val isEditMode = transactionToEdit != null

    var amount by remember { mutableStateOf(if (isEditMode) transactionToEdit?.amount?.toLong()?.toString() ?: "" else "") }
    var description by remember { mutableStateOf(if (isEditMode) transactionToEdit?.description ?: "" else "") }
    var transactionType by remember { mutableStateOf(if (isEditMode) transactionToEdit?.type else "Expense") }
    var selectedCategory by remember { mutableStateOf(if (isEditMode) transactionToEdit?.category ?: "" else "") }
    var date by remember { mutableStateOf(transactionToEdit?.date?.time ?: Calendar.getInstance().timeInMillis) }
    var isLoading by remember { mutableStateOf(false) }

    // State ສຳລັບ Dialog
    var showDialog by remember { mutableStateOf(false) }
    var dialogType by remember { mutableStateOf(DialogType.INFO) }
    var dialogMessage by remember { mutableStateOf("") }

    if (showDialog) {
        StyledInfoDialog(
            dialogType = dialogType,
            message = dialogMessage,
            onDismiss = {
                showDialog = false
                if (dialogType == DialogType.SUCCESS) {
                    navController.popBackStack()
                }
            }
        )
    }

    val incomeCategories = listOf("ເງິນເດືອນ", "ລາຍໄດ້ເສີມ", "ຂອງຂວັນ")
    val expenseCategories = listOf("ອາຫານ", "ການເດີນທາງ", "ຄ່າໃຊ້ຈ່າຍສ່ວນຕົວ", "ບັນເທີງ", "ຄ່າເຊົ່າ", "ບິນຕ່າງໆ")

    Scaffold(
        topBar = { TopAppBar(title = { Text(if (isEditMode) "ແກ້ໄຂລາຍການ" else "ເພີ່ມລາຍການໃໝ່") }) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(value = amount, onValueChange = { amount = it.filter { c -> c.isDigit() } }, label = { Text("ຈຳນວນເງິນ") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Button(onClick = { transactionType = "Income" }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (transactionType == "Income") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)) { Text("ລາຍຮັບ") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(onClick = { transactionType = "Expense" }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (transactionType == "Expense") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)) { Text("ລາຍຈ່າຍ") }
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("ລາຍລະອຽດ") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            CategorySelector(categories = if (transactionType == "Income") incomeCategories else expenseCategories, selectedCategory = selectedCategory, onCategorySelected = { selectedCategory = it })
            Spacer(modifier = Modifier.height(16.dp))
            DatePickerField(selectedDate = date, onDateSelected = { date = it })
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = {
                    val finalAmount = amount.toDoubleOrNull()
                    if (finalAmount == null || transactionType == null || description.isBlank() || selectedCategory.isBlank()) {
                        dialogType = DialogType.ERROR
                        dialogMessage = "ກະລຸນາປ້ອນຂໍ້ມູນໃຫ້ຄົບຖ້ວນ"
                        showDialog = true
                        return@Button
                    }
                    isLoading = true
                    val selectedDate = Date(date)
                    val onResult: (Boolean) -> Unit = { success ->
                        isLoading = false
                        dialogType = if (success) DialogType.SUCCESS else DialogType.ERROR
                        dialogMessage = if (success) {
                            if (isEditMode) "ແກ້ໄຂລາຍການສຳເລັດ!" else "ບັນທຶກລາຍການສຳເລັດ!"
                        } else {
                            "ເກີດຂໍ້ຜິດພາດ, ກະລຸນາລອງໃໝ່ອີກຄັ້ງ."
                        }
                        showDialog = true
                    }

                    if (isEditMode) {
                        val updatedTransaction = transactionToEdit!!.copy(amount = finalAmount, type = transactionType!!, description = description, category = selectedCategory, date = selectedDate)
                        viewModel.updateTransaction(updatedTransaction, onResult)
                    } else {
                        viewModel.addTransaction(finalAmount, transactionType!!, description, selectedCategory, selectedDate, onResult)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp)) else Text(if (isEditMode) "ບັນທຶກການແກ້ໄຂ" else "ບັນທຶກ")
            }
        }
    }
}

// --- ໜ້າປະຫວັດລາຍການ (Transaction History) ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(navController: NavController, viewModel: TransactionViewModel = viewModel()) {
    val allTransactions by viewModel.allTransactions.collectAsState(initial = emptyList())
    var filterType by remember { mutableStateOf("All") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("ປະຫວັດລາຍການ") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            FilterChips(selectedType = filterType, onTypeSelected = { filterType = it })
            if (allTransactions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("ຍັງບໍ່ມີປະຫວັດລາຍການເທື່ອ", style = MaterialTheme.typography.bodyMedium)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp)) {
                    val filteredList = when (filterType) {
                        "Income" -> allTransactions.filter { it.type == "Income" }
                        "Expense" -> allTransactions.filter { it.type == "Expense" }
                        else -> allTransactions
                    }
                    if (filteredList.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text("ບໍ່ພົບລາຍການ", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        items(filteredList, key = { it.id }) { transaction ->
                            TransactionItem(transaction = transaction, navController = navController)
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}

// --- Transaction Item with Edit/Delete ---
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun TransactionItem(transaction: Transaction, navController: NavController, viewModel: TransactionViewModel = viewModel()) {
    var showOptionsDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var showResultDialog by remember { mutableStateOf(false) }
    var resultDialogType by remember { mutableStateOf(DialogType.INFO) }
    var resultDialogMessage by remember { mutableStateOf("") }

    if (showResultDialog) {
        StyledInfoDialog(
            dialogType = resultDialogType,
            message = resultDialogMessage,
            onDismiss = { showResultDialog = false }
        )
    }

    if (showOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showOptionsDialog = false },
            title = { Text("ເລືອກການກະທຳ") },
            text = { Text("ທ່ານຕ້ອງການແກ້ໄຂ ຫຼື ລຶບລາຍການນີ້?") },
            confirmButton = {
                TextButton(onClick = {
                    showOptionsDialog = false
                    navController.currentBackStackEntry?.savedStateHandle?.set("transactionToEdit", transaction)
                    navController.navigate("add_transaction")
                }) { Text("ແກ້ໄຂ") }
            },
            dismissButton = {
                TextButton(onClick = {
                    showOptionsDialog = false
                    showDeleteConfirmDialog = true
                }) { Text("ລຶບ") }
            }
        )
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            icon = { Icon(Icons.Filled.Warning, contentDescription = null, tint = RedColor) },
            title = { Text("ຢືນຢັນການລຶບ") },
            text = { Text("ທ່ານແນ່ໃຈບໍ່ວ່າຕ້ອງການລຶບລາຍການນີ້ຢ່າງຖາວອນ?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        viewModel.deleteTransaction(transaction.id) { success ->
                            resultDialogType = if (success) DialogType.SUCCESS else DialogType.ERROR
                            resultDialogMessage = if (success) "ລຶບລາຍການສຳເລັດ!" else "ເກີດຂໍ້ຜິດພາດ"
                            showResultDialog = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RedColor)
                ) { Text("ຢືນຢັນລຶບ") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) { Text("ຍົກເລີກ") }
            }
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = {},
                onLongClick = { showOptionsDialog = true }
            )
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(transaction.description, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
            Text(transaction.category, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = formatCurrency(transaction.amount), color = if (transaction.type == "Income") GreenColor else RedColor, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            transaction.date?.let {
                Text(text = SimpleDateFormat("dd/MM/yyyy", laoLocale).format(it), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
    }
}


// --- ສ່ວນປະກອບ UI ອື່ນໆ ---

@Composable
fun SummaryCard(income: Double, expense: Double, balance: Double) {
    Card(elevation = CardDefaults.cardElevation(4.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("ສະຫຼຸບເດືອນນີ້", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SummaryItem("ລາຍຮັບລວມ", income, GreenColor)
                SummaryItem("ລາຍຈ່າຍລວມ", expense, RedColor)
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("ຍອດເຫຼືອຄົງເຫຼືອ: ", style = MaterialTheme.typography.bodyLarge)
                Text(formatCurrency(balance), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = if (balance >= 0) GreenColor else RedColor)
            }
        }
    }
}

@Composable
fun SummaryItem(label: String, amount: Double, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(formatCurrency(amount), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold), color = color)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategorySelector(categories: List<String>, selectedCategory: String, onCategorySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            label = { Text("ໝວດໝູ່") },
            readOnly = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            categories.forEach { category ->
                DropdownMenuItem(text = { Text(category) }, onClick = {
                    onCategorySelected(category)
                    expanded = false
                })
            }
        }
    }
}

@Composable
fun DatePickerField(selectedDate: Long, onDateSelected: (Long) -> Unit) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            calendar.set(year, month, dayOfMonth)
            onDateSelected(calendar.timeInMillis)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )
    Box(modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() }) {
        OutlinedTextField(
            value = SimpleDateFormat("dd/MM/yyyy", laoLocale).format(Date(selectedDate)),
            onValueChange = {},
            label = { Text("ວັນທີ") },
            readOnly = true,
            trailingIcon = { Icon(Icons.Filled.DateRange, "Select Date") },
            modifier = Modifier.fillMaxWidth(),
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = LocalContentColor.current.copy(LocalContentColor.current.alpha),
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChips(selectedType: String, onTypeSelected: (String) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = selectedType == "All", onClick = { onTypeSelected("All") }, label = { Text("ທັງໝົດ") })
        FilterChip(selected = selectedType == "Income", onClick = { onTypeSelected("Income") }, label = { Text("ລາຍຮັບ") })
        FilterChip(selected = selectedType == "Expense", onClick = { onTypeSelected("Expense") }, label = { Text("ລາຍຈ່າຍ") })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(navController: NavController, viewModel: TransactionViewModel = viewModel()) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("ລາຍງານ") }) }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("ຟັງຊັນລາຍງານຈະຖືກເພີ່ມໃນໄລຍະທີ 3", style = MaterialTheme.typography.bodyLarge)
        }
    }
}

fun formatCurrency(amount: Double): String {
    return NumberFormat.getCurrencyInstance(laoLocale).apply {
        currency = Currency.getInstance("LAK")
        maximumFractionDigits = 0
    }.format(amount)
}
