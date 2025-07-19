package com.axena;

import net.wesjd.anvilgui.AnvilGUI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class LoginManager {
    private static AnvilGUI.Builder createLoginGUI() {
        return new AnvilGUI.Builder()
            .plugin(OLGUIMain.getInstance())
            .title("🔐 Enter Password")
            .text("Password")
            .preventClose();
    }

    private static AnvilGUI.Builder createRegisterGUI() {
        return new AnvilGUI.Builder()
            .plugin(OLGUIMain.getInstance())
            .title("📝 Register Password")
            .text("New Password")
            .preventClose();
    }

    public static void scheduleLoginGUI(Player player) {
        Bukkit.getScheduler().runTaskLater(OLGUIMain.getInstance(), () -> {
            if (OpeNLoginBridge.isRegistered(player.getUniqueId())) {
                showLoginGUI(player);
            } else {
                showRegisterGUI(player);
            }
        }, 20L);
    }

    private static void showLoginGUI(Player player) {
        player.setLevel(1); // 🛠 Bypass XP restriction
        createLoginGUI()
            .onClick((slot, state) -> {
                if (slot != AnvilGUI.Slot.OUTPUT) return Collections.emptyList();

                boolean result = OpeNLoginBridge.tryLogin(state.getPlayer(), state.getText());
                state.getPlayer().sendMessage(result ? "§aLogin successful!" : "§cWrong password.");
                return List.of(AnvilGUI.ResponseAction.close());
            })
            .preventClose()
            .open(player);
    }

    private static void showRegisterGUI(Player player) {
        player.setLevel(1); // 🛠 Bypass XP restriction
        createRegisterGUI()
            .onClick((slot, state) -> {
                if (slot != AnvilGUI.Slot.OUTPUT) return Collections.emptyList();

                confirmRegisterGUI(player, state.getText());
                return List.of(AnvilGUI.ResponseAction.close());
            })
            .preventClose()
            .open(player);
    }

    private static void confirmRegisterGUI(Player player, String password) {
        player.setLevel(1); // 🛠 Bypass XP restriction
        new AnvilGUI.Builder()
            .plugin(OLGUIMain.getInstance())
            .title("✔ Confirm Password")
            .text("Confirm")
            .onClick((slot, state) -> {
                if (slot != AnvilGUI.Slot.OUTPUT) return Collections.emptyList();

                if (!state.getText().equals(password)) {
                    state.getPlayer().sendMessage("§cPasswords do not match.");
                    return List.of(AnvilGUI.ResponseAction.close());
                }

                boolean result = OpeNLoginBridge.tryRegister(state.getPlayer(), password);
                state.getPlayer().sendMessage(result ? "§aRegistered!" : "§cFailed to register.");
                return List.of(AnvilGUI.ResponseAction.close());
            })
            .preventClose()
            .open(player);
    }

    public static boolean resetPassword(String playerName) {
        return OpeNLoginBridge.resetPassword(playerName);
    }
}
