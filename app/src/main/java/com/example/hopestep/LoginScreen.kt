package com.example.hopestep

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit, 
    onNavigateToRegistration: () -> Unit,
    error: String?,
    onValueChange: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }

    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) return false
        val localPart = email.substringBefore('@')
        return !(localPart.startsWith(".") || localPart.endsWith(".") || localPart.contains("..") ||
                 localPart.startsWith("-") || localPart.endsWith("-") || localPart.contains("--"))
    }

    fun validateEmail() {
        emailError = email.isNotEmpty() && !isValidEmail(email)
    }

    val isFormValid = email.isNotEmpty() && password.isNotEmpty() && !emailError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Вход", style = MaterialTheme.typography.headlineLarge)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = email, 
            onValueChange = { 
                email = it
                validateEmail()
                onValueChange()
            }, 
            label = { Text("Email") },
            isError = emailError || error != null,
            supportingText = { if (emailError) Text("Некорректный email") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password, 
            onValueChange = { 
                password = it 
                onValueChange()
            }, 
            label = { Text("Пароль") },
            isError = error != null,
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(image, "toggle password visibility")
                }
            }
        )
        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { onLogin(email, password) }, enabled = isFormValid) {
            Text("Войти")
        }
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(onClick = onNavigateToRegistration) {
            Text("У вас еще нет аккаунта? Зарегистрируйтесь")
        }
    }
}
