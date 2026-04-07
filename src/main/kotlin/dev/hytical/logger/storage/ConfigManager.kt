package dev.hytical.logger.storage

import org.bukkit.configuration.file.FileConfiguration

/**
 * Provides typed, null-safe access to values in config.yml.
 *
 * @param config The Bukkit [FileConfiguration] loaded from config.yml.
 */
class ConfigManager(private val config: FileConfiguration) {
    val joinMessage: String
        get() = config.getString(
            "join-message",
            "<gray>[<color:FFC0CB>+<gray>]<reset> <color:333333><player>"
        ) ?: "<gray>[<color:FFC0CB>+<gray>]<reset> <color:333333><player>"

    val leaveMessage: String
        get() = config.getString(
            "leave-message",
            "<gray>[<red>-<gray>]<reset> <color:333333><player>"
        ) ?: "<gray>[<red>-<gray>]<reset> <color:333333><player>"
}
