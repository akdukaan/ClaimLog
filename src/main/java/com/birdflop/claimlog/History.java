package com.birdflop.claimlog;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.logging.Level;

public class History {
    public static YamlConfiguration history;
    public static File historyFile;

    public static void save() {
        try {
            history.save(historyFile);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void reload() {
        historyFile = new File(ClaimLog.plugin.getDataFolder(), "history.yml");

        if (!historyFile.exists()) {
            try {
                historyFile.createNewFile();
            } catch (IOException e) {
                disable("Could not create history.yml.", e);
                return;
            }
        }

        YamlConfiguration loaded = new YamlConfiguration();
        try {
            loaded.load(historyFile);
        } catch (IOException | InvalidConfigurationException e) {
            // Keep the unreadable file, otherwise the next save would overwrite it and lose all history
            File backup = new File(ClaimLog.plugin.getDataFolder(), "history-broken-" + System.currentTimeMillis() + ".yml");
            if (!historyFile.renameTo(backup)) {
                disable("Could not load or back up history.yml.", e);
                return;
            }
            ClaimLog.plugin.getLogger().log(Level.SEVERE, "Could not load history.yml. It was kept as " + backup.getName() + ".", e);
            if (history != null) { // reload: keep the history already in memory
                save();
                return;
            }
        }
        history = loaded;
    }

    private static void disable(String message, Exception cause) {
        ClaimLog.plugin.getLogger().log(Level.SEVERE, message + " Disabling ClaimLog to prevent data loss.", cause);
        ClaimLog.plugin.getServer().getPluginManager().disablePlugin(ClaimLog.plugin);
    }
}
