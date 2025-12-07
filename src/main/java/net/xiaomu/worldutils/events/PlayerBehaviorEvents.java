package net.xiaomu.worldutils.events;

import net.xiaomu.worldutils.ConfigManager;
import net.xiaomu.worldutils.utils.ActionBar;
import org.bukkit.Material;
import org.bukkit.entity.GlowItemFrame;
import org.bukkit.entity.Hanging;
import org.bukkit.entity.ItemFrame;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.*;

import java.util.EnumSet;
import java.util.Set;

public class PlayerBehaviorEvents implements Listener {
    private static final Set<Material> USABLE_ITEMS = EnumSet.of(
            // 武器
            Material.BOW,
            Material.CROSSBOW,
            Material.TRIDENT,
            Material.MACE,
            Material.SNOWBALL,
            Material.EGG,
            Material.ENDER_PEARL,
            Material.ENDER_EYE,
            Material.FIREWORK_ROCKET,
            Material.LINGERING_POTION, // 滞留药水
            Material.SPLASH_POTION,    // 飞溅药水
            Material.EXPERIENCE_BOTTLE,

            // 工具
            Material.FISHING_ROD,
            Material.FLINT_AND_STEEL,
            Material.SHIELD,
            Material.WIND_CHARGE, // 1.21 新增的风弹
            Material.OMINOUS_TRIAL_KEY // 1.21 新增的不祥试炼钥匙
    );

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        // 仅检测右键事件
        if (event.getAction().isRightClick()) {
            if (event.hasBlock()) {
                if (ConfigManager.shouldIntercept(player, "anti-block-interaction")) {
                    event.setCancelled(true);
                    ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-block-interaction"));
                    return;
                }
                // 没有被 anti-block-interaction 处理则交给 anti-use-item
            }

            if (event.hasItem() && USABLE_ITEMS.contains(event.getItem().getType())) {
                if (ConfigManager.shouldIntercept(player, "anti-use-item")) {
                    event.setCancelled(true);
                    ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-use-item"));
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Player player = event.getPlayer();

        // 检查物品展示框交互 (属于 world-edit)
        if (event.getRightClicked() instanceof ItemFrame || event.getRightClicked() instanceof GlowItemFrame) {
            if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
                event.setCancelled(true);
                ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
                return;
            }
        }

        // 检查画和其他悬挂实体 (属于 world-edit)
        if (event.getRightClicked() instanceof Hanging) {
            if (ConfigManager.shouldIntercept(player, "anti-world-edit")) {
                event.setCancelled(true);
                ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-world-edit"));
                return;
            }
        }

        // 检查一般实体交互保护
        if (ConfigManager.shouldIntercept(player, "anti-entity-interaction")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-entity-interaction"));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onEntityPickupItem(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player) {
            Player player = (Player) event.getEntity();
            if (ConfigManager.shouldIntercept(player, "anti-pickup-drop-items")) {
                event.setCancelled(true);
                ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-pickup-drop-items"));
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPlayerDropItem(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        if (ConfigManager.shouldIntercept(player, "anti-pickup-drop-items")) {
            event.setCancelled(true);
            ActionBar.sendActionBar(player, ConfigManager.getMessage(player.getWorld().getName(), "anti-pickup-drop-items"));
        }
    }
}
