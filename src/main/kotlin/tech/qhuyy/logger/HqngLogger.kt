package tech.qhuyy.logger

import tech.qhuyy.logger.listeners.PlayerCommandListener
import tech.qhuyy.logger.listeners.PlayerJoinListener
import tech.qhuyy.logger.listeners.PlayerLeaveListener
import tech.qhuyy.logger.storage.ConfigManager
import net.kyori.adventure.platform.bukkit.BukkitAudiences
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver
import org.bukkit.plugin.java.JavaPlugin
import java.time.format.DateTimeFormatter

class HqngLogger : JavaPlugin() {

    val blacklistCommands: MutableSet<String> = mutableSetOf()
    val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss")

    lateinit var adventure: BukkitAudiences
        private set

    lateinit var configManager: ConfigManager
        private set

    override fun onEnable() {
        saveDefaultConfig()

        adventure = BukkitAudiences.create(this)

        configManager = ConfigManager(config)

        config.getStringList("blacklist-commands").forEach { command ->
            blacklistCommands.add(command.lowercase())
        }

        val listeners = listOf(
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

    fun miniMessage(pattern: String, resolver: TagResolver): Component {
        return MiniMessage.miniMessage().deserialize(pattern, resolver)
    }
}
