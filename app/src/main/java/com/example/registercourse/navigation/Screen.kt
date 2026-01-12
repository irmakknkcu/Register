package com.example.registercourse.navigation

sealed class Screen(val route: String) {
    object Registration : Screen("registration")
    object Verification : Screen("verification")
}
