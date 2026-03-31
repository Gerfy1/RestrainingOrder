package me.gerfy.restrainingOrder;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class RestrainingOrder extends JavaPlugin {

    private final Map<UUID, Set<UUID>> activeProtections = new HashMap<>();
    private final double SAFE_DISTANCE = 5.0;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("RestrainingOrder ativado! Preparando medidas protetivas...");
        startProtectionLoop();
    }

    private String getMessage(String path) {
        String lang = getConfig().getString("language", "en");
        String msg = getConfig().getString("messages." + lang + "." + path, "Mensagem não encontrada: " + path);
        return ChatColor.translateAlternateColorCodes('&', msg);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("Apenas jogadores podem usar este comando.");
            return true;
        }

        Player player = (Player) sender;

        if (command.getName().equalsIgnoreCase("restrain")) {
            if (args.length == 0) {
                player.sendMessage(getMessage("usage"));
                return true;
            }

            Player target = Bukkit.getPlayer(args[0]);

            if (target == null) {
                player.sendMessage(getMessage("player-not-found"));
                return true;
            }

            if (target.equals(player)) {
                player.sendMessage(getMessage("cannot-restrain-self"));
                return true;
            }

            UUID playerId = player.getUniqueId();
            UUID targetId = target.getUniqueId();

            activeProtections.putIfAbsent(playerId, new HashSet<>());
            Set<UUID> blockedPlayers = activeProtections.get(playerId);

            if (blockedPlayers.contains(targetId)) {
                blockedPlayers.remove(targetId);
                String msg = getMessage("protection-disabled").replace("%player%", target.getName());
                player.sendMessage(msg);
            } else {
                blockedPlayers.add(targetId);
                String msg = getMessage("protection-enabled").replace("%player%", target.getName());
                player.sendMessage(msg);
            }
            return true;
        }
        return false;
    }

    private void startProtectionLoop() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Map.Entry<UUID, Set<UUID>> entry : activeProtections.entrySet()) {
                    Player protegido = Bukkit.getPlayer(entry.getKey());

                    if (protegido == null || !protegido.isOnline()) continue;

                    for (UUID blockedId : entry.getValue()) {
                        Player invasor = Bukkit.getPlayer(blockedId);

                        if (invasor == null || !invasor.isOnline()) continue;

                        if (protegido.getWorld().equals(invasor.getWorld())) {
                            Location locProtegido = protegido.getLocation();
                            Location locInvasor = invasor.getLocation();

                            if (locProtegido.distance(locInvasor) < SAFE_DISTANCE) {
                                Vector pushDirection = locInvasor.toVector().subtract(locProtegido.toVector()).normalize();
                                pushDirection.multiply(0.8).setY(0.3);
                                invasor.setVelocity(pushDirection);
                                invasor.playSound(locInvasor, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.0f);
                                protegido.playSound(locProtegido, Sound.ENTITY_EXPERIENCE_ORB_PICKUP, 0.5f, 1.0f);
                            }
                        }
                    }
                }
            }
        }.runTaskTimer(this, 0L, 5L);
    }
}