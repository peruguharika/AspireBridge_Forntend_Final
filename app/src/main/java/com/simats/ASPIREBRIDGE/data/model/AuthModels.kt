package com.simats.ASPIREBRIDGE.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("token") val token: String?,
    @SerializedName("user") val user: User?
)

data class User(
    @SerializedName("id") val id: String?,
    @SerializedName("_id") val _id: String?,
    @SerializedName("name") val name: String,
    @SerializedName("email") val email: String,
    @SerializedName("userType") val userType: String?,
    @SerializedName("phone") val phone: String?,
    @SerializedName("bio") val bio: String?,
    @SerializedName("rank") val rank: String?,
    @SerializedName("year") val year: String?,
    @SerializedName("examCategory") val examCategory: String?,
    @SerializedName("examSubCategory") val examSubCategory: String?,
    @SerializedName("experience") val experience: String?,
    @SerializedName("rating") val rating: Double?,
    @SerializedName("reviewsCount") val reviewsCount: Int?,
    @SerializedName("sessionsCompleted") val sessionsCompleted: Int?,
    @SerializedName("studentsHelped") val studentsHelped: Int?,
    @SerializedName("photoUrl") val photoUrl: String?,
    @SerializedName("approved") val approved: Boolean?,
    @SerializedName("approvalStatus") val approvalStatus: String?,
    @SerializedName("hourlyRate") val hourlyRate: Int?,
    @SerializedName("examCleared") val examCleared: String?,
    @SerializedName("isApproved") val isApproved: Boolean = false
) {
    fun getUserId(): String = id ?: _id ?: ""
    fun getUserTypeNormalized(): String = userType?.lowercase() ?: "aspirant"
}

data class LoginRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class SignupRequest(
    val name: String,
    val email: String,
    val phone: String,
    val password: String,
    val userType: String,
    val examCategory: String,
    val examSubCategory: String,
    // Aspirant fields
    val currentStatus: String? = null,
    // Achiever fields
    val rank: String? = null,
    val year: String? = null,
    val bio: String? = null,
    val examCleared: String? = null,
    val isApproved: Boolean? = false,
    val scorecardUrl: String? = null
)

data class OtpRequest(
    val email: String
)

data class VerifyOtpRequest(
    val email: String,
    val otp: String
)
