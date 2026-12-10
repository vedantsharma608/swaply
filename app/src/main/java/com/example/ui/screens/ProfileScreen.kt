package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExchangeReview
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.data.model.UserAccount
import com.example.ui.components.MemberAvatar
import com.example.ui.components.RatingSummaryRow
import com.example.ui.components.ReportSafetyDialog
import com.example.ui.components.SafetyReminderBanner
import com.example.ui.components.SwapListingCard
import com.example.ui.components.VerifiedEmailBadge

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    isOwnProfile: Boolean,
    account: UserAccount?,
    profile: PublicProfile,
    listings: List<SwapListing>,
    reviews: List<ExchangeReview>,
    savedIds: List<String>,
    onBack: (() -> Unit)? = null,
    onSaveProfileAndPrivacy: (
        displayName: String,
        neighborhood: String,
        bio: String,
        photoUri: String,
        interests: List<String>,
        skills: List<String>,
        exchangeCategories: List<String>,
        showNeighborhoodOnly: Boolean,
        hideOnlineStatus: Boolean,
        allowDirectMessages: Boolean
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onListingClick: (String) -> Unit,
    onToggleSave: (String) -> Unit,
    onReportUser: (reason: String, details: String) -> Unit = { _, _ -> },
    onSignOut: () -> Unit = {}
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var showEditDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    val memberReviews = remember(reviews, profile.userId) {
        reviews.filter { it.revieweeId == profile.userId }
    }
    val computedRating = remember(memberReviews, profile) {
        if (memberReviews.isNotEmpty()) {
            memberReviews.map { it.rating.toDouble() }.average()
        } else profile.ratingAvg
    }
    val computedReviewCount = remember(memberReviews, profile) {
        if (memberReviews.isNotEmpty()) memberReviews.size.toLong() else profile.reviewCount
    }

    val content: @Composable (PaddingValues) -> Unit = { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Identity Header Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MemberAvatar(
                                name = profile.displayName,
                                photoUri = profile.photoUri,
                                size = 72.dp,
                                verified = profile.verifiedEmail
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(profile.displayName, style = MaterialTheme.typography.headlineMedium)
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = profile.neighborhood.ifBlank { "India" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (profile.verifiedEmail) VerifiedEmailBadge()
                                    Text(
                                        text = "Member since ${profile.memberSinceLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (profile.bio.isNotBlank()) {
                            Text(profile.bio, style = MaterialTheme.typography.bodyMedium)
                        }

                        // Stats Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ProfileStatChip(
                                label = "Active Listings",
                                value = listings.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatChip(
                                label = "Completed Swaps",
                                value = profile.completedExchanges.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            ProfileStatChip(
                                label = "Rating",
                                value = "${String.format(java.util.Locale.ENGLISH, "%.1f", computedRating)} ★",
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (isOwnProfile) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { showEditDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("edit_profile_button")
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit Profile")
                                }
                                OutlinedButton(
                                    onClick = { showPrivacyDialog = true },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("privacy_settings_button")
                                ) {
                                    Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Safety & Privacy")
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { showReportDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Filled.Flag, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Report User")
                            }
                        }
                    }
                }
            }

            // Interests & Skills
            if (profile.interests.isNotEmpty() || profile.skills.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (profile.skills.isNotEmpty()) {
                                Text("Skills", style = MaterialTheme.typography.titleSmall)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    profile.skills.forEach { skill ->
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(999.dp)) {
                                            Text(skill, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                        }
                                    }
                                }
                            }
                            if (profile.interests.isNotEmpty()) {
                                Text("Interests", style = MaterialTheme.typography.titleSmall)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    profile.interests.forEach { interest ->
                                        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(999.dp)) {
                                            Text(interest, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Active Listings
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isOwnProfile) "Your Active Listings (${listings.size})" else "${profile.displayName}'s Listings",
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            if (listings.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = "No active listings posted yet. Tap Create to share an item, skill, or service.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                items(listings, key = { "profile_listing_${it.id}" }) { listing ->
                    SwapListingCard(
                        listing = listing,
                        isSaved = listing.id in savedIds,
                        onToggleSave = { onToggleSave(listing.id) },
                        onViewDetails = { onListingClick(listing.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                    )
                }
            }

            // Ratings & Reviews
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Ratings & Reviews", style = MaterialTheme.typography.headlineSmall)
                        RatingSummaryRow(computedRating, computedReviewCount)
                    }
                    if (memberReviews.isEmpty()) {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = "Reviews from completed exchanges will appear here.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
            }

            items(memberReviews, key = { it.id }) { rev ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 840.dp),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(rev.reviewerName, style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${rev.rating}/5", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(rev.comment, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            if (isOwnProfile) {
                item {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .height(50.dp)
                            .testTag("sign_out_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                }
            }
        }
    }

    if (onBack != null) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(profile.displayName) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
            content = content
        )
    } else {
        Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
            content(PaddingValues(0.dp))
        }
    }

    if (showEditDialog && isOwnProfile) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, hood, bioText, photoUri, interests, skills ->
                showEditDialog = false
                onSaveProfileAndPrivacy(
                    name,
                    hood,
                    bioText,
                    photoUri,
                    interests,
                    skills,
                    profile.exchangeCategories,
                    account?.showNeighborhoodOnly ?: true,
                    account?.hideOnlineStatus ?: false,
                    account?.allowDirectMessages ?: true
                )
            }
        )
    }

    if (showPrivacyDialog && isOwnProfile) {
        PrivacySafetyDialog(
            account = account,
            onDismiss = { showPrivacyDialog = false },
            onSave = { hoodOnly, hideOnline, allowDms ->
                showPrivacyDialog = false
                onSaveProfileAndPrivacy(
                    profile.displayName,
                    profile.neighborhood,
                    profile.bio,
                    profile.photoUri,
                    profile.interests,
                    profile.skills,
                    profile.exchangeCategories,
                    hoodOnly,
                    hideOnline,
                    allowDms
                )
            }
        )
    }

    if (showReportDialog) {
        ReportSafetyDialog(
            targetTypeLabel = "User",
            targetTitle = profile.displayName,
            onDismiss = { showReportDialog = false },
            onSubmitReport = { reason, details ->
                showReportDialog = false
                onReportUser(reason, details)
            }
        )
    }
}

@Composable
private fun ProfileStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.background,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun EditProfileDialog(
    profile: PublicProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, List<String>, List<String>) -> Unit
) {
    var name by remember { mutableStateOf(profile.displayName) }
    var hood by remember { mutableStateOf(profile.neighborhood) }
    var bio by remember { mutableStateOf(profile.bio) }
    var photoUri by remember { mutableStateOf(profile.photoUri) }
    var interestsText by remember { mutableStateOf(profile.interests.joinToString(", ")) }
    var skillsText by remember { mutableStateOf(profile.skills.joinToString(", ")) }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) photoUri = uri.toString() }
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MemberAvatar(name = name.ifBlank { "S" }, photoUri = photoUri, size = 50.dp)
                    OutlinedButton(onClick = {
                        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }) {
                        Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Change Photo")
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = hood, onValueChange = { hood = it }, label = { Text("Neighbourhood / City") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = skillsText, onValueChange = { skillsText = it }, label = { Text("Skills (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = interestsText, onValueChange = { interestsText = it }, label = { Text("Interests (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    name.trim().ifEmpty { profile.displayName },
                    hood.trim(),
                    bio.trim(),
                    photoUri,
                    interestsText.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                    skillsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                )
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PrivacySafetyDialog(
    account: UserAccount?,
    onDismiss: () -> Unit,
    onSave: (Boolean, Boolean, Boolean) -> Unit
) {
    var hoodOnly by remember { mutableStateOf(account?.showNeighborhoodOnly ?: true) }
    var hideOnline by remember { mutableStateOf(account?.hideOnlineStatus ?: false) }
    var allowDms by remember { mutableStateOf(account?.allowDirectMessages ?: true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trust, Safety & Privacy") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SafetyReminderBanner(compact = false)
                Text(
                    text = "Your email (${account?.email ?: "verified"}) is kept private and never displayed publicly.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Neighbourhood-only location", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Hide exact address on listings", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = hoodOnly, onCheckedChange = { hoodOnly = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Hide online status", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Browse privately", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = hideOnline, onCheckedChange = { hideOnline = it })
                }
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Allow direct messages", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Text("Let verified members message you", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = allowDms, onCheckedChange = { allowDms = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(hoodOnly, hideOnline, allowDms) }) { Text("Save Privacy") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
