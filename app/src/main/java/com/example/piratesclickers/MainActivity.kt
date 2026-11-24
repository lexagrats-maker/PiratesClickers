package com.example.piratesclickers

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RssFeed
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.piratesclickers.data.local.db.AppDatabase
import com.example.piratesclickers.ui.viewmodel.GameViewModel
import com.example.piratesclickers.ui.viewmodel.LoginViewModel

import androidx.compose.ui.res.painterResource
import com.example.piratesclickers.R

// --- ЦВЕТА (В будущем вынести в Color.kt) ---
val PirateBackground = Color(0xFF4B6A85)
val PirateButtonColor = Color(0xFFE8E6DF)
val PirateNavBackground = Color(0xFFD3D2CD)
val PirateActiveNav = Color(0xFF9E9E9E)
val PirateText = Color.Black
val PirateMaxColor = Color(0xFFE57373)
val PirateXpColor = Color(0xFF81C784)

val PirateFont = FontFamily.Cursive

// --- ФАБРИКИ VIEWMODEL (Для передачи зависимостей из Room) ---
class LoginViewModelFactory(private val loginViewModel: LoginViewModel) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return loginViewModel as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class GameViewModelFactory(private val gameViewModel: GameViewModel) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GameViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return gameViewModel as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Инициализация Базы Данных (SQLite через Room)
        val db = AppDatabase.getDatabase(applicationContext)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(navController = navController, startDestination = "login") {

                    // ЭКРАН 1: АВТОРИЗАЦИЯ
                    composable("login") {
                        // Создаем LoginViewModel вручную через фабрику, передавая UserDao
                        val loginViewModel = remember { LoginViewModel(db.userDao()) }

                        LoginScreen(
                            viewModel = loginViewModel,
                            onLoginSuccess = { userId ->
                                // Переход в игру с очисткой стека (чтобы кнопка "Назад" не вернула на логин)
                                navController.navigate("game/$userId") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    // ЭКРАН 2: ИГРА (С нижним меню)
                    composable("game/{userId}") { backStackEntry ->
                        // Достаем ID пользователя из навигации
                        val userId = backStackEntry.arguments?.getString("userId")?.toInt() ?: 0

                        // Создаем GameViewModel с привязкой к конкретному пользователю
                        val gameViewModel = remember { GameViewModel(db.gameDao(), userId) }

                        // Запускаем контейнер с нижним меню и передаем туда ViewModel
                        MainContainer(navController = navController, viewModel = gameViewModel)
                    }
                }
            }
        }
    }
}

// --- КОНТЕЙНЕР С НИЖНИМ МЕНЮ (Управляет вкладками Игры, Магазина, Соцсетей) ---
@Composable
fun MainContainer(navController: NavController, viewModel: GameViewModel) {
    // Внутренний NavController для нижнего меню
    val bottomNavController = rememberNavController()

    Scaffold(
        bottomBar = { PirateBottomNav(navController = bottomNavController) },
        containerColor = PirateBackground
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            NavHost(navController = bottomNavController, startDestination = "main_game") {
                composable("main_game") { GameScreen(viewModel) }
                composable("shop") { ShopScreen(viewModel) }
                composable("socials") { SocialsScreen() }
                composable("character") {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Профиль в разработке", color = PirateText, fontFamily = PirateFont, fontSize = 24.sp)
                    }
                }
            }
        }
    }
}

// --- НИЖНЕЕ МЕНЮ ---
sealed class BottomNavItem(val route: String, val icon: ImageVector) {
    object Home : BottomNavItem("main_game", Icons.Default.Home)
    object Character : BottomNavItem("character", Icons.Default.Person)
    object Shop : BottomNavItem("shop", Icons.Default.ShoppingCart)
    object Socials : BottomNavItem("socials", Icons.Default.RssFeed)
}

@Composable
fun PirateBottomNav(navController: NavController) {
    val items = listOf(BottomNavItem.Home, BottomNavItem.Character, BottomNavItem.Shop, BottomNavItem.Socials)
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
        shape = RoundedCornerShape(30.dp),
        color = PirateNavBackground
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = currentRoute == item.route
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) PirateActiveNav else Color.Transparent)
                        .clickable {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = item.icon, contentDescription = null, tint = PirateText)
                }
            }
        }
    }
}

// --- ЭКРАН АВТОРИЗАЦИИ ---
@Composable
fun LoginScreen(viewModel: LoginViewModel, onLoginSuccess: (Int) -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(PirateBackground).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Вход в игру",
            fontFamily = PirateFont, fontSize = 40.sp, color = PirateText,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        OutlinedTextField(
            value = viewModel.emailState,
            onValueChange = { viewModel.emailState = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PirateButtonColor,
                unfocusedContainerColor = PirateButtonColor
            )
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = viewModel.passwordState,
            onValueChange = { viewModel.passwordState = it },
            label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = PirateButtonColor,
                unfocusedContainerColor = PirateButtonColor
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
            colors = ButtonDefaults.buttonColors(containerColor = PirateButtonColor),
            shape = RoundedCornerShape(28.dp)
        ) {
            Text("Войти", color = PirateText, fontFamily = PirateFont, fontSize = 20.sp)
        }
    }
}

// --- ЭКРАН ИГРЫ (КЛИКЕР) ---
@Composable
fun GameScreen(viewModel: GameViewModel) {
    val balance by viewModel.balance.collectAsStateWithLifecycle()
    val playerLevel by viewModel.playerLevel.collectAsStateWithLifecycle()
    val playerXp by viewModel.playerXp.collectAsStateWithLifecycle()
    val clickPower by viewModel.clickPower.collectAsStateWithLifecycle()
    val xpPower by viewModel.xpPower.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        val isLandscape = maxWidth > maxHeight

        if (isLandscape) {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    PlayerStatsBar(balance, playerLevel, playerXp, viewModel.xpToNextLevel, clickPower, xpPower)
                }
                PirateClicker(viewModel = viewModel, playerLevel = playerLevel, modifier = Modifier.weight(1f))
            }
        } else {
            Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                PlayerStatsBar(balance, playerLevel, playerXp, viewModel.xpToNextLevel, clickPower, xpPower)
                Spacer(modifier = Modifier.weight(0.1f))
                PirateClicker(viewModel = viewModel, playerLevel = playerLevel, modifier = Modifier.weight(0.9f))
            }
        }
    }
}

// Панель с балансом, уровнем, опытом и силой клика
@Composable
fun PlayerStatsBar(balance: Int, level: Int, xp: Int, xpMax: Int, clickPower: Int, xpPower: Int) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(30.dp)).background(PirateButtonColor).padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Монеты: $balance", fontFamily = PirateFont, fontSize = 24.sp, color = PirateText)
            Text(text = "Уровень: $level", fontFamily = PirateFont, fontSize = 20.sp, color = PirateText)
        }

        Text(
            text = "За клик: +$clickPower монет | +$xpPower XP",
            fontFamily = PirateFont, fontSize = 16.sp, color = PirateText.copy(alpha = 0.8f),
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { xp.toFloat() / xpMax.toFloat() },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
            color = PirateXpColor,
            trackColor = Color.LightGray
        )
        Text(text = "XP: $xp / $xpMax", fontSize = 12.sp, color = PirateText.copy(alpha = 0.7f), modifier = Modifier.align(Alignment.End))
    }
}

@Composable
fun PirateClicker(viewModel: GameViewModel, playerLevel: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().clickable { viewModel.onPirateClicked() }, contentAlignment = Alignment.Center) {
        // Здесь будет картинка. Пока заглушка в виде текста.
        val pirateImage = when {
            playerLevel >= 16 -> R.drawable.blackbeard
            playerLevel >= 11 -> R.drawable.davy_jones
            playerLevel >= 6 -> R.drawable.barbossa
            else -> R.drawable.jack_sparrow
        }

        // Отображаем картинку
        Image(
            painter = painterResource(id = pirateImage),
            contentDescription = "Пират",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.8f) // Картинка занимает 80% отведенного места
        )

    }
}

// --- ЭКРАН МАГАЗИНА ---
@Composable
fun ShopScreen(viewModel: GameViewModel) {
    val upgrades by viewModel.upgrades.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = "Магазин", fontFamily = PirateFont, fontSize = 36.sp, color = PirateText, modifier = Modifier.padding(bottom = 16.dp))

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 110.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(upgrades) { item ->
                val isMaxLevel = item.level >= viewModel.MAX_LEVEL
                val currentCost = item.baseCost * item.level

                Card(
                    colors = CardDefaults.cardColors(containerColor = PirateButtonColor),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth().height(140.dp).clickable(enabled = !isMaxLevel) { viewModel.buyUpgrade(item.id) }
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.SpaceBetween, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = item.name, fontFamily = PirateFont, fontSize = 16.sp, textAlign = TextAlign.Center, color = PirateText)
                        Text(text = item.description, fontSize = 11.sp, textAlign = TextAlign.Center, color = PirateText.copy(alpha = 0.8f))
                        Text(text = "Ур. ${item.level}/${viewModel.MAX_LEVEL}", fontSize = 12.sp, color = PirateText)
                        Text(
                            text = if (isMaxLevel) "МАКС" else "Цена: $currentCost",
                            fontSize = 12.sp,
                            fontFamily = if (isMaxLevel) PirateFont else FontFamily.Default,
                            color = if (isMaxLevel) PirateMaxColor else PirateText.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

// --- ЭКРАН СОЦСЕТЕЙ ---
@Composable
fun SocialsScreen() {
    val context = LocalContext.current
    fun openLink(url: String) {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(url))
        context.startActivity(intent)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().padding(32.dp)) {
        val isLandscape = maxWidth > maxHeight
        Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = if (isLandscape) Arrangement.Center else Arrangement.Top) {
            Text(text = "Наши Соц Сети", fontFamily = PirateFont, fontSize = 36.sp, color = PirateText, modifier = Modifier.padding(bottom = 48.dp, top = if(isLandscape) 0.dp else 32.dp))

            if (isLandscape) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SocialButton("Telegram") { openLink("https://t.me/") }
                    SocialButton("Max") { openLink("https://max.ru/") }
                    SocialButton("Instagram") { openLink("https://instagram.com/") }
                    SocialButton("VK") { openLink("https://vk.com/") }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SocialButton("Telegram") { openLink("https://t.me/") }
                    SocialButton("Max") { openLink("https://max.ru/") }
                }
                Spacer(modifier = Modifier.height(32.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    SocialButton("Instagram") { openLink("https://instagram.com/") }
                    SocialButton("VK") { openLink("https://vk.com/") }
                }
            }
        }
    }
}

@Composable
fun SocialButton(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.width(150.dp).height(56.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PirateButtonColor),
        shape = RoundedCornerShape(28.dp)
    ) {
        Text(text = text, color = PirateText, fontFamily = PirateFont, fontSize = 18.sp)
    }
}