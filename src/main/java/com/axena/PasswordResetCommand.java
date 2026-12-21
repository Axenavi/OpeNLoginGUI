package com.axena;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class PasswordResetCommand implements CommandExecutor {

    private final OpeNLoginBridge bridge;

    public PasswordResetCommand(OpeNLoginBridge bridge) {
        this.bridge = bridge;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("openlogingui.reset")) {
            sender.sendMessage("§cYou do not have permission.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage("§eUsage: /resetpassword <player>");
            return true;
        }

        String target = args[0];
        boolean success = bridge.resetPassword(target);
        sender.sendMessage(success ? "§aPassword reset for " + target : "§cReset failed.");
        return true;
    }
}
