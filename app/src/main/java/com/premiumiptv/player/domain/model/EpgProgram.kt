package com.premiumiptv.player.domain.model

data class EpgProgram(
    val id: String,
    val channelId: String,
    val title: String,
    val description: String? = null,
    val startTime: Long,
    val endTime: Long,
    val iconUrl: String? = null
)

data class EpgNowNext(
    val now: EpgProgram?,
    val next: EpgProgram?
)
