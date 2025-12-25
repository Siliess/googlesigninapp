package com.example.googlesigninapp.navigation

enum class Screen(val route: String) {
    SignIn("sign_in"),
    Message("message");

    companion object {
        fun fromRoute(route: String?): Screen =
            entries.firstOrNull { it.route == route } ?: SignIn
    }
}