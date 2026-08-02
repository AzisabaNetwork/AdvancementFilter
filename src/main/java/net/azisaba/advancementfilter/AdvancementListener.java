package net.azisaba.advancementfilter;

import io.papermc.paper.advancement.AdvancementDisplay;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

public class AdvancementListener implements Listener {
    private final ConfigManager config;

    public AdvancementListener(ConfigManager config) {
        this.config = config;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        Player achiever = event.getPlayer();
        Advancement advancement = event.getAdvancement();
        AdvancementDisplay display = advancement.getDisplay();

        if (display == null || !display.doesAnnounceToChat()) {
            return;
        }

        String key = advancement.getKey().getKey();
        if (key.startsWith("recipes/") || key.endsWith("/root")) {
            return;
        }

        TextColor color;
        String typeStr;

        AdvancementDisplay.Frame frame = display.frame();
        if (frame == AdvancementDisplay.Frame.CHALLENGE) {
            color = NamedTextColor.DARK_PURPLE;
            typeStr = "challenge";
        } else if (frame == AdvancementDisplay.Frame.GOAL) {
            color = NamedTextColor.AQUA;
            typeStr = "goal";
        } else {
            color = NamedTextColor.GREEN;
            typeStr = "task";
        }

        Component title = display.title();
        Component description = display.description();

        Component hoverComponent = Component.text()
                .append(title.color(color))
                .append(Component.newline())
                .append(description.color(NamedTextColor.WHITE))
                .build();

        Component bracketedAdv = Component.text("[")
                .color(color)
                .append(title.color(color))
                .append(Component.text("]"))
                .hoverEvent(HoverEvent.showText(hoverComponent));

        Component finalMsg = Component.translatable(
                "chat.type.advancement." + typeStr,
                achiever.displayName(),
                bracketedAdv
        );

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getUniqueId().equals(achiever.getUniqueId()) || !config.isHidden(onlinePlayer.getUniqueId())) {
                onlinePlayer.sendMessage(finalMsg);
            }
        }
    }
}