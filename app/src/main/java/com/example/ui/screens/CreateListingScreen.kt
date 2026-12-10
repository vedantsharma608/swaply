package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Preview
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.ItemCondition
import com.example.data.model.ListingCategory
import com.example.data.model.ListingType
import com.example.data.model.SwapListing
import com.example.ui.components.SwapListingCard
import com.example.ui.components.ZeroMoneyPill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateListingScreen(
    defaultLocation: String,
    ownerName: String,
    editingListing: SwapListing? = null,
    onCancelEdit: () -> Unit = {},
    onPublish: (
        listingType: ListingType,
        title: String,
        description: String,
        category: String,
        condition: String,
        experienceLevel: String,
        availability: String,
        location: String,
        lookingFor: String,
        exchangePreferences: String,
        imageKey: String,
        photoUris: List<String>
    ) -> Unit
) {
    var listingType by remember(editingListing) {
        mutableStateOf(editingListing?.typeEnum ?: ListingType.PRODUCT)
    }
    var title by remember(editingListing) { mutableStateOf(editingListing?.title ?: "") }
    var description by remember(editingListing) { mutableStateOf(editingListing?.description ?: "") }
    var selectedCategory by remember(editingListing) {
        mutableStateOf(editingListing?.categoryEnum ?: ListingCategory.HOME)
    }
    var selectedCondition by remember(editingListing) {
        mutableStateOf(editingListing?.condition?.ifBlank { ItemCondition.LIKE_NEW.label } ?: ItemCondition.LIKE_NEW.label)
    }
    var experienceLevel by remember(editingListing) {
        mutableStateOf(editingListing?.experienceLevel?.ifBlank { "Intermediate" } ?: "Intermediate")
    }
    var availability by remember(editingListing) {
        mutableStateOf(editingListing?.availability ?: "")
    }
    var location by remember(editingListing) {
        mutableStateOf(editingListing?.location?.ifBlank { defaultLocation } ?: defaultLocation.ifBlank { "Indiranagar, Bengaluru" })
    }
    var lookingFor by remember(editingListing) { mutableStateOf(editingListing?.lookingFor ?: "") }
    var exchangePreferences by remember(editingListing) { mutableStateOf(editingListing?.exchangePreferences ?: "") }

    val photoUris = remember(editingListing) {
        mutableStateListOf<String>().apply {
            if (editingListing != null) addAll(editingListing.photoUris)
        }
    }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5),
        onResult = { uris ->
            uris.forEach { uri ->
                val str = uri.toString()
                if (str !in photoUris && photoUris.size < 5) {
                    photoUris.add(str)
                }
            }
        }
    )

    var showPreview by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val defaultImageKey = when (listingType) {
        ListingType.PRODUCT -> when (selectedCategory) {
            ListingCategory.CLOTHING -> "denim_jacket"
            ListingCategory.BOOKS -> "alchemist_book"
            ListingCategory.ART -> "ceramic_vase"
            ListingCategory.HOME -> "money_plant"
            else -> "study_table"
        }
        ListingType.SKILL -> "graphic_design"
        ListingType.SERVICE -> "photography_camera"
    }

    fun validate(): Boolean {
        return when {
            title.trim().length < 2 -> {
                validationError = "Please enter a clear title (at least 2 characters)."
                false
            }
            description.trim().length < 5 -> {
                validationError = "Please add a helpful description (at least 5 characters)."
                false
            }
            location.trim().length < 2 -> {
                validationError = "Please provide your neighbourhood or online availability."
                false
            }
            lookingFor.trim().length < 2 -> {
                validationError = "Please specify what you would like in exchange."
                false
            }
            else -> {
                validationError = null
                true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (editingListing == null) "Create a Listing" else "Edit Listing",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Offer an item, skill, or service for pure barter.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (editingListing != null) {
                    TextButton(onClick = onCancelEdit) {
                        Text("Cancel Edit")
                    }
                } else {
                    ZeroMoneyPill()
                }
            }

            // Segmented Option A / B / C
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ListingType.entries.forEachIndexed { index, type ->
                    SegmentedButton(
                        selected = listingType == type,
                        onClick = {
                            listingType = type
                            selectedCategory = when (type) {
                                ListingType.PRODUCT -> ListingCategory.HOME
                                ListingType.SKILL -> ListingCategory.SKILLS
                                ListingType.SERVICE -> ListingCategory.SERVICES
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = ListingType.entries.size),
                        modifier = Modifier.testTag("listing_type_${type.name.lowercase()}")
                    ) {
                        Text("${type.label} Exchange")
                    }
                }
            }

            // Photographs (Product + optional for Skill/Service)
            Card(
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
                        Column {
                            Text(
                                text = if (listingType == ListingType.PRODUCT) "Photographs (up to 5)" else "Cover Photo (optional)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = "Uses Android Photo Picker — no storage permission needed",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                multiPhotoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("pick_listing_photos_button")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Photos")
                        }
                    }

                    if (photoUris.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(photoUris, key = { it }) { uri ->
                                Box(modifier = Modifier.size(92.dp)) {
                                    AsyncImage(
                                        model = uri,
                                        contentDescription = "Selected photo",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(MaterialTheme.shapes.small),
                                        contentScale = ContentScale.Crop
                                    )
                                    IconButton(
                                        onClick = { photoUris.remove(uri) },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f))
                                    ) {
                                        Icon(Icons.Filled.Close, contentDescription = "Remove photo", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Form Fields Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val titleLabel = when (listingType) {
                        ListingType.PRODUCT -> "Item Title"
                        ListingType.SKILL -> "Skill Name"
                        ListingType.SERVICE -> "Service Title"
                    }
                    val descLabel = when (listingType) {
                        ListingType.PRODUCT -> "Item Description"
                        ListingType.SKILL -> "Description of the Skill"
                        ListingType.SERVICE -> "Service Description"
                    }
                    val returnLabel = when (listingType) {
                        ListingType.PRODUCT -> "What am I looking for in exchange?"
                        ListingType.SKILL -> "What skill or knowledge would I like in return?"
                        ListingType.SERVICE -> "What service would I like in return?"
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it; validationError = null },
                        label = { Text(titleLabel) },
                        placeholder = {
                            Text(
                                when (listingType) {
                                    ListingType.PRODUCT -> "e.g., Denim Jacket"
                                    ListingType.SKILL -> "e.g., Graphic Design Skills"
                                    ListingType.SERVICE -> "e.g., Portrait Photography Services"
                                }
                            )
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_title_input")
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it; validationError = null },
                        label = { Text(descLabel) },
                        minLines = 3,
                        maxLines = 5,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_description_input")
                    )

                    if (listingType != ListingType.SKILL) {
                        Text("Category", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ListingCategory.entries.forEach { cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = { selectedCategory = cat },
                                    label = { Text(cat.shortName) }
                                )
                            }
                        }
                    }

                    if (listingType == ListingType.PRODUCT) {
                        Text("Item Condition", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ItemCondition.entries.forEach { cond ->
                                FilterChip(
                                    selected = selectedCondition == cond.label,
                                    onClick = { selectedCondition = cond.label },
                                    label = { Text(cond.label) }
                                )
                            }
                        }
                    }

                    if (listingType == ListingType.SKILL) {
                        Text("Experience Level", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Beginner", "Intermediate", "Advanced", "Expert").forEach { level ->
                                FilterChip(
                                    selected = experienceLevel == level,
                                    onClick = { experienceLevel = level },
                                    label = { Text(level) }
                                )
                            }
                        }
                    }

                    if (listingType != ListingType.PRODUCT) {
                        OutlinedTextField(
                            value = availability,
                            onValueChange = { availability = it },
                            label = { Text("Availability") },
                            placeholder = { Text("e.g., Weekends 9 AM – 1 PM or Online") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_availability_input")
                        )
                    }

                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it; validationError = null },
                        label = {
                            Text(if (listingType == ListingType.SKILL) "Location or Online Availability" else "Location / Neighbourhood")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_location_input")
                    )

                    OutlinedTextField(
                        value = lookingFor,
                        onValueChange = { lookingFor = it; validationError = null },
                        label = { Text(returnLabel) },
                        placeholder = { Text("e.g., Guitar lessons, fiction books, indoor plants...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("create_looking_for_input")
                    )

                    if (listingType == ListingType.PRODUCT) {
                        OutlinedTextField(
                            value = exchangePreferences,
                            onValueChange = { exchangePreferences = it },
                            label = { Text("Additional exchange preferences (optional)") },
                            placeholder = { Text("e.g., Happy to meet at Indiranagar metro café") },
                            minLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("create_preferences_input")
                        )
                    }
                }
            }

            if (validationError != null) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { if (validate()) showPreview = true },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("preview_listing_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Filled.Preview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Preview")
                }

                Button(
                    onClick = {
                        if (validate()) {
                            onPublish(
                                listingType,
                                title.trim(),
                                description.trim(),
                                selectedCategory.displayName,
                                if (listingType == ListingType.PRODUCT) selectedCondition else "",
                                if (listingType == ListingType.SKILL) experienceLevel else "",
                                availability.trim(),
                                location.trim(),
                                lookingFor.trim(),
                                exchangePreferences.trim(),
                                defaultImageKey,
                                photoUris.toList()
                            )
                            if (editingListing == null) {
                                title = ""
                                description = ""
                                lookingFor = ""
                                exchangePreferences = ""
                                availability = ""
                                photoUris.clear()
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("publish_listing_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(if (editingListing == null) "Publish Listing" else "Save Changes")
                }
            }
        }
    }

    if (showPreview) {
        val previewListing = SwapListing(
            id = "preview",
            ownerId = "preview",
            ownerName = ownerName,
            ownerVerified = true,
            listingType = listingType.wireValue,
            title = title.trim(),
            description = description.trim(),
            category = selectedCategory.displayName,
            condition = if (listingType == ListingType.PRODUCT) selectedCondition else "",
            experienceLevel = if (listingType == ListingType.SKILL) experienceLevel else "",
            availability = availability.trim(),
            location = location.trim(),
            lookingFor = lookingFor.trim(),
            exchangePreferences = exchangePreferences.trim(),
            imageKey = defaultImageKey,
            photoUris = photoUris.toList()
        )
        AlertDialog(
            onDismissRequest = { showPreview = false },
            title = { Text("Listing Preview") },
            text = {
                SwapListingCard(
                    listing = previewListing,
                    isSaved = false,
                    onToggleSave = {},
                    onViewDetails = {}
                )
            },
            confirmButton = {
                Button(onClick = {
                    showPreview = false
                    onPublish(
                        listingType,
                        title.trim(),
                        description.trim(),
                        selectedCategory.displayName,
                        if (listingType == ListingType.PRODUCT) selectedCondition else "",
                        if (listingType == ListingType.SKILL) experienceLevel else "",
                        availability.trim(),
                        location.trim(),
                        lookingFor.trim(),
                        exchangePreferences.trim(),
                        defaultImageKey,
                        photoUris.toList()
                    )
                }) {
                    Text(if (editingListing == null) "Publish Now" else "Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPreview = false }) { Text("Edit") }
            }
        )
    }
}
