package com.example.myapp.data

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.firestore.ktx.toObjects
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import java.util.Date

// ViewModel ທີ່ເຮັດວຽກກັບ Firestore
class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val _allTransactions = MutableStateFlow<List<Transaction>>(emptyList())
    val allTransactions = _allTransactions.asStateFlow()

    init {
        // ຕິດຕາມການປ່ຽນແປງຂອງ user
        auth.addAuthStateListener { firebaseAuth ->
            if (firebaseAuth.currentUser != null) {
                // ຖ້າມີການລັອກອິນ, ໃຫ້ເລີ່ມຟັງຂໍ້ມູນ
                listenToTransactions(firebaseAuth.currentUser!!.uid)
            } else {
                // ຖ້າລັອກເອົ້າ, ໃຫ້ລ້າງຂໍ້ມູນ
                _allTransactions.value = emptyList()
            }
        }
    }

    private fun listenToTransactions(userId: String) {
        db.collection("transactions")
            .whereEqualTo("userId", userId) // ກັ່ນຕອງເອົາສະເພາະຂອງ user ຄົນນີ້
            .orderBy("date", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshots, e ->
                if (e != null) {
                    Log.w("ViewModel", "Listen failed.", e)
                    return@addSnapshotListener
                }
                snapshots?.let {
                    _allTransactions.value = it.toObjects()
                }
            }
    }

    // ຟັງຊັນເພີ່ມຂໍ້ມູນ
    fun addTransaction(amount: Double, type: String, description: String, category: String, date: Date, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            auth.currentUser?.uid?.let { userId ->
                val transaction = Transaction(
                    userId = userId,
                    amount = amount,
                    type = type,
                    description = description,
                    category = category,
                    date = date
                )
                try {
                    db.collection("transactions").add(transaction).await()
                    onResult(true)
                } catch (e: Exception) {
                    Log.e("ViewModel", "Error adding transaction", e)
                    onResult(false)
                }
            } ?: onResult(false)
        }
    }

    // ຟັງຊັນແກ້ໄຂຂໍ້ມູນ
    fun updateTransaction(transaction: Transaction, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                db.collection("transactions").document(transaction.id).set(transaction).await()
                onResult(true)
            } catch (e: Exception) {
                Log.e("ViewModel", "Error updating transaction", e)
                onResult(false)
            }
        }
    }

    // ຟັງຊັນລຶບຂໍ້ມູນ
    fun deleteTransaction(transactionId: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                db.collection("transactions").document(transactionId).delete().await()
                onResult(true)
            } catch (e: Exception) {
                Log.e("ViewModel", "Error deleting transaction", e)
                onResult(false)
            }
        }
    }

    // --- ສ່ວນຂອງການຄຳນວນສະຫຼຸບ (ຄືເກົ່າແຕ່ປັບປຸງ) ---
    val recentTransactions = allTransactions.map { it.take(5) }

    val monthlySummary = allTransactions.map { transactions ->
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYear = calendar.get(Calendar.YEAR)

        val monthlyTransactions = transactions.filter {
            it.date?.let { txDate ->
                calendar.time = txDate
                calendar.get(Calendar.MONTH) == currentMonth && calendar.get(Calendar.YEAR) == currentYear
            } ?: false
        }

        val income = monthlyTransactions.filter { it.type == "Income" }.sumOf { it.amount }
        val expense = monthlyTransactions.filter { it.type == "Expense" }.sumOf { it.amount }
        val balance = income - expense

        Triple(income, expense, balance)
    }
}
