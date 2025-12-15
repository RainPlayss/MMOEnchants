package com.aresrpg.mmoenchants;

import com.aresrpg.mmoenchants.cmd.MMOEnchantsCommand;
import com.aresrpg.mmoenchants.enchant.EnchantManager;
import com.aresrpg.mmoenchants.integration.MythicLibIntegration;
import com.aresrpg.mmoenchants.listener.ApplyListener;
import com.aresrpg.mmoenchants.listener.EquipmentListener;
import com.aresrpg.mmoenchants.stat.PlayerStatApplier;
import org.bukkit.Bukkit;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class MMOEnchantsPlugin extends JavaPlugin {

    private EnchantManager enchantManager;
    private MythicLibIntegration mythic;
    private PlayerStatApplier statApplier;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResourceIfMissing("enchants.yml");

        enchantManager = new EnchantManager(this);
        enchantManager.reload();

        mythic = new MythicLibIntegration(this);
        statApplier = new PlayerStatApplier(this, enchantManager, mythic);

        PluginCommand cmd = getCommand("mmoenchants");
        if (cmd != null) {
            MMOEnchantsCommand exec = new MMOEnchantsCommand(this, enchantManager, statApplier);
            cmd.setExecutor(exec);
            cmd.setTabCompleter(exec);
        }

        Bukkit.getPluginManager().registerEvents(new EquipmentListener(statApplier), this);
        Bukkit.getPluginManager().registerEvents(new ApplyListener(this, enchantManager, statApplier), this);

        int interval = Math.max(1, getConfig().getInt("settings.refresh-interval-ticks", 20));
        Bukkit.getScheduler().runTaskTimer(this, statApplier::refreshAllOnline, interval, interval);
        Bukkit.getScheduler().runTask(this, statApplier::refreshAllOnline);

        getLogger().info("MMOEnchants enabled. MythicLib hooked: " + mythic.isHooked());
    }

    @Override
    public void onDisable() {
        if (statApplier != null) statApplier.clearAllOnline();
    }

    private void saveResourceIfMissing(String name) {
        if (!getDataFolder().exists()) getDataFolder().mkdirs();
        File f = new File(getDataFolder(), name);
        if (!f.exists()) saveResource(name, false);
    }
}
