package com.simats.ASPIREBRIDGE.data.network

import com.simats.ASPIREBRIDGE.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE

interface ApiService {
    @GET("/")
    suspend fun checkHealth(): Response<Unit>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("auth/signup")
    suspend fun signup(@Body request: SignupRequest): Response<AuthResponse>

    @POST("auth/send-otp")
    suspend fun sendOtp(@Body request: OtpRequest): Response<AuthResponse>

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): Response<AuthResponse>

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: Map<String, String>): Response<Map<String, Any>>

    @GET("users")
    suspend fun getAllUsers(
        @retrofit2.http.Query("userType") userType: String?,
        @retrofit2.http.Query("approved") approved: Boolean?
    ): Response<UserListResponse>

    @GET("users/{id}")
    suspend fun getUserDetails(
        @retrofit2.http.Path("id") id: String
    ): Response<AuthResponse>

    @PUT("users/profile")
    suspend fun updateProfile(
        @Body profileData: @JvmSuppressWildcards Map<String, Any>
    ): Response<@JvmSuppressWildcards Map<String, Any>>

    // Availability
    @GET("availability/{mentorId}")
    suspend fun getAvailability(
        @retrofit2.http.Path("mentorId") mentorId: String
    ): Response<AvailabilityResponse>

    @PUT("availability")
    suspend fun updateAvailability(
        @Body availability: AvailabilityRequest
    ): Response<Map<String, Any>>

    // Bookings
    @GET("bookings/user/{userId}")
    suspend fun getUserBookings(
        @retrofit2.http.Path("userId") userId: String,
        @retrofit2.http.Query("userType") userType: String
    ): Response<BookingResponse>

    @POST("bookings")
    suspend fun createBooking(
        @Body bookingRequest: com.simats.ASPIREBRIDGE.data.model.BookingRequest
    ): Response<com.simats.ASPIREBRIDGE.data.model.SingleBookingResponse>
    
    @POST("bookings/{bookingId}/start-session")
    suspend fun startSession(
        @retrofit2.http.Path("bookingId") bookingId: String
    ): Response<Map<String, Any>>

    @GET("bookings/{id}")
    suspend fun getBookingDetails(
        @retrofit2.http.Path("id") id: String
    ): Response<com.simats.ASPIREBRIDGE.data.model.SingleBookingResponse>

    // Sessions
    @GET("sessions/user/{userId}")
    suspend fun getUserSessions(
        @retrofit2.http.Path("userId") userId: String
    ): Response<SessionResponse>

    @GET("sessions/booking/{bookingId}")
    suspend fun getSessionByBooking(
        @retrofit2.http.Path("bookingId") bookingId: String
    ): Response<Map<String, Any>>

    @retrofit2.http.PUT("sessions/{id}/join")
    suspend fun joinSession(
        @retrofit2.http.Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<Map<String, Any>>

    @retrofit2.http.PUT("sessions/{id}/leave")
    suspend fun leaveSession(
        @retrofit2.http.Path("id") id: String,
        @Body body: Map<String, String>
    ): Response<Map<String, Any>>

    @POST("sessions/{id}/feedback")
    suspend fun submitFeedback(
        @retrofit2.http.Path("id") id: String,
        @Body request: FeedbackRequest
    ): Response<FeedbackResponse>

    // Payments / Earnings
    @GET("payments/mentor/{mentorId}/earnings")
    suspend fun getMentorEarnings(
        @retrofit2.http.Path("mentorId") mentorId: String
    ): Response<EarningsResponse>

    // Booking Actions
    @retrofit2.http.PUT("bookings/{id}/status")
    suspend fun updateBookingStatus(
        @retrofit2.http.Path("id") id: String,
        @Body body: Map<String, String> // { "status": "confirmed", "cancelledBy": "..." }
    ): Response<com.simats.ASPIREBRIDGE.data.model.SingleBookingResponse>

    // Resources
    @GET("resources")
    suspend fun getAllResources(): Response<Map<String, Any>> // Using Map for loose typing or create ResourceResponse

    // Masterclasses
    @GET("masterclasses")
    suspend fun getAllMasterClasses(): Response<Map<String, Any>>

    // Jobs
    @GET("jobs")
    suspend fun getAllJobs(): Response<Map<String, Any>>

    // Wallet & Payments
    @GET("wallets/user/{userId}")
    suspend fun getWallet(@retrofit2.http.Path("userId") userId: String): Response<WalletResponse>

    @POST("payments/create-order")
    suspend fun createOrder(@Body request: CreateOrderRequest): Response<GenericResponse>

    @POST("payments/verify")
    suspend fun verifyPayment(@Body request: PaymentVerifyRequest): Response<GenericResponse>

    @POST("wallets/topup")
    suspend fun topup(@Body request: TopupRequest): Response<GenericResponse>

    // Success Stories
    @GET("successStories")
    suspend fun getSuccessStories(): Response<List<SuccessStory>>

    @POST("successStories")
    suspend fun addSuccessStory(@Body story: SuccessStoryRequest): Response<SuccessStory>

    @POST("wallets/pay-from-wallet")
    suspend fun payFromWallet(@Body request: WalletPayRequest): Response<GenericResponse>

    @POST("wallets/withdrawal")
    suspend fun requestWithdrawal(@Body request: WithdrawalRequest): Response<Map<String, Any>>

    @PUT("wallets/bank-details/{userId}")
    suspend fun updateBankDetails(
        @retrofit2.http.Path("userId") userId: String,
        @Body body: Map<String, BankDetails>
    ): Response<Map<String, Any>>

    @GET("mentorposts")
    suspend fun getMentorPosts(): Response<List<MentorPost>>

    @POST("mentorposts")
    suspend fun createPost(@Body request: @JvmSuppressWildcards Map<String, Any>): Response<@JvmSuppressWildcards Map<String, Any>>

    @POST("mentorposts/{id}/like")
    suspend fun likePost(@retrofit2.http.Path("id") id: String): Response<Map<String, Any>>

    @POST("mentorposts/{id}/comment")
    suspend fun commentOnPost(
        @retrofit2.http.Path("id") id: String,
        @Body request: Map<String, String>
    ): Response<Map<String, Any>>

    // Reports
    @GET("reports/user/{userId}")
    suspend fun getUserReports(@retrofit2.http.Path("userId") userId: String): Response<ReportResponse>

    @POST("reports")
    suspend fun createReport(@Body request: @JvmSuppressWildcards Map<String, Any>): Response<@JvmSuppressWildcards Map<String, Any>>


    // Admin
    @POST("auth/admin-login")
    suspend fun adminLogin(@Body request: LoginRequest): Response<AuthResponse>

    @GET("admin/stats")
    suspend fun getAdminStats(): Response<Map<String, Any>>

    @GET("admin/users")
    suspend fun getAdminUsers(
        @retrofit2.http.Query("userType") userType: String? = null,
        @retrofit2.http.Query("approvalStatus") approvalStatus: String? = null
    ): Response<Map<String, Any>>

    @PUT("admin/users/{id}/approve")
    suspend fun approveUser(@retrofit2.http.Path("id") id: String): Response<Map<String, Any>>

    @PUT("admin/users/{id}/reject")
    suspend fun rejectUser(@retrofit2.http.Path("id") id: String, @Body body: Map<String, String>): Response<Map<String, Any>>

    @GET("admin/bookings")
    suspend fun getAdminBookings(): Response<Map<String, Any>>

    @GET("admin/reports")
    suspend fun getAdminReports(): Response<Map<String, Any>>

    @PUT("admin/reports/{id}/respond")
    suspend fun respondToReport(@retrofit2.http.Path("id") id: String, @Body body: Map<String, String>): Response<Map<String, Any>>

    @DELETE("mentorposts/{id}")
    suspend fun deletePost(@retrofit2.http.Path("id") id: String): Response<Map<String, Any>>

    @GET("admin/wallets")
    suspend fun getAdminWallets(): Response<Map<String, Any>>

    @GET("admin/withdrawals")
    suspend fun getAdminWithdrawals(): Response<Map<String, Any>>

    @PUT("admin/withdrawals/{id}/approve")
    suspend fun approveWithdrawal(@retrofit2.http.Path("id") id: String, @Body body: Map<String, String>): Response<Map<String, Any>>

    @PUT("admin/withdrawals/{id}/reject")
    suspend fun rejectWithdrawal(@retrofit2.http.Path("id") id: String, @Body body: Map<String, String>): Response<Map<String, Any>>

    @GET("admin/exam-prices")
    suspend fun getExamPrices(): Response<Map<String, Any>>

    @PUT("admin/exam-prices/{id}")
    suspend fun updateExamPrice(@retrofit2.http.Path("id") id: String, @Body body: @JvmSuppressWildcards Map<String, Any>): Response<@JvmSuppressWildcards Map<String, Any>>



    @PUT("bookings/{id}/reject")
    suspend fun rejectBooking(
        @retrofit2.http.Path("id") id: String,
        @Body body: Map<String, String> // { "rejectionReason": "...", "rejectedBy": "..." }
    ): Response<Map<String, Any>>

    @GET("follow/{userId}/followers")
    suspend fun getFollowers(@retrofit2.http.Path("userId") userId: String): Response<Map<String, Any>>

    @GET("follow/{userId}/following")
    suspend fun getFollowing(@retrofit2.http.Path("userId") userId: String): Response<Map<String, Any>>

    // Email System
    @POST("email/send")
    suspend fun sendEmail(@Body request: Map<String, Any>): Response<Map<String, Any>>

    @POST("email/bulk")
    suspend fun sendBulkEmail(@Body request: Map<String, Any>): Response<Map<String, Any>>

    @retrofit2.http.Multipart
    @POST("upload")
    suspend fun uploadScorecard(
        @retrofit2.http.Part file: okhttp3.MultipartBody.Part
    ): Response<Map<String, Any>>

    @retrofit2.http.Multipart
    @POST("upload")
    suspend fun uploadFile(
        @retrofit2.http.Part file: okhttp3.MultipartBody.Part
    ): Response<Map<String, Any>>
}
