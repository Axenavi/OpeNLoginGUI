package com.axena;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class OLGUIMain extends JavaPlugin {

    private static OLGUIMain instance;

    @Override
    public void onEnable() {
        instance = this;

        // Print ASCII art banner
        getLogger().info("");
        getLogger().info("   ____             _   _ _                 _        _____ _    _ _____ ");
        getLogger().info("  / __ \\           | \\ | | |               (_)      / ____| |  | |_   _|");
        getLogger().info(" | |  | |_ __   ___|  \\| | |     ___   __ _ _ _ __ | |  __| |  | | | |  ");
        getLogger().info(" | |  | | '_ \\ / _ \\ . ` | |    / _ \\ / _` | | '_ \\| | |_ | |  | | | |  ");
        getLogger().info(" | |__| | |_) |  __/ |\\  | |___| (_) | (_| | | | | | |__| | |__| |_| |_ ");
        getLogger().info("  \\____/| .__/ \\___|_| \\_|______\\___/ \\__, |_|_| |_|\\_____|\\_____/|_____|");
        getLogger().info("        | |                            __/ |                            ");
        getLogger().info("        |_|                           |___/                             ");
        getLogger().info("");
        getLogger().info("                          By: Axey - Version 1.0");
        getLogger().info("");

        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(), this);
        
        if (getCommand("resetpassword") != null) {
            getCommand("resetpassword").setExecutor(new PasswordResetCommand());
        } else {
            getLogger().severe("Failed to register resetpassword command!");
        }

        getLogger().info("OpeNLoginGUI plugin enabled.");
    }

    public static OLGUIMain getInstance() {
        return instance;
    }
}
