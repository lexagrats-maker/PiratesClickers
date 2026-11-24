package com.example.piratesclickers.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.piratesclickers.data.local.db.dao.UserDao
import com.example.piratesclickers.data.local.db.entities.UserEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class LoginViewModel(private val userDao: UserDao) : ViewModel() {
    var emailState by androidx.compose.runtime.mutableStateOf("")
    var passwordState by androidx.compose.runtime.mutableStateOf("")
    var errorMessage by androidx.compose.runtime.mutableStateOf<String?>(null)

    // Валидация (ПР 13-15)
    fun validateAndLogin(onSuccess: (Int) -> Unit) {
        val emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$".toRegex()

        if (emailState.isBlank() || passwordState.isBlank()) {
            errorMessage = "Заполните все поля"
            return
        }
        if (!emailState.matches(emailRegex)) {
            errorMessage = "Неверный формат Email"
            return
        }
        if (passwordState.length < 6) {
            errorMessage = "Пароль должен быть от 6 символов"
            return
        }

        viewModelScope.launch(Dispatchers.IO) {
            // В реальном проекте пароль нужно хэшировать (например, через SHA-256)
            // Для учебного проекта оставим как есть
            var user = userDao.getUserByEmail(emailState)

            if (user == null) {
                // Если пользователя нет - регистрируем его (Create из CRUD)
                val newUser = UserEntity(email = emailState, passwordHash = passwordState)
                val newId = userDao.registerUser(newUser)
                user = newUser.copy(id = newId.toInt())
            } else if (user.passwordHash != passwordState) {
                withContext(Dispatchers.Main) {
                    errorMessage = "Неверный пароль"
                }
                return@launch
            }

            // Успешный вход
            withContext(Dispatchers.Main) {
                errorMessage = null
                onSuccess(user.id) // Передаем ID пользователя в игру
            }
        }
    }
}