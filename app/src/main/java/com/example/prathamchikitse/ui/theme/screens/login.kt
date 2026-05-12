package com.example.prathamchikitse.ui.theme.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.prathamchikitse.data.LoginResult
import com.example.prathamchikitse.data.RegisterResult
import com.example.prathamchikitse.data.UserViewModel

@Composable
fun LoginScreen(
    isKannada: Boolean = false,
    onLogin: () -> Unit,
    onSkip: () -> Unit,
    viewModel: UserViewModel = viewModel()
) {
    val context = LocalContext.current
    var selectedTabIndex by remember { mutableIntStateOf(1) } // Default to Register
    val isLoginMode = selectedTabIndex == 0

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val loginStatus by viewModel.loginStatus.collectAsState()
    val registerStatus by viewModel.registerStatus.collectAsState()

    // Handle Login/Register Success
    LaunchedEffect(loginStatus) {
        if (loginStatus is LoginResult.Success) {
            onLogin()
            viewModel.resetStatus()
        }
    }

    LaunchedEffect(registerStatus) {
        if (registerStatus is RegisterResult.Success) {
            Toast.makeText(context, if (isKannada) "ನೋಂದಣಿ ಯಶಸ್ವಿಯಾಗಿದೆ! ದಯವಿಟ್ಟು ಲಾಗಿನ್ ಮಾಡಿ" else "Registration Successful! Please login", Toast.LENGTH_SHORT).show()
            selectedTabIndex = 0 // Switch to login tab
            viewModel.resetStatus()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFB71C1C), Color(0xFF880E4F))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 20.dp)
        ) {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                border = BorderStroke(2.dp, Color.White)
            ) {
                Icon(
                    imageVector = Icons.Default.MedicalServices,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .padding(bottom = 24.dp),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    TabRow(
                        selectedTabIndex = selectedTabIndex,
                        containerColor = Color.Transparent,
                        contentColor = Color(0xFFB71C1C),
                        indicator = { tabPositions ->
                            if (selectedTabIndex < tabPositions.size) {
                                TabRowDefaults.SecondaryIndicator(
                                    Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]),
                                    color = Color(0xFFB71C1C)
                                )
                            }
                        },
                        divider = {}
                    ) {
                        Tab(
                            selected = isLoginMode,
                            onClick = { selectedTabIndex = 0; errorMessage = null },
                            text = { Text(if (isKannada) "ಲಾಗಿನ್" else "Login", fontWeight = FontWeight.Bold) }
                        )
                        Tab(
                            selected = !isLoginMode,
                            onClick = { selectedTabIndex = 1; errorMessage = null },
                            text = { Text(if (isKannada) "ಸೈನ್ ಅಪ್" else "Sign Up", fontWeight = FontWeight.Bold) }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = if (isLoginMode) (if (isKannada) "ಮರಳಿ ಸ್ವಾಗತ" else "Welcome Back") 
                               else (if (isKannada) "ಖಾತೆಯನ್ನು ರಚಿಸಿ" else "Create Account"),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.Black,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Display errors from UI validation or Room DB
                    val displayError = errorMessage ?: when(loginStatus) {
                        is LoginResult.Error -> (loginStatus as LoginResult.Error).message
                        else -> null
                    } ?: when(registerStatus) {
                        is RegisterResult.Error -> (registerStatus as RegisterResult.Error).message
                        else -> null
                    }

                    displayError?.let {
                        Text(it, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp).fillMaxWidth())
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (!isLoginMode) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text(if (isKannada) "ಪೂರ್ಣ ಹೆಸರು" else "Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, null) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { if (it.length <= 10) phone = it },
                        label = { Text(if (isKannada) "ಫೋನ್ ಸಂಖ್ಯೆ" else "Phone Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(if (isKannada) "ಪಾಸ್‌ವರ್ಡ್" else "Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                            }
                        },
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = if (isLoginMode) ImeAction.Done else ImeAction.Next)
                    )

                    if (!isLoginMode) {
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text(if (isKannada) "ಪಾಸ್‌ವರ್ಡ್ ಖಚಿತಪಡಿಸಿ" else "Confirm Password") },
                            leadingIcon = { Icon(Icons.Default.Lock, null) },
                            trailingIcon = {
                                IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                    Icon(if (confirmPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null)
                                }
                            },
                            visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    val isLoading = loginStatus is LoginResult.Loading || registerStatus is RegisterResult.Loading

                    Button(
                        onClick = {
                            errorMessage = null
                            when {
                                !isLoginMode && name.isBlank() -> errorMessage = if (isKannada) "ಹೆಸರನ್ನು ನಮೂದಿಸಿ" else "Enter your name"
                                phone.length < 10 -> errorMessage = if (isKannada) "ಸರಿಯಾದ ಫೋನ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ" else "Invalid phone number"
                                password.length < 6 -> errorMessage = if (isKannada) "ಪಾಸ್‌ವರ್ಡ್ ಕನಿಷ್ಠ 6 ಅಕ್ಷರಗಳಿರಲಿ" else "Password too short"
                                !isLoginMode && password != confirmPassword -> errorMessage = if (isKannada) "ಪಾಸ್‌ವರ್ಡ್ ಹೊಂದಿಕೆಯಾಗುತ್ತಿಲ್ಲ" else "Passwords do not match"
                                else -> {
                                    if (isLoginMode) viewModel.login(phone, password)
                                    else viewModel.register(name, phone, password)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                        shape = RoundedCornerShape(16.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                if (isLoginMode) (if (isKannada) "ಲಾಗಿನ್" else "LOGIN") 
                                else (if (isKannada) "ಸೈನ್ ಅಪ್" else "SIGN UP"),
                                fontSize = 16.sp, 
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    TextButton(onClick = onSkip, modifier = Modifier.padding(top = 8.dp)) {
                        Text(
                            if (isKannada) "ಅತಿಥಿಯಾಗಿ ಮುಂದುವರಿಯಿರಿ" else "Continue as Guest",
                            color = Color.Gray, 
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
            }
        }
    }
}
