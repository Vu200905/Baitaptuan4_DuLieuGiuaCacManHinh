package com.example.smarttasksapp

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

sealed class Screen(val route: String) {
    object ForgetPassword : Screen("forget_password")
    object Verification : Screen("verification/{email}")
    object ResetPassword : Screen("reset_password/{email}")
    object Confirm : Screen("confirm/{email}/{password}")

    fun withArgs(vararg args: String): String {
        var finalRoute = route
        args.forEach { arg ->
            // Tìm và thay thế tham số đầu tiên tìm thấy
            finalRoute = finalRoute.replaceFirst(Regex("\\{.*?\\}"), arg)
        }
        return finalRoute
    }
}



@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.ForgetPassword.route
    ) {
        composable(Screen.ForgetPassword.route) {
            ForgetPasswordScreen(navController = navController)
        }

        composable(
            route = Screen.Verification.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            VerificationScreen(navController = navController, email = email)
        }

        composable(
            route = Screen.ResetPassword.route,
            arguments = listOf(navArgument("email") { type = NavType.StringType })
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            ResetPasswordScreen(navController = navController, email = email)
        }

        composable(
            route = Screen.Confirm.route,
            arguments = listOf(
                navArgument("email") { type = NavType.StringType },
                navArgument("password") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email") ?: ""
            val password = backStackEntry.arguments?.getString("password") ?: ""
            ConfirmScreen(navController = navController, email = email, password = password)
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(title: String, showBackButton: Boolean = false, onBackClicked: () -> Unit = {}) {
    TopAppBar(
        title = { Text(title, fontSize = 16.sp, color = Color.Gray) },
        navigationIcon = {
            if (showBackButton) {
                IconButton(onClick = onBackClicked) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color(0xFF00A2FF))
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
    )
}

@Composable
fun ForgetPasswordScreen(navController: NavHostController) {
    var email by remember { mutableStateOf("") }

    Scaffold(topBar = { AppTopBar(title = "Nav (Data Flow)") }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            Image(painter = painterResource(id = R.drawable.uth_logo), contentDescription = "UTH Logo", modifier = Modifier.height(80.dp))
            Text(text = "SmartTasks", color = Color(0xFF00A2FF), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(50.dp))

            Text(text = "Forget Password?", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Enter your Email, we will send you a verification code", modifier = Modifier.fillMaxWidth(), color = Color.Gray)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Your Email") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.weight(1f)) // Đẩy nút xuống dưới

            Button(
                onClick = { if (email.isNotBlank()) { navController.navigate(Screen.Verification.withArgs(email)) } },
                modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp).height(50.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A2FF))
            ) { Text("Next", fontSize = 18.sp, color = Color.White) }
        }
    }
}

@Composable
fun VerificationScreen(navController: NavHostController, email: String) {
    Scaffold(topBar = { AppTopBar(title = "Verification", showBackButton = true, onBackClicked = { navController.navigateUp() }) }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            Image(painter = painterResource(id = R.drawable.uth_logo), contentDescription = "UTH Logo", modifier = Modifier.height(80.dp))
            Text(text = "SmartTasks", color = Color(0xFF00A2FF), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(50.dp))

            Text(text = "Verify Code", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Enter the code we just sent you on your registered Email", modifier = Modifier.fillMaxWidth(), color = Color.Gray)
            Spacer(modifier = Modifier.height(32.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(4) { OutlinedTextField(value = "", onValueChange = {}, modifier = Modifier.weight(1f), textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center), shape = RoundedCornerShape(12.dp)) }
            }
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { navController.navigate(Screen.ResetPassword.withArgs(email)) },
                modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp).height(50.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A2FF))
            ) { Text("Next", fontSize = 18.sp, color = Color.White) }
        }
    }
}

@Composable
fun ResetPasswordScreen(navController: NavHostController, email: String) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    Scaffold(topBar = { AppTopBar(title = "Reset Password", showBackButton = true, onBackClicked = { navController.navigateUp() }) }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            Image(painter = painterResource(id = R.drawable.uth_logo), contentDescription = "UTH Logo", modifier = Modifier.height(80.dp))
            Text(text = "SmartTasks", color = Color(0xFF00A2FF), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(50.dp))

            Text(text = "Create new password", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Your new password must be different from previously used password", modifier = Modifier.fillMaxWidth(), color = Color.Gray)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = confirmPassword, onValueChange = { confirmPassword = it }, label = { Text("Confirm Password") }, visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { if (password.isNotBlank() && password == confirmPassword) { navController.navigate(Screen.Confirm.withArgs(email, password)) } },
                modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp).height(50.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A2FF))
            ) { Text("Next", fontSize = 18.sp, color = Color.White) }
        }
    }
}

@Composable
fun ConfirmScreen(navController: NavHostController, email: String, password: String) {
    val hiddenPassword = "*".repeat(password.length)

    Scaffold(topBar = { AppTopBar(title = "Confirm", showBackButton = true, onBackClicked = { navController.navigateUp() }) }) { paddingValues ->
        Column(
            modifier = Modifier.fillMaxSize().padding(paddingValues).padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(30.dp))
            Image(painter = painterResource(id = R.drawable.uth_logo), contentDescription = "UTH Logo", modifier = Modifier.height(80.dp))
            Text(text = "SmartTasks", color = Color(0xFF00A2FF), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(50.dp))

            Text(text = "Confirm", fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "We are here to help you!", modifier = Modifier.fillMaxWidth(), color = Color.Gray)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(value = email, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = password, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) // Hiển thị password thật theo mẫu
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = hiddenPassword, onValueChange = {}, readOnly = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    navController.navigate(Screen.ForgetPassword.route) {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(bottom = 40.dp).height(50.dp),
                shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00A2FF))
            ) { Text("Summit", fontSize = 18.sp, color = Color.White) }
        }
    }
}
