package net.azisaba.advancementfilter

import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

class ToggleCommand(private val config: ConfigManager) : CommandExecutor {

    override fun onCommand(sender: CommandSender, command: Command, label: String, args: Array<out String>): Boolean {
        if (sender !is Player) {
            sender.sendMessage("このコマンドはプレイヤーのみ実行可能です。")
            return true
        }

        config.toggle(sender.uniqueId)

        val hidden = config.isHidden(sender.uniqueId)
        sender.sendMessage("§f進捗通知を" + (if (hidden) "§c非表示" else "§a表示") + "§fに設定しました。")
        return true
    }
}