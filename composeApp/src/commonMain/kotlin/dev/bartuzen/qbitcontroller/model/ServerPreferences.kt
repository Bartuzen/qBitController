package dev.bartuzen.qbitcontroller.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ServerPreferences(
    @SerialName("auto_tmm_enabled")
    val isAutoTorrentManagementEnabled: Boolean? = null,
)
