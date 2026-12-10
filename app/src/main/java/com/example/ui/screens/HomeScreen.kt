package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExchangeProposal
import com.example.data.model.ExchangeStatus
import com.example.data.model.ListingCategory
import com.example.data.model.PerfectMatch
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.data.model.UserAccount
import com.example.data.seed.SampleMarketplaceData
import com.example.ui.components.ExchangeStatusBadge
import com.example.ui.components.MemberAvatar
import com.example.ui.components.RatingSummaryRow
import com.example.ui.components.SwapListingCard
import com.example.ui.components.SwaplyWordmark
import com.example.ui.components.ZeroMoneyPill

@Composable
fun HomeScreen(
    account: UserAccount?,
    listings: List<SwapListing>,
    exchanges: List<ExchangeProposal>,
    communityProfiles: List<PublicProfile>,
    perfectMatches: List<PerfectMatch>,
    savedIds: List<String>,
    onSearchSubmit: (String) -> Unit,
    onCategoryClick: (ListingCategory) -> Unit,
    onCreateListingClick: () -> Unit,
    onExploreAllClick: () -> Unit,
    onViewMatchesClick: () -> Unit,
    onOpenExchangesClick: () -> Unit,
    onListingClick: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onOpenUserProfile: (PublicProfile) -> Unit
) {
    val firstName = account?.displayName?.trim()?.substringBefore(" ")?.ifEmpty { "Swapper" } ?: "Swapper"
    val userNeighborhood = account?.neighborhood?.ifBlank { "Bengaluru" } ?: "Bengaluru"
    val userCity = userNeighborhood.substringAfterLast(",").trim()

    var quickSearch by remember { mutableStateOf("") }

    val activeExchanges = remember(exchanges) {
        exchanges.filter {
            it.statusEnum in listOf(
                ExchangeStatus.PENDING,
                ExchangeStatus.ACCEPTED,
                ExchangeStatus.COUNTER_OFFER_RECEIVED,
                ExchangeStatus.CONFIRMED
            )
        }
    }

    val nearbyListings = remember(listings, userCity) {
        val local = listings.filter { it.location.contains(userCity, ignoreCase = true) }
        if (local.isNotEmpty()) local else listings.take(4)
    }

    val suggestedListings = remember(listings, account) {
        listings.filter { it.ownerId != account?.userId }.take(5)
    }

    val recentlyAdded = remember(listings) {
        listings.take(6)
    }

    val recommendedUsers = remember(communityProfiles, account) {
        communityProfiles.filter { it.userId != account?.userId }.take(6)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header + Welcome
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SwaplyWordmark()
                    ZeroMoneyPill()
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Namaste, $firstName",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Ready to trade something meaningful around $userNeighborhood?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Search bar + Quick Create action
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quickSearch,
                        onValueChange = { quickSearch = it },
                        placeholder = { Text("Search items, skills, services...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        trailingIcon = {
                            if (quickSearch.isNotBlank()) {
                                TextButton(onClick = { onSearchSubmit(quickSearch) }) {
                                    Text("Go")
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_search_input")
                    )
                    Button(
                        onClick = onCreateListingClick,
                        modifier = Modifier
                            .height(54.dp)
                            .testTag("home_quick_create_button"),
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 14.dp)
                    ) {
                        Icon(Icons.Filled.AddCircleOutline, contentDescription = "Create Listing")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("List")
                    }
                }
            }
        }

        // Active Exchange Requests Summary (if any)
        if (activeExchanges.isNotEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 960.dp)
                        .clickable(onClick = onOpenExchangesClick),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Active Exchange Requests (${activeExchanges.size})",
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = onOpenExchangesClick) {
                                Text("Manage")
                            }
                        }
                        activeExchanges.take(2).forEach { ex ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${ex.offeredListingTitle} ↔ ${ex.targetListingTitle}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "With ${if (ex.proposerId == account?.userId) ex.receiverName else ex.proposerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                ExchangeStatusBadge(ex.statusEnum)
                            }
                        }
                    }
                }
            }
        }

        // Perfect Matches Spotlight
        if (perfectMatches.isNotEmpty()) {
            item {
                val topMatch = perfectMatches.first()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 960.dp)
                        .testTag("home_perfect_matches_card")
                        .clickable(onClick = onViewMatchesClick),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text(
                                    text = "Perfect Matches",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.tertiary,
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Text(
                                    text = "${topMatch.compatibilityPercent}% Match",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "${topMatch.offerA.ownerName}'s ${topMatch.offerA.title} ↔ ${topMatch.offerB.ownerName}'s ${topMatch.offerB.title}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = topMatch.matchReason,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                        OutlinedButton(
                            onClick = onViewMatchesClick,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("Explore All ${perfectMatches.size} Matches", color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }
                }
            }
        }

        // Popular Categories
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Popular categories",
                    actionLabel = "See all",
                    onAction = onExploreAllClick
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(ListingCategory.entries, key = { it.name }) { category ->
                        Surface(
                            modifier = Modifier
                                .clickable { onCategoryClick(category) }
                                .testTag("home_category_${category.name.lowercase()}"),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(category.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text(category.shortName, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }

        // "People are offering" (Suggested exchanges)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "People are offering",
                    actionLabel = "Explore",
                    onAction = onExploreAllClick
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(suggestedListings, key = { "offer_${it.id}" }) { listing ->
                        SwapListingCard(
                            listing = listing,
                            isSaved = listing.id in savedIds,
                            onToggleSave = { onToggleSave(listing.id) },
                            onViewDetails = { onListingClick(listing.id) },
                            modifier = Modifier.width(268.dp)
                        )
                    }
                }
            }
        }

        // "People are looking for"
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "People are looking for",
                    actionLabel = "Matches",
                    onAction = onViewMatchesClick
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(SampleMarketplaceData.lookingForPrompts, key = { it.id }) { prompt ->
                        Card(
                            modifier = Modifier
                                .width(260.dp)
                                .clickable { onListingClick(prompt.relatedListingId) },
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(prompt.category.icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = prompt.requesterName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "Looking for: ${prompt.wantedItem}",
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = MaterialTheme.colorScheme.background,
                                    shape = MaterialTheme.shapes.small,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Offers: ${prompt.offeringInReturn}",
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = prompt.neighborhood,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Nearby exchange opportunities
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Nearby exchange opportunities",
                    actionLabel = "View all",
                    onAction = onExploreAllClick
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(nearbyListings, key = { "nearby_${it.id}" }) { listing ->
                        SwapListingCard(
                            listing = listing,
                            isSaved = listing.id in savedIds,
                            onToggleSave = { onToggleSave(listing.id) },
                            onViewDetails = { onListingClick(listing.id) },
                            modifier = Modifier.width(268.dp)
                        )
                    }
                }
            }
        }

        // Recently added listings
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader(
                    title = "Recently added",
                    actionLabel = "Explore",
                    onAction = onExploreAllClick
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recentlyAdded, key = { "recent_${it.id}" }) { listing ->
                        SwapListingCard(
                            listing = listing,
                            isSaved = listing.id in savedIds,
                            onToggleSave = { onToggleSave(listing.id) },
                            onViewDetails = { onListingClick(listing.id) },
                            modifier = Modifier.width(268.dp)
                        )
                    }
                }
            }
        }

        // Recommended users
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Recommended community swappers",
                    style = MaterialTheme.typography.headlineSmall
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommendedUsers, key = { it.userId }) { member ->
                        Card(
                            modifier = Modifier
                                .width(220.dp)
                                .clickable { onOpenUserProfile(member) },
                            shape = MaterialTheme.shapes.large,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MemberAvatar(
                                        name = member.displayName,
                                        photoUri = member.photoUri,
                                        size = 44.dp,
                                        verified = member.verifiedEmail
                                    )
                                    Column {
                                        Text(
                                            text = member.displayName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = member.neighborhood,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Text(
                                    text = member.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                RatingSummaryRow(member.ratingAvg, member.reviewCount)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(onClick = onAction) {
            Text(actionLabel)
        }
    }
}
