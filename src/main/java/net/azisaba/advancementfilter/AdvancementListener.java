package net.azisaba.advancementfilter;

import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.Bukkit;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

import java.lang.reflect.Method;

public class AdvancementListener implements Listener {
    private final ConfigManager config;

    public AdvancementListener(ConfigManager config) {
        this.config = config;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAdvancement(PlayerAdvancementDoneEvent event) {
        Player achiever = event.getPlayer();
        String key = event.getAdvancement().getKey().getKey();

        if (key.startsWith("recipes/") || key.endsWith("/root")) return;

        ChatColor color = ChatColor.GREEN;
        String type = "task";

        try {
            Method getHandle = event.getAdvancement().getClass().getMethod("getHandle");
            Object nmsAdvancement = getHandle.invoke(event.getAdvancement());
            Object displayInfo = null;
            for (Method m : nmsAdvancement.getClass().getMethods()) {
                if (m.getReturnType().getSimpleName().equals("AdvancementDisplay")) {
                    displayInfo = m.invoke(nmsAdvancement);
                    break;
                }
            }
            if (displayInfo != null) {
                Object frameType = null;
                for (Method m : displayInfo.getClass().getMethods()) {
                    if (m.getReturnType().getSimpleName().equals("AdvancementFrameType")) {
                        frameType = m.invoke(displayInfo);
                        break;
                    }
                }
                if (frameType != null) {
                    String frameName = frameType.toString();
                    if (frameName.equalsIgnoreCase("CHALLENGE")) {
                        color = ChatColor.DARK_PURPLE;
                        type = "challenge";
                    } else if (frameName.equalsIgnoreCase("GOAL")) {
                        color = ChatColor.AQUA;
                        type = "goal";
                    }
                }
            }
        } catch (Exception e) {
            if (key.contains("monsters_hunted") || key.contains("adventuring_time")) {
                color = ChatColor.DARK_PURPLE;
                type = "challenge";
            }
        }

        String titleKey = "advancements." + key.replace("/", ".") + ".title";
        String descKey = "advancements." + key.replace("/", ".") + ".description";

        TranslatableComponent advTitle = new TranslatableComponent(titleKey);
        advTitle.setColor(color);

        ComponentBuilder hoverBuilder = new ComponentBuilder("");
        hoverBuilder.append(new TranslatableComponent(titleKey)).color(color).append("\n");
        hoverBuilder.append(new TranslatableComponent(descKey)).color(ChatColor.WHITE);

        advTitle.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, hoverBuilder.create()));

        TextComponent bracketedAdv = new TextComponent("[");
        bracketedAdv.setColor(color);
        bracketedAdv.addExtra(advTitle);
        bracketedAdv.addExtra("]");

        TranslatableComponent finalMsg = new TranslatableComponent("chat.type.advancement." + type,
                achiever.getDisplayName(), bracketedAdv);

        for (Player onlinePlayer : Bukkit.getOnlinePlayers()) {
            if (onlinePlayer.getUniqueId().equals(achiever.getUniqueId())) {
                onlinePlayer.spigot().sendMessage(finalMsg);
                continue;
            }
            if (!config.isHidden(onlinePlayer.getUniqueId())) {
                onlinePlayer.spigot().sendMessage(finalMsg);
            }
        }
    }
}