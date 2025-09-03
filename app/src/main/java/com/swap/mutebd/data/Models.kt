package com.swap.mutebd.data

data class UserProfile(
    val uid: String = "",
    val email: String? = null,
    val username: String? = null
)

data class SilentZone(
    val id: String = "",
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val radiusMeters: Float = 100f,
    val enabled: Boolean = true
)

data class UserPreferences(
    val autoMuteEnabled: Boolean = true
)


