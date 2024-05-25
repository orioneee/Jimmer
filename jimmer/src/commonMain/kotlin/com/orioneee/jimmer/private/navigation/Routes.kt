package com.orioneee.jimmer.private.navigation

sealed class Routes(val route: String) {
    data object MainScreen: Routes("main_screen")
    data object DeatilScreen: Routes("detail_screen")
}