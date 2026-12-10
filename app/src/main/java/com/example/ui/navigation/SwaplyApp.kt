package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.R
import com.example.data.firebase.SwaplyRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.signOut
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.data.model.UiState
import com.example.data.seed.SampleMarketplaceData
import com.example.ui.components.SwaplyEmblem
import com.example.ui.screens.CreateListingScreen
import com.example.ui.screens.ExchangesScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LandingAndAuthScreen
import com.example.ui.screens.ListingDetailScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.MessagesScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.viewmodel.SwaplyViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private enum class MainTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    CREATE("Create", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
    EXCHANGES("Exchanges", Icons.Filled.SwapHoriz, Icons.Outlined.SwapHoriz),
    MESSAGES("Messages", Icons.AutoMirrored.Filled.Chat, Icons.AutoMirrored.Outlined.Chat),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.Person)
}

@Composable
fun SwaplyApp(auth: FirebaseAuth? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val firebaseReady = remember(context) { FirebaseApp.getApps(context).isNotEmpty() }
    val resolvedAuth = remember(auth, firebaseReady) {
        auth ?: if (firebaseReady) Firebase.auth else null
    }

    var currentUser by remember(resolvedAuth) { mutableStateOf<FirebaseUser?>(resolvedAuth?.currentUser) }

    DisposableEffect(resolvedAuth) {
        if (resolvedAuth == null) {
            onDispose { }
        } else {
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                currentUser = firebaseAuth.currentUser
            }
            resolvedAuth.addAuthStateListener(listener)
            onDispose { resolvedAuth.removeAuthStateListener(listener) }
        }
    }

    LaunchedEffect(resolvedAuth) {
        if (resolvedAuth != null && resolvedAuth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = resolvedAuth.currentUser },
                onUnauthenticated = { },
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        LandingAndAuthScreen(
            onAuthSuccess = { currentUser = resolvedAuth?.currentUser }
        )
    } else {
        val uid = user.uid
        key(uid) {
            val viewModel: SwaplyViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SwaplyViewModel(SwaplyRepository(db), uid)
                    }
                }
            )

            LaunchedEffect(uid) {
                viewModel.initializeUserIfNeeded(user)
            }

            AuthenticatedSwaplyShell(
                viewModel = viewModel,
                user = user,
                onSignOut = {
                    signOut(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedSwaplyShell(
    viewModel: SwaplyViewModel,
    user: FirebaseUser,
    onSignOut: () -> Unit
) {
    val accountState by viewModel.userAccountState.collectAsStateWithLifecycle()
    val listingsState by viewModel.allListingsState.collectAsStateWithLifecycle()
    val myListings by viewModel.myListings.collectAsStateWithLifecycle()
    val communityProfiles by viewModel.communityProfiles.collectAsStateWithLifecycle()
    val exchangesState by viewModel.exchangesState.collectAsStateWithLifecycle()
    val conversationsState by viewModel.conversationsState.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val activeConversationId by viewModel.activeConversationId.collectAsStateWithLifecycle()
    val reviews by viewModel.reviewsState.collectAsStateWithLifecycle()
    val perfectMatches by viewModel.perfectMatches.collectAsStateWithLifecycle()
    val filterState by viewModel.filterState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.toastMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    when (val acc = accountState) {
        is UiState.Loading -> {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            return
        }
        is UiState.Error -> {
            // Proceed gracefully with fallback if transient
        }
        is UiState.Success -> {
            val userAcc = acc.data
            if (userAcc == null || !userAcc.onboardingCompleted) {
                OnboardingScreen(
                    account = userAcc,
                    onComplete = { name, hood, bio, photoUri, interests, skills, cats ->
                        viewModel.completeOnboarding(
                            displayName = name,
                            neighborhood = hood,
                            bio = bio,
                            photoUri = photoUri,
                            interests = interests,
                            skills = skills,
                            exchangeCategories = cats
                        )
                    }
                )
                return
            }
        }
    }

    val account = (accountState as? UiState.Success)?.data
    val allListings = (listingsState as? UiState.Success)?.data ?: SampleMarketplaceData.sampleListings
    val exchanges = (exchangesState as? UiState.Success)?.data ?: emptyList()
    val conversations = (conversationsState as? UiState.Success)?.data ?: emptyList()
    val activeMessages = (activeMessagesState as? UiState.Success)?.data ?: emptyList()
    val savedIds = account?.savedListingIds ?: emptyList()

    var selectedTab by remember { mutableStateOf(MainTab.HOME) }
    var detailListingId by remember { mutableStateOf<String?>(null) }
    var showMatchesScreen by remember { mutableStateOf(false) }
    var inspectedMemberProfile by remember { mutableStateOf<PublicProfile?>(null) }
    var editingListing by remember { mutableStateOf<SwapListing?>(null) }

    val ownPublicProfile = remember(communityProfiles, account, user) {
        communityProfiles.firstOrNull { it.userId == user.uid } ?: PublicProfile(
            id = user.uid,
            userId = user.uid,
            displayName = account?.displayName?.ifBlank { user.displayName ?: "SWAPLY Member" } ?: "SWAPLY Member",
            neighborhood = account?.neighborhood?.ifBlank { "India" } ?: "India",
            bio = account?.bio ?: "",
            photoUri = account?.photoUri ?: (user.photoUrl?.toString() ?: ""),
            verifiedEmail = true
        )
    }

    // Sub-screen overlays with BackHandler
    val openDetail = detailListingId?.let { id -> allListings.firstOrNull { it.id == id } }
    if (openDetail != null) {
        val ownerProf = communityProfiles.firstOrNull { it.userId == openDetail.ownerId }
        val related = remember(allListings, openDetail) {
            allListings.filter {
                it.id != openDetail.id &&
                    (it.category == openDetail.category || it.typeEnum == openDetail.typeEnum)
            }.take(4)
        }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { _ ->
            ListingDetailScreen(
                listing = openDetail,
                ownerProfile = ownerProf,
                currentUserId = user.uid,
                myActiveListings = myListings,
                relatedListings = related,
                savedIds = savedIds,
                onBack = { detailListingId = null },
                onToggleSave = { viewModel.toggleSaved(it) },
                onProposeExchange = { offeredId, offeredTitle, offeredDesc, msg ->
                    viewModel.proposeExchange(
                        targetListing = openDetail,
                        offeredListingId = offeredId,
                        offeredListingTitle = offeredTitle,
                        offeredDescription = offeredDesc,
                        personalMessage = msg,
                        onSuccess = {
                            detailListingId = null
                            selectedTab = MainTab.EXCHANGES
                        }
                    )
                },
                onMessageOwner = {
                    val existingConv = conversations.firstOrNull {
                        openDetail.ownerId in it.participantIds && user.uid in it.participantIds
                    }
                    viewModel.startOrSendMessage(
                        existingConversationId = existingConv?.id,
                        partnerId = openDetail.ownerId,
                        partnerName = openDetail.ownerName,
                        listingId = openDetail.id,
                        listingTitle = openDetail.title,
                        listingImageKey = openDetail.imageKey,
                        messageText = "Hi ${openDetail.ownerName.substringBefore(" ")}, I saw your '${openDetail.title}' on SWAPLY and would love to discuss an exchange!"
                    ) {
                        detailListingId = null
                        selectedTab = MainTab.MESSAGES
                    }
                },
                onEditListing = {
                    editingListing = openDetail
                    detailListingId = null
                    selectedTab = MainTab.CREATE
                },
                onDeleteListing = {
                    viewModel.deleteListing(openDetail.id) {
                        detailListingId = null
                    }
                },
                onReport = { type, targetId, targetTitle, reason, details ->
                    viewModel.submitReport(type, targetId, targetTitle, reason, details) {}
                },
                onRelatedClick = { detailListingId = it },
                onOwnerProfileClick = { prof ->
                    detailListingId = null
                    inspectedMemberProfile = prof
                }
            )
        }
        return
    }

    if (showMatchesScreen) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { _ ->
            MatchesScreen(
                matches = perfectMatches,
                currentUserId = user.uid,
                onBack = { showMatchesScreen = false },
                onListingClick = { id ->
                    showMatchesScreen = false
                    detailListingId = id
                }
            )
        }
        return
    }

    val member = inspectedMemberProfile
    if (member != null) {
        val memberListings = remember(allListings, member) {
            allListings.filter { it.ownerId == member.userId }
        }
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { _ ->
            ProfileScreen(
                isOwnProfile = member.userId == user.uid,
                account = account,
                profile = member,
                listings = memberListings,
                reviews = reviews,
                savedIds = savedIds,
                onBack = { inspectedMemberProfile = null },
                onListingClick = { id ->
                    inspectedMemberProfile = null
                    detailListingId = id
                },
                onToggleSave = { viewModel.toggleSaved(it) },
                onReportUser = { reason, details ->
                    viewModel.submitReport("USER", member.userId, member.displayName, reason, details) {}
                }
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 720.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    if (tab != MainTab.CREATE) editingListing = null
                                    selectedTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        header = {
                            SwaplyEmblem(size = 34.dp)
                        },
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        MainTab.entries.forEach { tab ->
                            val selected = selectedTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    if (tab != MainTab.CREATE) editingListing = null
                                    selectedTab = tab
                                },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        modifier = Modifier.size(22.dp)
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        MainTab.HOME -> HomeScreen(
                            account = account,
                            listings = allListings,
                            exchanges = exchanges,
                            communityProfiles = communityProfiles,
                            perfectMatches = perfectMatches,
                            savedIds = savedIds,
                            onSearchSubmit = { query ->
                                viewModel.updateSearchQuery(query)
                                selectedTab = MainTab.EXPLORE
                            },
                            onCategoryClick = { cat ->
                                viewModel.selectCategory(cat)
                                selectedTab = MainTab.EXPLORE
                            },
                            onCreateListingClick = {
                                editingListing = null
                                selectedTab = MainTab.CREATE
                            },
                            onExploreAllClick = { selectedTab = MainTab.EXPLORE },
                            onViewMatchesClick = { showMatchesScreen = true },
                            onOpenExchangesClick = { selectedTab = MainTab.EXCHANGES },
                            onListingClick = { detailListingId = it },
                            onToggleSave = { viewModel.toggleSaved(it) },
                            onOpenUserProfile = { inspectedMemberProfile = it }
                        )

                        MainTab.EXPLORE -> ExploreScreen(
                            listings = allListings,
                            savedIds = savedIds,
                            filterState = filterState,
                            onQueryChange = viewModel::updateSearchQuery,
                            onSelectCategory = viewModel::selectCategory,
                            onSelectType = viewModel::selectType,
                            onSelectCondition = viewModel::selectCondition,
                            onLocationChange = viewModel::updateLocationFilter,
                            onToggleSavedOnly = viewModel::toggleSavedOnly,
                            onSetSort = viewModel::setSort,
                            onClearFilters = viewModel::clearFilters,
                            onToggleSave = viewModel::toggleSaved,
                            onListingClick = { detailListingId = it },
                            onViewMatchesClick = { showMatchesScreen = true }
                        )

                        MainTab.CREATE -> CreateListingScreen(
                            defaultLocation = account?.neighborhood ?: "Indiranagar, Bengaluru",
                            ownerName = account?.displayName ?: "SWAPLY Member",
                            editingListing = editingListing,
                            onCancelEdit = {
                                editingListing = null
                                selectedTab = MainTab.PROFILE
                            },
                            onPublish = { type, title, desc, cat, cond, exp, avail, loc, looking, prefs, imgKey, uris ->
                                val editItem = editingListing
                                if (editItem != null) {
                                    viewModel.updateListing(
                                        listingId = editItem.id,
                                        listingType = type,
                                        title = title,
                                        description = desc,
                                        category = cat,
                                        condition = cond,
                                        experienceLevel = exp,
                                        availability = avail,
                                        location = loc,
                                        lookingFor = looking,
                                        exchangePreferences = prefs,
                                        imageKey = imgKey,
                                        photoUris = uris
                                    ) {
                                        editingListing = null
                                        selectedTab = MainTab.EXPLORE
                                    }
                                } else {
                                    viewModel.createListing(
                                        listingType = type,
                                        title = title,
                                        description = desc,
                                        category = cat,
                                        condition = cond,
                                        experienceLevel = exp,
                                        availability = avail,
                                        location = loc,
                                        lookingFor = looking,
                                        exchangePreferences = prefs,
                                        imageKey = imgKey,
                                        photoUris = uris
                                    ) { newId ->
                                        selectedTab = MainTab.EXPLORE
                                        detailListingId = newId
                                    }
                                }
                            }
                        )

                        MainTab.EXCHANGES -> ExchangesScreen(
                            exchanges = exchanges,
                            currentUserId = user.uid,
                            onUpdateStatus = viewModel::updateExchangeStatus,
                            onSaveHandoverNote = viewModel::saveHandoverNote,
                            onMessagePartner = { ex ->
                                val partnerId = if (ex.proposerId == user.uid) ex.receiverId else ex.proposerId
                                val partnerName = if (ex.proposerId == user.uid) ex.receiverName else ex.proposerName
                                val existingConv = conversations.firstOrNull {
                                    partnerId in it.participantIds && user.uid in it.participantIds
                                }
                                viewModel.startOrSendMessage(
                                    existingConversationId = existingConv?.id,
                                    partnerId = partnerId,
                                    partnerName = partnerName,
                                    listingId = ex.targetListingId,
                                    listingTitle = ex.targetListingTitle,
                                    listingImageKey = "denim_jacket",
                                    messageText = "Hi ${partnerName.substringBefore(" ")}, let's coordinate the handover for '${ex.targetListingTitle}'!"
                                ) {
                                    selectedTab = MainTab.MESSAGES
                                }
                            },
                            onSubmitReview = { ex, rating, comment ->
                                viewModel.submitReview(ex, rating, comment) {}
                            },
                            onExploreClick = { selectedTab = MainTab.EXPLORE }
                        )

                        MainTab.MESSAGES -> MessagesScreen(
                            conversations = conversations,
                            activeConversationId = activeConversationId,
                            messages = activeMessages,
                            currentUserId = user.uid,
                            onSelectConversation = viewModel::selectConversation,
                            onSendMessage = { conv, text ->
                                val partnerId = if (conv.userAId == user.uid) conv.userBId else conv.userAId
                                val partnerName = if (conv.userAId == user.uid) conv.userBName else conv.userAName
                                viewModel.startOrSendMessage(
                                    existingConversationId = conv.id,
                                    partnerId = partnerId,
                                    partnerName = partnerName,
                                    listingId = conv.listingId,
                                    listingTitle = conv.listingTitle,
                                    listingImageKey = conv.listingImageKey,
                                    messageText = text
                                )
                            },
                            onExploreClick = { selectedTab = MainTab.EXPLORE },
                            onOpenListing = { detailListingId = it }
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            isOwnProfile = true,
                            account = account,
                            profile = ownPublicProfile,
                            listings = myListings,
                            reviews = reviews,
                            savedIds = savedIds,
                            onSaveProfileAndPrivacy = { name, hood, bio, photoUri, interests, skills, cats, hoodOnly, hideOnline, allowDms ->
                                viewModel.updateProfileAndPrivacy(
                                    displayName = name,
                                    neighborhood = hood,
                                    bio = bio,
                                    photoUri = photoUri,
                                    interests = interests,
                                    skills = skills,
                                    exchangeCategories = cats,
                                    showNeighborhoodOnly = hoodOnly,
                                    hideOnlineStatus = hideOnline,
                                    allowDirectMessages = allowDms
                                )
                            },
                            onListingClick = { detailListingId = it },
                            onToggleSave = viewModel::toggleSaved,
                            onSignOut = onSignOut
                        )
                    }
                }
            }
        }
    }
}
