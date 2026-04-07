package io.github.roxyRg.survivalplus;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.entity.Player;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.*;

// ─────────────────────────────────────────────────────────────────────────────
// PLAYER LISTENER — join/quit messages + new player protection
// ─────────────────────────────────────────────────────────────────────────────
class PlayerListener implements Listener {

    private final SurvivalPlus plugin;
    private final Set<UUID> newPlayers = new HashSet<>();

    public PlayerListener(SurvivalPlus plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Custom join message
        String joinMsg = plugin.getConfig().getString("messages.join",
                "§8[§a+§8] §e{player} §7joined the server!");
        event.setJoinMessage(joinMsg.replace("{player}", player.getName()));

        // First-time player detection
        if (!player.hasPlayedBefore()) {
            newPlayers.add(player.getUniqueId());
            plugin.getServer().broadcastMessage(
                    "§6★ §eWelcome §f" + player.getName() + " §eto the server for the first time! §6★");
            player.sendMessage("§aType §e/kit starter §ato get your starter items!");
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        String quitMsg = plugin.getConfig().getString("messages.quit",
                "§8[§c-§8] §e{player} §7left the server.");
        event.setQuitMessage(quitMsg.replace("{player}", player.getName()));
    }

    // Protect brand-new players from fall damage on first login
    @EventHandler
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        if (newPlayers.contains(player.getUniqueId())
                && event.getCause() == EntityDamageEvent.DamageCause.FALL) {
            event.setCancelled(true);
            newPlayers.remove(player.getUniqueId());
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// DEATH TRACKER — tracks deaths per player per session
// ─────────────────────────────────────────────────────────────────────────────
class DeathTracker {
    private final Map<UUID, Integer> deaths = new HashMap<>();

    public void increment(UUID uuid) {
        deaths.merge(uuid, 1, Integer::sum);
    }

    public int getDeaths(UUID uuid) {
        return deaths.getOrDefault(uuid, 0);
    }

    public Map<UUID, Integer> getAll() {
        return Collections.unmodifiableMap(deaths);
    }
}


class DeathListener implements Listener {
    private final DeathTracker tracker;

    public DeathListener(DeathTracker tracker) {
        this.tracker = tracker;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        tracker.increment(event.getEntity().getUniqueId());
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// COMMANDS
// ─────────────────────────────────────────────────────────────────────────────

/** /kit [name] */
class KitCommand implements CommandExecutor {
    private final KitManager km;

    public KitCommand(KitManager km) { this.km = km; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }
        Player player = (Player) sender;
        if (args.length == 0) {
            player.sendMessage("§7Available kits: §e" + String.join("§7, §e", km.getKitNames()));
            player.sendMessage("§7Usage: §e/kit <name>");
            return true;
        }
        km.giveKit(player, args[0]);
        return true;
    }
}


/** /heal [player] — op only */
class HealCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("survivalplus.heal")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }
        Player target;
        if (args.length > 0) {
            target = sender.getServer().getPlayer(args[0]);
            if (target == null) { sender.sendMessage("§cPlayer not found."); return true; }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            sender.sendMessage("§cSpecify a player name."); return true;
        }
        target.setHealth(target.getMaxHealth());
        target.setFoodLevel(20);
        target.setSaturation(20);
        target.sendMessage("§aYou have been healed!");
        if (!target.equals(sender)) sender.sendMessage("§aHealed §e" + target.getName());
        return true;
    }
}


/** /feed [player] — op only */
class FeedCommand implements CommandExecutor {
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!sender.hasPermission("survivalplus.feed")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }
        Player target;
        if (args.length > 0) {
            target = sender.getServer().getPlayer(args[0]);
            if (target == null) { sender.sendMessage("§cPlayer not found."); return true; }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            sender.sendMessage("§cSpecify a player name."); return true;
        }
        target.setFoodLevel(20);
        target.setSaturation(20);
        target.sendMessage("§aYour hunger has been restored!");
        if (!target.equals(sender)) sender.sendMessage("§aFed §e" + target.getName());
        return true;
    }
}


/** /stats [player] — shows session death count */
class StatsCommand implements CommandExecutor {
    private final DeathTracker tracker;

    public StatsCommand(DeathTracker tracker) { this.tracker = tracker; }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        Player target;
        if (args.length > 0) {
            target = sender.getServer().getPlayer(args[0]);
            if (target == null) { sender.sendMessage("§cPlayer not found."); return true; }
        } else if (sender instanceof Player) {
            target = (Player) sender;
        } else {
            sender.sendMessage("§cSpecify a player name."); return true;
        }
        int deaths = tracker.getDeaths(target.getUniqueId());
        sender.sendMessage("§7Stats for §e" + target.getName() + "§7:");
        sender.sendMessage("  §7Deaths this session: §c" + deaths);
        return true;
    }
}
