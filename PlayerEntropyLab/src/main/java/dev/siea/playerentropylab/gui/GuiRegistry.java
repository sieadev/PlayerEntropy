package dev.siea.playerentropylab.gui;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import dev.siea.playerentropylab.gui.pages.LabHubPage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class GuiRegistry implements Listener {
    private final JavaPlugin plugin;
    private final PlayerEntropyLabEngine engine;
    private final Map<UUID, OpenGui> open = new ConcurrentHashMap<>();

    public GuiRegistry(JavaPlugin plugin, PlayerEntropyLabEngine engine) {
        this.plugin = plugin;
        this.engine = engine;
    }

    public void openMain(Player player) {
        open(player, new LabHubPage());
    }

    public void open(Player player, GuiPage page) {
        UUID id = UUID.randomUUID();
        GuiSession session = new GuiSession(id, player, engine, this);
        GuiHolder holder = new GuiHolder(id);

        int size = clampSize(page.size(session));
        Inventory inv = Bukkit.createInventory(holder, size, page.title(session));
        holder.setInventory(inv);

        open.put(id, new OpenGui(session, page));
        page.render(session, inv);

        player.openInventory(inv);
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent e) {
        if (!(e.getWhoClicked() instanceof Player player)) return;
        Inventory inv = e.getInventory();
        if (!(inv.getHolder() instanceof GuiHolder holder)) return;

        OpenGui og = open.get(holder.sessionId());
        if (og == null) return;

        // Hard-stop all vanilla behavior for our GUIs.
        e.setCancelled(true);

        // Only allow clicks inside the top inventory.
        if (e.getClickedInventory() == null || e.getClickedInventory() != inv) return;

        // Extra safety: session should match the current viewer.
        if (!og.session.player().getUniqueId().equals(player.getUniqueId())) return;

        og.page.onClick(og.session, e);
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent e) {
        Inventory inv = e.getInventory();
        if (!(inv.getHolder() instanceof GuiHolder holder)) return;

        OpenGui og = open.remove(holder.sessionId());
        if (og == null) return;
    }

    private int clampSize(int size) {
        int s = Math.max(9, Math.min(54, size));
        return ((s + 8) / 9) * 9;
    }

    private record OpenGui(GuiSession session, GuiPage page) {
    }
}
