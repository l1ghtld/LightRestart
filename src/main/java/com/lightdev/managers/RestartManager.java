package com.lightdev.managers;

import com.lightdev.LightRestart;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class RestartManager {

    private static final Set<Integer> TITLE_MILESTONES = new HashSet<>(Arrays.asList(300, 200, 100, 60, 30));

    private final LightRestart plugin;
    private final ConfigManager configManager;

    private BukkitTask autoRestartTask;
    private BukkitTask countdownTask;
    private BossBar bossBar;

    private boolean countdownActive = false;
    private int countdownSeconds;
    private long autoRestartSecondsLeft;

    public RestartManager(LightRestart plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }

    public void startAutoRestartScheduler() {
        autoRestartSecondsLeft = (long) configManager.getAutoRestartInterval() * 60;

        autoRestartTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            autoRestartSecondsLeft--;
            if (autoRestartSecondsLeft <= 0) {
                autoRestartSecondsLeft = (long) configManager.getAutoRestartInterval() * 60;
                if (!countdownActive) {
                    startCountdown();
                }
            }
        }, 20L, 20L);
    }

    public void stopAutoRestartScheduler() {
        if (autoRestartTask != null) {
            autoRestartTask.cancel();
            autoRestartTask = null;
        }
    }

    public void startCountdown() {
        if (countdownActive) return;

        countdownActive = true;
        countdownSeconds = configManager.getCountdownTime();

        bossBar = Bukkit.createBossBar(
                configManager.getBossBarRestart(countdownSeconds),
                BarColor.RED,
                BarStyle.SOLID
        );

        for (Player player : Bukkit.getOnlinePlayers()) {
            bossBar.addPlayer(player);
        }

        Bukkit.broadcastMessage(configManager.getMsgStarted());

        if (shouldShowTitle(countdownSeconds)) {
            Sound sound = configManager.getTitleSound();
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendTitle(
                        configManager.getBossBarTitle(),
                        configManager.getBossBarSubtitle(countdownSeconds),
                        10, 40, 10
                );
                player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
            }
        }

        countdownTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            countdownSeconds--;

            double progress = (double) countdownSeconds / configManager.getCountdownTime();
            bossBar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
            bossBar.setTitle(configManager.getBossBarRestart(countdownSeconds));

            for (Player player : Bukkit.getOnlinePlayers()) {
                if (!bossBar.getPlayers().contains(player)) {
                    bossBar.addPlayer(player);
                }
            }

            if (shouldShowTitle(countdownSeconds)) {
                Sound sound = configManager.getTitleSound();
                for (Player player : Bukkit.getOnlinePlayers()) {
                    player.sendTitle(
                            configManager.getBossBarTitle(),
                            configManager.getBossBarSubtitle(countdownSeconds),
                            10, 40, 10
                    );
                    player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
                }
            }

            if (countdownSeconds <= 0) {
                stopCountdown(false);
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "restart");
            }
        }, 20L, 20L);
    }

    private boolean shouldShowTitle(int seconds) {
        if (seconds < 30) {
            return true;
        }
        return TITLE_MILESTONES.contains(seconds);
    }

    public boolean stopCountdown(boolean manual) {
        if (!countdownActive) return false;

        countdownActive = false;
        countdownSeconds = 0;

        if (countdownTask != null) {
            countdownTask.cancel();
            countdownTask = null;
        }

        if (bossBar != null) {
            bossBar.removeAll();
            bossBar = null;
        }

        if (manual) {
            Bukkit.broadcastMessage(configManager.getMsgStopped());
        }

        return true;
    }

    public boolean isCountdownActive() {
        return countdownActive;
    }

    public int getCountdownSeconds() {
        return countdownSeconds;
    }

    public long getAutoRestartSecondsLeft() {
        return autoRestartSecondsLeft;
    }

    public void addPlayerToBossBar(Player player) {
        if (bossBar != null && countdownActive) {
            bossBar.addPlayer(player);
        }
    }

    public void shutdown() {
        stopCountdown(false);
        stopAutoRestartScheduler();
    }
}
