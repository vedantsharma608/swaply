package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.ListingType
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.ui.components.MemberAvatar
import com.example.ui.components.ProposeExchangeDialog
import com.example.ui.components.RatingSummaryRow
import com.example.ui.components.ReportSafetyDialog
import com.example.ui.components.SafetyReminderBanner
import com.example.ui.components.SwapListingCard
import com.example.ui.components.SwaplyListingImage
import com.example.ui.components.VerifiedEmailBadge
import com.example.ui.components.ZeroMoneyPill

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListingDetailScreen(
    listing: SwapListing,
    ownerProfile: PublicProfile?,
    currentUserId: String,
    myActiveListings: List<SwapListing>,
    relatedListings: List<SwapListing>,
    savedIds: List<String>,
    onBack: () -> Unit,
    onToggleSave: (String) -> Unit,
    onProposeExchange: (
        offeredListingId: String,
        offeredTitle: String,
        offeredDescription: String,
        personalMessage: String
    ) -> Unit,
    onMessageOwner: () -> Unit,
    onEditListing: () -> Unit,
    onDeleteListing: () -> Unit,
    onReport: (targetType: String, targetId: String, targetTitle: String, reason: String, details: String) -> Unit,
    onRelatedClick: (String) -> Unit,
    onOwnerProfileClick: (PublicProfile) -> Unit
) {
    BackHandler(onBack = onBack)

    val isOwner = listing.ownerId == currentUserId
    val isSaved = listing.id in savedIds

    var showProposeDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Listing Details", maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onToggleSave(listing.id) },
                        modifier = Modifier.testTag("detail_save_button")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isSaved) "Remove from saved" else "Save listing",
                            tint = if (isSaved) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (!isOwner) {
                        IconButton(
                            onClick = { showReportDialog = "LISTING" to listing.title },
                            modifier = Modifier.testTag("detail_report_button")
                        ) {
                            Icon(Icons.Filled.Flag, contentDescription = "Report listing")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 840.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Hero Image & Optional Gallery
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(260.dp)
                        ) {
                            SwaplyListingImage(
                                imageKey = listing.imageKey,
                                photoUris = listing.photoUris,
                                contentDescription = listing.title,
                                modifier = Modifier.fillMaxSize()
                            )
                            ZeroMoneyPill(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(12.dp)
                            )
                        }
                        if (listing.photoUris.size > 1) {
                            LazyRow(
                                contentPadding = PaddingValues(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(listing.photoUris) { uri ->
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Additional item photo",
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(MaterialTheme.shapes.small),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }
                }

                // Title & Chips
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = listing.category,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        val metaBadge = when {
                            listing.typeEnum == ListingType.PRODUCT && listing.condition.isNotBlank() -> "Condition: ${listing.condition}"
                            listing.typeEnum == ListingType.SKILL && listing.experienceLevel.isNotBlank() -> listing.experienceLevel
                            else -> listing.typeEnum.label
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text(
                                text = metaBadge,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.displayMedium
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(listing.location, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (listing.availability.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                Text(listing.availability, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                // Exchange Preferences Box
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "What ${listing.ownerName.substringBefore(" ")} wants in exchange",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                            )
                            Text(
                                text = listing.lookingFor,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (listing.exchangePreferences.isNotBlank()) {
                                Text(
                                    text = listing.exchangePreferences,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }

                // Description
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("About this ${listing.typeEnum.label.lowercase()}", style = MaterialTheme.typography.titleMedium)
                        Text(listing.description, style = MaterialTheme.typography.bodyLarge)
                    }
                }

                // Primary Actions
                if (isOwner) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = onEditListing,
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("edit_own_listing_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit Listing")
                        }
                        Button(
                            onClick = { showDeleteConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("delete_own_listing_button")
                        ) {
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showProposeDialog = true },
                            modifier = Modifier
                                .weight(1.25f)
                                .height(52.dp)
                                .testTag("propose_exchange_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Propose Exchange")
                        }
                        OutlinedButton(
                            onClick = onMessageOwner,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp)
                                .testTag("message_owner_button"),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Message")
                        }
                    }
                }

                // Owner Profile Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { if (ownerProfile != null) onOwnerProfileClick(ownerProfile) },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            MemberAvatar(
                                name = listing.ownerName,
                                photoUri = ownerProfile?.photoUri ?: "",
                                size = 52.dp,
                                verified = listing.ownerVerified
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(listing.ownerName, style = MaterialTheme.typography.titleMedium)
                                    if (listing.ownerVerified) VerifiedEmailBadge()
                                }
                                Text(
                                    text = ownerProfile?.neighborhood?.ifBlank { listing.location } ?: listing.location,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                RatingSummaryRow(
                                    ratingAvg = ownerProfile?.ratingAvg ?: 4.9,
                                    reviewCount = ownerProfile?.reviewCount ?: 8L
                                )
                            }
                        }
                        if (!isOwner) {
                            TextButton(
                                onClick = { showReportDialog = "USER" to listing.ownerName },
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Report User")
                            }
                        }
                    }
                }

                SafetyReminderBanner()

                // Related Listings
                if (relatedListings.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Related exchanges", style = MaterialTheme.typography.headlineSmall)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(relatedListings, key = { it.id }) { rel ->
                                SwapListingCard(
                                    listing = rel,
                                    isSaved = rel.id in savedIds,
                                    onToggleSave = { onToggleSave(rel.id) },
                                    onViewDetails = { onRelatedClick(rel.id) },
                                    modifier = Modifier.width(250.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showProposeDialog) {
        ProposeExchangeDialog(
            targetListing = listing,
            myActiveListings = myActiveListings,
            onDismiss = { showProposeDialog = false },
            onSubmit = { offeredId, offeredTitle, offeredDesc, msg ->
                showProposeDialog = false
                onProposeExchange(offeredId, offeredTitle, offeredDesc, msg)
            }
        )
    }

    showReportDialog?.let { (type, title) ->
        val targetId = if (type == "USER") listing.ownerId else listing.id
        ReportSafetyDialog(
            targetTypeLabel = if (type == "USER") "User" else "Listing",
            targetTitle = title,
            onDismiss = { showReportDialog = null },
            onSubmitReport = { reason, details ->
                showReportDialog = null
                onReport(type, targetId, title, reason, details)
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Listing?") },
            text = { Text("This will remove '${listing.title}' from SWAPLY.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteListing()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
