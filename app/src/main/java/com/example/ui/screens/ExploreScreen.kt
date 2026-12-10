package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ItemCondition
import com.example.data.model.ListingCategory
import com.example.data.model.ListingType
import com.example.data.model.SwapListing
import com.example.ui.components.SwapListingCard
import com.example.ui.viewmodel.ExploreFilterState
import com.example.ui.viewmodel.MarketplaceSort
import com.google.firebase.Timestamp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    listings: List<SwapListing>,
    savedIds: List<String>,
    filterState: ExploreFilterState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (ListingCategory?) -> Unit,
    onSelectType: (ListingType?) -> Unit,
    onSelectCondition: (String?) -> Unit,
    onLocationChange: (String) -> Unit,
    onToggleSavedOnly: () -> Unit,
    onSetSort: (MarketplaceSort) -> Unit,
    onClearFilters: () -> Unit,
    onToggleSave: (String) -> Unit,
    onListingClick: (String) -> Unit,
    onViewMatchesClick: () -> Unit
) {
    var showFilterSheet by remember { mutableStateOf(false) }

    val filteredListings by remember(listings, filterState, savedIds) {
        derivedStateOf {
            val q = filterState.query.trim()
            val loc = filterState.locationFilter.trim()
            val base = listings.filter { item ->
                val matchesQuery = q.isEmpty() ||
                    item.title.contains(q, ignoreCase = true) ||
                    item.description.contains(q, ignoreCase = true) ||
                    item.lookingFor.contains(q, ignoreCase = true) ||
                    item.ownerName.contains(q, ignoreCase = true) ||
                    item.location.contains(q, ignoreCase = true)
                val matchesCat = filterState.selectedCategory == null ||
                    item.category.equals(filterState.selectedCategory.displayName, ignoreCase = true)
                val matchesType = filterState.selectedType == null ||
                    item.typeEnum == filterState.selectedType
                val matchesCond = filterState.selectedCondition == null ||
                    item.condition.equals(filterState.selectedCondition, ignoreCase = true)
                val matchesLoc = loc.isEmpty() || item.location.contains(loc, ignoreCase = true)
                val matchesSaved = !filterState.savedOnly || item.id in savedIds

                matchesQuery && matchesCat && matchesType && matchesCond && matchesLoc && matchesSaved
            }
            when (filterState.sort) {
                MarketplaceSort.RECENTLY_ADDED -> base.sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                MarketplaceSort.MOST_POPULAR -> base.sortedByDescending { it.popularScore }
            }
        }
    }

    val activeFilterCount = listOfNotNull(
        filterState.selectedType,
        filterState.selectedCondition,
        filterState.locationFilter.takeIf { it.isNotBlank() }
    ).size + if (filterState.sort == MarketplaceSort.MOST_POPULAR) 1 else 0

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val columns = when {
            maxWidth >= 920.dp -> 3
            maxWidth >= 600.dp -> 2
            else -> 1
        }
        val chunkedRows = remember(filteredListings, columns) {
            filteredListings.chunked(columns)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 1040.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Explore Marketplace",
                                style = MaterialTheme.typography.headlineLarge
                            )
                            Text(
                                text = "${filteredListings.size} money-free exchanges available",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = onViewMatchesClick,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("explore_matches_button")
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Matches")
                        }
                    }

                    // Search + Filter + Saved row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = filterState.query,
                            onValueChange = onQueryChange,
                            placeholder = { Text("Search goods, skills, wants...") },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            trailingIcon = {
                                if (filterState.query.isNotEmpty()) {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("explore_search_input")
                        )
                        OutlinedButton(
                            onClick = { showFilterSheet = true },
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("explore_filter_button"),
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Filled.FilterList, contentDescription = "Filter listings")
                            if (activeFilterCount > 0) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("($activeFilterCount)")
                            }
                        }
                        IconButton(
                            onClick = onToggleSavedOnly,
                            modifier = Modifier
                                .size(54.dp)
                                .testTag("explore_saved_toggle")
                        ) {
                            Icon(
                                imageVector = if (filterState.savedOnly) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Show saved listings",
                                tint = if (filterState.savedOnly) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Category chips
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            FilterChip(
                                selected = filterState.selectedCategory == null,
                                onClick = { onSelectCategory(null) },
                                label = { Text("All Categories") },
                                modifier = Modifier.testTag("filter_category_all")
                            )
                        }
                        items(ListingCategory.entries, key = { it.name }) { cat ->
                            FilterChip(
                                selected = filterState.selectedCategory == cat,
                                onClick = {
                                    onSelectCategory(if (filterState.selectedCategory == cat) null else cat)
                                },
                                leadingIcon = {
                                    Icon(cat.icon, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(cat.shortName) },
                                modifier = Modifier.testTag("filter_category_${cat.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (chunkedRows.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(vertical = 24.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SearchOff,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "No matching exchanges found",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Try widening your location, clearing category filters, or searching another keyword.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onClearFilters,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Reset All Filters")
                            }
                        }
                    }
                }
            } else {
                items(chunkedRows) { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 1040.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            SwapListingCard(
                                listing = item,
                                isSaved = item.id in savedIds,
                                onToggleSave = { onToggleSave(item.id) },
                                onViewDetails = { onListingClick(item.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Filter & Sort", style = MaterialTheme.typography.headlineSmall)
                    TextButton(onClick = onClearFilters) {
                        Text("Reset")
                    }
                }

                Text("Sort by", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MarketplaceSort.entries.forEach { sortOption ->
                        FilterChip(
                            selected = filterState.sort == sortOption,
                            onClick = { onSetSort(sortOption) },
                            label = { Text(sortOption.label) }
                        )
                    }
                }

                Text("Exchange type", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filterState.selectedType == null,
                        onClick = { onSelectType(null) },
                        label = { Text("All Types") }
                    )
                    ListingType.entries.forEach { type ->
                        FilterChip(
                            selected = filterState.selectedType == type,
                            onClick = { onSelectType(if (filterState.selectedType == type) null else type) },
                            label = { Text(type.label) }
                        )
                    }
                }

                Text("Item condition", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = filterState.selectedCondition == null,
                        onClick = { onSelectCondition(null) },
                        label = { Text("Any") }
                    )
                    ItemCondition.entries.forEach { cond ->
                        FilterChip(
                            selected = filterState.selectedCondition == cond.label,
                            onClick = {
                                onSelectCondition(if (filterState.selectedCondition == cond.label) null else cond.label)
                            },
                            label = { Text(cond.label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = filterState.locationFilter,
                    onValueChange = onLocationChange,
                    label = { Text("City or neighbourhood") },
                    placeholder = { Text("e.g., Bengaluru, Mumbai, Pune, Delhi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Apply Filters", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
