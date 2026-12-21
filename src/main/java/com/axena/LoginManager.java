package com.axena;

import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Shows the password screens and passes what the player typed to OpeNLogin. */
public class LoginManager {

    private static final long JOIN_DELAY_TICKS = 20L;
    /** Gives OpeNLogin time to check the password in the background. */
    private static final long RESULT_DELAY_TICKS = 40L;

    private final Plugin plugin;
    private final OpeNLoginBridge bridge;

    public LoginManager(Plugin plugin, OpeNLoginBridge bridge) {
        this.plugin = plugin;
        this.bridge = bridge;
    }

    public void openAfterJoin(Player player) {
        openLater(player, JOIN_DELAY_TICKS);
    }

    private void openLater(Player player, long delayTicks) {
        Bukkit.getScheduler().runTaskLater(plugin, () -> openIfNeeded(player), delayTicks);
    }

    private void openIfNeeded(Player player) {
        if (!player.isOnline() || bridge.isAwaitingSetup() || bridge.isAuthenticated(player)) {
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
        new AnvilGUI.Builder()
                .plugin(plugin)
                .title(title)
                .text(placeholder)
                .preventClose()
                .onClick((slot, state) -> {
                    if (slot != AnvilGUI.Slot.OUTPUT) return Collections.emptyList();

                    String text = state.getText();
                    if (text.isEmpty() || text.chars().anyMatch(Character::isWhitespace)) {
                        return List.of(AnvilGUI.ResponseAction.updateTitle("No spaces allowed", true));
                    }
                    return List.of(
                            AnvilGUI.ResponseAction.close(),
                            AnvilGUI.ResponseAction.run(() -> Bukkit.getScheduler().runTask(plugin, () -> {
                                if (player.isOnline()) onSubmit.accept(text);
                            })));
                })
                .open(player);
    }
}
