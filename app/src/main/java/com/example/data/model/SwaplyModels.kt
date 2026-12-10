package com.example.data.model

import androidx.annotation.Keep
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chair
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Handyman
import androidx.compose.material.icons.outlined.School
import androidx.compose.ui.graphics.vector.ImageVector
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class ListingType(val wireValue: String, val label: String) {
    PRODUCT("PRODUCT", "Product"),
    SKILL("SKILL", "Skill"),
    SERVICE("SERVICE", "Service");

    companion object {
        fun fromWire(raw: String?): ListingType =
            entries.firstOrNull { it.wireValue == raw } ?: PRODUCT
    }
}

enum class ListingCategory(
    val displayName: String,
    val shortName: String,
    val onboardingPrompt: String,
    val icon: ImageVector
) {
    CLOTHING(
        "Clothing & Accessories",
        "Clothing",
        "Clothing and accessories",
        Icons.Outlined.Checkroom
    ),
    BOOKS(
        "Books & Stationery",
        "Books",
        "Books and stationery",
        Icons.AutoMirrored.Outlined.MenuBook
    ),
    ELECTRONICS(
        "Electronics & Gadgets",
        "Electronics",
        "Electronics and gadgets",
        Icons.Outlined.Devices
    ),
    HOME(
        "Home & Lifestyle",
        "Home",
        "Home and lifestyle",
        Icons.Outlined.Chair
    ),
    ART(
        "Art & Handmade",
        "Handmade",
        "Art and handmade products",
        Icons.Outlined.AutoAwesome
    ),
    SKILLS(
        "Skills & Knowledge",
        "Skills",
        "Skills and knowledge",
        Icons.Outlined.School
    ),
    SERVICES(
        "Services",
        "Services",
        "Services",
        Icons.Outlined.Handyman
    );

    companion object {
        fun fromDisplayName(raw: String?): ListingCategory =
            entries.firstOrNull {
                it.displayName.equals(raw, ignoreCase = true) ||
                    it.onboardingPrompt.equals(raw, ignoreCase = true)
            } ?: HOME
    }
}

enum class ItemCondition(val label: String) {
    NEW("New"),
    LIKE_NEW("Like New"),
    GOOD("Good"),
    FAIR("Fair")
}

enum class ExchangeStatus(val wireValue: String, val label: String) {
    PENDING("PENDING", "Pending"),
    ACCEPTED("ACCEPTED", "Accepted"),
    COUNTER_OFFER_RECEIVED("COUNTER_OFFER_RECEIVED", "Counter-offer received"),
    CONFIRMED("CONFIRMED", "Confirmed"),
    COMPLETED("COMPLETED", "Completed"),
    CANCELLED("CANCELLED", "Cancelled");

    companion object {
        fun fromWire(raw: String?): ExchangeStatus =
            entries.firstOrNull { it.wireValue == raw } ?: PENDING
    }
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val neighborhood: String = "",
    val bio: String = "",
    val photoUri: String = "",
    val onboardingCompleted: Boolean = false,
    val showNeighborhoodOnly: Boolean = true,
    val hideOnlineStatus: Boolean = false,
    val allowDirectMessages: Boolean = true,
    val savedListingIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val neighborhood: String = "",
    val bio: String = "",
    val photoUri: String = "",
    val avatarKey: String = "default",
    val interests: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val exchangeCategories: List<String> = emptyList(),
    val verifiedEmail: Boolean = true,
    val discoverable: Boolean = true,
    val ratingAvg: Double = 5.0,
    val reviewCount: Long = 0L,
    val completedExchanges: Long = 0L,
    val memberSinceLabel: String = "Dec 2026",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SwapListing(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerVerified: Boolean = true,
    val listingType: String = ListingType.PRODUCT.wireValue,
    val title: String = "",
    val description: String = "",
    val category: String = ListingCategory.HOME.displayName,
    val condition: String = ItemCondition.GOOD.label,
    val experienceLevel: String = "",
    val availability: String = "",
    val location: String = "",
    val lookingFor: String = "",
    val exchangePreferences: String = "",
    val imageKey: String = "denim_jacket",
    val photoUris: List<String> = emptyList(),
    val visibility: String = "PUBLIC",
    val status: String = "ACTIVE",
    val popularScore: Long = 10L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val typeEnum: ListingType
        get() = ListingType.fromWire(listingType)

    val categoryEnum: ListingCategory
        get() = ListingCategory.fromDisplayName(category)

    val sampleListing: Boolean
        get() = id.startsWith("sample_")
}

@Keep
@IgnoreExtraProperties
data class ExchangeProposal(
    @DocumentId val id: String = "",
    val proposerId: String = "",
    val proposerName: String = "",
    val receiverId: String = "",
    val receiverName: String = "",
    val participantIds: List<String> = emptyList(),
    val offeredListingId: String = "",
    val offeredListingTitle: String = "",
    val offeredDescription: String = "",
    val targetListingId: String = "",
    val targetListingTitle: String = "",
    val targetCategory: String = "",
    val personalMessage: String = "",
    val counterOfferNote: String = "",
    val handoverNote: String = "",
    val status: String = ExchangeStatus.PENDING.wireValue,
    val lastUpdatedBy: String = "",
    val proposerReviewed: Boolean = false,
    val receiverReviewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val statusEnum: ExchangeStatus
        get() = ExchangeStatus.fromWire(status)
}

@Keep
@IgnoreExtraProperties
data class ConversationThread(
    @DocumentId val id: String = "",
    val participantIds: List<String> = emptyList(),
    val userAId: String = "",
    val userAName: String = "",
    val userBId: String = "",
    val userBName: String = "",
    val listingId: String = "",
    val listingTitle: String = "",
    val listingImageKey: String = "",
    val lastMessageText: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val participantIds: List<String> = emptyList(),
    val text: String = "",
    val listingRefTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExchangeReview(
    @DocumentId val id: String = "",
    val exchangeId: String = "",
    val reviewerId: String = "",
    val reviewerName: String = "",
    val revieweeId: String = "",
    val revieweeName: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val visibility: String = "PUBLIC",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SafetyReport(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val targetType: String = "LISTING",
    val targetId: String = "",
    val targetTitle: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = "SUBMITTED",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PerfectMatch(
    val id: String,
    val offerA: SwapListing,
    val offerB: SwapListing,
    val compatibilityPercent: Int,
    val matchReason: String,
    val involvesCurrentUser: Boolean
)

data class LookingForPrompt(
    val id: String,
    val requesterName: String,
    val neighborhood: String,
    val wantedItem: String,
    val offeringInReturn: String,
    val category: ListingCategory,
    val relatedListingId: String
)

data class TestimonialSample(
    val name: String,
    val city: String,
    val quote: String,
    val swappedSummary: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
