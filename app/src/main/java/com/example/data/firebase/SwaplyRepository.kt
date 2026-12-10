package com.example.data.firebase

import android.content.Context
import com.example.R
import com.example.data.model.ChatMessage
import com.example.data.model.ConversationThread
import com.example.data.model.ExchangeProposal
import com.example.data.model.ExchangeReview
import com.example.data.model.ExchangeStatus
import com.example.data.model.ListingType
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.data.model.UserAccount
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SwaplyRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun unwrapAndLogFlowError(
        error: Throwable,
        operationType: OperationType,
        path: String,
        expectedUid: String
    ): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
        throw error
    }

    fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Refusing cross-user account read" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { it.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.GET, path, uid) }
        )
    }

    fun observePublicProfiles(userId: String): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "publicProfiles"
        emitAll(
            db.collection("publicProfiles")
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snap -> snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observePublicListings(userId: String): Flow<List<SwapListing>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "listings"
        emitAll(
            db.collection("listings")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(SwapListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeMyListings(userId: String): Flow<List<SwapListing>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "listings"
        emitAll(
            db.collection("listings")
                .whereEqualTo("ownerId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(SwapListing::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeExchanges(userId: String): Flow<List<ExchangeProposal>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "exchanges"
        emitAll(
            db.collection("exchanges")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap -> snap.toObjects(ExchangeProposal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeConversations(userId: String): Flow<List<ConversationThread>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "conversations"
        emitAll(
            db.collection("conversations")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap -> snap.toObjects(ConversationThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeMessages(userId: String, conversationId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "conversations/$conversationId/messages"
        emitAll(
            db.collection("conversations").document(conversationId)
                .collection("messages")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap -> snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    fun observeReviews(userId: String): Flow<List<ExchangeReview>> = flow {
        val uid = requireUserId()
        check(uid == userId)
        val path = "reviews"
        emitAll(
            db.collection("reviews")
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snap -> snap.toObjects(ExchangeReview::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { unwrapAndLogFlowError(it, OperationType.LIST, path, uid) }
        )
    }

    suspend fun ensureUserInitialized(user: FirebaseUser): Result<Unit> {
        val uid = user.uid
        val userPath = "users/$uid"
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val safeName = (user.displayName?.trim()?.takeIf { it.isNotEmpty() } ?: "SWAPLY Member").take(60)
            val safeEmail = (user.email?.trim()?.takeIf { it.length >= 3 } ?: "$uid@swaply.local").take(120)
            val photo = (user.photoUrl?.toString() ?: "").take(500)
            val memberSince = SimpleDateFormat("MMM yyyy", Locale.ENGLISH).format(Date())

            if (!snap.exists()) {
                val userPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "neighborhood" to "Indiranagar, Bengaluru",
                    "bio" to "",
                    "photoUri" to photo,
                    "onboardingCompleted" to false,
                    "showNeighborhoodOnly" to true,
                    "hideOnlineStatus" to false,
                    "allowDirectMessages" to true,
                    "savedListingIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val publicRef = db.collection("publicProfiles").document(uid)
                val publicPayload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "neighborhood" to "Indiranagar, Bengaluru",
                    "bio" to "Excited to swap goods, skills & services without money.",
                    "photoUri" to photo,
                    "avatarKey" to "default",
                    "interests" to emptyList<String>(),
                    "skills" to emptyList<String>(),
                    "exchangeCategories" to emptyList<String>(),
                    "verifiedEmail" to user.isEmailVerified,
                    "discoverable" to true,
                    "ratingAvg" to 5.0,
                    "reviewCount" to 0L,
                    "completedExchanges" to 0L,
                    "memberSinceLabel" to memberSince,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                val batch = db.batch()
                batch.set(userRef, userPayload)
                batch.set(publicRef, publicPayload)
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userPath)
            Result.failure(e)
        }
    }

    suspend fun completeOnboarding(
        displayName: String,
        neighborhood: String,
        bio: String,
        photoUri: String,
        interests: List<String>,
        skills: List<String>,
        exchangeCategories: List<String>
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().ifEmpty { "SWAPLY Member" }.take(60)
            val cleanNeighborhood = neighborhood.trim().ifEmpty { "Bengaluru, India" }.take(80)
            val cleanBio = bio.trim().take(300)
            val cleanPhoto = photoUri.trim().take(500)
            val cleanInterests = interests.map { it.trim() }.filter { it.isNotEmpty() }.take(15)
            val cleanSkills = skills.map { it.trim() }.filter { it.isNotEmpty() }.take(15)
            val cleanCategories = exchangeCategories.map { it.trim() }.filter { it.isNotEmpty() }.take(10)

            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "neighborhood" to cleanNeighborhood,
                    "bio" to cleanBio,
                    "photoUri" to cleanPhoto,
                    "onboardingCompleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("publicProfiles").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "neighborhood" to cleanNeighborhood,
                    "bio" to cleanBio.ifEmpty { "Swapping skills and mindful goods on SWAPLY." },
                    "photoUri" to cleanPhoto,
                    "interests" to cleanInterests,
                    "skills" to cleanSkills,
                    "exchangeCategories" to cleanCategories,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileAndPrivacy(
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
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = displayName.trim().ifEmpty { "SWAPLY Member" }.take(60)
            val cleanNeighborhood = neighborhood.trim().take(80)
            val cleanBio = bio.trim().take(300)
            val cleanPhoto = photoUri.trim().take(500)
            val cleanInterests = interests.map { it.trim() }.filter { it.isNotEmpty() }.take(15)
            val cleanSkills = skills.map { it.trim() }.filter { it.isNotEmpty() }.take(15)
            val cleanCategories = exchangeCategories.map { it.trim() }.filter { it.isNotEmpty() }.take(10)

            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "neighborhood" to cleanNeighborhood,
                    "bio" to cleanBio,
                    "photoUri" to cleanPhoto,
                    "showNeighborhoodOnly" to showNeighborhoodOnly,
                    "hideOnlineStatus" to hideOnlineStatus,
                    "allowDirectMessages" to allowDirectMessages,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("publicProfiles").document(uid),
                mapOf(
                    "displayName" to cleanName,
                    "neighborhood" to cleanNeighborhood,
                    "bio" to cleanBio,
                    "photoUri" to cleanPhoto,
                    "interests" to cleanInterests,
                    "skills" to cleanSkills,
                    "exchangeCategories" to cleanCategories,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSavedListing(currentSaved: List<String>, listingId: String): Result<Boolean> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val isAdding = !currentSaved.contains(listingId)
            val updated = if (isAdding) {
                (currentSaved + listingId).distinct().take(50)
            } else {
                currentSaved.filterNot { it == listingId }
            }
            db.collection("users").document(uid).update(
                mapOf(
                    "savedListingIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(isAdding)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createListing(
        ownerName: String,
        ownerVerified: Boolean,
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
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("listings").document()
        return try {
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanLoc = location.trim()
            val cleanLooking = lookingFor.trim()
            require(cleanTitle.length in 2..100) { "Title must be between 2 and 100 characters" }
            require(cleanDesc.length in 5..1000) { "Description must be between 5 and 1000 characters" }
            require(cleanLoc.length in 2..100) { "Location must be between 2 and 100 characters" }
            require(cleanLooking.length in 2..150) { "Please specify what you want in exchange" }

            val payload = mapOf(
                "ownerId" to uid,
                "ownerName" to ownerName.trim().ifEmpty { "SWAPLY Member" }.take(60),
                "ownerVerified" to ownerVerified,
                "listingType" to listingType.wireValue,
                "title" to cleanTitle,
                "description" to cleanDesc,
                "category" to category.trim().take(60),
                "condition" to condition.trim().take(30),
                "experienceLevel" to experienceLevel.trim().take(40),
                "availability" to availability.trim().take(100),
                "location" to cleanLoc,
                "lookingFor" to cleanLooking,
                "exchangePreferences" to exchangePreferences.trim().take(300),
                "imageKey" to imageKey.trim().take(80),
                "photoUris" to photoUris.take(5).map { it.take(500) },
                "visibility" to "PUBLIC",
                "status" to "ACTIVE",
                "popularScore" to 10L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateListing(
        listingId: String,
        ownerName: String,
        ownerVerified: Boolean,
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
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "listings/$listingId"
        return try {
            require(listingId.isNotBlank() && !listingId.startsWith("sample_")) { "Cannot edit showcase listing" }
            val cleanTitle = title.trim()
            val cleanDesc = description.trim()
            val cleanLoc = location.trim()
            val cleanLooking = lookingFor.trim()
            require(cleanTitle.length in 2..100) { "Title must be between 2 and 100 characters" }
            require(cleanDesc.length in 5..1000) { "Description must be between 5 and 1000 characters" }
            require(cleanLoc.length in 2..100) { "Location must be between 2 and 100 characters" }
            require(cleanLooking.length in 2..150) { "Please specify what you want in exchange" }

            db.collection("listings").document(listingId).update(
                mapOf(
                    "ownerName" to ownerName.trim().ifEmpty { "SWAPLY Member" }.take(60),
                    "ownerVerified" to ownerVerified,
                    "listingType" to listingType.wireValue,
                    "title" to cleanTitle,
                    "description" to cleanDesc,
                    "category" to category.trim().take(60),
                    "condition" to condition.trim().take(30),
                    "experienceLevel" to experienceLevel.trim().take(40),
                    "availability" to availability.trim().take(100),
                    "location" to cleanLoc,
                    "lookingFor" to cleanLooking,
                    "exchangePreferences" to exchangePreferences.trim().take(300),
                    "imageKey" to imageKey.trim().take(80),
                    "photoUris" to photoUris.take(5).map { it.take(500) },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteListing(listingId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "listings/$listingId"
        return try {
            require(listingId.isNotBlank() && !listingId.startsWith("sample_"))
            db.collection("listings").document(listingId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun proposeExchange(
        proposerName: String,
        targetListing: SwapListing,
        offeredListingId: String,
        offeredListingTitle: String,
        offeredDescription: String,
        personalMessage: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("exchanges").document()
        return try {
            require(targetListing.ownerId != uid) { "You cannot propose an exchange with yourself." }
            val cleanOfferTitle = offeredListingTitle.trim().take(100)
            val cleanOfferDesc = offeredDescription.trim().take(400)
            val cleanMsg = personalMessage.trim().take(500)
            require(cleanOfferTitle.isNotEmpty()) { "Please choose or describe what you are offering" }
            require(cleanOfferDesc.length >= 2) { "Please explain what you are offering" }
            require(cleanMsg.isNotEmpty()) { "Please add a short personal note" }

            val payload = mapOf(
                "proposerId" to uid,
                "proposerName" to proposerName.trim().ifEmpty { "SWAPLY Member" }.take(60),
                "receiverId" to targetListing.ownerId,
                "receiverName" to targetListing.ownerName.trim().ifEmpty { "Partner" }.take(60),
                "participantIds" to listOf(uid, targetListing.ownerId),
                "offeredListingId" to offeredListingId.ifBlank { "custom_offer" },
                "offeredListingTitle" to cleanOfferTitle,
                "offeredDescription" to cleanOfferDesc,
                "targetListingId" to targetListing.id,
                "targetListingTitle" to targetListing.title.take(100),
                "targetCategory" to targetListing.category.take(60),
                "personalMessage" to cleanMsg,
                "counterOfferNote" to "",
                "handoverNote" to "",
                "status" to ExchangeStatus.PENDING.wireValue,
                "lastUpdatedBy" to uid,
                "proposerReviewed" to false,
                "receiverReviewed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateExchangeStatus(
        exchangeId: String,
        newStatus: ExchangeStatus,
        counterOfferNote: String? = null,
        handoverNote: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "exchanges/$exchangeId"
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus.wireValue,
                "lastUpdatedBy" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (counterOfferNote != null) {
                updates["counterOfferNote"] = counterOfferNote.trim().take(500)
            }
            if (handoverNote != null) {
                updates["handoverNote"] = handoverNote.trim().take(500)
            }
            db.collection("exchanges").document(exchangeId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateHandoverNote(exchangeId: String, handoverNote: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "exchanges/$exchangeId"
        return try {
            db.collection("exchanges").document(exchangeId).update(
                mapOf(
                    "handoverNote" to handoverNote.trim().take(500),
                    "lastUpdatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startOrSendMessage(
        existingConversationId: String?,
        currentUserName: String,
        partnerId: String,
        partnerName: String,
        listingId: String,
        listingTitle: String,
        listingImageKey: String,
        messageText: String
    ): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val cleanText = messageText.trim().take(1000)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message cannot be empty"))

        val convId = existingConversationId?.takeIf { it.isNotBlank() }
            ?: listOf(uid, partnerId).sorted().joinToString("_").take(120)
        val convRef = db.collection("conversations").document(convId)
        val msgRef = convRef.collection("messages").document()

        return try {
            val existingConv = convRef.get().await()
            val participants = listOf(uid, partnerId)
            val batch = db.batch()
            if (!existingConv.exists()) {
                batch.set(
                    convRef,
                    mapOf(
                        "participantIds" to participants,
                        "userAId" to uid,
                        "userAName" to currentUserName.trim().ifEmpty { "SWAPLY Member" }.take(60),
                        "userBId" to partnerId,
                        "userBName" to partnerName.trim().ifEmpty { "Partner" }.take(60),
                        "listingId" to listingId.take(128),
                        "listingTitle" to listingTitle.take(100),
                        "listingImageKey" to listingImageKey.take(80),
                        "lastMessageText" to cleanText.take(500),
                        "lastSenderId" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    convRef,
                    mapOf(
                        "lastMessageText" to cleanText.take(500),
                        "lastSenderId" to uid,
                        "listingId" to listingId.take(128),
                        "listingTitle" to listingTitle.take(100),
                        "listingImageKey" to listingImageKey.take(80),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.set(
                msgRef,
                mapOf(
                    "senderId" to uid,
                    "senderName" to currentUserName.trim().ifEmpty { "SWAPLY Member" }.take(60),
                    "participantIds" to participants,
                    "text" to cleanText,
                    "listingRefTitle" to listingTitle.take(100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(convId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, convRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitReview(
        exchange: ExchangeProposal,
        reviewerName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val reviewRef = db.collection("reviews").document()
        return try {
            val isProposer = exchange.proposerId == uid
            val revieweeId = if (isProposer) exchange.receiverId else exchange.proposerId
            val revieweeName = if (isProposer) exchange.receiverName else exchange.proposerName
            val cleanComment = comment.trim().take(500)
            require(cleanComment.length >= 2) { "Please write a brief review" }
            require(rating in 1..5) { "Rating must be between 1 and 5" }

            val batch = db.batch()
            batch.set(
                reviewRef,
                mapOf(
                    "exchangeId" to exchange.id,
                    "reviewerId" to uid,
                    "reviewerName" to reviewerName.trim().ifEmpty { "SWAPLY Member" }.take(60),
                    "revieweeId" to revieweeId,
                    "revieweeName" to revieweeName.trim().ifEmpty { "Partner" }.take(60),
                    "rating" to rating.toLong(),
                    "comment" to cleanComment,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            val reviewFlagKey = if (isProposer) "proposerReviewed" else "receiverReviewed"
            batch.update(
                db.collection("exchanges").document(exchange.id),
                mapOf(
                    reviewFlagKey to true,
                    "lastUpdatedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, reviewRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitSafetyReport(
        targetType: String,
        targetId: String,
        targetTitle: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val docRef = db.collection("reports").document()
        return try {
            val cleanReason = reason.trim().take(120)
            require(cleanReason.length >= 2) { "Please select or enter a reason" }
            docRef.set(
                mapOf(
                    "reporterId" to uid,
                    "targetType" to if (targetType == "USER") "USER" else "LISTING",
                    "targetId" to targetId.take(128),
                    "targetTitle" to targetTitle.trim().ifEmpty { "Reported item" }.take(120),
                    "reason" to cleanReason,
                    "details" to details.trim().take(600),
                    "status" to "SUBMITTED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
