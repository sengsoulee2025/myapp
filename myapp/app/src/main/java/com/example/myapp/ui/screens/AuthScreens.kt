package com.example.myapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.myapp.data.AuthViewModel

// Enum ເພື່ອກຳນົດປະເພດຂອງ Dialog
enum class DialogType {
    SUCCESS, ERROR, INFO
}

// --- ໜ້າຈໍເຂົ້າສູ່ລະບົບ (Login) ---
@Composable
fun LoginScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    var email by remember { mutableStateOf(authViewModel.getLastLoginIdentifier()) }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // State ສຳລັບ Dialog
    var showDialog by remember { mutableStateOf(false) }
    var dialogType by remember { mutableStateOf(DialogType.INFO) }
    var dialogMessage by remember { mutableStateOf("") }

    if (showDialog) {
        StyledInfoDialog(
            dialogType = dialogType,
            message = dialogMessage,
            onDismiss = { showDialog = false }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ເຂົ້າສູ່ລະບົບ", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("ອີເມວ") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("ລະຫັດຜ່ານ") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    dialogType = DialogType.ERROR
                    dialogMessage = "ກະລຸນາປ້ອນອີເມວ ແລະ ລະຫັດຜ່ານໃຫ້ຄົບຖ້ວນ."
                    showDialog = true
                    return@Button
                }
                isLoading = true
                authViewModel.login(email, password) { success, message ->
                    isLoading = false
                    if (success) {
                        navController.navigate("main") { popUpTo("auth") { inclusive = true } }
                    } else {
                        dialogType = DialogType.ERROR
                        dialogMessage = message
                        showDialog = true
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            else Text("ເຂົ້າສູ່ລະບົບ")
        }
        Spacer(modifier = Modifier.height(16.dp))
        ClickableText(text = AnnotatedString("ຍັງບໍ່ມີບັນຊີ? ລົງທະບຽນທີ່ນີ້"), onClick = { navController.navigate("register") }, style = TextStyle(color = MaterialTheme.colorScheme.primary))
    }
}

// --- ໜ້າຈໍລົງທະບຽນ (Register) ---
@Composable
fun RegisterScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    // State ສຳລັບ Dialog
    var showDialog by remember { mutableStateOf(false) }
    var dialogType by remember { mutableStateOf(DialogType.INFO) }
    var dialogMessage by remember { mutableStateOf("") }
    var registrationSuccess by remember { mutableStateOf(false) }

    if (showDialog) {
        StyledInfoDialog(
            dialogType = dialogType,
            message = dialogMessage,
            onDismiss = {
                showDialog = false
                if (registrationSuccess) {
                    navController.popBackStack() // ກັບໄປໜ້າລັອກອິນ
                }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 32.dp, vertical = 16.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("ສ້າງບັນຊີໃໝ່", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("ຊື່ (ສຳລັບສະແດງຜົນ)") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("ອີເມວ (ສຳລັບຢືນຢັນ)") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("ລະຫັດຜ່ານ (6+ ຕົວອັກສອນ)") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("ຢືນຢັນລະຫັດຜ່ານ") }, modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password))
        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isBlank() || email.isBlank() || password.isBlank()) {
                    dialogType = DialogType.ERROR
                    dialogMessage = "ກະລຸນາປ້ອນຂໍ້ມູນທີ່ຈຳເປັນໃຫ້ຄົບຖ້ວນ."
                    showDialog = true
                    return@Button
                }
                if (password != confirmPassword) {
                    dialogType = DialogType.ERROR
                    dialogMessage = "ລະຫັດຜ່ານທີ່ທ່ານປ້ອນບໍ່ກົງກັນ."
                    showDialog = true
                    return@Button
                }
                isLoading = true
                authViewModel.register(name, email, password) { success, message ->
                    isLoading = false
                    registrationSuccess = success
                    dialogType = if (success) DialogType.SUCCESS else DialogType.ERROR
                    dialogMessage = message
                    showDialog = true
                }
            },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            enabled = !isLoading
        ) {
            if (isLoading) CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
            else Text("ລົງທະບຽນ")
        }
        Spacer(modifier = Modifier.height(16.dp))
        ClickableText(text = AnnotatedString("ມີບັນຊີຢູ່ແລ້ວ? ເຂົ້າສູ່ລະບົບ"), onClick = { navController.popBackStack() }, style = TextStyle(color = MaterialTheme.colorScheme.primary))
    }
}


// --- ໜ້າຈໍກວດສອບສະຖານະ ---
@Composable
fun AuthCheckScreen(navController: NavController, authViewModel: AuthViewModel = viewModel()) {
    val userState by authViewModel.userState.collectAsState()
    LaunchedEffect(Unit) {
        val currentUser = authViewModel.userState.value
        if (currentUser != null && currentUser.isEmailVerified) {
            navController.navigate("main") { popUpTo("auth") { inclusive = true } }
        } else {
            navController.navigate("login") { popUpTo("auth_check") { inclusive = true } }
        }
    }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

// --- Dialog ແບບໃໝ່ (Styled Dialog) ---
@Composable
fun StyledInfoDialog(
    dialogType: DialogType,
    message: String,
    onDismiss: () -> Unit
) {
    val icon: ImageVector
    val color: Color

    when (dialogType) {
        DialogType.SUCCESS -> {
            icon = Icons.Filled.CheckCircle
            color = Color(0xFF4CAF50) // Green
        }
        DialogType.ERROR -> {
            icon = Icons.Filled.Error
            color = Color(0xFFF44336) // Red
        }
        DialogType.INFO -> {
            icon = Icons.Filled.Info
            color = MaterialTheme.colorScheme.primary
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("ຕົກລົງ") }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp),
                    tint = color
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    )
}
