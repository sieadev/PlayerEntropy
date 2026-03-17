package dev.siea.playerentropylab.gui;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import org.bukkit.entity.Player;

import java.util.UUID;

public final class GuiSession {
    private final UUID id;
    private final Player player;
    private final PlayerEntropyLabEngine engine;
    private final GuiRegistry registry;

    GuiSession(UUID id, Player player, PlayerEntropyLabEngine engine, GuiRegistry registry) {
        this.id = id;
        this.player = player;
        this.engine = engine;
        this.registry = registry;
    }

    public UUID id() {
        return id;
    }

    public Player player() {
        return player;
    }

    public PlayerEntropyLabEngine engine() {
        return engine;
    }

    public GuiRegistry registry() {
        return registry;
    }
}
