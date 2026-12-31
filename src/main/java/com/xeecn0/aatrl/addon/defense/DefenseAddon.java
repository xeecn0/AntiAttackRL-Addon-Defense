package com.xeecn0.aatrl.addon.defense;

import org.bukkit.plugin.java.JavaPlugin;
import com.relatev.minecraft.antiattack.common.manager.ConfigManager;

public final class DefenseAddon extends JavaPlugin {
    private static DefenseAddon instance;
    private CPGModule module;
    public static DefenseAddon getInstance() { return instance; }

    @Override public void onEnable() {
        instance = this;
        ConfigManager config = ConfigManager.getManager();
        config.setDefaultPath("CPGModule.enable", true);
        config.setDefaultPath("CPGModule.packet-window-click-guard", true);
        config.setDefaultPath("CPGModule.creative-slot-guard", false);
        config.setDefaultPath("CPGModule.bukkit-inventory-event-guard", true);
        config.setDefaultPath("CPGModule.rate-limit-window-click", true);
        config.setDefaultPath("CPGModule.max-window-clicks-per-second", 30);
        config.setDefaultPath("CPGModule.absolute-min-slot", -999);
        config.setDefaultPath("CPGModule.absolute-max-slot", 200);
        config.setDefaultPath("CPGModule.creative-min-slot", -1);
        config.setDefaultPath("CPGModule.creative-max-slot", 45);
        config.setDefaultPath("CPGModule.log-to-file", true);
        config.save();
        module = new CPGModule();
        getLogger().info("AntiAttackRL addon enabled.");
    }

    @Override public void onDisable() {
        if (module != null) { module.shutdown(); module = null; }
        instance = null;
    }
}
