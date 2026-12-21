package com.axena;

import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.MenuType;
import org.bukkit.inventory.view.AnvilView;
import org.bukkit.plugin.Plugin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** A text box made from Paper's own anvil menu. It stays open until something is submitted. */
@SuppressWarnings("UnstableApiUsage")
public class PasswordScreens implements Listener {

    private static final int INPUT_SLOT = 0;
    private static final int OUTPUT_SLOT = 2;

    private record Screen(InventoryView view, String title, String text, Consumer<String> onSubmit) {}

    private final Plugin plugin;
    private final Predicate<Player> stillNeeded;
    private final Map<UUID, Screen> open = new HashMap<>();

    public PasswordScreens(Plugin plugin, Predicate<Player> stillNeeded) {
        this.plugin = plugin;
        this.stillNeeded = stillNeeded;
    }

    public void show(Player player, String title, String text, Consumer<String> onSubmit) {
        AnvilView view = MenuType.ANVIL.create(player, Component.text(title));
        view.setItem(INPUT_SLOT, paper(text));
        // Replaces any earlier screen first, so closing that one does not bring it back.
        Screen previous = open.put(player.getUniqueId(), new Screen(view, title, text, onSubmit));
        if (previous != null) takeBackPaper(previous);
        player.openInventory(view);
    }

    private static ItemStack paper(String text) {
        ItemStack item = new ItemStack(Material.PAPER);
        item.editMeta(meta -> meta.displayName(Component.text(text)));
        return item;
    }

    /** Anvils hand their items back when closed, and the paper is not the player's. */
    private static void takeBackPaper(Screen screen) {
        screen.view().getTopInventory().clear();
    }

    /** Returns null if the player is looking at something other than their password screen. */
    private Screen screenOf(UUID player, InventoryView view) {
        Screen screen = open.get(player);
        return screen != null && screen.view().getTopInventory().equals(view.getTopInventory()) ? screen : null;
    }

    /** OpeNLogin blocks every menu until the player has logged in, including this one. */
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onOpen(InventoryOpenEvent event) {
        if (screenOf(event.getPlayer().getUniqueId(), event.getView()) != null) event.setCancelled(false);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepare(PrepareAnvilEvent event) {
        if (screenOf(event.getView().getPlayer().getUniqueId(), event.getView()) == null) return;
        // Without a result there would be nothing to click. It is free, so no levels are used.
        event.setResult(event.getInventory().getItem(INPUT_SLOT));
        event.getView().setRepairCost(0);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onClick(InventoryClickEvent event) {
        Screen screen = screenOf(event.getWhoClicked().getUniqueId(), event.getView());
        if (screen == null) return;
        event.setCancelled(true);
        if (event.getRawSlot() != OUTPUT_SLOT) return;

        Player player = (Player) event.getWhoClicked();
        String typed = ((AnvilView) screen.view()).getRenameText();
        // Menus must not be opened or closed while a click is being handled.
        Bukkit.getScheduler().runTask(plugin, () -> submit(player, screen, typed == null ? "" : typed));
    }

    private void submit(Player player, Screen screen, String typed) {
        // A fast double click would otherwise submit twice.
        if (open.get(player.getUniqueId()) != screen) return;

        if (typed.isEmpty() || typed.chars().anyMatch(Character::isWhitespace)) {
            show(player, "No spaces allowed", typed.isEmpty() ? screen.text() : typed, screen.onSubmit());
            return;
        }
        open.remove(player.getUniqueId());
        takeBackPaper(screen);
        player.closeInventory();
        screen.onSubmit().accept(typed);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onDrag(InventoryDragEvent event) {
        if (screenOf(event.getWhoClicked().getUniqueId(), event.getView()) != null) event.setCancelled(true);
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {
        Player player = (Player) event.getPlayer();
        Screen screen = screenOf(player.getUniqueId(), event.getView());
        if (screen == null) return;

        takeBackPaper(screen);
        Bukkit.getScheduler().runTask(plugin, () -> {
            if (open.get(player.getUniqueId()) != screen) return;
            if (player.isOnline() && stillNeeded.test(player)) {
                show(player, screen.title(), screen.text(), screen.onSubmit());
            } else {
                open.remove(player.getUniqueId());
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        open.remove(event.getPlayer().getUniqueId());
    }

    /** Takes the paper back if the plugin is turned off while screens are open. */
    public void closeAll() {
        Map<UUID, Screen> screens = new HashMap<>(open);
        open.clear();
        screens.forEach((id, screen) -> {
            takeBackPaper(screen);
            Player player = Bukkit.getPlayer(id);
            if (player != null) player.closeInventory();
        });
    }
}
