package com.premiumiptv.player.data.remote

import com.premiumiptv.player.domain.model.Category
import com.premiumiptv.player.domain.model.CategoryType
import com.premiumiptv.player.domain.model.Channel
import java.io.BufferedReader
import java.io.InputStream
import java.io.InputStreamReader

/**
 * Simple but robust M3U / M3U8 playlist parser.
 * Supports #EXTINF attributes: tvg-id, tvg-name, tvg-logo, group-title
 */
object M3uParser {

    data class ParsedPlaylist(
        val channels: List<Channel>,
        val categories: List<Category>
    )

    fun parse(
        inputStream: InputStream,
        playlistId: Long
    ): ParsedPlaylist {
        val channels = mutableListOf<Channel>()
        val categoryMap = linkedMapOf<String, Int>() // name -> count

        BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
            var line: String?
            var currentName: String? = null
            var currentLogo: String? = null
            var currentGroup: String? = null
            var currentTvgId: String? = null
            var currentIdCounter = 0

            while (reader.readLine().also { line = it } != null) {
                val trimmed = line!!.trim()
                if (trimmed.isEmpty()) continue

                when {
                    trimmed.startsWith("#EXTINF", ignoreCase = true) -> {
                        // Example: #EXTINF:-1 tvg-id="..." tvg-name="..." tvg-logo="..." group-title="...",Channel Name
                        val commaIndex = trimmed.lastIndexOf(',')
                        currentName = if (commaIndex >= 0) {
                            trimmed.substring(commaIndex + 1).trim()
                        } else {
                            "Unknown"
                        }

                        currentLogo = extractAttribute(trimmed, "tvg-logo")
                        currentGroup = extractAttribute(trimmed, "group-title") ?: "All"
                        currentTvgId = extractAttribute(trimmed, "tvg-id")
                            ?: extractAttribute(trimmed, "tvg-name")
                    }

                    trimmed.startsWith("#") -> {
                        // ignore other tags
                    }

                    else -> {
                        // Stream URL
                        if (currentName != null) {
                            currentIdCounter++
                            val id = currentTvgId?.takeIf { it.isNotBlank() }
                                ?: "m3u_$currentIdCounter"

                            val group = currentGroup ?: "All"
                            categoryMap[group] = (categoryMap[group] ?: 0) + 1

                            channels.add(
                                Channel(
                                    id = id,
                                    name = currentName,
                                    streamUrl = trimmed,
                                    logoUrl = currentLogo,
                                    categoryId = group,
                                    categoryName = group,
                                    epgChannelId = currentTvgId,
                                    playlistId = playlistId
                                )
                            )

                            // reset
                            currentName = null
                            currentLogo = null
                            currentGroup = null
                            currentTvgId = null
                        }
                    }
                }
            }
        }

        val categories = categoryMap.map { (name, count) ->
            Category(
                id = name,
                name = name,
                channelCount = count,
                type = CategoryType.LIVE
            )
        }.sortedBy { it.name }

        return ParsedPlaylist(channels, categories)
    }

    private fun extractAttribute(line: String, key: String): String? {
        val regex = """$key="([^"]*)"""".toRegex(RegexOption.IGNORE_CASE)
        return regex.find(line)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }
}
