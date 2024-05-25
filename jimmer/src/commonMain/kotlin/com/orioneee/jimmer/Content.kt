package com.orioneee.jimmer

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.orioneee.jimmer.private.navigation.NavClass


@Composable
fun JimmerContent(){
    val navHostController = rememberNavController()
    NavClass().Nav(navHostController)
}