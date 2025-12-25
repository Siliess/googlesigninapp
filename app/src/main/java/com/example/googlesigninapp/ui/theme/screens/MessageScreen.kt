package com.example.googlesigninapp.ui.theme.screens

import android.content.Context
import android.widget.Toast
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
import com.example.googlesigninapp.utils.containsEmojiOrInvalid
import com.example.googlesigninapp.utils.isInternetAvailable
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

@Composable
fun MessageScreen(
    userId: String,
    auth: FirebaseAuth,
    googleSignInClient: GoogleSignInClient,
    navController: NavController
) {
    val db = FirebaseFirestore.getInstance()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var message by remember { mutableStateOf("") }
    var actualMessage by remember { mutableStateOf("Завантаження...") }

    LaunchedEffect(userId) {
        if (!isInternetAvailable(context)) {
            actualMessage = "Немає з’єднання"
            return@LaunchedEffect
        }

        db.collection("messages").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    actualMessage = "Помилка"
                    return@addSnapshotListener
                }
                actualMessage = if (snapshot?.exists() == true) {
                    snapshot.getString("text") ?: ""
                } else {
                    ""
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.wrapContentSize()
        ) {
            Text(
                text = "Actual message:",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF3B3C93)
            )

            Text(
                text = actualMessage,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF3B3C93),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )

            TextField(
                value = message,
                onValueChange = { newText ->

                    if (newText.contains("\n")) {
                        Toast.makeText(context, "Не можна вставляти нові рядки", Toast.LENGTH_SHORT).show()
                        return@TextField
                    }
                    if (newText.length > 100) {
                        Toast.makeText(context, "Забагато символів (макс. 100)", Toast.LENGTH_SHORT).show()
                        return@TextField
                    }
                    message = newText
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                placeholder = { Text("New message", color = Color.Gray) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color(0xFF3B3C93),
                    unfocusedIndicatorColor = Color(0xFF3B3C93)
                ),
                singleLine = true
            )

            Button(
                onClick = {

                    if (!isInternetAvailable(context)) {
                        Toast.makeText(context, "Перевірте з’єднання!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (message.isBlank()) {
                        Toast.makeText(context, "Поле не може бути пустим!", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (containsEmojiOrInvalid(message)) {
                        Toast.makeText(context, "Емодзі та спецсимволи заборонені", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    if (message.length > 100) {
                        Toast.makeText(context, "Забагато символів (макс. 100)", Toast.LENGTH_SHORT).show()
                        return@Button
                    }

                    scope.launch {
                        db.collection("messages").document(userId)
                            .set(mapOf("text" to message))
                            .addOnSuccessListener {
                                Toast.makeText(context, "Повідомлення оновлено!", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Помилка збереження", Toast.LENGTH_SHORT).show()
                            }
                    }
                },
                modifier = Modifier
                    .width(220.dp)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B3C93))
            ) {
                Text("Update message", color = Color.White, fontSize = 16.sp)
            }
        }

        Spacer(modifier = Modifier.height(60.dp))

        Button(
            onClick = {
                googleSignInClient.signOut().addOnCompleteListener {
                    auth.signOut()
                    navController.navigate(Screen.SignIn.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            },
            modifier = Modifier
                .width(200.dp)
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B3C93))
        ) {
            Text("Logout", color = Color.White, fontSize = 16.sp)
        }
    }
}