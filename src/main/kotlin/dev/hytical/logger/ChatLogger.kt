package dev.hytical.logger

import dev.hytical.logger.listeners.PlayerChatListener
import dev.hytical.logger.listeners.PlayerCommandListener
import dev.hytical.logger.listeners.PlayerJoinListener
import dev.hytical.logger.listeners.PlayerLeaveListener
import dev.hytical.logger.storage.ConfigManager
import net.kyori.adventure.platform.bukkit.BukkitAudiences
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.plugin.java.JavaPlugin
import java.time.format.DateTimeFormatter

class ChatLogger : JavaPlugin() {

    val blacklistCommands: MutableSet<String> = mutableSetOf()
    val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    lateinit var adventure: BukkitAudiences
        private set

    lateinit var configManager: ConfigManager
        private set

    // -------------------------------------------------------------------------
    // Lifecycle
    // -------------------------------------------------------------------------

    override fun onEnable() {
        saveDefaultConfig()

        // Initialize Adventure for legacy Bukkit compatibility
        adventure = BukkitAudiences.create(this)

        // Wrap the Bukkit FileConfiguration in a typed manager
        configManager = ConfigManager(config)

        // Load blacklisted commands from config
        config.getStringList("blacklist-commands").forEach { command ->
            blacklistCommands.add(command.lowercase())
        }

        // Register all event listeners
        val listeners = listOf(
            PlayerChatListener(this),
            PlayerCommandListener(this),
            PlayerJoinListener(this),
            PlayerLeaveListener(this)
        )
        listeners.forEach { listener ->
            server.pluginManager.registerEvents(listener, this)
        }

        logger.info("ChatLogger v${pluginMeta.version} enabled.")
    }

    override fun onDisable() {
        if (::adventure.isInitialized) {
            adventure.close()
        }
        logger.info("ChatLogger disabled.")
    }

    // -------------------------------------------------------------------------
    // Utilities
    // -------------------------------------------------------------------------

    /**
     * Deserializes a MiniMessage [pattern] with the given tag [resolver]
     * and returns the resulting [Component].
     */
    fun miniMessage(pattern: String, resolver: TagResolver): Component {
        return MiniMessage.miniMessage().deserialize(pattern, resolver)
    }
}
