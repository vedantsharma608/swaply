package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExchangeProposal
import com.example.data.model.SwapListing

@Composable
fun ProposeExchangeDialog(
    targetListing: SwapListing,
    myActiveListings: List<SwapListing>,
    onDismiss: () -> Unit,
    onSubmit: (
        offeredListingId: String,
        offeredTitle: String,
        offeredDescription: String,
        personalMessage: String
    ) -> Unit
) {
    var selectedListingId by remember(myActiveListings) {
        mutableStateOf(myActiveListings.firstOrNull()?.id ?: "custom_offer")
    }
    var customOfferTitle by remember { mutableStateOf("") }
    var offeredExplanation by remember(selectedListingId, myActiveListings) {
        val picked = myActiveListings.firstOrNull { it.id == selectedListingId }
        mutableStateOf(picked?.description ?: "")
    }
    var personalMessage by remember {
        mutableStateOf("Hi ${targetListing.ownerName.substringBefore(" ")}, I'd love to exchange for your ${targetListing.title}!")
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Propose an Exchange",
                style = MaterialTheme.typography.headlineSmall
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.background,
                    shape = MaterialTheme.shapes.small
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "You want",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${targetListing.title} (${targetListing.ownerName})",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Owner wants: ${targetListing.lookingFor}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "Select one of your active listings to offer",
                    style = MaterialTheme.typography.labelLarge
                )

                if (myActiveListings.isNotEmpty()) {
                    myActiveListings.forEach { myItem ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedListingId = myItem.id
                                    offeredExplanation = myItem.description
                                    validationError = null
                                },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(
                                1.dp,
                                if (selectedListingId == myItem.id) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            color = if (selectedListingId == myItem.id) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedListingId == myItem.id,
                                    onClick = {
                                        selectedListingId = myItem.id
                                        offeredExplanation = myItem.description
                                        validationError = null
                                    }
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = myItem.title,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        text = "${myItem.categoryEnum.shortName} • ${myItem.location}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            selectedListingId = "custom_offer"
                            offeredExplanation = ""
                        },
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(
                        1.dp,
                        if (selectedListingId == "custom_offer") MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedListingId == "custom_offer",
                            onClick = {
                                selectedListingId = "custom_offer"
                                offeredExplanation = ""
                            }
                        )
                        Text(
                            text = if (myActiveListings.isEmpty()) "Describe a direct item or skill offer" else "Or propose a different item/skill",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                if (selectedListingId == "custom_offer") {
                    OutlinedTextField(
                        value = customOfferTitle,
                        onValueChange = { customOfferTitle = it; validationError = null },
                        label = { Text("What are you offering?") },
                        placeholder = { Text("e.g., 4 Acoustic Guitar Lessons") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_offer_title_input")
                    )
                }

                OutlinedTextField(
                    value = offeredExplanation,
                    onValueChange = { offeredExplanation = it; validationError = null },
                    label = { Text("Explain what you're offering (condition / details)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("offer_explanation_input")
                )

                OutlinedTextField(
                    value = personalMessage,
                    onValueChange = { personalMessage = it; validationError = null },
                    label = { Text("Personal message") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("proposal_message_input")
                )

                if (validationError != null) {
                    Text(
                        text = validationError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val picked = myActiveListings.firstOrNull { it.id == selectedListingId }
                    val finalTitle = picked?.title ?: customOfferTitle.trim()
                    if (finalTitle.length < 2) {
                        validationError = "Please enter or select what you are offering."
                    } else if (offeredExplanation.trim().length < 2) {
                        validationError = "Please explain what you are offering."
                    } else if (personalMessage.trim().isEmpty()) {
                        validationError = "Please include a short personal note."
                    } else {
                        onSubmit(
                            picked?.id ?: "custom_offer",
                            finalTitle,
                            offeredExplanation.trim(),
                            personalMessage.trim()
                        )
                    }
                },
                modifier = Modifier.testTag("submit_proposal_button")
            ) {
                Text("Send Proposal")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun CounterOfferDialog(
    exchange: ExchangeProposal,
    onDismiss: () -> Unit,
    onSubmitCounter: (String) -> Unit
) {
    var counterText by remember { mutableStateOf(exchange.counterOfferNote) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Send Counter-Proposal") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Suggest an adjusted swap or extra session/item for '${exchange.targetListingTitle}' (no cash or money).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = counterText,
                    onValueChange = { counterText = it; error = null },
                    label = { Text("Counter-offer details") },
                    placeholder = { Text("e.g., Could you add a sketchbook or one extra weekend session?") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("counter_offer_input")
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (counterText.trim().length < 3) {
                        error = "Please enter your counter-offer terms."
                    } else {
                        onSubmitCounter(counterText.trim())
                    }
                },
                modifier = Modifier.testTag("confirm_counter_offer_button")
            ) {
                Text("Send Counter-Offer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ReviewExchangeDialog(
    partnerName: String,
    onDismiss: () -> Unit,
    onSubmitReview: (Int, String) -> Unit
) {
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Review Exchange with $partnerName") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "How was your exchange experience?",
                    style = MaterialTheme.typography.bodyMedium
                )
                Row(
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    (1..5).forEach { star ->
                        IconButton(
                            onClick = { rating = star },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (star <= rating) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star stars",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it; error = null },
                    label = { Text("Write a community review") },
                    placeholder = { Text("Punctual, item matched description, great communication...") },
                    minLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("review_comment_input")
                )
                if (error != null) {
                    Text(error!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (comment.trim().length < 3) {
                        error = "Please write a brief review for the community."
                    } else {
                        onSubmitReview(rating, comment.trim())
                    }
                },
                modifier = Modifier.testTag("submit_review_button")
            ) {
                Text("Submit Review")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun ReportSafetyDialog(
    targetTypeLabel: String,
    targetTitle: String,
    onDismiss: () -> Unit,
    onSubmitReport: (reason: String, details: String) -> Unit
) {
    val reasons = listOf(
        "Asked for money / UPI / payment",
        "Misleading item condition",
        "Inappropriate or spam content",
        "Unsafe meetup behaviour"
    )
    var selectedReason by remember { mutableStateOf(reasons.first()) }
    var details by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report $targetTypeLabel") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Reporting: $targetTitle",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                reasons.forEach { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedReason = reason },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = selectedReason == reason,
                            onClick = { selectedReason = reason }
                        )
                        Text(text = reason, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Additional details (optional)") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("report_details_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmitReport(selectedReason, details.trim()) },
                modifier = Modifier.testTag("submit_report_button")
            ) {
                Text("Submit Report")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
