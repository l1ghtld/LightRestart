package com.lightdev.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import com.lightdev.managers.RestartManager;

public class PlayerJoinListener implements Listener {

    private final RestartManager restartManager;

    public PlayerJoinListener(RestartManager restartManager) {
        this.restartManager = restartManager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        restartManager.addPlayerToBossBar(event.getPlayer());
    }
}
