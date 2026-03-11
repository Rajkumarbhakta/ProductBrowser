package com.rkexus.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.rkexus.ui.screens.product_details.ProductDetailsScreen
import com.rkexus.ui.screens.productlist.ProductListScreen
import com.rkexus.ui.screens.search.SearchScreen


@Composable
fun NavGraph(
    navController: NavHostController,
    startDestination: Routes,
    modifier: Modifier = Modifier,
){
    NavHost(
        modifier=modifier,
        navController = navController, startDestination = startDestination,){

        composable <Routes.ProductList>{
            ProductListScreen(
                navController = navController
            )
        }

        composable<Routes.ProductDetail> {
            ProductDetailsScreen(navController = navController)
        }

        composable<Routes.Search>{
            SearchScreen(navController = navController)
        }

    }
}