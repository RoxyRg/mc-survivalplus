package io.github.roxyRg.survivalplus;

import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.Bukkit;

/**
 * SurvivalPlus Plugin - Main entry point
 *
 * A Minecraft Spigot/Paper plugin that enhances the survival experience with:
 *  - /kit command for starter kits
 *  - Player join/quit messages with style
 *  - Anti-fall-damage on first spawn
 *  - Basic /heal and /feed commands for operators
 *  - Death counter per session
 *
 * Author: Alan Méndez | github.com/RoxyRg
 * API: Spigot 1.20+
 */
public class SurvivalPlus extends JavaPlugin {

    private static SurvivalPlus instance;
    private KitManager kitManager;
    private DeathTracker deathTracker;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config.yml
        saveDefaultConfig();

        // Initialize managers
        kitManager   = new KitManager(this);
        deathTracker = new DeathTracker();

        // Register event listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);
        getServer().getPluginManager().registerEvents(new DeathListener(deathTracker), this);

        // Register commands
        getCommand("kit").setExecutor(new KitCommand(kitManager));
        getCommand("heal").setExecutor(new HealCommand());
        getCommand("feed").setExecutor(new FeedCommand());
        getCommand("stats").setExecutor(new StatsCommand(deathTracker));

        getLogger().info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        getLogger().info("  SurvivalPlus v" + getDescription().getVersion() + " enabled!");
        getLogger().info("  Author: Alan Méndez (RoxyRg)");
        getLogger().info("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public void onDisable() {
        getLogger().info("SurvivalPlus disabled. Goodbye!");
        instance = null;
    }

    public static SurvivalPlus getInstance() { return instance; }
    public KitManager getKitManager()        { return kitManager; }
    public DeathTracker getDeathTracker()    { return deathTracker; }
}
