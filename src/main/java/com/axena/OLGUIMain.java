package com.axena;

import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.logging.Level;

public class OLGUIMain extends JavaPlugin {

    private static final int BSTATS_ID = 36214;

    private PasswordScreens screens;

    @Override
    public void onEnable() {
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
        getLogger().info("                          By: Axey - Version " + getDescription().getVersion());
        getLogger().info("");

        saveDefaultConfig();
        new Metrics(this, BSTATS_ID);
        final OpeNLoginBridge bridge;
        try {
            bridge = new OpeNLoginBridge(Bukkit.getPluginManager().getPlugin("OpeNLogin"));
        } catch (ReflectiveOperationException | RuntimeException e) {
            getLogger().log(Level.SEVERE, "This version of OpeNLogin is not supported. Players can still use its chat commands.", e);
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        screens = new PasswordScreens(this, player -> !bridge.isAuthenticated(player));
        Bukkit.getPluginManager().registerEvents(screens, this);
        UpdateCheck updates = new UpdateCheck(this, "Axenavi/OpeNLoginGUI", "openlogingui.update");
        Runnable loadSettings = () -> updates.setEnabled(getConfig().getBoolean("check-for-updates", true));
        loadSettings.run();
        getCommand("openlogingui").setExecutor(new ReloadCommand(this, loadSettings));
        LoginManager loginManager = new LoginManager(this, bridge, screens, updates);
        Bukkit.getPluginManager().registerEvents(new PlayerJoinListener(loginManager), this);
        
        if (getCommand("resetpassword") != null) {
            getCommand("resetpassword").setExecutor(new PasswordResetCommand(bridge));
        } else {
            getLogger().severe("Failed to register resetpassword command!");
        }

        getLogger().info("OpeNLoginGUI plugin enabled.");
    }

    @Override
    public void onDisable() {
        if (screens != null) screens.closeAll();
    }
}
