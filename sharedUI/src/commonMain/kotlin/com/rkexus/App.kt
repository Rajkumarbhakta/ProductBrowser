package com.rkexus

import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.rkexus.navigation.NavGraph
import com.rkexus.navigation.Routes
import com.rkexus.ui.theme.AppTheme

@Preview
@Composable
fun App(
    navController: NavHostController = rememberNavController()
) = AppTheme(
    darkTheme = false
) {
    Surface {
        NavGraph(navController = navController, startDestination = Routes.ProductList)
    }
}
