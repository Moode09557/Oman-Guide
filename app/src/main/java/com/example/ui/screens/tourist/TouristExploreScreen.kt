package com.example.ui.screens.tourist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.*
import com.example.ui.components.TourCard
import com.example.ui.theme.OmanGreenPrimary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TouristExploreScreen(
    tours: List<Tour>,
    favoriteIds: Set<String>,
    searchQuery: String,
    selectedCategory: TourCategory,
    selectedGovernorate: OmanGovernorate,
    currentLanguage: AppLanguage,
    onSearchChange: (String) -> Unit,
    onCategoryChange: (TourCategory) -> Unit,
    onGovernorateChange: (OmanGovernorate) -> Unit,
    onTourClick: (Tour) -> Unit,
    onToggleFavorite: (String) -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tourist_explore_screen")
    ) {
        // Search bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("explore_search_input"),
            placeholder = {
                Text(
                    text = if (isAr) "ابحث عن جولة، نشاط، أو ولاية عمانية..." else "Search tours, activities or locations..."
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = OmanGreenPrimary
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            shape = RoundedCornerShape(12.dp),
            singleLine = true
        )

        // Category Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(TourCategory.values()) { category ->
                FilterChip(
                    selected = category == selectedCategory,
                    onClick = { onCategoryChange(category) },
                    label = {
                        Text(
                            text = if (isAr) category.labelAr else category.labelEn,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    modifier = Modifier.testTag("chip_cat_${category.name.lowercase()}")
                )
            }
        }

        // Governorate Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(OmanGovernorate.values()) { gov ->
                FilterChip(
                    selected = gov == selectedGovernorate,
                    onClick = { onGovernorateChange(gov) },
                    label = {
                        Text(
                            text = if (isAr) gov.labelAr else gov.labelEn,
                            style = MaterialTheme.typography.labelSmall
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                    },
                    modifier = Modifier.testTag("chip_gov_${gov.name.lowercase()}")
                )
            }
        }

        // Results Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAr) "الجولات المتاحة (${tours.size})" else "Available Tours (${tours.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (selectedCategory != TourCategory.ALL || selectedGovernorate != OmanGovernorate.ALL || searchQuery.isNotEmpty()) {
                TextButton(
                    onClick = {
                        onSearchChange("")
                        onCategoryChange(TourCategory.ALL)
                        onGovernorateChange(OmanGovernorate.ALL)
                    }
                ) {
                    Text(
                        text = if (isAr) "إعادة تعيين" else "Reset Filters",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Tours List or Empty State
        if (tours.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SearchOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = if (isAr) "لا توجد نتائج مطابقة لبحثك" else "No matching tours found",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isAr) "جرب تغيير كلمات البحث أو تصفية المحافظات" else "Try clearing filters or searching another keyword",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(tours) { tour ->
                    TourCard(
                        tour = tour,
                        isFavorite = favoriteIds.contains(tour.id),
                        currentLanguage = currentLanguage,
                        onTourClick = onTourClick,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }
    }
}
