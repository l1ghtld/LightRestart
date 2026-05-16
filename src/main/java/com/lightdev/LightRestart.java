package com.lightdev;

import org.bukkit.plugin.java.JavaPlugin;
import com.lightdev.cmds.RestartCommand;
import com.lightdev.cmds.RestartTabCompleter;
import com.lightdev.listeners.PlayerJoinListener;
import com.lightdev.managers.ConfigManager;
import com.lightdev.managers.RestartManager;

import java.util.Objects;

public final class LightRestart extends JavaPlugin {

    private ConfigManager configManager;
    private RestartManager restartManager;

    @Override
    public void onEnable() {
        configManager = new ConfigManager(this);
        restartManager = new RestartManager(this, configManager);

        Objects.requireNonNull(getCommand("lightrestart")).setExecutor(new RestartCommand(restartManager, configManager));
        Objects.requireNonNull(getCommand("lightrestart")).setTabCompleter(new RestartTabCompleter());
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(restartManager), this);

        restartManager.startAutoRestartScheduler();
    }

    @Override
    public void onDisable() {
        if (restartManager != null) {
            restartManager.shutdown();
        }
    }
}
