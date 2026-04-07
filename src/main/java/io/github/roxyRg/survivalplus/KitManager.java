package io.github.roxyRg.survivalplus;

import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

/**
 * KitManager
 * Loads kit definitions from config.yml and delivers them to players.
 */
public class KitManager {

    private final SurvivalPlus plugin;
    // kitName -> list of ItemStacks
    private final Map<String, List<ItemStack>> kits = new HashMap<>();
    // player UUID -> last kit claim time (ms)
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public KitManager(SurvivalPlus plugin) {
        this.plugin = plugin;
        loadKits();
    }

    /** Load kit definitions from config.yml */
    public void loadKits() {
        kits.clear();
        ConfigurationSection kitsSection = plugin.getConfig().getConfigurationSection("kits");
        if (kitsSection == null) {
            plugin.getLogger().warning("No 'kits' section found in config.yml!");
            return;
        }
        for (String kitName : kitsSection.getKeys(false)) {
            List<ItemStack> items = new ArrayList<>();
            List<?> itemList = kitsSection.getList(kitName + ".items");
            if (itemList == null) continue;

            for (Object obj : itemList) {
                if (obj instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = (Map<String, Object>) obj;
                    String materialName = (String) map.getOrDefault("material", "STONE");
                    int amount = (int) map.getOrDefault("amount", 1);
                    String displayName = (String) map.get("name");

                    Material mat = Material.getMaterial(materialName.toUpperCase());
                    if (mat == null) {
                        plugin.getLogger().warning("Unknown material in kit '" + kitName + "': " + materialName);
                        continue;
                    }
                    ItemStack item = new ItemStack(mat, amount);
                    if (displayName != null) {
                        ItemMeta meta = item.getItemMeta();
                        if (meta != null) {
                            meta.setDisplayName("§6" + displayName);
                            item.setItemMeta(meta);
                        }
                    }
                    items.add(item);
                }
            }
            kits.put(kitName.toLowerCase(), items);
            plugin.getLogger().info("  Loaded kit: " + kitName + " (" + items.size() + " items)");
        }
    }

    /**
     * Give a kit to a player.
     * @return true if kit was given, false if on cooldown or kit not found
     */
    public boolean giveKit(Player player, String kitName) {
        String key = kitName.toLowerCase();

        if (!kits.containsKey(key)) {
            player.sendMessage("§cKit '§e" + kitName + "§c' does not exist.");
            player.sendMessage("§7Available kits: §e" + String.join("§7, §e", kits.keySet()));
            return false;
        }

        // Cooldown check
        long cooldownMs = plugin.getConfig().getLong("kits." + key + ".cooldown_seconds", 3600) * 1000L;
        UUID uuid = player.getUniqueId();
        if (cooldowns.containsKey(uuid)) {
            long elapsed = System.currentTimeMillis() - cooldowns.get(uuid);
            if (elapsed < cooldownMs) {
                long remaining = (cooldownMs - elapsed) / 1000;
                player.sendMessage("§cKit on cooldown! Wait §e" + formatTime(remaining) + "§c.");
                return false;
            }
        }

        // Give items
        List<ItemStack> items = kits.get(key);
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(items.toArray(new ItemStack[0]));

        // Drop overflow on the ground
        if (!overflow.isEmpty()) {
            overflow.values().forEach(item ->
                    player.getWorld().dropItemNaturally(player.getLocation(), item));
            player.sendMessage("§eYour inventory was full! Some items were dropped.");
        }

        cooldowns.put(uuid, System.currentTimeMillis());
        player.sendMessage("§a✔ Kit §e" + kitName + " §agiven! Enjoy.");
        return true;
    }

    public Set<String> getKitNames() {
        return kits.keySet();
    }

    private String formatTime(long seconds) {
        if (seconds < 60)   return seconds + "s";
        if (seconds < 3600) return (seconds / 60) + "m " + (seconds % 60) + "s";
        return (seconds / 3600) + "h " + ((seconds % 3600) / 60) + "m";
    }
}
