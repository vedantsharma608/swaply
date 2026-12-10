package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.ExchangeStatus
import com.example.ui.components.CounterOfferDialog
import com.example.ui.components.ExchangeStatusBadge
import com.example.ui.components.ReviewExchangeDialog
import com.example.ui.components.SafetyReminderBanner

private enum class ExchangeTab(val label: String) {
    INCOMING("Incoming"),
    SENT("Sent"),
    ACTIVE("Active"),
    COMPLETED("Completed"),
    CANCELLED("Cancelled")
}

@Composable
fun ExchangesScreen(
    exchanges: List<ExchangeProposal>,
    currentUserId: String,
    onUpdateStatus: (exchangeId: String, status: ExchangeStatus, counterNote: String?, handoverNote: String?) -> Unit,
    onSaveHandoverNote: (exchangeId: String, note: String) -> Unit,
    onMessagePartner: (ExchangeProposal) -> Unit,
    onSubmitReview: (ExchangeProposal, Int, String) -> Unit,
    onExploreClick: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var counterTarget by remember { mutableStateOf<ExchangeProposal?>(null) }
    var reviewTarget by remember { mutableStateOf<ExchangeProposal?>(null) }

    val selectedTab = ExchangeTab.entries[selectedTabIndex]

    val tabItems = remember(exchanges, currentUserId, selectedTab) {
        when (selectedTab) {
            ExchangeTab.INCOMING -> exchanges.filter {
                it.receiverId == currentUserId &&
                    it.statusEnum in listOf(ExchangeStatus.PENDING, ExchangeStatus.COUNTER_OFFER_RECEIVED)
            }
            ExchangeTab.SENT -> exchanges.filter {
                it.proposerId == currentUserId &&
                    it.statusEnum in listOf(ExchangeStatus.PENDING, ExchangeStatus.COUNTER_OFFER_RECEIVED)
            }
            ExchangeTab.ACTIVE -> exchanges.filter {
                it.statusEnum in listOf(ExchangeStatus.ACCEPTED, ExchangeStatus.CONFIRMED)
            }
            ExchangeTab.COMPLETED -> exchanges.filter { it.statusEnum == ExchangeStatus.COMPLETED }
            ExchangeTab.CANCELLED -> exchanges.filter { it.statusEnum == ExchangeStatus.CANCELLED }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 900.dp)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "My Exchanges",
                style = MaterialTheme.typography.headlineLarge
            )
            Text(
                text = "Track proposals, arrange safe public handovers, and leave community reviews.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTabIndex,
            edgePadding = 16.dp,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            ExchangeTab.entries.forEachIndexed { idx, tab ->
                val count = when (tab) {
                    ExchangeTab.INCOMING -> exchanges.count {
                        it.receiverId == currentUserId &&
                            it.statusEnum in listOf(ExchangeStatus.PENDING, ExchangeStatus.COUNTER_OFFER_RECEIVED)
                    }
                    ExchangeTab.SENT -> exchanges.count {
                        it.proposerId == currentUserId &&
                            it.statusEnum in listOf(ExchangeStatus.PENDING, ExchangeStatus.COUNTER_OFFER_RECEIVED)
                    }
                    ExchangeTab.ACTIVE -> exchanges.count {
                        it.statusEnum in listOf(ExchangeStatus.ACCEPTED, ExchangeStatus.CONFIRMED)
                    }
                    ExchangeTab.COMPLETED -> exchanges.count { it.statusEnum == ExchangeStatus.COMPLETED }
                    ExchangeTab.CANCELLED -> exchanges.count { it.statusEnum == ExchangeStatus.CANCELLED }
                }
                Tab(
                    selected = selectedTabIndex == idx,
                    onClick = { selectedTabIndex = idx },
                    text = {
                        Text(if (count > 0) "${tab.label} ($count)" else tab.label)
                    },
                    modifier = Modifier.testTag("exchange_tab_${tab.name.lowercase()}")
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (tabItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 600.dp)
                            .padding(vertical = 20.dp),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.SwapHoriz,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = "No ${selectedTab.label.lowercase()} exchanges yet",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Browse listings in Explore and tap 'Propose Exchange' to start a trade.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Button(
                                onClick = onExploreClick,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Browse Marketplace")
                            }
                        }
                    }
                }
            } else {
                items(tabItems, key = { it.id }) { exchange ->
                    ExchangeProposalCard(
                        exchange = exchange,
                        currentUserId = currentUserId,
                        onAccept = {
                            onUpdateStatus(exchange.id, ExchangeStatus.ACCEPTED, null, exchange.handoverNote)
                        },
                        onReject = {
                            onUpdateStatus(exchange.id, ExchangeStatus.CANCELLED, null, null)
                        },
                        onCounter = { counterTarget = exchange },
                        onConfirm = {
                            onUpdateStatus(exchange.id, ExchangeStatus.CONFIRMED, null, exchange.handoverNote)
                        },
                        onComplete = {
                            onUpdateStatus(exchange.id, ExchangeStatus.COMPLETED, null, exchange.handoverNote)
                        },
                        onSaveHandover = { note -> onSaveHandoverNote(exchange.id, note) },
                        onMessagePartner = { onMessagePartner(exchange) },
                        onLeaveReview = { reviewTarget = exchange },
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                    )
                }
            }
        }
    }

    counterTarget?.let { target ->
        CounterOfferDialog(
            exchange = target,
            onDismiss = { counterTarget = null },
            onSubmitCounter = { note ->
                counterTarget = null
                onUpdateStatus(target.id, ExchangeStatus.COUNTER_OFFER_RECEIVED, note, null)
            }
        )
    }

    reviewTarget?.let { target ->
        val partnerName = if (target.proposerId == currentUserId) target.receiverName else target.proposerName
        ReviewExchangeDialog(
            partnerName = partnerName,
            onDismiss = { reviewTarget = null },
            onSubmitReview = { rating, comment ->
                reviewTarget = null
                onSubmitReview(target, rating, comment)
            }
        )
    }
}

@Composable
private fun ExchangeProposalCard(
    exchange: ExchangeProposal,
    currentUserId: String,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onCounter: () -> Unit,
    onConfirm: () -> Unit,
    onComplete: () -> Unit,
    onSaveHandover: (String) -> Unit,
    onMessagePartner: () -> Unit,
    onLeaveReview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isProposer = exchange.proposerId == currentUserId
    val partnerName = if (isProposer) exchange.receiverName else exchange.proposerName
    val partnerIsDemo = exchange.receiverId.startsWith("demo_")
    val alreadyReviewed = if (isProposer) exchange.proposerReviewed else exchange.receiverReviewed

    var handoverInput by remember(exchange.id, exchange.handoverNote) {
        mutableStateOf(exchange.handoverNote)
    }

    Card(
        modifier = modifier.testTag("exchange_card_${exchange.id}"),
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
                    text = if (isProposer) "To $partnerName" else "From $partnerName",
                    style = MaterialTheme.typography.titleMedium
                )
                ExchangeStatusBadge(exchange.statusEnum)
            }

            Surface(
                color = MaterialTheme.colorScheme.background,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Offered: ${exchange.offeredListingTitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "For: ${exchange.targetListingTitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Text(
                text = "Offer details: ${exchange.offeredDescription}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Message: \"${exchange.personalMessage}\"",
                style = MaterialTheme.typography.bodyMedium
            )

            if (exchange.counterOfferNote.isNotBlank()) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Counter-proposal: ${exchange.counterOfferNote}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // Handover arrangement section when accepted or confirmed
            if (exchange.statusEnum in listOf(ExchangeStatus.ACCEPTED, ExchangeStatus.CONFIRMED)) {
                SafetyReminderBanner(compact = true)
                OutlinedTextField(
                    value = handoverInput,
                    onValueChange = { handoverInput = it },
                    label = { Text("Handover / session arrangement") },
                    placeholder = { Text("e.g., Saturday 5 PM at Third Wave Coffee, Indiranagar") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (handoverInput != exchange.handoverNote && handoverInput.isNotBlank()) {
                    TextButton(
                        onClick = { onSaveHandover(handoverInput) },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Save Handover Plan")
                    }
                }
            }

            // Actions by role & status
            when (exchange.statusEnum) {
                ExchangeStatus.PENDING -> {
                    if (!isProposer) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onAccept,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("accept_exchange_${exchange.id}")
                            ) {
                                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Accept")
                            }
                            OutlinedButton(
                                onClick = onCounter,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Counter")
                            }
                            TextButton(
                                onClick = onReject,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Reject", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = onMessagePartner,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Message")
                            }
                            if (partnerIsDemo) {
                                Button(
                                    onClick = onAccept,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("demo_accept_${exchange.id}")
                                ) {
                                    Text("Demo: Accept")
                                }
                            }
                            TextButton(
                                onClick = onReject,
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Text("Cancel")
                            }
                        }
                    }
                }

                ExchangeStatus.COUNTER_OFFER_RECEIVED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onAccept,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Accept Terms")
                        }
                        OutlinedButton(
                            onClick = onCounter,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text("Counter")
                        }
                        TextButton(onClick = onReject, modifier = Modifier.height(48.dp)) {
                            Text("Cancel", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                ExchangeStatus.ACCEPTED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onMessagePartner,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Discuss")
                        }
                        Button(
                            onClick = onConfirm,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("confirm_exchange_${exchange.id}")
                        ) {
                            Text("Confirm Plan")
                        }
                    }
                }

                ExchangeStatus.CONFIRMED -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onMessagePartner,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Chat")
                        }
                        Button(
                            onClick = onComplete,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("complete_exchange_${exchange.id}")
                        ) {
                            Icon(Icons.Filled.Handshake, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mark Completed")
                        }
                    }
                }

                ExchangeStatus.COMPLETED -> {
                    if (!alreadyReviewed) {
                        Button(
                            onClick = onLeaveReview,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("leave_review_${exchange.id}")
                        ) {
                            Icon(Icons.Filled.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Leave Rating & Review")
                        }
                    } else {
                        Text(
                            text = "You reviewed this exchange. Thank you!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                ExchangeStatus.CANCELLED -> {
                    Text(
                        text = "This exchange proposal was cancelled.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
