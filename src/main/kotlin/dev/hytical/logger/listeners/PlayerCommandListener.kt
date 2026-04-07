package dev.hytical.logger.listeners

import dev.hytical.logger.ChatLogger
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerCommandPreprocessEvent
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Listens to [PlayerCommandPreprocessEvent] and:
 *  1. Skips commands that are present in the [ChatLogger.blacklistCommands] set.
 *  2. Logs the command to the server console.
 *  3. Forwards the alert to all online players with OP or `oplogger.alert` permission,
 *     excluding the original sender.
 */
class PlayerCommandListener(private val plugin: ChatLogger) : Listener {

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    private val commandAlertPattern =
        "<yellow>⚡ <white><time> ┃ <gradient:#FFD700:#FFA500><player><reset> <dark_gray>➜ <aqua>/<command>"

    @EventHandler
    fun onPlayerCommand(event: PlayerCommandPreprocessEvent) {
        val sender: Player = event.player

        val commandName: String = event.message
            .removePrefix("/")
            .split(" ")
            .first()
            .lowercase()

        if (commandName in plugin.blacklistCommands) return

        val currentTime: String = LocalDateTime.now().format(timeFormatter)

        val resolver: TagResolver = TagResolver.builder()
            .tag("player", Tag.inserting(Component.text(sender.name)))
            .tag("time", Tag.inserting(Component.text(currentTime)))
            .tag("command", Tag.inserting(Component.text(commandName)))
            .build()

        val alertMessage = plugin.miniMessage(commandAlertPattern, resolver)

        plugin.adventure.console().sendMessage(alertMessage)

        val alertPlayers: List<Player> = plugin.server.onlinePlayers
            .filter { recipient ->
                recipient != sender && (recipient.isOp || recipient.hasPermission("oplogger.alert"))
            }

        alertPlayers.forEach { recipient ->
            plugin.adventure.player(recipient).sendMessage(alertMessage)
        }
    }
}
