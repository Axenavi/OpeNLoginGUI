package com.axena;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

    private final LoginManager loginManager;

    public PlayerJoinListener(LoginManager loginManager) {
        this.loginManager = loginManager;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        loginManager.openAfterJoin(event.getPlayer());
    }
}
