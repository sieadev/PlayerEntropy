package dev.siea.playerentropylab.gui;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

final class GuiHolder implements InventoryHolder {
    private final UUID sessionId;
    private Inventory inventory;

    GuiHolder(UUID sessionId) {
        this.sessionId = sessionId;
    }

    UUID sessionId() {
        return sessionId;
    }

    void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    @Override
    public @NotNull Inventory getInventory() {
        return inventory;
    }
}
