package com.example.data.seed

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.model.ExchangeReview
import com.example.data.model.ItemCondition
import com.example.data.model.ListingCategory
import com.example.data.model.ListingType
import com.example.data.model.LookingForPrompt
import com.example.data.model.PublicProfile
import com.example.data.model.SwapListing
import com.example.data.model.TestimonialSample
import com.google.firebase.Timestamp
import java.util.Date

object SampleMarketplaceData {

    @DrawableRes
    fun drawableForKey(imageKey: String): Int {
        return when (imageKey) {
            "denim_jacket" -> R.drawable.img_denim_jacket
            "alchemist_book" -> R.drawable.img_alchemist_book
            "photography_camera" -> R.drawable.img_photography_camera
            "ceramic_vase" -> R.drawable.img_ceramic_vase
            "graphic_design" -> R.drawable.img_graphic_design
            "money_plant" -> R.drawable.img_money_plant
            "study_table" -> R.drawable.img_item_home_craft
            "crochet_tote" -> R.drawable.img_crochet_tote
            "guitar_lessons" -> R.drawable.img_guitar_lessons
            "hero_exchange" -> R.drawable.img_hero_exchange
            else -> R.drawable.img_item_denim_books
        }
    }

    private fun sampleTimestamp(hoursAgo: Long): Timestamp {
        val ms = System.currentTimeMillis() - hoursAgo * 3_600_000L
        return Timestamp(Date(ms))
    }

    val sampleProfiles: List<PublicProfile> = listOf(
        PublicProfile(
            id = "demo_ananya",
            userId = "demo_ananya",
            displayName = "Ananya Sharma",
            neighborhood = "Indiranagar, Bengaluru",
            bio = "Sustainable fashion lover & weekend potter. Always happy to swap wardrobe staples and indoor greens.",
            interests = listOf("Sustainable Fashion", "Ceramics", "Indie Coffee"),
            skills = listOf("Wardrobe Styling", "Plant Care"),
            exchangeCategories = listOf(ListingCategory.CLOTHING.displayName, ListingCategory.HOME.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.9,
            reviewCount = 14L,
            completedExchanges = 16L,
            memberSinceLabel = "Mar 2025"
        ),
        PublicProfile(
            id = "demo_rohan",
            userId = "demo_rohan",
            displayName = "Rohan Verma",
            neighborhood = "Bandra West, Mumbai",
            bio = "Product designer & avid reader. Cycling through fiction paperbacks and swapping vinyl or books.",
            interests = listOf("Fiction", "Architecture", "Coffee"),
            skills = listOf("UI Critique", "Book Curation"),
            exchangeCategories = listOf(ListingCategory.BOOKS.displayName, ListingCategory.ELECTRONICS.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.8,
            reviewCount = 9L,
            completedExchanges = 11L,
            memberSinceLabel = "Jun 2025"
        ),
        PublicProfile(
            id = "demo_kabir",
            userId = "demo_kabir",
            displayName = "Kabir Mehta",
            neighborhood = "Hauz Khas, New Delhi",
            bio = "Documentary & portrait photographer trading studio sessions for acoustic guitar lessons.",
            interests = listOf("Street Photography", "Acoustic Music", "Film"),
            skills = listOf("Portrait Photography", "Lightroom Editing"),
            exchangeCategories = listOf(ListingCategory.SERVICES.displayName, ListingCategory.SKILLS.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 5.0,
            reviewCount = 18L,
            completedExchanges = 21L,
            memberSinceLabel = "Jan 2025"
        ),
        PublicProfile(
            id = "demo_meera",
            userId = "demo_meera",
            displayName = "Meera Nair",
            neighborhood = "Koregaon Park, Pune",
            bio = "Small-batch ceramicist crafting stoneware vases & planters in exchange for lush houseplants.",
            interests = listOf("Wheel Pottery", "Urban Gardening", "Zero Waste"),
            skills = listOf("Ceramic Glazing", "Handbuilding"),
            exchangeCategories = listOf(ListingCategory.ART.displayName, ListingCategory.HOME.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.9,
            reviewCount = 12L,
            completedExchanges = 15L,
            memberSinceLabel = "Apr 2025"
        ),
        PublicProfile(
            id = "demo_siddharth",
            userId = "demo_siddharth",
            displayName = "Siddharth Rao",
            neighborhood = "Koramangala, Bengaluru",
            bio = "Brand & visual designer offering logo/poster design skills in exchange for product photography.",
            interests = listOf("Typography", "Brand Systems", "Analog Cameras"),
            skills = listOf("Graphic Design", "Brand Identity"),
            exchangeCategories = listOf(ListingCategory.SKILLS.displayName, ListingCategory.SERVICES.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.8,
            reviewCount = 10L,
            completedExchanges = 12L,
            memberSinceLabel = "May 2025"
        ),
        PublicProfile(
            id = "demo_tara",
            userId = "demo_tara",
            displayName = "Tara Kapoor",
            neighborhood = "Jubilee Hills, Hyderabad",
            bio = "Propagating healthy indoor money plants and ferns. Looking for handcrafted terracotta or ceramic planters.",
            interests = listOf("Botany", "Pottery", "Tea Rituals"),
            skills = listOf("Plant Propagation"),
            exchangeCategories = listOf(ListingCategory.HOME.displayName, ListingCategory.ART.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.9,
            reviewCount = 7L,
            completedExchanges = 8L,
            memberSinceLabel = "Aug 2025"
        ),
        PublicProfile(
            id = "demo_vikram",
            userId = "demo_vikram",
            displayName = "Vikram Joshi",
            neighborhood = "Powai, Mumbai",
            bio = "Architect refreshing my home studio. Swapping solid wood furniture for storage & shelves.",
            interests = listOf("Woodworking", "Minimal Interiors", "Cycling"),
            skills = listOf("CAD Drafting"),
            exchangeCategories = listOf(ListingCategory.HOME.displayName, ListingCategory.ELECTRONICS.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.7,
            reviewCount = 6L,
            completedExchanges = 7L,
            memberSinceLabel = "Jul 2025"
        ),
        PublicProfile(
            id = "demo_diya",
            userId = "demo_diya",
            displayName = "Diya Sen",
            neighborhood = "Adyar, Chennai",
            bio = "Textile artist crocheting organic cotton totes and bookmarks. Always hunting for watercolor & sketch supplies.",
            interests = listOf("Crochet", "Watercolor", "Slow Living"),
            skills = listOf("Crochet Patterns", "Natural Dyeing"),
            exchangeCategories = listOf(ListingCategory.ART.displayName, ListingCategory.BOOKS.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 5.0,
            reviewCount = 11L,
            completedExchanges = 13L,
            memberSinceLabel = "Feb 2025"
        ),
        PublicProfile(
            id = "demo_arjun",
            userId = "demo_arjun",
            displayName = "Arjun Malhotra",
            neighborhood = "Hauz Khas, New Delhi",
            bio = "Indie guitarist & music teacher. Trading beginner-to-intermediate acoustic guitar sessions for portrait photography.",
            interests = listOf("Fingerstyle Guitar", "Songwriting", "Live Gigs"),
            skills = listOf("Guitar Lessons", "Music Theory"),
            exchangeCategories = listOf(ListingCategory.SKILLS.displayName, ListingCategory.SERVICES.displayName),
            verifiedEmail = true,
            discoverable = true,
            ratingAvg = 4.9,
            reviewCount = 15L,
            completedExchanges = 17L,
            memberSinceLabel = "Jan 2025"
        )
    )

    val sampleListings: List<SwapListing> = listOf(
        SwapListing(
            id = "sample_denim_jacket",
            ownerId = "demo_ananya",
            ownerName = "Ananya Sharma",
            ownerVerified = true,
            listingType = ListingType.PRODUCT.wireValue,
            title = "Denim Jacket",
            description = "Classic mid-wash indigo denim jacket (Size M). Gently worn twice, heavyweight breathable cotton with brass buttons and crisp stitching.",
            category = ListingCategory.CLOTHING.displayName,
            condition = ItemCondition.LIKE_NEW.label,
            experienceLevel = "",
            availability = "Weekends & evenings",
            location = "Indiranagar, Bengaluru",
            lookingFor = "A pair of sneakers (UK 7 / EU 40)",
            exchangePreferences = "Prefer clean canvas or lifestyle sneakers. Happy to meet at a café near Indiranagar Metro.",
            imageKey = "denim_jacket",
            popularScore = 94L,
            createdAt = sampleTimestamp(3)
        ),
        SwapListing(
            id = "sample_alchemist_book",
            ownerId = "demo_rohan",
            ownerName = "Rohan Verma",
            ownerVerified = true,
            listingType = ListingType.PRODUCT.wireValue,
            title = "The Alchemist – Paperback",
            description = "Well-kept paperback copy of Paulo Coelho's The Alchemist. Clean spine, zero annotations or dog-eared pages.",
            category = ListingCategory.BOOKS.displayName,
            condition = ItemCondition.GOOD.label,
            experienceLevel = "",
            availability = "Weekday evenings",
            location = "Bandra West, Mumbai",
            lookingFor = "Another fiction book",
            exchangePreferences = "Open to contemporary literary fiction, Murakami, or Indian authors in English.",
            imageKey = "alchemist_book",
            popularScore = 88L,
            createdAt = sampleTimestamp(6)
        ),
        SwapListing(
            id = "sample_photography_services",
            ownerId = "demo_kabir",
            ownerName = "Kabir Mehta",
            ownerVerified = true,
            listingType = ListingType.SERVICE.wireValue,
            title = "Photography Services",
            description = "2-hour outdoor portrait, portfolio, or product photography session on a Fujifilm mirrorless kit, including 25 colour-graded edits.",
            category = ListingCategory.SERVICES.displayName,
            condition = "",
            experienceLevel = "Expert (5+ years)",
            availability = "Saturdays & Sundays, 7 AM – 11 AM",
            location = "Hauz Khas, New Delhi",
            lookingFor = "Guitar lessons",
            exchangePreferences = "Looking for 4 beginner-to-intermediate acoustic guitar sessions in South Delhi or online.",
            imageKey = "photography_camera",
            popularScore = 97L,
            createdAt = sampleTimestamp(8)
        ),
        SwapListing(
            id = "sample_ceramic_vase",
            ownerId = "demo_meera",
            ownerName = "Meera Nair",
            ownerVerified = true,
            listingType = ListingType.PRODUCT.wireValue,
            title = "Handmade Ceramic Vase",
            description = "Wheel-thrown speckled stoneware vase (22 cm tall) with a warm matte cream glaze. Watertight and ideal for dried botanicals or stems.",
            category = ListingCategory.ART.displayName,
            condition = ItemCondition.NEW.label,
            experienceLevel = "",
            availability = "Flexible daytime",
            location = "Koregaon Park, Pune",
            lookingFor = "Indoor plants",
            exchangePreferences = "Would love healthy pothos, monstera cuttings, or peace lilies in good soil.",
            imageKey = "ceramic_vase",
            popularScore = 91L,
            createdAt = sampleTimestamp(12)
        ),
        SwapListing(
            id = "sample_graphic_design",
            ownerId = "demo_siddharth",
            ownerName = "Siddharth Rao",
            ownerVerified = true,
            listingType = ListingType.SKILL.wireValue,
            title = "Graphic Design Skills",
            description = "Hands-on brand identity, poster design, or Figma portfolio review. Happy to design social kits or mentor you over 3 sessions.",
            category = ListingCategory.SKILLS.displayName,
            condition = "",
            experienceLevel = "Advanced (4 years)",
            availability = "Tue & Thu evenings or Online",
            location = "Koramangala, Bengaluru (or Online)",
            lookingFor = "Photography assistance",
            exchangePreferences = "Need help shooting ceramic & lifestyle product photos or learning studio lighting basics.",
            imageKey = "graphic_design",
            popularScore = 85L,
            createdAt = sampleTimestamp(16)
        ),
        SwapListing(
            id = "sample_money_plant",
            ownerId = "demo_tara",
            ownerName = "Tara Kapoor",
            ownerVerified = true,
            listingType = ListingType.PRODUCT.wireValue,
            title = "Indoor Money Plant",
            description = "Thriving, root-established indoor money plant / Pilea in breathable potting mix. Easy-care foliage that brightens any study desk.",
            category = ListingCategory.HOME.displayName,
            condition = ItemCondition.LIKE_NEW.label,
            experienceLevel = "",
            availability = "Mornings & weekends",
            location = "Jubilee Hills, Hyderabad",
            lookingFor = "A handmade planter",
            exchangePreferences = "Looking for a ceramic or terracotta planter (15–20 cm diameter) with a drainage saucer.",
            imageKey = "money_plant",
            popularScore = 89L,
            createdAt = sampleTimestamp(20)
        ),
        SwapListing(
            id = "sample_study_table",
            ownerId = "demo_vikram",
            ownerName = "Vikram Joshi",
            ownerVerified = true,
            listingType = ListingType.PRODUCT.wireValue,
            title = "Wooden Study Table",
            description = "Solid sheesham-finish compact study desk (110 x 55 cm) with smooth matte grain and sturdy legs. Fits laptops, books, and lamps comfortably.",
            category = ListingCategory.HOME.displayName,
            condition = ItemCondition.GOOD.label,
            experienceLevel = "",
            availability = "Sunday afternoons",
            location = "Powai, Mumbai",
            lookingFor = "A bookshelf",
            exchangePreferences = "Looking for a 3-tier or 4-tier wooden or metal bookshelf. Pickup near Hiranandani Gardens.",
            imageKey = "study_table",
            popularScore = 82L,
            createdAt = sampleTimestamp(28)
        ),
        SwapListing(
            id = "sample_crochet_tote",
            ownerId = "demo_diya",
            ownerName = "Diya Sen",
            ownerVerified = true,
            listingType = ListingType.PRODUCT.wireValue,
            title = "Crochet Tote Bag",
            description = "Hand-crocheted granny-square tote bag in unbleached organic cotton yarn with wooden bead accents. Spacious enough for a 14-inch laptop and books.",
            category = ListingCategory.ART.displayName,
            condition = ItemCondition.NEW.label,
            experienceLevel = "",
            availability = "Weekends",
            location = "Adyar, Chennai",
            lookingFor = "Art supplies",
            exchangePreferences = "Seeking cold-press watercolor paper, gouache tubes, or fine-liner sketch pens.",
            imageKey = "crochet_tote",
            popularScore = 93L,
            createdAt = sampleTimestamp(34)
        ),
        SwapListing(
            id = "sample_guitar_lessons",
            ownerId = "demo_arjun",
            ownerName = "Arjun Malhotra",
            ownerVerified = true,
            listingType = ListingType.SKILL.wireValue,
            title = "Acoustic Guitar Lessons",
            description = "4 structured 60-minute acoustic guitar lessons covering chord transitions, strumming rhythms, and fingerpicking for beginners or intermediates.",
            category = ListingCategory.SKILLS.displayName,
            condition = "",
            experienceLevel = "Expert (7 years)",
            availability = "Evenings & Weekends (In-person or Online)",
            location = "Hauz Khas, New Delhi",
            lookingFor = "Photography services",
            exchangePreferences = "Looking for crisp live performance or artist portrait photography for my upcoming indie EP.",
            imageKey = "guitar_lessons",
            popularScore = 90L,
            createdAt = sampleTimestamp(40)
        )
    )

    val lookingForPrompts: List<LookingForPrompt> = listOf(
        LookingForPrompt(
            id = "lf_1",
            requesterName = "Kabir Mehta",
            neighborhood = "Hauz Khas, New Delhi",
            wantedItem = "Guitar lessons (4 sessions)",
            offeringInReturn = "Portrait or event photography services",
            category = ListingCategory.SKILLS,
            relatedListingId = "sample_photography_services"
        ),
        LookingForPrompt(
            id = "lf_2",
            requesterName = "Meera Nair",
            neighborhood = "Koregaon Park, Pune",
            wantedItem = "Healthy indoor plants or cuttings",
            offeringInReturn = "Wheel-thrown ceramic vase",
            category = ListingCategory.HOME,
            relatedListingId = "sample_ceramic_vase"
        ),
        LookingForPrompt(
            id = "lf_3",
            requesterName = "Diya Sen",
            neighborhood = "Adyar, Chennai",
            wantedItem = "Watercolor & sketching art supplies",
            offeringInReturn = "Handcrafted organic cotton crochet tote",
            category = ListingCategory.ART,
            relatedListingId = "sample_crochet_tote"
        ),
        LookingForPrompt(
            id = "lf_4",
            requesterName = "Ananya Sharma",
            neighborhood = "Indiranagar, Bengaluru",
            wantedItem = "Clean casual sneakers (UK 7)",
            offeringInReturn = "Classic Indigo Denim Jacket",
            category = ListingCategory.CLOTHING,
            relatedListingId = "sample_denim_jacket"
        )
    )

    val sampleReviews: List<ExchangeReview> = listOf(
        ExchangeReview(
            id = "sample_rev_1",
            exchangeId = "sample_ex_1",
            reviewerId = "demo_arjun",
            reviewerName = "Arjun Malhotra",
            revieweeId = "demo_kabir",
            revieweeName = "Kabir Mehta",
            rating = 5L,
            comment = "Kabir shot incredible natural-light portraits for my acoustic EP in exchange for four guitar sessions. Warm, punctual, zero money involved!",
            visibility = "PUBLIC",
            createdAt = sampleTimestamp(72)
        ),
        ExchangeReview(
            id = "sample_rev_2",
            exchangeId = "sample_ex_2",
            reviewerId = "demo_tara",
            reviewerName = "Tara Kapoor",
            revieweeId = "demo_meera",
            revieweeName = "Meera Nair",
            rating = 5L,
            comment = "Meera's stoneware vase is even prettier in person. We met at a neighbourhood café and swapped plants for pottery.",
            visibility = "PUBLIC",
            createdAt = sampleTimestamp(96)
        )
    )

    val sampleTestimonials: List<TestimonialSample> = listOf(
        TestimonialSample(
            name = "Aarav K. (Sample Story)",
            city = "Bengaluru",
            quote = "I traded two coding mentorship sessions for a handmade ceramic pour-over set and three fiction books. SWAPLY feels like a warm neighbourhood studio.",
            swappedSummary = "Python Mentorship ↔ Pour-over Set & Books"
        ),
        TestimonialSample(
            name = "Niharika P. (Sample Story)",
            city = "Pune",
            quote = "My closet had jackets I hadn't worn in a year. Within a weekend I swapped one for running shoes and met a fellow sustainability enthusiast nearby.",
            swappedSummary = "Denim Jacket ↔ Lifestyle Sneakers"
        ),
        TestimonialSample(
            name = "Devansh M. (Sample Story)",
            city = "New Delhi",
            quote = "Learning acoustic guitar without spending a rupee—by offering weekend portrait photography in return—made the whole exchange deeply rewarding.",
            swappedSummary = "Portrait Shoot ↔ 4 Guitar Lessons"
        )
    )
}
