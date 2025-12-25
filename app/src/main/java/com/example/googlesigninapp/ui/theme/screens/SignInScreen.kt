    package com.example.googlesigninapp.ui.theme.screens

    import android.app.Activity
    import android.content.Context
    import android.net.ConnectivityManager
    import android.net.NetworkCapabilities
    import android.widget.Toast
    import androidx.activity.compose.rememberLauncherForActivityResult
    import androidx.activity.result.contract.ActivityResultContracts
    import androidx.compose.foundation.layout.*
    import androidx.compose.material3.*
    import androidx.compose.runtime.*
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.unit.dp
    import androidx.compose.ui.unit.sp
    import androidx.navigation.NavController
    import com.example.googlesigninapp.navigation.Screen
    import com.example.googlesigninapp.utils.isInternetAvailable
    import com.google.android.gms.auth.api.signin.GoogleSignIn
    import com.google.android.gms.auth.api.signin.GoogleSignInClient
    import com.google.android.gms.common.api.ApiException
    import com.google.firebase.auth.FirebaseAuth
    import com.google.firebase.auth.GoogleAuthProvider

    @Composable
    fun SignInScreen(
        googleSignInClient: GoogleSignInClient,
        auth: FirebaseAuth,
        navController: NavController
    ) {
        val context = LocalContext.current
        var isLoading by remember { mutableStateOf(false) }

        val launcher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult()
        ) { result ->
            isLoading = false
            if (result.resultCode == Activity.RESULT_OK) {
                val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
                try {
                    val account = task.getResult(ApiException::class.java)
                    val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                    auth.signInWithCredential(credential)
                        .addOnSuccessListener {
                            Toast.makeText(context, "Привіт, ${account.displayName}!", Toast.LENGTH_SHORT).show()
                            navController.navigate(Screen.Message.route) {
                                popUpTo(Screen.SignIn.route) { inclusive = true }
                            }
                        }
                        .addOnFailureListener {
                            Toast.makeText(context, "Помилка входу", Toast.LENGTH_SHORT).show()
                        }
                } catch (e: ApiException) {
                    if (e.statusCode != 12501) {
                        Toast.makeText(context, "Помилка: ${e.statusCode}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Bottom,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFF3B3C93))
                Spacer(modifier = Modifier.height(32.dp))
            }

            Button(
                onClick = {
                    if (!isInternetAvailable(context)) {
                        Toast.makeText(context, "Перевірте підключення до інтернету!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }
                    isLoading = true
                    launcher.launch(googleSignInClient.signInIntent)
                },
                modifier = Modifier
                    .width(220.dp)
                    .height(55.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B3C93)),
                enabled = !isLoading
            ) {
                Text("Sign in", color = Color.White, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(100.dp))
        }
    }