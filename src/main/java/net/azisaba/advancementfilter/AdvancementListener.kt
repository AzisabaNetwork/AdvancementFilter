package net.azisaba.advancementfilter

import net.md_5.bungee.api.ChatColor
import net.md_5.bungee.api.chat.ComponentBuilder
import net.md_5.bungee.api.chat.HoverEvent
import net.md_5.bungee.api.chat.TextComponent
import net.md_5.bungee.api.chat.TranslatableComponent
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerAdvancementDoneEvent
import org.bukkit.event.player.PlayerChangedWorldEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.world.WorldLoadEvent
import java.util.concurrent.ConcurrentHashMap

class AdvancementListener(
    private val plugin: AdvancementFilter,
    private val config: ConfigManager
) : Listener {

    // 短時間の重複発火を防止するためのキャッシュ (PlayerUUID:AdvancementKey -> 処理時刻)
    private val processedAdvancements = ConcurrentHashMap<String, Long>()

    @EventHandler
    fun onWorldLoad(event: WorldLoadEvent) {
        plugin.disableAdvancementAnnouncement(event.world)
    }

    @EventHandler
    fun onPlayerChangedWorld(event: PlayerChangedWorldEvent) {
        plugin.disableAdvancementAnnouncement(event.player.world)
    }

    @EventHandler
    fun onPlayerJoin(event: PlayerJoinEvent) {
        plugin.disableAdvancementAnnouncement(event.player.world)
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    fun onAdvancement(event: PlayerAdvancementDoneEvent) {
        val achiever = event.player
        val advancement = event.advancement
        val key = advancement.key.key

        // レシピやルート進捗は除外
        if (key.startsWith("recipes/") || key.endsWith("/root")) return

        // 進捗が完全に完了しているか確認（サブ基準達成時の誤発火を防止）
        if (!achiever.getAdvancementProgress(advancement).isDone) return

        // 重複発火（Spigot/Paperのイベント多重呼び出しバグ）の防止
        val cacheKey = "${achiever.uniqueId}:$key"
        val now = System.currentTimeMillis()
        val lastProcessed = processedAdvancements[cacheKey]
        if (lastProcessed != null && now - lastProcessed < 3000L) {
            return
        }
        processedAdvancements[cacheKey] = now

        // 定期的に古いキャッシュを削除（メモリリーク防止）
        if (processedAdvancements.size > 500) {
            processedAdvancements.entries.removeIf { now - it.value > 10000L }
        }

        // 該当ワールドのバニラ通知が無効になっていることを担保
        plugin.disableAdvancementAnnouncement(achiever.world)

        var color = ChatColor.GREEN
        var type = "task"
        var hasDisplay = false

        try {
            val getHandle = advancement.javaClass.getMethod("getHandle")
            val nmsAdvancement = getHandle.invoke(advancement)
            var displayInfo: Any? = null
            for (m in nmsAdvancement.javaClass.methods) {
                if (m.returnType.simpleName == "AdvancementDisplay") {
                    displayInfo = m.invoke(nmsAdvancement)
                    break
                }
            }
            if (displayInfo != null) {
                hasDisplay = true
                var frameType: Any? = null
                for (m in displayInfo.javaClass.methods) {
                    if (m.returnType.simpleName == "AdvancementFrameType") {
                        frameType = m.invoke(displayInfo)
                        break
                    }
                }
                if (frameType != null) {
                    val frameName = frameType.toString()
                    if (frameName.equals("CHALLENGE", ignoreCase = true)) {
                        color = ChatColor.DARK_PURPLE
                        type = "challenge"
                    } else if (frameName.equals("GOAL", ignoreCase = true)) {
                        color = ChatColor.AQUA
                        type = "goal"
                    }
                }
            }
        } catch (_: Exception) {
            hasDisplay = true
            if (key.contains("monsters_hunted") || key.contains("adventuring_time")) {
                color = ChatColor.DARK_PURPLE
                type = "challenge"
            }
        }

        // 表示情報を持たない進捗（技術用進捗など）はチャット通知しない
        if (!hasDisplay) return

        val titleKey = "advancements." + key.replace("/", ".") + ".title"
        val descKey = "advancements." + key.replace("/", ".") + ".description"

        val advTitle = TranslatableComponent(titleKey)
        advTitle.color = color

        val hoverBuilder = ComponentBuilder("")
        hoverBuilder.append(TranslatableComponent(titleKey)).color(color).append("\n")
        hoverBuilder.append(TranslatableComponent(descKey)).color(ChatColor.WHITE)

        advTitle.hoverEvent = HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverBuilder.create())

        val bracketedAdv = TextComponent("[")
        bracketedAdv.color = color
        bracketedAdv.addExtra(advTitle)
        bracketedAdv.addExtra("]")

        val finalMsg = TranslatableComponent(
            "chat.type.advancement.$type",
            achiever.displayName, bracketedAdv
        )

        for (onlinePlayer in Bukkit.getOnlinePlayers()) {
            // 非表示設定しているプレイヤーには送信しない
            if (!config.isHidden(onlinePlayer.uniqueId)) {
                onlinePlayer.spigot().sendMessage(finalMsg)
            }
        }
    }
}