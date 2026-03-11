package com.rkexus.ui.screens.productlist

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import app.cash.paging.LoadStateError
import app.cash.paging.LoadStateLoading
import app.cash.paging.LoadStateNotLoading
import app.cash.paging.compose.LazyPagingItems
import app.cash.paging.compose.collectAsLazyPagingItems
import coil3.compose.SubcomposeAsyncImage
import com.rkexus.models.Products
import com.rkexus.navigation.Routes
import com.rkexus.ui.composable.shimmerBrush
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import productbrowser.sharedui.generated.resources.Res
import productbrowser.sharedui.generated.resources.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductListScreen(
    navController: NavHostController,
    viewModel: ProductListViewModel = koinViewModel()
) {

    val categories by viewModel.categoryList.collectAsStateWithLifecycle()
    val products = viewModel.productList.collectAsLazyPagingItems()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()


    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(Res.string.app_name),
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            SearchBar{
                navController.navigate(Routes.Search)
            }
            when{
                categories.data!=null ->{
                    CategoryTabs(categories = categories.data!!, selectedCategory = selectedCategory){
                        viewModel.changeCategory(it)
                    }
                }
            }
            ProductGrid(products){product->
                product.id?.let {
                    navController.navigate(Routes.ProductDetail(it))
                }
            }
        }
    }
}


@Composable
private fun SearchBar(
    onclick:()-> Unit
) {
    var searchText by remember { mutableStateOf("") }
    Box(modifier = Modifier
        .padding(16.dp)
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .clickable{
            onclick()
        }
        .background(MaterialTheme.colorScheme.secondaryContainer,)
        ) {

        Row(
            modifier = Modifier.padding(15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(imageVector = Icons.Default.Search, contentDescription = stringResource(Res.string.search), tint = Color.Gray)
            Text(stringResource(Res.string.search_products_hint), color = Color.Gray, fontSize = 14.sp)
        }
    }
}

// Helper to format string "mobile-accessories" -> "Mobile Accessories"
private fun String.formatCategoryName(): String {
    return this.split("-").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

@Composable
private fun CategoryTabs(
    categories: List<String>,
    selectedCategory: String,
    onSelectionChange:(String)-> Unit
) {

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(bottom = 16.dp)
    ) {
        items(listOf("All")+categories) { category ->
            val isSelected = category == selectedCategory
            val displayCategory = if (category == "All") "All" else category.formatCategoryName()
            
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,)
                    .border(
                        width = 1.dp, color = if (isSelected) Color.Transparent else Color(0xFFE5E7EB), shape = CircleShape
                    )
                    .clickable { onSelectionChange(category) }
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = displayCategory,
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


@Composable
fun ShimmerProductCard() {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
        modifier = Modifier.fillMaxWidth().height(290.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(shimmerBrush())
            )
            Column(
                modifier = Modifier.padding(12.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .background(shimmerBrush(), RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.5f)
                            .height(16.dp)
                            .background(shimmerBrush(), RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.3f)
                            .height(12.dp)
                            .background(shimmerBrush(), RoundedCornerShape(4.dp))
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(20.dp)
                            .background(shimmerBrush(), RoundedCornerShape(4.dp))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.2f)
                            .height(12.dp)
                            .background(shimmerBrush(), RoundedCornerShape(4.dp))
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(16.dp)
                            .background(shimmerBrush(), RoundedCornerShape(50))
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductGrid(
    productList: LazyPagingItems<Products>,
    onProductClick: (Products) -> Unit
) {


    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (productList.loadState.refresh is LoadStateLoading && productList.itemCount == 0) {
            items(6) {
                ShimmerProductCard()
            }
        } else {
            items(count = productList.itemCount) { index ->
                productList[index]?.let { product ->
                    ProductCard(product = product,onProductClick=onProductClick)
                }
            }
        }

        productList.loadState.apply {
            when {
                refresh is LoadStateNotLoading && productList.itemCount < 9 && productList.itemCount > 0 -> {
                    item(
                        span = { GridItemSpan(2) }
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(Res.string.no_more_items),
                                modifier = Modifier.align(Alignment.Center),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                append is LoadStateLoading -> {
                    item {
                        ShimmerProductCard()
                    }
                    item {
                        ShimmerProductCard()
                    }
                }

                refresh is LoadStateError -> {
                    item(
                        span = { GridItemSpan(8) }
                    ) {
                        ErrorView(
                            message = stringResource(Res.string.something_went_wrong),
                            onClickRetry = { productList.retry() },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                append is LoadStateError -> {
                    item(
                        span = { GridItemSpan(8) }
                    ) {
                        ErrorView(
                            message = stringResource(Res.string.something_went_wrong),
                            onClickRetry = { productList.retry() },
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ErrorView(message: String, onClickRetry: () -> Unit, modifier: Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, color = Color.Red)
            OutlinedButton(
                onClick = onClickRetry,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(Res.string.try_again))
            }
        }
    }
}

@Composable
private fun ProductCard(
    product: Products,
    onProductClick: (Products) -> Unit
                        ) {
    Card(
        onClick = {onProductClick(product)},
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF3F4F6)),
        modifier = Modifier.fillMaxWidth().height(290.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                if (product.thumbnail!=null){
                    SubcomposeAsyncImage(
                        model = product.thumbnail,
                        contentDescription = product.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color(0xFFE5E7EB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(stringResource(Res.string.image), color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    )
                }else{
                    Box(
                        modifier = Modifier.fillMaxSize().background(Color(0xFFE5E7EB)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(stringResource(Res.string.image), color = Color.Gray, fontSize = 12.sp)
                    }
                }

                if (product.discountPercentage != null) {
                    Box(
                        modifier = Modifier
                            .padding(8.dp)
                            .background(Color.Red, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${product.discountPercentage}% OFF",
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(12.dp).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Column {
                    Text(
                        text = product.title?:"",
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    product.brand?.let {
                        Text(
                            text = product.brand,
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                Column {
                    Text(
                        text = "$${product.price ?: 0.0}",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    product.rating?.let {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = stringResource(Res.string.rating),
                                tint = Color(0xFFFACC15),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "${product.rating}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    product.stock?.let {
                        val stockStatus = if (product.stock > 0) stringResource(Res.string.in_stock) else stringResource(Res.string.low_stock)
                        val stockBgColor = if (product.stock > 0) Color(0xFFDCFCE7) else Color(0xFFFFEDD5)
                        val stockTextColor = if (product.stock > 0) Color(0xFF15803D) else Color(0xFFC2410C)

                        Box(
                            modifier = Modifier
                                .padding(top = 8.dp)
                                .background(stockBgColor, RoundedCornerShape(50))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = stockStatus,
                                style = MaterialTheme.typography.labelSmall,
                                color = stockTextColor
                            )
                        }
                    }

                }
            }
        }
    }
}
