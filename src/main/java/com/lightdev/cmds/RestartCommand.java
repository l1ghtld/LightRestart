package com.lightdev.cmds;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import com.lightdev.managers.ConfigManager;
import com.lightdev.managers.RestartManager;

public class RestartCommand implements CommandExecutor {

    private final RestartManager restartManager;
    private final ConfigManager configManager;

    public RestartCommand(RestartManager restartManager, ConfigManager configManager) {
        this.restartManager = restartManager;
        this.configManager = configManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("lightrestart.admin")) {
            sender.sendMessage(configManager.getMsgNoPermission());
            return true;
        }

        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "start":
                handleStart(sender);
                break;
            case "stop":
                handleStop(sender);
                break;
            case "delay":
                handleDelay(sender);
                break;
            default:
                sendUsage(sender);
                break;
        }

        return true;
    }

    private void handleStart(CommandSender sender) {
        if (restartManager.isCountdownActive()) {
            sender.sendMessage(configManager.getMsgAlreadyRunning());
            return;
        }
        restartManager.startCountdown();
    }

    private void handleStop(CommandSender sender) {
        boolean stopped = restartManager.stopCountdown(true);
        if (!stopped) {
            sender.sendMessage(configManager.getMsgNoRestart());
        }
    }

    private void handleDelay(CommandSender sender) {
        if (restartManager.isCountdownActive()) {
            sender.sendMessage(configManager.getMsgCountdown(restartManager.getCountdownSeconds()));
        } else {
            sender.sendMessage(configManager.getMsgSchedulerDelay(restartManager.getAutoRestartSecondsLeft()));
        }
    }

    private void sendUsage(CommandSender sender) {
        for (String line : configManager.getMsgUsage()) {
            sender.sendMessage(line);
        }
    }
}
