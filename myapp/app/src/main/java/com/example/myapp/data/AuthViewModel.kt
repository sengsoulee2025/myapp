package com.example.myapp.data

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth = Firebase.auth
    private val db = Firebase.firestore

    private val _userState = MutableStateFlow(auth.currentUser)
    val userState = _userState.asStateFlow()

    fun register(name: String, email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val firebaseUser = result.user ?: throw Exception("ບໍ່ສາມາດສ້າງບັນຊີໄດ້")
                firebaseUser.sendEmailVerification().await()
                val userProfile = User(uid = firebaseUser.uid, name = name, email = email)
                db.collection("users").document(firebaseUser.uid).set(userProfile).await()
                auth.signOut()
                onResult(true, "ລົງທະບຽນສຳເລັດ! ກະລຸນາກວດສອບອີເມວຂອງທ່ານເພື່ອຢືນຢັນບັນຊີກ່ອນເຂົ້າສູ່ລະບົບ.")
            } catch (e: Exception) {
                onResult(false, translateFirebaseException(e))
            }
        }
    }

    fun login(email: String, password: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val result = auth.signInWithEmailAndPassword(email, password).await()
                val firebaseUser = result.user ?: throw Exception("ບໍ່ສາມາດເຂົ້າສູ່ລະບົບໄດ້")

                if (firebaseUser.isEmailVerified) {
                    saveLastLoginIdentifier(email)
                    _userState.value = firebaseUser
                    onResult(true, "ເຂົ້າສູ່ລະບົບສຳເລັດ!")
                } else {
                    auth.signOut()
                    onResult(false, "ບັນຊີຂອງທ່ານຍັງບໍ່ໄດ້ຮັບການຢືນຢັນ. ກະລຸນາກວດສອບອີເມວຂອງທ່ານກ່ອນ.")
                }
            } catch (e: Exception) {
                onResult(false, translateFirebaseException(e))
            }
        }
    }

    fun logout() {
        auth.signOut()
        _userState.value = null
    }

    private fun saveLastLoginIdentifier(identifier: String) {
        val sharedPref = getApplication<Application>().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        with(sharedPref.edit()) {
            putString("LAST_LOGIN_IDENTIFIER", identifier)
            apply()
        }
    }

    fun getLastLoginIdentifier(): String {
        val sharedPref = getApplication<Application>().getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("LAST_LOGIN_IDENTIFIER", "") ?: ""
    }

    // ຟັງຊັນແປຂໍ້ຜິດພາດຂອງ Firebase ເປັນພາສາລາວ (ສະບັບແກ້ໄຂ)
    private fun translateFirebaseException(e: Exception): String {
        return when (e) {
            is FirebaseAuthWeakPasswordException -> "ລະຫັດຜ່ານສັ້ນເກີນໄປ, ກະລຸນາຕັ້ງລະຫັດຜ່ານຢ່າງໜ້ອຍ 6 ຕົວອັກສອນ."
            is FirebaseAuthInvalidCredentialsException -> "ອີເມວ ຫຼື ລະຫັດຜ່ານບໍ່ຖືກຕ້ອງ."
            is FirebaseAuthUserCollisionException -> "ອີເມວນີ້ຖືກໃຊ້ງານແລ້ວໃນລະບົບ."
            is FirebaseException -> {
                // ກວດສອບຂໍ້ຄວາມພາຍໃນເພື່ອແຍກກໍລະນີອີເມວຜິດຮູບແບບ
                if (e.message?.contains("badly formatted") == true) {
                    "ຮູບແບບອີເມວບໍ່ຖືກຕ້ອງ, ກະລຸນາກວດສອບໃໝ່."
                } else {
                    "ເກີດຂໍ້ຜິດພາດ: ${e.message}"
                }
            }
            else -> "ເກີດຂໍ້ຜິດພາດທີ່ບໍ່ຄາດຄິດ, ກະລຸນາລອງໃໝ່ອີກຄັ້ງ."
        }
    }
}
