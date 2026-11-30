package com.queueless.college.data.local

import com.queueless.college.core.PasswordHasher
import com.queueless.college.data.local.entity.ActivityItemEntity
import com.queueless.college.data.local.entity.AdminServiceEntity
import com.queueless.college.data.local.entity.AdminTokenEntity
import com.queueless.college.data.local.entity.BookEntity
import com.queueless.college.data.local.entity.BookReservationEntity
import com.queueless.college.data.local.entity.CanteenOrderEntity
import com.queueless.college.data.local.entity.FoodItemEntity
import com.queueless.college.data.local.entity.NotificationEntity
import com.queueless.college.data.local.entity.UserEntity
import com.queueless.college.data.model.UserRole

/**
 * Seeds initial local Room accounts, all 6 Administration services,
 * and starter campus activities/notifications for offline-ready live demos.
 */
object LocalDataSeeder {

    suspend fun ensureSeeded(db: QueueLessDatabase) {
        val userDao = db.userDao()
        if (userDao.countUsers() == 0) {
            val now = System.currentTimeMillis()
            val demoUsers = listOf(
                UserEntity(
                    userId = "usr_student_01",
                    name = "Aarav Sharma",
                    email = "student@college.edu",
                    passwordHash = PasswordHasher.hash("student123", "student@college.edu"),
                    studentId = "CS24B1024",
                    department = "Computer Science",
                    semester = "Semester 4",
                    role = UserRole.STUDENT.firestoreValue,
                    rewardPoints = 185,
                    isActive = true,
                    createdAt = now
                ),
                UserEntity(
                    userId = "usr_staff_01",
                    name = "Priya Nair",
                    email = "staff@college.edu",
                    passwordHash = PasswordHasher.hash("staff123", "staff@college.edu"),
                    studentId = "STF-ADM-07",
                    department = "Administration & Exam Cell",
                    semester = "Counter A2",
                    role = UserRole.STAFF.firestoreValue,
                    assignedServiceId = "srv_bonafide",
                    rewardPoints = 0,
                    isActive = true,
                    createdAt = now
                ),
                UserEntity(
                    userId = "usr_admin_01",
                    name = "Dr. Vikram Rao",
                    email = "admin@college.edu",
                    passwordHash = PasswordHasher.hash("admin123", "admin@college.edu"),
                    studentId = "ADM-001",
                    department = "Campus Operations",
                    semester = "Administrator",
                    role = UserRole.ADMIN.firestoreValue,
                    rewardPoints = 0,
                    isActive = true,
                    createdAt = now
                )
            )
            userDao.insertIgnore(demoUsers)
        }

        ensureAdminServicesSeeded(db)
        ensureCanteenSeeded(db)
        ensureLibrarySeeded(db)
        seedStudentHubIfEmpty(db, "usr_student_01")
    }

    suspend fun ensureLibrarySeeded(db: QueueLessDatabase) {
        val bookDao = db.bookDao()
        if (bookDao.countBooks() == 0) {
            bookDao.insertAllIgnore(
                listOf(
                    BookEntity("bk_ddia", "Designing Data-Intensive Apps", "Martin Kleppmann", "Distributed Systems", "Reliable, scalable, and maintainable data architectures.", "Shelf CS-04", 3, 2),
                    BookEntity("bk_clean", "Clean Code", "Robert C. Martin", "Software Engineering", "A handbook of agile software craftsmanship.", "Shelf CS-02", 4, 3),
                    BookEntity("bk_clrs", "Introduction to Algorithms", "Cormen, Leiserson, Rivest", "Algorithms", "Comprehensive reference on algorithms and data structures.", "Shelf CS-01", 2, 0),
                    BookEntity("bk_os", "Operating System Concepts", "Silberschatz & Galvin", "Operating Systems", "Core OS design, scheduling, concurrency, and memory.", "Shelf CS-06", 3, 1),
                    BookEntity("bk_kotlin", "Kotlin in Action", "Dmitry Jemerov", "Mobile Development", "Idiomatic Kotlin programming for JVM and Android.", "Shelf CS-09", 2, 2),
                    BookEntity("bk_ai", "Artificial Intelligence: A Modern Approach", "Russell & Norvig", "AI & Machine Learning", "Foundations of intelligent agents, search, and ML.", "Shelf AI-03", 2, 0),
                    BookEntity("bk_dbms", "Database System Concepts", "Korth & Sudarshan", "Databases", "Relational models, SQL optimization, and transactions.", "Shelf CS-05", 3, 2),
                    BookEntity("bk_cn", "Computer Networking: Top-Down", "Kurose & Ross", "Networks", "Internet protocols, routing, and transport layers.", "Shelf EC-02", 3, 1)
                )
            )
        }

        val resDao = db.bookReservationDao()
        if (resDao.countAll() == 0) {
            val now = System.currentTimeMillis()
            resDao.insertIgnore(
                listOf(
                    BookReservationEntity(
                        reservationId = "res_seed_86",
                        reservationCode = "#LIB-86",
                        sequenceNumber = 86,
                        bookId = "bk_clrs",
                        bookTitle = "Introduction to Algorithms",
                        shelfLocation = "Shelf CS-01",
                        userId = "usr_student_ext_01",
                        studentName = "Rohan Verma",
                        studentId = "CS24B1041",
                        status = "ISSUED",
                        dueDateText = "Due in 5 days",
                        qrPayload = "QLC:LIB:86:usr_student_ext_01",
                        createdAt = now - 3 * 24 * 60 * 60_000L,
                        updatedAt = now - 3 * 24 * 60 * 60_000L
                    ),
                    BookReservationEntity(
                        reservationId = "res_seed_87",
                        reservationCode = "#LIB-87",
                        sequenceNumber = 87,
                        bookId = "bk_ai",
                        bookTitle = "Artificial Intelligence: A Modern Approach",
                        shelfLocation = "Shelf AI-03",
                        userId = "usr_student_ext_02",
                        studentName = "Meera Iyer",
                        studentId = "CS24B1058",
                        status = "ISSUED",
                        dueDateText = "Due in 2 days",
                        qrPayload = "QLC:LIB:87:usr_student_ext_02",
                        createdAt = now - 5 * 24 * 60 * 60_000L,
                        updatedAt = now - 5 * 24 * 60 * 60_000L
                    ),
                    BookReservationEntity(
                        reservationId = "res_seed_88",
                        reservationCode = "#LIB-88",
                        sequenceNumber = 88,
                        bookId = "bk_ddia",
                        bookTitle = "Designing Data-Intensive Apps",
                        shelfLocation = "Shelf CS-04",
                        userId = "usr_student_01",
                        studentName = "Aarav Sharma",
                        studentId = "CS24B1024",
                        status = "RESERVED",
                        dueDateText = "Collect within 24h",
                        qrPayload = "QLC:LIB:88:usr_student_01",
                        createdAt = now - 45 * 60_000L,
                        updatedAt = now - 1 * 60_000L
                    )
                )
            )
        }
    }

    suspend fun ensureCanteenSeeded(db: QueueLessDatabase) {
        val foodDao = db.foodItemDao()
        if (foodDao.countItems() == 0) {
            foodDao.insertAllIgnore(
                listOf(
                    FoodItemEntity("food_dosa", "Masala Dosa", "Crispy golden dosa with potato masala & chutneys", 55, "Meals", true, 7, true),
                    FoodItemEntity("food_thali", "Mini Veg Thali", "2 rotis, dal, paneer curry, rice & curd", 90, "Meals", true, 10, true),
                    FoodItemEntity("food_biryani", "Chicken Biryani", "Aromatic spiced basmati biryani with raita", 120, "Meals", false, 9, true),
                    FoodItemEntity("food_sandwich", "Grilled Veg Sandwich", "Toasted multigrain sandwich with cheese & veggies", 60, "Snacks", true, 6, true),
                    FoodItemEntity("food_roll", "Paneer Tikka Roll", "Spiced cottage cheese wrap in flaky paratha", 75, "Snacks", true, 7, true),
                    FoodItemEntity("food_samosa", "Samosa Plate (2 pcs)", "Crispy samosas served with mint & tamarind chutney", 30, "Snacks", true, 3, true),
                    FoodItemEntity("food_coffee", "Cold Coffee", "Chilled blended espresso with ice cream", 40, "Beverages", true, 4, true),
                    FoodItemEntity("food_lime", "Fresh Lime Soda", "Refreshing sweet & salted sparkling lime", 25, "Beverages", true, 2, true)
                )
            )
        }

        val orderDao = db.canteenOrderDao()
        if (orderDao.countAll() == 0) {
            val now = System.currentTimeMillis()
            orderDao.insertIgnore(
                listOf(
                    CanteenOrderEntity(
                        orderId = "ord_seed_105",
                        orderNumber = "#105",
                        sequenceNumber = 105,
                        userId = "usr_student_01",
                        studentName = "Aarav Sharma",
                        studentId = "CS24B1024",
                        itemsSummary = "1x Masala Dosa, 1x Cold Coffee",
                        totalAmountInr = 95,
                        paymentMode = "Pay at Counter",
                        pickupSlot = "ASAP (~10m)",
                        orderStatus = "PREPARING",
                        estimatedMinutes = 6,
                        qrPayload = "QLC:ORDER:105:usr_student_01",
                        createdAt = now - 9 * 60_000L,
                        updatedAt = now - 2 * 60_000L
                    )
                )
            )
        }
    }

    suspend fun ensureAdminServicesSeeded(db: QueueLessDatabase) {
        val serviceDao = db.adminServiceDao()
        if (serviceDao.countServices() == 0) {
            serviceDao.insertAllIgnore(
                listOf(
                    AdminServiceEntity(
                        serviceId = "srv_bonafide",
                        departmentName = "Student Section",
                        serviceName = "Bonafide Certificate",
                        description = "Official bonafide certificate for bank, passport, scholarship, or internship verification.",
                        avgDurationMinutes = 4,
                        requiredDocumentsCsv = "College ID Card|Current Semester Fee Receipt|Purpose Request Letter",
                        counterName = "Counter A2",
                        prefix = "B",
                        isCounterOpen = true
                    ),
                    AdminServiceEntity(
                        serviceId = "srv_study",
                        departmentName = "Student Section",
                        serviceName = "Study Certificate",
                        description = "Verify enrolment and academic year details for external institutions or transport passes.",
                        avgDurationMinutes = 5,
                        requiredDocumentsCsv = "College ID Card|Previous Semester Marks Card",
                        counterName = "Counter A1",
                        prefix = "S",
                        isCounterOpen = true
                    ),
                    AdminServiceEntity(
                        serviceId = "srv_transcript",
                        departmentName = "Examination Cell",
                        serviceName = "Transcript Request",
                        description = "Consolidated official academic transcript for higher studies or placement verification.",
                        avgDurationMinutes = 8,
                        requiredDocumentsCsv = "All Semester Marks Cards|No-Dues Clearance Slip|2 Passport Photos",
                        counterName = "Counter E1",
                        prefix = "T",
                        isCounterOpen = true
                    ),
                    AdminServiceEntity(
                        serviceId = "srv_hall_ticket",
                        departmentName = "Examination Cell",
                        serviceName = "Hall Ticket Issue",
                        description = "Resolve missing subjects, photo mismatch, or duplicate hall ticket queries.",
                        avgDurationMinutes = 3,
                        requiredDocumentsCsv = "College ID Card|Exam Registration Receipt",
                        counterName = "Counter E2",
                        prefix = "H",
                        isCounterOpen = true
                    ),
                    AdminServiceEntity(
                        serviceId = "srv_revaluation",
                        departmentName = "Examination Cell",
                        serviceName = "Revaluation Enquiry",
                        description = "Submit paper revaluation tracking enquiry or photocopy verification.",
                        avgDurationMinutes = 6,
                        requiredDocumentsCsv = "Provisional Result Copy|Revaluation Fee Challan",
                        counterName = "Counter E3",
                        prefix = "R",
                        isCounterOpen = true
                    ),
                    AdminServiceEntity(
                        serviceId = "srv_fee_query",
                        departmentName = "Accounts Desk",
                        serviceName = "Fee Receipt Query",
                        description = "Reconcile online fee transactions, scholarship deductions, or duplicate receipts.",
                        avgDurationMinutes = 5,
                        requiredDocumentsCsv = "Bank Transaction Reference|College ID Card",
                        counterName = "Counter B1",
                        prefix = "F",
                        isCounterOpen = true
                    )
                )
            )
        }

        val tokenDao = db.adminTokenDao()
        if (tokenDao.countAll() == 0) {
            val now = System.currentTimeMillis()
            tokenDao.insertIgnore(
                listOf(
                    AdminTokenEntity(
                        tokenId = "tok_seed_b021",
                        userId = "usr_peer_01",
                        studentName = "Diya Kulkarni",
                        studentId = "CS24B1018",
                        serviceId = "srv_bonafide",
                        serviceName = "Bonafide Certificate",
                        counterName = "Counter A2",
                        tokenNumber = "B021",
                        sequenceNumber = 21,
                        tokenStatus = "CALLED",
                        applicationStatus = "UNDER_REVIEW",
                        notes = "Internship verification",
                        qrPayload = "QLC:ADMIN:B021:usr_peer_01",
                        createdAt = now - 25 * 60_000L,
                        calledAt = now - 2 * 60_000L
                    ),
                    AdminTokenEntity(
                        tokenId = "tok_seed_b022",
                        userId = "usr_peer_02",
                        studentName = "Rohan Verma",
                        studentId = "EC24B1041",
                        serviceId = "srv_bonafide",
                        serviceName = "Bonafide Certificate",
                        counterName = "Counter A2",
                        tokenNumber = "B022",
                        sequenceNumber = 22,
                        tokenStatus = "WAITING",
                        applicationStatus = "SUBMITTED",
                        notes = "Education loan renewal",
                        qrPayload = "QLC:ADMIN:B022:usr_peer_02",
                        createdAt = now - 20 * 60_000L
                    ),
                    AdminTokenEntity(
                        tokenId = "tok_seed_b024",
                        userId = "usr_student_01",
                        studentName = "Aarav Sharma",
                        studentId = "CS24B1024",
                        serviceId = "srv_bonafide",
                        serviceName = "Bonafide Certificate",
                        counterName = "Counter A2",
                        tokenNumber = "B024",
                        sequenceNumber = 24,
                        tokenStatus = "WAITING",
                        applicationStatus = "SUBMITTED",
                        notes = "Passport renewal",
                        qrPayload = "QLC:ADMIN:B024:usr_student_01",
                        createdAt = now - 15 * 60_000L
                    )
                )
            )
        }
    }

    suspend fun seedStudentHubIfEmpty(db: QueueLessDatabase, userId: String) {
        val activityDao = db.activityDao()
        val notificationDao = db.notificationDao()
        val now = System.currentTimeMillis()

        if (activityDao.countForUser(userId) == 0) {
            val sampleActivities = mutableListOf(
                ActivityItemEntity(
                    activityId = "act_${userId}_canteen_01",
                    userId = userId,
                    module = "CANTEEN",
                    title = "Masala Dosa + Cold Coffee",
                    referenceCode = "Order #105",
                    status = "PREPARING",
                    subtitle = "Main Canteen • Pay at Counter (₹95)",
                    estimatedMinutes = 6,
                    qrPayload = "QLC:ORDER:105:$userId",
                    createdAt = now - 9 * 60_000L,
                    updatedAt = now - 2 * 60_000L
                ),
                ActivityItemEntity(
                    activityId = "act_${userId}_library_01",
                    userId = userId,
                    module = "LIBRARY",
                    title = "Designing Data-Intensive Apps",
                    referenceCode = "Res #LIB-88",
                    status = "READY",
                    subtitle = "Central Library • Shelf CS-04 • Collect today",
                    estimatedMinutes = 0,
                    qrPayload = "QLC:LIB:88:$userId",
                    createdAt = now - 45 * 60_000L,
                    updatedAt = now - 1 * 60_000L
                )
            )

            if (userId == "usr_student_01") {
                sampleActivities.add(
                    ActivityItemEntity(
                        activityId = "act_tok_tok_seed_b024",
                        userId = userId,
                        module = "ADMIN",
                        title = "Bonafide Certificate",
                        referenceCode = "Token B024",
                        status = "WAITING",
                        subtitle = "Counter A2 • App: SUBMITTED • Passport renewal",
                        estimatedMinutes = 8,
                        qrPayload = "QLC:ADMIN:B024:usr_student_01",
                        createdAt = now - 15 * 60_000L,
                        updatedAt = now - 4 * 60_000L
                    )
                )
            }
            activityDao.upsertAll(sampleActivities)
        }

        if (notificationDao.countForUser(userId) == 0) {
            val sampleNotifications = listOf(
                NotificationEntity(
                    notificationId = "noti_${userId}_1",
                    userId = userId,
                    title = "Book Ready for Collection",
                    message = "Reservation #LIB-88 (Designing Data-Intensive Apps) is held at Desk 2 until 5:00 PM.",
                    module = "LIBRARY",
                    isRead = false,
                    createdAt = now - 2 * 60_000L
                ),
                NotificationEntity(
                    notificationId = "noti_${userId}_2",
                    userId = userId,
                    title = "Canteen Order #105 Preparing",
                    message = "Your Masala Dosa + Cold Coffee is being prepared. Estimated pickup in ~6 mins.",
                    module = "CANTEEN",
                    isRead = false,
                    createdAt = now - 5 * 60_000L
                )
            )
            notificationDao.insertAll(sampleNotifications)
        }
    }
}
