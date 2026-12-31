package com.birdflop.claimlog;

import org.bstats.bukkit.Metrics;
import org.bukkit.plugin.java.JavaPlugin;

public final class ClaimLog extends JavaPlugin {

    public static ClaimLog plugin;

    @Override
    public void onEnable() {
        plugin = this;

        Config.reload();
        Lang.reload();
        History.reload();

        getServer().getPluginManager().registerEvents(new ListenerClaimDelete(), this);
        getServer().getPluginManager().registerEvents(new ListenerClaimCreate(), this);
        getServer().getPluginManager().registerEvents(new ListenerClaimResize(), this);
        getServer().getPluginManager().registerEvents(new ListenerClaimTransfer(), this);
        UpdateChecker.run(this, "claimlog");

        getCommand("claimlog").setExecutor(new CommandClaimLog());

        new Metrics(this, 36387);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
