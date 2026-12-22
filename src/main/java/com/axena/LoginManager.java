package com.axena;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.function.Consumer;

/** Shows the password screens and passes what the player typed to OpeNLogin. */
public class LoginManager {

    private static final long JOIN_DELAY_TICKS = 20L;
    /** Gives OpeNLogin time to check the password in the background. */
    private static final long RESULT_DELAY_TICKS = 40L;

    private final Plugin plugin;
    private final OpeNLoginBridge bridge;
    private final PasswordScreens screens;
    private final UpdateCheck updates;

    public LoginManager(Plugin plugin, OpeNLoginBridge bridge, PasswordScreens screens, UpdateCheck updates) {
        this.plugin = plugin;
        this.bridge = bridge;
        this.screens = screens;
        this.updates = updates;
    }

    public void openAfterJoin(Player player) {
        openLater(player, JOIN_DELAY_TICKS);
    }

    private void openLater(Player player, long delayTicks) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> openIfNeeded(player), delayTicks);
    }

    private void openIfNeeded(Player player) {
        if (!player.isOnline() || bridge.isAwaitingSetup()) return;
        if (bridge.isAuthenticated(player)) {
            updates.tell(player);
            return;
        }
        if (bridge.isRegistered(player)) {
            showLogin(player);
        } else {
            showRegister(player);
        }
    }

    private void showLogin(Player player) {
        show(player, "Enter your password", "Type password", password -> {
            bridge.login(player, password);
            openLater(player, RESULT_DELAY_TICKS);
        });
    }

    private void showRegister(Player player) {
        show(player, "Choose a password", "New password", password -> showConfirm(player, password));
    }

    private void showConfirm(Player player, String password) {
        show(player, "Confirm your password", "Same password", confirmation -> {
            if (!confirmation.equals(password)) {
                player.sendMessage(ChatColor.RED + "Passwords do not match. Try again.");
                showRegister(player);
                return;
            }
            bridge.register(player, password);
            // If OpeNLogin refused the password, for example because it is too short, ask again.
            openLater(player, RESULT_DELAY_TICKS);
        });
    }

    /**
     * The placeholders contain a space on purpose: passwords cannot, so an untouched
     * placeholder is never sent as a password.
     */
    private void show(Player player, String title, String placeholder, Consumer<String> onSubmit) {
        screens.show(player, title, placeholder, onSubmit);
    }
}
