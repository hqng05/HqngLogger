package dev.hytical.logger.listeners

import dev.hytical.logger.ChatLogger
import fr.xephi.authme.events.LoginEvent
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.Tag
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent

class PlayerJoinListener(private val plugin: ChatLogger) : Listener {

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    fun onPlayerJoin(event: PlayerJoinEvent) {
        event.joinMessage(null)
    }

    @EventHandler
    fun onAuthMeLogin(event: LoginEvent) {
        val resolver: TagResolver = TagResolver.builder()
            .tag("player", Tag.inserting(Component.text(event.player.name)))
            .build()

        plugin.adventure.all().sendMessage(
            plugin.miniMessage(plugin.configManager.joinMessage, resolver)
        )
    }
}