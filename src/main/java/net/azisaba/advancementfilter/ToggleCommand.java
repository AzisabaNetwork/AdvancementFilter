package net.azisaba.advancementfilter;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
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
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("このコマンドはプレイヤーのみ実行可能です。", NamedTextColor.RED));
            return true;
        }

        config.toggle(player.getUniqueId());

        boolean hidden = config.isHidden(player.getUniqueId());
        Component status = hidden
                ? Component.text("非表示", NamedTextColor.RED)
                : Component.text("表示", NamedTextColor.GREEN);

        Component message = Component.text("進捗通知を")
                .color(NamedTextColor.WHITE)
                .append(status)
                .append(Component.text("に設定しました。", NamedTextColor.WHITE));

        player.sendMessage(message);
        return true;
    }
}