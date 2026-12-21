package com.axena;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.Locale;
import java.util.Optional;

/**
 * Talks to OpeNLogin.
 *
 * Logging in and registering go through OpeNLogin's own commands, so its password rules,
 * kicks and events all still apply. Reflection is only used to read a player's status and
 * to reset an account, because OpeNLogin is not published as a library.
 */
public class OpeNLoginBridge {

    private final Plugin openLogin;
    private final Object loginManagement;
    private final Object accountManagement;
    private final Method isNewUser;
    private final Method isAuthenticated;
    private final Method retrieveOrLoad;
    private final Method search;
    private final Method delete;
    private final Method invalidateCache;

    public OpeNLoginBridge(Plugin openLogin) throws ReflectiveOperationException {
        this.openLogin = openLogin;
        loginManagement = openLogin.getClass().getMethod("getLoginManagement").invoke(openLogin);
        accountManagement = openLogin.getClass().getMethod("getAccountManagement").invoke(openLogin);
        if (loginManagement == null || accountManagement == null) {
            throw new IllegalStateException("OpeNLogin has not finished starting");
        }

        isNewUser = openLogin.getClass().getMethod("isNewUser");
        isAuthenticated = loginManagement.getClass().getMethod("isAuthenticated", String.class);
        retrieveOrLoad = accountManagement.getClass().getMethod("retrieveOrLoad", String.class);
        search = accountManagement.getClass().getMethod("search", String.class);
        delete = accountManagement.getClass().getMethod("delete", String.class);
        invalidateCache = accountManagement.getClass().getMethod("invalidateCache", String.class);
    }

    /** True until an admin has answered OpeNLogin's first-run question in chat. */
    public boolean isAwaitingSetup() {
        return (boolean) call(isNewUser, openLogin);
    }

    public boolean isAuthenticated(Player player) {
        return (boolean) call(isAuthenticated, loginManagement, player.getName());
    }

    public boolean isRegistered(Player player) {
        return ((Optional<?>) call(retrieveOrLoad, accountManagement, player.getName())).isPresent();
    }

    public void login(Player player, String password) {
        player.performCommand("openlogin:login " + password);
    }

    public void register(Player player, String password) {
        player.performCommand("openlogin:register " + password + " " + password);
    }

    /** Deletes the account, so the player chooses a new password the next time they join. */
    public boolean resetPassword(String playerName) {
        boolean exists = ((Optional<?>) call(search, accountManagement, playerName)).isPresent();
        if (!exists || !(boolean) call(delete, accountManagement, playerName)) {
            return false;
        }
        call(invalidateCache, accountManagement, playerName.toLowerCase(Locale.ROOT));

        Player online = Bukkit.getPlayerExact(playerName);
        if (online != null) {
            online.kickPlayer("Your password was reset. Rejoin to choose a new one.");
        }
        return true;
    }

    private static Object call(Method method, Object target, Object... args) {
        try {
            return method.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("OpeNLogin call failed: " + method.getName(), e);
        }
    }
}
