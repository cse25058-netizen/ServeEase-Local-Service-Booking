package com.example.data

object SeedData {
    private val now = System.currentTimeMillis()
    private const val HOUR = 3_600_000L
    private const val DAY = 86_400_000L

    val users = listOf(
        UserEntity("u_cust_1", "Aarav Mehta", "aarav.mehta@example.com", "CUSTOMER", "+1 555-0142", "Downtown North"),
        UserEntity("u_cust_2", "Maya Patel", "maya.patel@example.com", "CUSTOMER", "+1 555-0188", "Oakridge Hills"),
        UserEntity("u_prov_1", "Daniel Brooks", "daniel@voltcraft.example.com", "PROVIDER", "+1 555-0211", "Downtown & Midtown"),
        UserEntity("u_prov_2", "Priya Nair", "priya@flowfix.example.com", "PROVIDER", "+1 555-0244", "Oakridge & Westside"),
        UserEntity("u_prov_3", "Sofia Morales", "sofia@sparklehome.example.com", "PROVIDER", "+1 555-0277", "Citywide"),
        UserEntity("u_prov_4", "Kenji Takahashi", "kenji@appliancemed.example.com", "PROVIDER", "+1 555-0299", "Midtown & Eastpark"),
        UserEntity("u_prov_5", "Marcus Grant", "marcus@brightwire.example.com", "PROVIDER", "+1 555-0315", "Southbay"),
        UserEntity("u_admin_1", "Elena Vance", "admin@serveease.example.com", "ADMIN", "+1 555-0100", "HQ Operations")
    )

    val providers = listOf(
        ProviderProfileEntity(
            id = "p_1",
            userId = "u_prov_1",
            businessName = "VoltCraft Electrical",
            ownerName = "Daniel Brooks",
            category = ServiceCategory.ELECTRICIAN.name,
            bio = "Licensed residential electrician specializing in circuit diagnostics, panel upgrades, EV chargers, and smart lighting installations.",
            serviceArea = "Downtown & Midtown",
            yearsExperience = 9,
            approvalStatus = ApprovalStatus.APPROVED.name,
            ratingAvg = 4.9,
            totalReviews = 2,
            completedJobs = 184,
            responseTime = "~15 min",
            verifiedBadge = true
        ),
        ProviderProfileEntity(
            id = "p_2",
            userId = "u_prov_2",
            businessName = "FlowFix Plumbing Co.",
            ownerName = "Priya Nair",
            category = ServiceCategory.PLUMBER.name,
            bio = "Fast leak detection, kitchen & bath fixture repairs, drain clearing, and water heater servicing with upfront fixed pricing.",
            serviceArea = "Oakridge & Westside",
            yearsExperience = 7,
            approvalStatus = ApprovalStatus.APPROVED.name,
            ratingAvg = 4.8,
            totalReviews = 1,
            completedJobs = 142,
            responseTime = "~20 min",
            verifiedBadge = true
        ),
        ProviderProfileEntity(
            id = "p_3",
            userId = "u_prov_3",
            businessName = "SparkleHome Cleaners",
            ownerName = "Sofia Morales",
            category = ServiceCategory.CLEANER.name,
            bio = "Eco-friendly deep cleaning teams for apartments, kitchens, move-out refreshes, and weekly home maintenance.",
            serviceArea = "Citywide (8 mi radius)",
            yearsExperience = 6,
            approvalStatus = ApprovalStatus.APPROVED.name,
            ratingAvg = 4.7,
            totalReviews = 1,
            completedJobs = 260,
            responseTime = "~10 min",
            verifiedBadge = true
        ),
        ProviderProfileEntity(
            id = "p_4",
            userId = "u_prov_4",
            businessName = "ApplianceMed Tech",
            ownerName = "Kenji Takahashi",
            category = ServiceCategory.APPLIANCE.name,
            bio = "Certified technician for washers, dryers, refrigerators, dishwashers, and AC units across all major brands.",
            serviceArea = "Midtown & Eastpark",
            yearsExperience = 11,
            approvalStatus = ApprovalStatus.APPROVED.name,
            ratingAvg = 4.9,
            totalReviews = 1,
            completedJobs = 198,
            responseTime = "~25 min",
            verifiedBadge = true
        ),
        ProviderProfileEntity(
            id = "p_5",
            userId = "u_prov_5",
            businessName = "BrightWire Pros",
            ownerName = "Marcus Grant",
            category = ServiceCategory.ELECTRICIAN.name,
            bio = "New applicant awaiting admin verification for residential rewiring and ceiling fan installations.",
            serviceArea = "Southbay",
            yearsExperience = 4,
            approvalStatus = ApprovalStatus.PENDING.name,
            ratingAvg = 0.0,
            totalReviews = 0,
            completedJobs = 0,
            responseTime = "~30 min",
            verifiedBadge = false
        )
    )

    val services = listOf(
        ServiceEntity("s_1", "p_1", ServiceCategory.ELECTRICIAN.name, "Circuit Breaker & Safety Check", "Full panel inspection, loose terminal tightening, and load balancing report.", 75, 60),
        ServiceEntity("s_2", "p_1", ServiceCategory.ELECTRICIAN.name, "Smart Switch & Lighting Setup", "Install up to 4 smart dimmers or ceiling fixtures with app pairing.", 95, 90),
        ServiceEntity("s_3", "p_2", ServiceCategory.PLUMBER.name, "Kitchen Sink & Pipe Leak Repair", "Diagnose and seal under-sink leaks, trap replacements, and valve testing.", 65, 60),
        ServiceEntity("s_4", "p_2", ServiceCategory.PLUMBER.name, "High-Pressure Drain Clearing", "Clear slow or blocked bathroom and kitchen drains safely without harsh acids.", 85, 75),
        ServiceEntity("s_5", "p_3", ServiceCategory.CLEANER.name, "Deep Home Cleaning (2 BHK)", "Complete kitchen degreasing, bathroom sanitizing, dusting, and floor mopping.", 110, 150),
        ServiceEntity("s_6", "p_3", ServiceCategory.CLEANER.name, "Kitchen & Bath Express Refresh", "Targeted deep clean for high-traffic kitchen counters, appliances, and tiles.", 70, 90),
        ServiceEntity("s_7", "p_4", ServiceCategory.APPLIANCE.name, "AC Tune-Up & Filter Servicing", "Coil cleaning, drainage flush, coolant pressure check, and thermostat test.", 80, 75),
        ServiceEntity("s_8", "p_4", ServiceCategory.APPLIANCE.name, "Washing Machine Diagnostic & Fix", "Drum noise, drain pump, and error-code troubleshooting for front/top loaders.", 72, 60)
    )

    val slots = listOf(
        // VoltCraft
        AvailabilitySlotEntity("sl_1", "p_1", "Fri, Dec 18", "09:00 AM - 11:00 AM", isBooked = true, bookedByBookingId = "b_2"),
        AvailabilitySlotEntity("sl_2", "p_1", "Fri, Dec 18", "12:00 PM - 02:00 PM", isBooked = false),
        AvailabilitySlotEntity("sl_3", "p_1", "Sat, Dec 19", "10:00 AM - 12:00 PM", isBooked = false),
        AvailabilitySlotEntity("sl_4", "p_1", "Sat, Dec 19", "03:00 PM - 05:00 PM", isBooked = false),
        // FlowFix
        AvailabilitySlotEntity("sl_5", "p_2", "Fri, Dec 18", "10:00 AM - 12:00 PM", isBooked = false),
        AvailabilitySlotEntity("sl_6", "p_2", "Fri, Dec 18", "02:00 PM - 04:00 PM", isBooked = true, bookedByBookingId = "b_3"),
        AvailabilitySlotEntity("sl_7", "p_2", "Sat, Dec 19", "09:00 AM - 11:00 AM", isBooked = false),
        // SparkleHome
        AvailabilitySlotEntity("sl_8", "p_3", "Fri, Dec 18", "08:30 AM - 11:00 AM", isBooked = false),
        AvailabilitySlotEntity("sl_9", "p_3", "Sat, Dec 19", "01:00 PM - 03:30 PM", isBooked = false),
        // ApplianceMed
        AvailabilitySlotEntity("sl_10", "p_4", "Fri, Dec 18", "11:00 AM - 01:00 PM", isBooked = false),
        AvailabilitySlotEntity("sl_11", "p_4", "Sat, Dec 19", "02:00 PM - 04:00 PM", isBooked = false),
        AvailabilitySlotEntity("sl_12", "p_4", "Sun, Dec 20", "10:00 AM - 12:00 PM", isBooked = false)
    )

    val bookings = listOf(
        BookingEntity(
            id = "b_1",
            code = "SE-1042",
            customerId = "u_cust_1",
            customerName = "Aarav Mehta",
            providerId = "p_1",
            providerName = "VoltCraft Electrical",
            serviceId = "s_1",
            serviceTitle = "Circuit Breaker & Safety Check",
            category = ServiceCategory.ELECTRICIAN.name,
            slotId = "sl_2",
            dateLabel = "Fri, Dec 18",
            timeWindow = "12:00 PM - 02:00 PM",
            address = "412 Maple Ave, Apt 4B",
            notes = "Main breaker tripped twice when running microwave and kettle together.",
            totalPrice = 75,
            status = BookingStatus.REQUESTED.name,
            createdAt = now - 3 * HOUR,
            updatedAt = now - 3 * HOUR
        ),
        BookingEntity(
            id = "b_1_dup",
            code = "SE-1043",
            customerId = "u_cust_2",
            customerName = "Maya Patel",
            providerId = "p_1",
            providerName = "VoltCraft Electrical",
            serviceId = "s_2",
            serviceTitle = "Smart Switch & Lighting Setup",
            category = ServiceCategory.ELECTRICIAN.name,
            slotId = "sl_2", // Deliberate competing request for same slot to showcase conflict prevention!
            dateLabel = "Fri, Dec 18",
            timeWindow = "12:00 PM - 02:00 PM",
            address = "78 Pine Ridge Rd",
            notes = "Competing slot request — accepting either SE-1042 or SE-1043 auto-prevents double-booking.",
            totalPrice = 95,
            status = BookingStatus.REQUESTED.name,
            createdAt = now - 2 * HOUR,
            updatedAt = now - 2 * HOUR
        ),
        BookingEntity(
            id = "b_2",
            code = "SE-1039",
            customerId = "u_cust_1",
            customerName = "Aarav Mehta",
            providerId = "p_1",
            providerName = "VoltCraft Electrical",
            serviceId = "s_2",
            serviceTitle = "Smart Switch & Lighting Setup",
            category = ServiceCategory.ELECTRICIAN.name,
            slotId = "sl_1",
            dateLabel = "Fri, Dec 18",
            timeWindow = "09:00 AM - 11:00 AM",
            address = "412 Maple Ave, Apt 4B",
            notes = "Installing 2 Lutron dimmer switches in living room.",
            totalPrice = 95,
            status = BookingStatus.ACCEPTED.name,
            createdAt = now - DAY,
            updatedAt = now - 6 * HOUR
        ),
        BookingEntity(
            id = "b_3",
            code = "SE-1035",
            customerId = "u_cust_2",
            customerName = "Maya Patel",
            providerId = "p_2",
            providerName = "FlowFix Plumbing Co.",
            serviceId = "s_3",
            serviceTitle = "Kitchen Sink & Pipe Leak Repair",
            category = ServiceCategory.PLUMBER.name,
            slotId = "sl_6",
            dateLabel = "Fri, Dec 18",
            timeWindow = "02:00 PM - 04:00 PM",
            address = "78 Pine Ridge Rd",
            notes = "Slow drip beneath P-trap.",
            totalPrice = 65,
            status = BookingStatus.IN_PROGRESS.name,
            createdAt = now - 2 * DAY,
            updatedAt = now - HOUR
        ),
        BookingEntity(
            id = "b_4",
            code = "SE-1028",
            customerId = "u_cust_1",
            customerName = "Aarav Mehta",
            providerId = "p_4",
            providerName = "ApplianceMed Tech",
            serviceId = "s_7",
            serviceTitle = "AC Tune-Up & Filter Servicing",
            category = ServiceCategory.APPLIANCE.name,
            slotId = "sl_10",
            dateLabel = "Wed, Dec 16",
            timeWindow = "11:00 AM - 01:00 PM",
            address = "412 Maple Ave, Apt 4B",
            notes = "Seasonal check before winter heating mode.",
            totalPrice = 80,
            status = BookingStatus.COMPLETED.name,
            createdAt = now - 4 * DAY,
            updatedAt = now - 3 * DAY
        ),
        BookingEntity(
            id = "b_5",
            code = "SE-1022",
            customerId = "u_cust_1",
            customerName = "Aarav Mehta",
            providerId = "p_3",
            providerName = "SparkleHome Cleaners",
            serviceId = "s_5",
            serviceTitle = "Deep Home Cleaning (2 BHK)",
            category = ServiceCategory.CLEANER.name,
            slotId = "sl_8",
            dateLabel = "Mon, Dec 14",
            timeWindow = "08:30 AM - 11:00 AM",
            address = "412 Maple Ave, Apt 4B",
            notes = "Include balcony sliding glass.",
            totalPrice = 110,
            status = BookingStatus.COMPLETED.name,
            createdAt = now - 6 * DAY,
            updatedAt = now - 5 * DAY
        )
    )

    val histories = listOf(
        BookingStatusHistoryEntity(bookingId = "b_1", fromStatus = "NEW", toStatus = "REQUESTED", changedByRole = "CUSTOMER", note = "Booking requested by Aarav Mehta", timestamp = now - 3 * HOUR),
        BookingStatusHistoryEntity(bookingId = "b_1_dup", fromStatus = "NEW", toStatus = "REQUESTED", changedByRole = "CUSTOMER", note = "Competing slot request by Maya Patel", timestamp = now - 2 * HOUR),
        BookingStatusHistoryEntity(bookingId = "b_2", fromStatus = "NEW", toStatus = "REQUESTED", changedByRole = "CUSTOMER", note = "Booking created", timestamp = now - DAY),
        BookingStatusHistoryEntity(bookingId = "b_2", fromStatus = "REQUESTED", toStatus = "ACCEPTED", changedByRole = "PROVIDER", note = "Slot sl_1 locked atomically", timestamp = now - 6 * HOUR),
        BookingStatusHistoryEntity(bookingId = "b_3", fromStatus = "REQUESTED", toStatus = "ACCEPTED", changedByRole = "PROVIDER", note = "Accepted by FlowFix Plumbing", timestamp = now - DAY),
        BookingStatusHistoryEntity(bookingId = "b_3", fromStatus = "ACCEPTED", toStatus = "IN_PROGRESS", changedByRole = "PROVIDER", note = "Technician arrived on site", timestamp = now - HOUR),
        BookingStatusHistoryEntity(bookingId = "b_4", fromStatus = "IN_PROGRESS", toStatus = "COMPLETED", changedByRole = "PROVIDER", note = "Paid after service ($80)", timestamp = now - 3 * DAY),
        BookingStatusHistoryEntity(bookingId = "b_5", fromStatus = "IN_PROGRESS", toStatus = "COMPLETED", changedByRole = "PROVIDER", note = "Deep clean completed", timestamp = now - 5 * DAY)
    )

    val reviews = listOf(
        ReviewEntity("r_1", "b_5", "u_cust_1", "Aarav Mehta", "p_3", 5, "Spotless apartment and friendly two-person crew. Arrived right on time.", now - 5 * DAY),
        ReviewEntity("r_2", "b_old_1", "u_cust_2", "Maya Patel", "p_1", 5, "Daniel diagnosed a faulty breaker in 15 minutes and explained everything clearly.", now - 8 * DAY),
        ReviewEntity("r_3", "b_old_2", "u_cust_1", "Aarav Mehta", "p_1", 5, "Clean wiring work and transparent fixed pricing.", now - 12 * DAY),
        ReviewEntity("r_4", "b_old_3", "u_cust_2", "Maya Patel", "p_2", 5, "Fixed our kitchen pipe leak on the first visit with zero mess.", now - 10 * DAY),
        ReviewEntity("r_5", "b_old_4", "u_cust_2", "Maya Patel", "p_4", 5, "Our washer runs quietly again — highly recommended.", now - 9 * DAY)
    )

    val notifications = listOf(
        NotificationEntity(recipientRole = "PROVIDER", title = "Competing slot requests", message = "SE-1042 and SE-1043 both request Fri 12:00 PM. Accepting one will auto-guard the slot.", relatedBookingCode = "SE-1042", isRead = false, createdAt = now - 2 * HOUR),
        NotificationEntity(recipientRole = "CUSTOMER", title = "Booking Accepted", message = "VoltCraft Electrical confirmed SE-1039 for Fri, Dec 18 (09:00 AM).", relatedBookingCode = "SE-1039", isRead = false, createdAt = now - 6 * HOUR),
        NotificationEntity(recipientRole = "CUSTOMER", title = "Review pending", message = "Your AC Tune-Up (SE-1028) is complete. Leave a rating for ApplianceMed Tech!", relatedBookingCode = "SE-1028", isRead = false, createdAt = now - 2 * DAY),
        NotificationEntity(recipientRole = "ADMIN", title = "Provider awaiting approval", message = "BrightWire Pros submitted verification details for Electrician services.", relatedBookingCode = null, isRead = false, createdAt = now - 4 * HOUR),
        NotificationEntity(recipientRole = "ADMIN", title = "New complaint opened", message = "Follow-up requested on arrival delay for booking SE-1022.", relatedBookingCode = "SE-1022", isRead = false, createdAt = now - DAY)
    )

    val complaints = listOf(
        ComplaintEntity(
            id = "c_1",
            bookingCode = "SE-1022",
            customerName = "Aarav Mehta",
            providerName = "SparkleHome Cleaners",
            subject = "15-minute late arrival",
            description = "Team arrived 15 minutes after the start of the window, though cleaning quality was great.",
            status = ComplaintStatus.OPEN.name,
            resolutionNote = "",
            createdAt = now - DAY
        ),
        ComplaintEntity(
            id = "c_2",
            bookingCode = "SE-1019",
            customerName = "Maya Patel",
            providerName = "FlowFix Plumbing Co.",
            subject = "Invoice clarification",
            description = "Needed a breakdown between fixed call-out fee and optional replacement washer.",
            status = ComplaintStatus.RESOLVED.name,
            resolutionNote = "Verified itemized receipt matched fixed listing price. Customer confirmed satisfied.",
            createdAt = now - 5 * DAY
        )
    )
}
