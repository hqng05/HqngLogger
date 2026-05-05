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

/**
 * Listens to [PlayerCommandPreprocessEvent] and:
 *  1. Skips commands that are present in the [ChatLogger.blacklistCommands] set.
 *  2. Logs the command to the server console.
 *  3. Forwards the alert to all online players with OP or `oplogger.alert` permission,
 *     excluding the original sender.
 */
class PlayerCommandListener(private val plugin: ChatLogger) : Listener {

    private val timeFormatter = plugin.timeFormatter
    private val commandAlertPattern = plugin.configManager.commandMessageConsole
    private val playerAlertPattern = plugin.configManager.commandMessagePlayer

    @EventHandler
    fun onPlayerCommand(event: PlayerCommandPreprocessEvent) {
        val sender: Player = event.player

        val command: String = event.message.removePrefix("/")

        if (command in plugin.blacklistCommands) return

        val currentTime: String = LocalDateTime.now().format(timeFormatter)

        val resolver: TagResolver = TagResolver.builder()
            .tag("player", Tag.inserting(Component.text(sender.name)))
            .tag("time", Tag.inserting(Component.text(currentTime)))
            .tag("command", Tag.inserting(Component.text(command)))
            .build()

        val alertMessage = plugin.miniMessage(commandAlertPattern, resolver)
        val alertPlayerMessage = plugin.miniMessage(playerAlertPattern, resolver)

        plugin.adventure.console().sendMessage(alertMessage)

        val alertPlayers: List<Player> = plugin.server.onlinePlayers
            .filter { recipient ->
                recipient != sender && (recipient.isOp || recipient.hasPermission("oplogger.alert"))
            }

        alertPlayers.forEach { recipient ->
            plugin.adventure.player(recipient).sendMessage(alertPlayerMessage)
        }
    }
}
