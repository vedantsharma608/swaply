package com.example.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firebase.SwaplyRepository
import com.example.data.model.ChatMessage
import com.example.data.model.ConversationThread
import com.example.data.model.ExchangeProposal
import com.example.data.model.ExchangeReview
import com.example.data.model.ExchangeStatus
import com.example.data.model.ListingCategory
import com.example.data.model.ListingType
import com.example.data.model.PerfectMatch
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.data.model.UiState
import com.example.data.model.UserAccount
import com.example.data.seed.SampleMarketplaceData
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MarketplaceSort(val label: String) {
    RECENTLY_ADDED("Recently Added"),
    MOST_POPULAR("Most Popular")
}

data class ExploreFilterState(
    val query: String = "",
    val selectedCategory: ListingCategory? = null,
    val selectedType: ListingType? = null,
    val selectedCondition: String? = null,
    val locationFilter: String = "",
    val savedOnly: Boolean = false,
    val sort: MarketplaceSort = MarketplaceSort.RECENTLY_ADDED
)

@OptIn(ExperimentalCoroutinesApi::class)
class SwaplyViewModel(
    private val repository: SwaplyRepository,
    val currentUserId: String
) : ViewModel() {

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessages = _toastMessages.asSharedFlow()

    private val _filterState = MutableStateFlow(ExploreFilterState())
    val filterState: StateFlow<ExploreFilterState> = _filterState.asStateFlow()

    private val _activeConversationId = MutableStateFlow<String?>(null)
    val activeConversationId: StateFlow<String?> = _activeConversationId.asStateFlow()

    private fun <T> Flow<T>.toUiStateFlow(tag: String, fallbackMsg: String): StateFlow<UiState<T>> {
        return this
            .map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "$tag failed", rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    }

    val userAccountState: StateFlow<UiState<UserAccount?>> =
        repository.observeUserAccount(currentUserId)
            .toUiStateFlow("observeUserAccount", "Failed to load account")

    val communityProfiles: StateFlow<List<PublicProfile>> =
        repository.observePublicProfiles(currentUserId)
            .map { remote ->
                val remoteIds = remote.map { it.userId }.toSet()
                remote + SampleMarketplaceData.sampleProfiles.filterNot { it.userId in remoteIds }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "observePublicProfiles failed", firestoreError ?: error)
                emit(SampleMarketplaceData.sampleProfiles)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SampleMarketplaceData.sampleProfiles)

    val allListingsState: StateFlow<UiState<List<SwapListing>>> =
        combine(
            repository.observePublicListings(currentUserId),
            repository.observeMyListings(currentUserId)
        ) { publicList, myList ->
            val combinedUser = (myList + publicList).distinctBy { it.id }
            val merged = (combinedUser + SampleMarketplaceData.sampleListings)
                .distinctBy { it.id }
                .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            merged
        }.toUiStateFlow("observeListings", "Failed to load marketplace listings")

    val myListings: StateFlow<List<SwapListing>> =
        repository.observeMyListings(currentUserId)
            .map { list -> list.sortedByDescending { it.createdAt ?: Timestamp(0, 0) } }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "observeMyListings failed", firestoreError ?: error)
                emit(emptyList())
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val exchangesState: StateFlow<UiState<List<ExchangeProposal>>> =
        repository.observeExchanges(currentUserId)
            .map { list -> list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("observeExchanges", "Failed to load exchanges")

    val conversationsState: StateFlow<UiState<List<ConversationThread>>> =
        repository.observeConversations(currentUserId)
            .map { list -> list.sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) } }
            .toUiStateFlow("observeConversations", "Failed to load messages")

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> =
        _activeConversationId.flatMapLatest { convId ->
            if (convId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeMessages(currentUserId, convId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { msgs ->
                        UiState.Success(msgs.sortedBy { it.createdAt ?: Timestamp(0, 0) })
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "observeMessages failed", rootError)
                        emit(UiState.Error(rootError.localizedMessage ?: "Failed to load messages"))
                    }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val reviewsState: StateFlow<List<ExchangeReview>> =
        repository.observeReviews(currentUserId)
            .map { remote ->
                (remote + SampleMarketplaceData.sampleReviews)
                    .distinctBy { it.id }
                    .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                Log.w(TAG, "observeReviews failed", firestoreError ?: error)
                emit(SampleMarketplaceData.sampleReviews)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), SampleMarketplaceData.sampleReviews)

    val perfectMatches: StateFlow<List<PerfectMatch>> =
        allListingsState.map { state ->
            val listings = (state as? UiState.Success)?.data ?: SampleMarketplaceData.sampleListings
            computePerfectMatches(listings, currentUserId)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    fun initializeUserIfNeeded(user: FirebaseUser) {
        viewModelScope.launch {
            repository.ensureUserInitialized(user).onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Failed to initialize profile")
            }
        }
    }

    fun selectConversation(conversationId: String?) {
        _activeConversationId.value = conversationId
    }

    fun updateSearchQuery(query: String) {
        _filterState.value = _filterState.value.copy(query = query)
    }

    fun selectCategory(category: ListingCategory?) {
        _filterState.value = _filterState.value.copy(selectedCategory = category)
    }

    fun selectType(type: ListingType?) {
        _filterState.value = _filterState.value.copy(selectedType = type)
    }

    fun selectCondition(condition: String?) {
        _filterState.value = _filterState.value.copy(selectedCondition = condition)
    }

    fun updateLocationFilter(location: String) {
        _filterState.value = _filterState.value.copy(locationFilter = location)
    }

    fun toggleSavedOnly() {
        _filterState.value = _filterState.value.copy(savedOnly = !_filterState.value.savedOnly)
    }

    fun setSort(sort: MarketplaceSort) {
        _filterState.value = _filterState.value.copy(sort = sort)
    }

    fun clearFilters() {
        _filterState.value = ExploreFilterState()
    }

    fun completeOnboarding(
        displayName: String,
        neighborhood: String,
        bio: String,
        photoUri: String,
        interests: List<String>,
        skills: List<String>,
        exchangeCategories: List<String>,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.completeOnboarding(
                displayName = displayName,
                neighborhood = neighborhood,
                bio = bio,
                photoUri = photoUri,
                interests = interests,
                skills = skills,
                exchangeCategories = exchangeCategories
            ).onSuccess {
                _toastMessages.tryEmit("Welcome to SWAPLY! Your exchange profile is ready.")
                onSuccess()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not save onboarding details")
            }
        }
    }

    fun updateProfileAndPrivacy(
        displayName: String,
        neighborhood: String,
        bio: String,
        photoUri: String,
        interests: List<String>,
        skills: List<String>,
        exchangeCategories: List<String>,
        showNeighborhoodOnly: Boolean,
        hideOnlineStatus: Boolean,
        allowDirectMessages: Boolean,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.updateProfileAndPrivacy(
                displayName = displayName,
                neighborhood = neighborhood,
                bio = bio,
                photoUri = photoUri,
                interests = interests,
                skills = skills,
                exchangeCategories = exchangeCategories,
                showNeighborhoodOnly = showNeighborhoodOnly,
                hideOnlineStatus = hideOnlineStatus,
                allowDirectMessages = allowDirectMessages
            ).onSuccess {
                _toastMessages.tryEmit("Profile & privacy settings saved")
                onComplete()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not update profile")
            }
        }
    }

    fun toggleSaved(listingId: String) {
        val currentSaved = (userAccountState.value as? UiState.Success)?.data?.savedListingIds ?: emptyList()
        viewModelScope.launch {
            repository.toggleSavedListing(currentSaved, listingId).onSuccess { added ->
                _toastMessages.tryEmit(if (added) "Saved to your favourites" else "Removed from favourites")
            }.onFailure {
                _toastMessages.tryEmit("Could not update favourites")
            }
        }
    }

    fun createListing(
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
        photoUris: List<String>,
        onSuccess: (String) -> Unit
    ) {
        val account = (userAccountState.value as? UiState.Success)?.data
        val ownerName = account?.displayName?.ifBlank { "SWAPLY Member" } ?: "SWAPLY Member"
        viewModelScope.launch {
            repository.createListing(
                ownerName = ownerName,
                ownerVerified = true,
                listingType = listingType,
                title = title,
                description = description,
                category = category,
                condition = condition,
                experienceLevel = experienceLevel,
                availability = availability,
                location = location,
                lookingFor = lookingFor,
                exchangePreferences = exchangePreferences,
                imageKey = imageKey,
                photoUris = photoUris
            ).onSuccess { newId ->
                _toastMessages.tryEmit("Listing published to SWAPLY")
                onSuccess(newId)
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not publish listing")
            }
        }
    }

    fun updateListing(
        listingId: String,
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
        photoUris: List<String>,
        onSuccess: () -> Unit
    ) {
        val account = (userAccountState.value as? UiState.Success)?.data
        val ownerName = account?.displayName?.ifBlank { "SWAPLY Member" } ?: "SWAPLY Member"
        viewModelScope.launch {
            repository.updateListing(
                listingId = listingId,
                ownerName = ownerName,
                ownerVerified = true,
                listingType = listingType,
                title = title,
                description = description,
                category = category,
                condition = condition,
                experienceLevel = experienceLevel,
                availability = availability,
                location = location,
                lookingFor = lookingFor,
                exchangePreferences = exchangePreferences,
                imageKey = imageKey,
                photoUris = photoUris
            ).onSuccess {
                _toastMessages.tryEmit("Listing updated")
                onSuccess()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not update listing")
            }
        }
    }

    fun deleteListing(listingId: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteListing(listingId).onSuccess {
                _toastMessages.tryEmit("Listing removed")
                onSuccess()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not delete listing")
            }
        }
    }

    fun proposeExchange(
        targetListing: SwapListing,
        offeredListingId: String,
        offeredListingTitle: String,
        offeredDescription: String,
        personalMessage: String,
        onSuccess: () -> Unit
    ) {
        val account = (userAccountState.value as? UiState.Success)?.data
        val proposerName = account?.displayName?.ifBlank { "SWAPLY Member" } ?: "SWAPLY Member"
        viewModelScope.launch {
            repository.proposeExchange(
                proposerName = proposerName,
                targetListing = targetListing,
                offeredListingId = offeredListingId,
                offeredListingTitle = offeredListingTitle,
                offeredDescription = offeredDescription,
                personalMessage = personalMessage
            ).onSuccess {
                _toastMessages.tryEmit("Exchange proposal sent to ${targetListing.ownerName}")
                onSuccess()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not send exchange proposal")
            }
        }
    }

    fun updateExchangeStatus(
        exchangeId: String,
        newStatus: ExchangeStatus,
        counterOfferNote: String? = null,
        handoverNote: String? = null
    ) {
        viewModelScope.launch {
            repository.updateExchangeStatus(
                exchangeId = exchangeId,
                newStatus = newStatus,
                counterOfferNote = counterOfferNote,
                handoverNote = handoverNote
            ).onSuccess {
                _toastMessages.tryEmit("Exchange updated: ${newStatus.label}")
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not update exchange")
            }
        }
    }

    fun saveHandoverNote(exchangeId: String, note: String) {
        viewModelScope.launch {
            repository.updateHandoverNote(exchangeId, note).onSuccess {
                _toastMessages.tryEmit("Handover plan updated")
            }.onFailure {
                _toastMessages.tryEmit("Could not save handover note")
            }
        }
    }

    fun startOrSendMessage(
        existingConversationId: String?,
        partnerId: String,
        partnerName: String,
        listingId: String,
        listingTitle: String,
        listingImageKey: String,
        messageText: String,
        onOpened: (String) -> Unit = {}
    ) {
        val account = (userAccountState.value as? UiState.Success)?.data
        val myName = account?.displayName?.ifBlank { "SWAPLY Member" } ?: "SWAPLY Member"
        viewModelScope.launch {
            repository.startOrSendMessage(
                existingConversationId = existingConversationId,
                currentUserName = myName,
                partnerId = partnerId,
                partnerName = partnerName,
                listingId = listingId,
                listingTitle = listingTitle,
                listingImageKey = listingImageKey,
                messageText = messageText
            ).onSuccess { convId ->
                _activeConversationId.value = convId
                onOpened(convId)
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not send message")
            }
        }
    }

    fun submitReview(
        exchange: ExchangeProposal,
        rating: Int,
        comment: String,
        onSuccess: () -> Unit
    ) {
        val account = (userAccountState.value as? UiState.Success)?.data
        val reviewerName = account?.displayName?.ifBlank { "SWAPLY Member" } ?: "SWAPLY Member"
        viewModelScope.launch {
            repository.submitReview(exchange, reviewerName, rating, comment).onSuccess {
                _toastMessages.tryEmit("Thank you! Your review helps the SWAPLY community.")
                onSuccess()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not submit review")
            }
        }
    }

    fun submitReport(
        targetType: String,
        targetId: String,
        targetTitle: String,
        reason: String,
        details: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitSafetyReport(targetType, targetId, targetTitle, reason, details).onSuccess {
                _toastMessages.tryEmit("Report submitted. Thank you for keeping SWAPLY safe.")
                onSuccess()
            }.onFailure {
                _toastMessages.tryEmit(it.localizedMessage ?: "Could not submit report")
            }
        }
    }

    private fun computePerfectMatches(
        listings: List<SwapListing>,
        uid: String
    ): List<PerfectMatch> {
        val results = mutableListOf<PerfectMatch>()
        val seenPairs = mutableSetOf<String>()

        fun normalizeTokens(text: String): Set<String> {
            val stop = setOf("for", "and", "the", "with", "into", "from", "another", "pair", "skills", "services", "lessons", "looking")
            return text.lowercase()
                .replace(Regex("[^a-z0-9\\s]"), " ")
                .split(Regex("\\s+"))
                .filter { it.length >= 3 && it !in stop }
                .toSet()
        }

        for (i in listings.indices) {
            for (j in i + 1 until listings.size) {
                val a = listings[i]
                val b = listings[j]
                if (a.ownerId == b.ownerId) continue

                val aText = normalizeTokens("${a.title} ${a.category} ${a.description}")
                val aWants = normalizeTokens("${a.lookingFor} ${a.exchangePreferences}")
                val bText = normalizeTokens("${b.title} ${b.category} ${b.description}")
                val bWants = normalizeTokens("${b.lookingFor} ${b.exchangePreferences}")

                val aSatisfiesB = aText.intersect(bWants)
                val bSatisfiesA = bText.intersect(aWants)

                // Check direct mutual complementarity (including synonym boosts for plant/vase/photo/guitar)
                val plantVasePair = (a.title.contains("Ceramic Vase", true) && b.title.contains("Money Plant", true)) ||
                    (b.title.contains("Ceramic Vase", true) && a.title.contains("Money Plant", true))
                val photoGuitarPair = (a.title.contains("Photography", true) && b.title.contains("Guitar", true)) ||
                    (b.title.contains("Photography", true) && a.title.contains("Guitar", true))
                val designPhotoPair = (a.title.contains("Graphic Design", true) && b.title.contains("Photography", true)) ||
                    (b.title.contains("Graphic Design", true) && a.title.contains("Photography", true))

                val score = when {
                    photoGuitarPair -> 98
                    plantVasePair -> 95
                    designPhotoPair -> 89
                    aSatisfiesB.isNotEmpty() && bSatisfiesA.isNotEmpty() -> {
                        (84 + (aSatisfiesB.size + bSatisfiesA.size) * 4).coerceAtMost(99)
                    }
                    (a.ownerId == uid || b.ownerId == uid) && (aSatisfiesB.isNotEmpty() || bSatisfiesA.isNotEmpty()) -> 82
                    else -> 0
                }

                if (score >= 80) {
                    val key = listOf(a.id, b.id).sorted().joinToString("|")
                    if (seenPairs.add(key)) {
                        val involvesMe = a.ownerId == uid || b.ownerId == uid
                        val reason = when {
                            photoGuitarPair -> "${a.ownerName} & ${b.ownerName} want each other's creative skill — zero cash needed."
                            plantVasePair -> "Stoneware craft meets lush indoor greenery — both listings ask for what the other offers."
                            designPhotoPair -> "Brand visuals paired with studio photography — ideal creative collaboration."
                            else -> "${a.ownerName}'s '${a.title}' aligns with ${b.ownerName}'s '${b.title}' exchange goal."
                        }
                        // Put user's own listing first if involved
                        val (first, second) = if (b.ownerId == uid) b to a else a to b
                        results.add(
                            PerfectMatch(
                                id = key,
                                offerA = first,
                                offerB = second,
                                compatibilityPercent = score,
                                matchReason = reason,
                                involvesCurrentUser = involvesMe
                            )
                        )
                    }
                }
            }
        }
        return results.sortedWith(
            compareByDescending<PerfectMatch> { it.involvesCurrentUser }
                .thenByDescending { it.compatibilityPercent }
        )
    }

    private companion object {
        const val TAG = "SwaplyVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
