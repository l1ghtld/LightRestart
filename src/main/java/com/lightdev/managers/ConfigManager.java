package com.lightdev.managers;

import org.bukkit.Sound;
import com.lightdev.LightRestart;
import com.lightdev.utils.ColorUtil;
import com.lightdev.utils.TimeUtil;

import java.util.List;
import java.util.stream.Collectors;

public class ConfigManager {

    private final LightRestart plugin;

    public ConfigManager(LightRestart plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
    }

    public void reload() {
        plugin.reloadConfig();
    }

    public int getCountdownTime() {
        return plugin.getConfig().getInt("time");
    }

    public int getAutoRestartInterval() {
        return plugin.getConfig().getInt("autorestart-time");
    }

    public String getBossBarStandby(int time) {
        return ColorUtil.color(plugin.getConfig().getString("bb-st").replace("{time}", String.valueOf(time)));
    }

    public String getBossBarRestart(int time) {
        return ColorUtil.color(plugin.getConfig().getString("bb-restart").replace("{time}", String.valueOf(time)));
    }

    public String getBossBarTitle() {
        return ColorUtil.color(plugin.getConfig().getString("bb-title"));
    }

    public String getBossBarSubtitle(int time) {
        return ColorUtil.color(plugin.getConfig().getString("bb-subtitle").replace("{time}", String.valueOf(time)));
    }

    public Sound getTitleSound() {
        String raw = plugin.getConfig().getString("title-sound");
        try {
            return Sound.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            return Sound.UI_BUTTON_CLICK;
        }
    }

    public String getMsgNoPermission() {
        return ColorUtil.color(plugin.getConfig().getString("messages.no-permission"));
    }

    public String getMsgAlreadyRunning() {
        return ColorUtil.color(plugin.getConfig().getString("messages.already-running"));
    }

    public String getMsgNoRestart() {
        return ColorUtil.color(plugin.getConfig().getString("messages.no-restart"));
    }

    public String getMsgStarted() {
        return ColorUtil.color(plugin.getConfig().getString("messages.started"));
    }

    public String getMsgStopped() {
        return ColorUtil.color(plugin.getConfig().getString("messages.stopped"));
    }

    public String getMsgCountdown(int time) {
        return ColorUtil.color(plugin.getConfig().getString("messages.countdown").replace("{time}", String.valueOf(time)));
    }

    public String getMsgSchedulerDelay(long seconds) {
        return ColorUtil.color(plugin.getConfig().getString("messages.scheduler-delay").replace("{time}", TimeUtil.format(seconds)));
    }

    public List<String> getMsgUsage() {
        return plugin.getConfig().getStringList("messages.usage").stream()
                .map(ColorUtil::color)
                .collect(Collectors.toList());
    }
}
