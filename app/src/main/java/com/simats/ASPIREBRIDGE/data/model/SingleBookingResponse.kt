package com.simats.ASPIREBRIDGE.data.model

import com.google.gson.annotations.SerializedName

data class SingleBookingResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String?,
    @SerializedName("booking") val booking: Booking?
)
