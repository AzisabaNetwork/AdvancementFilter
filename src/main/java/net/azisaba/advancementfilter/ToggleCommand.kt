package net.azisaba.advancementfilter;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ToggleCommand implements CommandExecutor {

    private final ConfigManager config;

    public ToggleCommand(ConfigManager config) {
        this.config = config;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("このコマンドはプレイヤーのみ実行可能です。");
            return true;
        }

        Player player = (Player) sender;
        config.toggle(player.getUniqueId());

        boolean hidden = config.isHidden(player.getUniqueId());
        player.sendMessage("§f進捗通知を" + (hidden ? "§c非表示" : "§a表示") + "§fに設定しました。");
        return true;
    }
}