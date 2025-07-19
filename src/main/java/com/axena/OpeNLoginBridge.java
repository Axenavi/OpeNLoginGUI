package com.axena;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.UUID;

public class OpeNLoginBridge {

    private static Object apiInstance;
    private static Method isRegisteredMethod;
    private static Method tryLoginMethod;
    private static Method tryRegisterMethod;
    private static Method resetPasswordMethod;

    static {
        try {
            Plugin plugin = Bukkit.getPluginManager().getPlugin("OpeNLogin");
            if (plugin == null) throw new IllegalStateException("OpeNLogin plugin not found!");

            Class<?> apiClass = Class.forName("com.nickuc.openlogin.api.OpeNLoginAPI");
            Method getInstance = apiClass.getDeclaredMethod("getInstance");
            apiInstance = getInstance.invoke(null);

            isRegisteredMethod = apiClass.getDeclaredMethod("isRegistered", UUID.class);
            tryLoginMethod = apiClass.getDeclaredMethod("tryLogin", Player.class, String.class);
            tryRegisterMethod = apiClass.getDeclaredMethod("tryRegister", Player.class, String.class);
            resetPasswordMethod = apiClass.getDeclaredMethod("resetPassword", String.class);

            Bukkit.getLogger().info("[OpeNLoginGUI] Hooked into OpeNLogin API successfully.");
        } catch (Exception e) {
            Bukkit.getLogger().severe("[OpeNLoginGUI] Failed to hook into OpeNLogin API: " + e.getMessage());
        }
    }

    public static boolean isRegistered(UUID uuid) {
        try {
            return (boolean) isRegisteredMethod.invoke(apiInstance, uuid);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean tryLogin(Player player, String password) {
        try {
            return (boolean) tryLoginMethod.invoke(apiInstance, player, password);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean tryRegister(Player player, String password) {
        try {
            return (boolean) tryRegisterMethod.invoke(apiInstance, player, password);
        } catch (Exception e) {
            return false;
        }
    }

    public static boolean resetPassword(String playerName) {
        try {
            return (boolean) resetPasswordMethod.invoke(apiInstance, playerName);
        } catch (Exception e) {
            return false;
        }
    }
}
