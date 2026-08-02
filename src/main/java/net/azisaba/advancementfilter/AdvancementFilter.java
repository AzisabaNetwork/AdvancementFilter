package net.azisaba.advancementfilter;

import org.bukkit.Bukkit;
import org.bukkit.GameRules;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

public final class AdvancementFilter extends JavaPlugin implements Listener {

    private ConfigManager configManager;

    @Override
    public void onEnable() {
        this.configManager = new ConfigManager(getDataFolder());
        Bukkit.getWorlds().forEach(w -> w.setGameRule(GameRules.SHOW_ADVANCEMENT_MESSAGES, false));
        this.getServer().getPluginManager().registerEvents(new AdvancementListener(configManager), this);
        this.getCommand("advancementtoggle").setExecutor(new ToggleCommand(configManager));
        this.getLogger().info("AdvancementFilter has been enabled.");
    }

    @Override
    public void onDisable() {
        configManager.save();
    }
}