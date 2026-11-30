package com.example.nutriscan.ui.scan.ui_elements

import com.example.nutriscan.ui.scan.state_holder.ScanState

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nutriscan.R
import com.example.nutriscan.ui.components.EmptyView
import com.example.nutriscan.ui.components.ErrorView
import com.example.nutriscan.ui.components.ProductCard
import com.example.nutriscan.ui.components.ProductCardSkeleton
import com.example.nutriscan.ui.theme.PrimaryGreen
import kotlinx.coroutines.delay

/**
 * Écran de recherche manuelle de produits alimentaires via la base Open Food Facts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    state: ScanState,
    onSearchProducts: (String) -> Unit,
    onNavigateToProduct: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    onNavigateToScanHistory: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current
    var searchQuery by remember { mutableStateOf(state.searchQuery) }
    var lastImmediateQuery by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(searchQuery) {
        val trimmed = searchQuery.trim()
        if (lastImmediateQuery == trimmed) {
            lastImmediateQuery = null
            return@LaunchedEffect
        }
        if (trimmed.isEmpty()) {
            onSearchProducts("")
        } else if (trimmed.length >= 2 && searchQuery != state.searchQuery) {
            delay(400)
            onSearchProducts(trimmed)
        }
    }

    val quickSuggestions = listOf(
        "Flocons d'avoine",
        "Chocolat noir 85%",
        "Pain complet",
        "Amandes",
        "Yaourt grec",
        "Lentilles corail",
        "Huile d'olive"
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.search_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToScanHistory) {
                        Icon(
                            imageVector = Icons.Default.History,
                            contentDescription = stringResource(R.string.scanned_products_title)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            // Barre de recherche avec icône et bouton effacer
            OutlinedTextField(
                value = searchQuery,
                onValueChange = {
                    searchQuery = it
                },
                placeholder = { Text(stringResource(R.string.search_placeholder)) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = stringResource(R.string.search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = {
                            lastImmediateQuery = ""
                            searchQuery = ""
                            onSearchProducts("")
                        }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = null
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PrimaryGreen,
                    unfocusedBorderColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        focusManager.clearFocus()
                        lastImmediateQuery = searchQuery.trim()
                        onSearchProducts(searchQuery.trim())
                    }
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Suggestions de recherche rapides
            if (searchQuery.isBlank() && state.searchResults.isEmpty()) {
                Text(
                    text = stringResource(R.string.popular_suggestions),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(quickSuggestions) { suggestion ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                lastImmediateQuery = suggestion
                                searchQuery = suggestion
                                onSearchProducts(suggestion)
                            },
                            label = { Text(suggestion, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Zone de résultats
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when {
                    state.isSearching -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(5) {
                                ProductCardSkeleton()
                            }
                        }
                    }
                    state.error != null -> {
                        ErrorView(
                            message = state.error,
                            onRetry = { onSearchProducts(searchQuery) }
                        )
                    }
                    searchQuery.isNotBlank() && state.searchResults.isEmpty() -> {
                        EmptyView(
                            title = stringResource(R.string.no_product_found),
                            subtitle = stringResource(R.string.no_product_found_sub),
                            icon = Icons.Default.Search
                        )
                    }
                    searchQuery.isBlank() && state.searchResults.isEmpty() -> {
                        if (state.scanHistory.isNotEmpty()) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Text(
                                        text = stringResource(R.string.recent_scans_title, state.scanHistory.size),
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                items(state.scanHistory.take(5), key = { it.barcode }) { product ->
                                    ProductCard(
                                        product = product,
                                        onClick = { onNavigateToProduct(product.barcode) },
                                        matchedAllergens = state.historyAllergenAlertsByBarcode[product.barcode].orEmpty()
                                    )
                                }
                            }
                        } else {
                            EmptyView(
                                title = stringResource(R.string.search_empty_title),
                                subtitle = stringResource(R.string.search_empty_sub),
                                icon = Icons.Default.Fastfood
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(state.searchResults) { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onNavigateToProduct(product.barcode) },
                                    matchedAllergens = state.searchAllergenAlertsByBarcode[product.barcode].orEmpty()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
