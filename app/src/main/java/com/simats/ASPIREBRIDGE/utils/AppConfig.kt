package com.simats.ASPIREBRIDGE.utils

object AppConfig {
    // Razorpay Credentials
    const val RAZORPAY_KEY_ID = "rzp_test_DrASf34mihEAtB"

    // ZegoCloud Credentials
    const val ZEGO_APP_ID: Long = 1590580904L
    const val ZEGO_APP_SIGN = "e47237ce786aedb7f0f689739981a3a4c071ea189c9f7a991747599626132f0c"

    // API Config
    // ============================================
    // USING LOCALTUNNEL - Public URL (bypasses firewall)
    // Replace with YOUR actual localtunnel URL from terminal
    // ============================================
    
    // LOCALTUNNEL URL (Update this with your actual URL)
    // Check terminal where you ran: npx localtunnel --port 5000
    // Copy the URL shown and paste it here
    // const val BASE_URL = "https://swift-cows-lie.loca.lt/api/"
    
    // USING LOCALTUNNEL (Stable Port 8080)
    const val BASE_URL = "http://180.235.121.253:8028/api/"
    
    // Alternative URLs (uncomment if needed):
    // For Emulator (if localtunnel not working)
    // const val BASE_URL = "http://10.0.2.2:5000/api/"
    
    // For Physical Device (if on same network)
    // const val BASE_URL = "http://10.81.35.251:5000/api/"
    
    // Previous IPs (for reference):
    // WiFi IP: 192.168.1.6 (old)
    // Current PC IP: 10.81.35.251
    // Emulator alias: 10.0.2.2
}