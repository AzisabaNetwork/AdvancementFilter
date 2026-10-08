package net.azisaba.advancementfilter

import org.bukkit.Bukkit
import org.bukkit.GameRule
import org.bukkit.World
import org.bukkit.plugin.java.JavaPlugin

class AdvancementFilter : JavaPlugin() {

    private lateinit var configManager: ConfigManager

    override fun onEnable() {
        configManager = ConfigManager(dataFolder)

        // 現在ロードされているワールドのバニラ進捗通知を無効化
        disableAdvancementAnnouncements()

        // サーバー起動完了後（Nether, The End, Multiverseなどのワールドがロードされた後）にも確実に無効化
        server.scheduler.runTask(this, Runnable {
            disableAdvancementAnnouncements()
        })

        // イベントリスナー登録
        server.pluginManager.registerEvents(AdvancementListener(this, configManager), this)

        // コマンド登録
        getCommand("advancementtoggle")?.setExecutor(ToggleCommand(configManager))

        logger.info("AdvancementFilter has been enabled.")
    }

    override fun onDisable() {
        configManager.save()
    }

    fun disableAdvancementAnnouncements() {
        for (world in Bukkit.getWorlds()) {
            disableAdvancementAnnouncement(world)
        }
    }

    fun disableAdvancementAnnouncement(world: World) {
        if (world.getGameRuleValue(GameRule.ANNOUNCE_ADVANCEMENTS) != false) {
            world.setGameRule(GameRule.ANNOUNCE_ADVANCEMENTS, false)
        }
    }
}