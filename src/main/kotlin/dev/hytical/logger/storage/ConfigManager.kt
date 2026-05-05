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

    val chatMessageNormal: String
        get() = config.getString(
            "chat-message.normal",
            "<aqua><time> <green><player></green> <dark_gray>›</dark_gray> <white><message>"
        ) ?: "<aqua><time> <green><player></green> <dark_gray>›</dark_gray> <white><message>"

    val chatMessageStaff: String
        get() = config.getString(
            "chat-message.staff",
            "<aqua><time> <red><player></red> <dark_gray>›</dark_gray> <white><message>"
        ) ?: "<aqua><time> <red><player></red> <dark_gray>›</dark_gray> <white><message>"

    val commandMessageConsole: String
        get() = config.getString(
            "command-message.console",
            "<dark_gray>━━ <reset>┌─[<aqua><time><reset>]<newline><dark_gray>━━ <reset>└─<green><player><reset> <dark_gray>› <white>/<command>"
        ) ?: "<dark_gray>━━ <reset>┌─[<aqua><time><reset>]<newline><dark_gray>━━ <reset>└─<green><player><reset> <dark_gray>› <white>/<command>"

    val commandMessagePlayer: String
        get() = config.getString(
            "command-message.player",
            "<gray><time> <dark_gray>•</dark_gray> <green><player></green> <dark_gray>›</dark_gray> <white>/<command>"
        ) ?: "<gray><time> <dark_gray>•</dark_gray> <green><player></green> <dark_gray>›</dark_gray> <white>/<command>"
}
