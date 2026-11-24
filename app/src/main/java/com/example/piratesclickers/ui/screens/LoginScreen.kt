package com.example.piratesclickers.ui.screens



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.piratesclickers.ui.viewmodel.LoginViewModel
import androidx.compose.ui.graphics.Color

@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoginSuccess: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF4B6A85)).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Вход в игру",
            fontFamily = FontFamily.Cursive,
            fontSize = 40.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = viewModel.emailState,
            onValueChange = { viewModel.emailState = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE8E6DF),
                unfocusedContainerColor = Color(0xFFE8E6DF)
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = viewModel.passwordState,
            onValueChange = { viewModel.passwordState = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(), // Скрываем пароль
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFE8E6DF),
                unfocusedContainerColor = Color(0xFFE8E6DF)
            )
        )

        if (viewModel.errorMessage != null) {
            Text(
                text = viewModel.errorMessage!!,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.validateAndLogin(onLoginSuccess) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8E6DF)),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Войти / Регистрация", color = Color.Black, fontFamily = FontFamily.Cursive, fontSize = 20.sp)
        }
    }
}