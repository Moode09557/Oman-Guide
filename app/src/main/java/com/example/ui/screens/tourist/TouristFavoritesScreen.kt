package com.example.ui.screens.tourist

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Tour
import com.example.ui.components.TourCard
import com.example.ui.theme.OmanGreenPrimary

@Composable
fun TouristFavoritesScreen(
    tours: List<Tour>,
    favoriteIds: Set<String>,
    currentLanguage: AppLanguage,
    onTourClick: (Tour) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onExploreTours: () -> Unit
) {
    val isAr = currentLanguage == AppLanguage.ARABIC
    val favoriteTours = tours.filter { favoriteIds.contains(it.id) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("tourist_favorites_screen")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isAr) "الجولات المحفوظة في المفضلة" else "Saved Experiences",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            )
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "${favoriteTours.size}",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        if (favoriteTours.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.BookmarkBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = if (isAr) "لم تحفظ أي جولة سياحية بعد" else "No saved tours yet",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = if (isAr) "اضغط على أيقونة الإشارة المرجعية في أي جولة لحفظها هنا" else "Tap the bookmark icon on any tour to save it for later",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onExploreTours,
                        colors = ButtonDefaults.buttonColors(containerColor = OmanGreenPrimary)
                    ) {
                        Text(if (isAr) "استكشف جولات عمان" else "Explore Tours")
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(favoriteTours) { tour ->
                    TourCard(
                        tour = tour,
                        isFavorite = true,
                        currentLanguage = currentLanguage,
                        onTourClick = onTourClick,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }
    }
}
