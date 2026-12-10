package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ListingCategory
import com.example.data.model.UserAccount
import com.example.ui.components.MemberAvatar
import com.example.ui.components.SwaplyWordmark

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    account: UserAccount?,
    onComplete: (
        displayName: String,
        neighborhood: String,
        bio: String,
        photoUri: String,
        interests: List<String>,
        skills: List<String>,
        exchangeCategories: List<String>
    ) -> Unit
) {
    var displayName by remember(account) { mutableStateOf(account?.displayName ?: "") }
    var neighborhood by remember(account) {
        mutableStateOf(account?.neighborhood?.ifBlank { "Indiranagar, Bengaluru" } ?: "Indiranagar, Bengaluru")
    }
    var bio by remember(account) { mutableStateOf(account?.bio ?: "") }
    var photoUri by remember(account) { mutableStateOf(account?.photoUri ?: "") }
    var skillsInput by remember { mutableStateOf("Photography, Writing") }

    val selectedCategories = remember {
        mutableStateListOf(
            ListingCategory.BOOKS.displayName,
            ListingCategory.SKILLS.displayName
        )
    }

    val interestOptions = listOf(
        "Sustainable Living", "Fiction Books", "Indoor Plants", "Ceramics & Craft",
        "Acoustic Music", "Design & Art", "Tech & Gadgets", "Thrift Fashion"
    )
    val selectedInterests = remember { mutableStateListOf("Sustainable Living", "Fiction Books") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null) {
                photoUri = uri.toString()
            }
        }
    )

    var validationError by remember { mutableStateOf<String?>(null) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                SwaplyWordmark(showTagline = true)

                Text(
                    text = "Set up your barter profile",
                    style = MaterialTheme.typography.headlineLarge
                )
                Text(
                    text = "Tell your neighbourhood what you'd love to exchange. No prices, just meaningful trades.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Profile Photo & Basic Info
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            MemberAvatar(
                                name = displayName.ifBlank { "S" },
                                photoUri = photoUri,
                                size = 64.dp,
                                verified = true
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Profile Photo", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Pick a friendly photo (optional)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("onboarding_pick_photo_button")
                            ) {
                                Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Choose")
                            }
                        }

                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it; validationError = null },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_name_input")
                        )

                        OutlinedTextField(
                            value = neighborhood,
                            onValueChange = { neighborhood = it; validationError = null },
                            label = { Text("Neighbourhood / City") },
                            placeholder = { Text("e.g., Indiranagar, Bengaluru") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_location_input")
                        )

                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it },
                            label = { Text("Short Biography") },
                            placeholder = { Text("Share what you enjoy reading, crafting, or teaching...") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_bio_input")
                        )
                    }
                }

                // Multi-select categories: "What would you like to exchange?"
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "What would you like to exchange?",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Select all categories that interest you",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        ListingCategory.entries.forEach { category ->
                            val isSelected = category.displayName in selectedCategories
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isSelected) selectedCategories.remove(category.displayName)
                                        else selectedCategories.add(category.displayName)
                                        validationError = null
                                    }
                                    .testTag("onboarding_category_${category.name.lowercase()}"),
                                shape = MaterialTheme.shapes.small,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.background,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = category.icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = category.onboardingPrompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Interests & Skills
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Your interests", style = MaterialTheme.typography.titleMedium)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            interestOptions.forEach { interest ->
                                val picked = interest in selectedInterests
                                FilterChip(
                                    selected = picked,
                                    onClick = {
                                        if (picked) selectedInterests.remove(interest)
                                        else selectedInterests.add(interest)
                                    },
                                    label = { Text(interest) }
                                )
                            }
                        }

                        OutlinedTextField(
                            value = skillsInput,
                            onValueChange = { skillsInput = it },
                            label = { Text("Skills you can share (comma separated)") },
                            placeholder = { Text("e.g., Guitar, Figma, Pottery, Gardening") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("onboarding_skills_input")
                        )
                    }
                }

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        when {
                            displayName.trim().isEmpty() -> validationError = "Please enter your name."
                            neighborhood.trim().length < 2 -> validationError = "Please enter your neighbourhood or city."
                            selectedCategories.isEmpty() -> validationError = "Please select at least one exchange category."
                            else -> {
                                val parsedSkills = skillsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                                onComplete(
                                    displayName.trim(),
                                    neighborhood.trim(),
                                    bio.trim(),
                                    photoUri,
                                    selectedInterests.toList(),
                                    parsedSkills,
                                    selectedCategories.toList()
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("complete_onboarding_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Enter SWAPLY Marketplace", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
