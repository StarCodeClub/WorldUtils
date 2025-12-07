package net.xiaomu.worldutils.utils;

import net.jodah.expiringmap.ExpirationPolicy;
import net.jodah.expiringmap.ExpiringMap;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class ActionBar {
    private static final ExpiringMap<UUID, Boolean> actionBarCooldown = ExpiringMap.builder()
            .expiration(1, TimeUnit.SECONDS)
            .expirationPolicy(ExpirationPolicy.CREATED)
            .build();

    public static void sendActionBar(Player player, Component message) {
        if (actionBarCooldown.containsKey(player.getUniqueId()) || message == null) {
            return;
        }

        player.sendActionBar(message);
        actionBarCooldown.put(player.getUniqueId(), true);
    }
}
