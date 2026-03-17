package dev.siea.playerentropylab.gui;

import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

public interface GuiPage {
    String title(GuiSession session);

    int size(GuiSession session);

    void render(GuiSession session, Inventory inv);

    default void onClick(GuiSession session, InventoryClickEvent e) {
    }
}
