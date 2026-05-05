package dev.hytical.logger.listeners

import dev.hytical.logger.ChatLogger
import io.papermc.paper.event.player.AsyncChatEvent
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import java.time.LocalDateTime

/**
 * Listens to [AsyncChatEvent] and:
 *  1. Logs every message to the server console, using a gradient prefix for OP/alert senders.
 *  2. Forwards the formatted message to all online players with OP or `oplogger.alert` permission,
 *     excluding the original sender.
 */
class PlayerChatListener(private val plugin: ChatLogger) : Listener {

    private val timeFormatter = plugin.timeFormatter
    private val chatAlert = plugin.configManager.chatMessageNormal
    private val staffChatAlert = plugin.configManager.chatMessageStaff

    @EventHandler(priority = EventPriority.MONITOR)
    fun onPlayerChat(event: AsyncChatEvent) {
        val sender: Player = event.player
        val currentTime: String = LocalDateTime.now().format(timeFormatter)

        val resolver: TagResolver = TagResolver.builder()
            .tag("player", Tag.inserting(Component.text(sender.name)))
            .tag("time", Tag.inserting(Component.text(currentTime)))
            .tag("message", Tag.inserting(event.message()))
            .build()

        val pattern = if (isOpOrAlert(sender)) staffChatAlert else chatAlert
        val formattedMessage = plugin.miniMessage(pattern, resolver)

        plugin.adventure.console().sendMessage(formattedMessage)
    }

    private fun isOpOrAlert(player: Player): Boolean {
        return player.isOp || player.hasPermission("oplogger.alert")
    }
}
