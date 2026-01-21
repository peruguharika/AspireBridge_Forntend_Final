package com.simats.ASPIREBRIDGE.data.model

import com.google.gson.annotations.SerializedName

data class BookingResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("bookings") val bookings: List<Booking>?
)

data class SessionResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("sessions") val sessions: List<Session>?
)

data class EarningsResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("earnings") val earnings: Earnings?
)

data class Earnings(
    @SerializedName("totalEarnings") val totalEarnings: Int?,
    @SerializedName("pendingPayouts") val pendingPayouts: Int?
)

data class UserListResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("users") val users: List<User>?,
    @SerializedName("message") val message: String?
)

data class Review(
    @SerializedName("_id") val _id: String,
    @SerializedName("studentName") val studentName: String?,
    @SerializedName("rating") val rating: Int,
    @SerializedName("comment") val comment: String,
    @SerializedName("createdAt") val createdAt: String
)

data class Slot(
    @SerializedName("day") val day: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String,
    @SerializedName("isBooked") val isBooked: Boolean,
    @SerializedName("date") val date: String? // Optional based on flattening
)

data class AvailabilityResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("availability") val availability: Availability?
)

data class Availability(
    @SerializedName("userId") val userId: String,
    @SerializedName("weeklySlots") val weeklySlots: List<WeeklySlot>?,
    @SerializedName("specificSlots") val specificSlots: List<SpecificSlot>?,
    @SerializedName("timezone") val timezone: String?
)

data class WeeklySlot(
    @SerializedName("_id") val _id: String?,
    @SerializedName("day") val day: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String
)

// Request class without _id for creating new slots
data class WeeklySlotRequest(
    @SerializedName("day") val day: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String
)

data class SpecificSlot(
    @SerializedName("_id") val _id: String?,
    @SerializedName("date") val date: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String,
    @SerializedName("isBooked") val isBooked: Boolean,
    @SerializedName("bookingId") val bookingId: String?
)

// Request class with optional _id for updating slots
data class SpecificSlotRequest(
    @SerializedName("_id") val _id: String?,
    @SerializedName("date") val date: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String,
    @SerializedName("duration") val duration: Int? = null
)

data class AvailabilityRequest(
    @SerializedName("weeklySlots") val weeklySlots: List<WeeklySlotRequest>,
    @SerializedName("specificSlots") val specificSlots: List<SpecificSlotRequest>,
    @SerializedName("timezone") val timezone: String
)

data class AvailabilityDay(
    val day: String,
    val slots: List<Slot>
)

data class Booking(
    @SerializedName("_id") val _id: String,
    @SerializedName("mentorId") val mentorId: String,
    @SerializedName("studentId") val studentId: String,
    @SerializedName("aspirantId") val aspirantId: String? = null,
    @SerializedName("mentorName") val mentorName: String,
    @SerializedName("studentName") val studentName: String,
    @SerializedName("aspirantName") val aspirantName: String? = null,
    @SerializedName("date") val date: String,
    @SerializedName("time") val time: String,
    @SerializedName("duration") val duration: Int,
    @SerializedName("amount") val amount: Int,
    @SerializedName("status") val status: String, // pending, confirmed, rejected, cancelled, completed
    @SerializedName("sessionStatus") val sessionStatus: String? = "scheduled", // scheduled, active, completed
    @SerializedName("sessionStartedAt") val sessionStartedAt: String? = null,
    @SerializedName("meetingLink") val meetingLink: String?,
    @SerializedName("rejectionReason") val rejectionReason: String?,
    @SerializedName("refundStatus") val refundStatus: String?,
    @SerializedName("meetingCode") val meetingCode: String?
)

data class Session(
    @SerializedName("_id") val _id: String,
    @SerializedName("bookingId") val bookingId: String,
    @SerializedName("mentorId") val mentorId: String,
    @SerializedName("studentId") val studentId: String,
    @SerializedName("mentorName") val mentorName: String,
    @SerializedName("studentName") val studentName: String,
    @SerializedName("startTime") val startTime: String,
    @SerializedName("endTime") val endTime: String?,
    @SerializedName("duration") val duration: Int,
    @SerializedName("status") val status: String, // scheduled, ongoing, completed
    @SerializedName("meetingLink") val meetingLink: String?,
    @SerializedName("meetingCode") val meetingCode: String?
)

data class PostComment(
    @SerializedName("_id") val _id: String?,
    @SerializedName("userId") val userId: String?,
    @SerializedName("userName") val userName: String?,
    @SerializedName("comment") val comment: String?,
    @SerializedName("createdAt") val createdAt: String?
)

data class MentorPost(
    @SerializedName("_id") val _id: String?,
    @SerializedName("id") val id: String?,
    @SerializedName("mentorId") val mentorId: Any?,
    @SerializedName("mentorName") val mentorName: String?,
    @SerializedName("content") val content: String,
    @SerializedName("mediaUrl") val mediaUrl: String?,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("likes") val likes: Int?,
    @SerializedName("likedBy") val likedBy: List<String>?,
    @SerializedName("isLiked") val isLiked: Boolean?,
    @SerializedName("likesCount") val likesCount: Int?,
    @SerializedName("comments") val comments: List<PostComment>?,
    @SerializedName("createdAt") val createdAt: String?
)

data class Report(
    @SerializedName("_id") val _id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("subject") val subject: String,
    @SerializedName("description") val description: String,
    @SerializedName("status") val status: String, // pending, resolved
    @SerializedName("createdAt") val createdAt: String
)

data class ReportResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("count") val count: Int?,
    @SerializedName("reports") val reports: List<Report>?
)
data class FeedbackRequest(
    @SerializedName("rating") val rating: Int,
    @SerializedName("review") val review: String
)

data class FeedbackResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("bothFeedbacksSubmitted") val bothFeedbacksSubmitted: Boolean?,
    @SerializedName("paymentReleased") val paymentReleased: Boolean?
)
data class BankDetails(
    @SerializedName("bankName") val bankName: String?,
    @SerializedName("accountNumber") val accountNumber: String?,
    @SerializedName("ifscCode") val ifscCode: String?
)

data class WithdrawalRequest(
    @SerializedName("amount") val amount: Int,
    @SerializedName("bankDetails") val bankDetails: BankDetails
)

data class WalletResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("wallet") val wallet: WalletData?
)

data class WalletData(
    @SerializedName("_id") val _id: String,
    @SerializedName("userId") val userId: String,
    @SerializedName("balance") val balance: Double,
    @SerializedName("lockedBalance") val lockedBalance: Double?,
    @SerializedName("availableBalance") val availableBalance: Double?,
    @SerializedName("transactions") val transactions: List<Map<String, Any>>?
)

data class BookingRequest(
    @SerializedName("achieverId") val achieverId: String,
    @SerializedName("aspirantId") val aspirantId: String,
    @SerializedName("aspirantName") val aspirantName: String,
    @SerializedName("aspirantEmail") val aspirantEmail: String,
    @SerializedName("mentorName") val mentorName: String,
    @SerializedName("date") val date: String,
    @SerializedName("time") val time: String,
    @SerializedName("duration") val duration: Int = 60,
    @SerializedName("amount") val amount: Int,
    @SerializedName("status") val status: String,
    @SerializedName("paymentId") val paymentId: String,
    @SerializedName("orderId") val orderId: String? = null,
    @SerializedName("message") val message: String = ""
)

data class CreateOrderRequest(
    @SerializedName("amount") val amount: Long,
    @SerializedName("type") val type: String,
    @SerializedName("mentorId") val mentorId: String? = null,
    @SerializedName("bookingId") val bookingId: String? = null
)

data class PaymentVerifyRequest(
    @SerializedName("razorpay_payment_id") val paymentId: String,
    @SerializedName("razorpay_order_id") val orderId: String,
    @SerializedName("razorpay_signature") val signature: String,
    @SerializedName("userId") val userId: String
)

data class TopupRequest(
    @SerializedName("amount") val amount: Long,
    @SerializedName("paymentId") val paymentId: String,
    @SerializedName("orderId") val orderId: String? = null,
    @SerializedName("userId") val userId: String
)

data class GenericResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("orderId") val orderId: String? = null,
    @SerializedName("wallet") val wallet: WalletData? = null,
    @SerializedName("newBalance") val newBalance: Double? = null
)

data class WalletPayRequest(
    @SerializedName("amount") val amount: Long,
    @SerializedName("bookingId") val bookingId: String,
    @SerializedName("description") val description: String? = null
)

data class SuccessStory(
    @SerializedName("_id") val _id: String,
    @SerializedName("name") val name: String,
    @SerializedName("role") val role: String,
    @SerializedName("company") val company: String,
    @SerializedName("imageUrl") val imageUrl: String?,
    @SerializedName("story") val story: String,
    @SerializedName("quote") val quote: String?,
    @SerializedName("createdAt") val createdAt: String?
)

data class SuccessStoryRequest(
    @SerializedName("name") val name: String,
    @SerializedName("role") val role: String,
    @SerializedName("company") val company: String,
    @SerializedName("story") val story: String,
    @SerializedName("quote") val quote: String?,
    @SerializedName("imageUrl") val imageUrl: String? = null
)

