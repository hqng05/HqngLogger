package dev.hytical.logger.listeners

import dev.hytical.logger.ChatLogger
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent

/**
 * Handles player quit behavior:
 *  - Suppresses the vanilla quit message.
 *  - Broadcasts the custom MiniMessage leave notification to all players.
 */
class PlayerLeaveListener(private val plugin: ChatLogger) : Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    fun onPlayerLeave(event: PlayerQuitEvent) {
        event.quitMessage(null)

        val player: Player = event.player

        val resolver: TagResolver = TagResolver.builder()
            .tag("player", Tag.inserting(Component.text(player.name)))
            .build()

        plugin.adventure.all().sendMessage(
            plugin.miniMessage(plugin.configManager.leaveMessage, resolver)
        )
    }
}
