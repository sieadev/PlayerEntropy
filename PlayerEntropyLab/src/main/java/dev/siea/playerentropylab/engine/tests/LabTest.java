package dev.siea.playerentropylab.engine.tests;

import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

public abstract class LabTest {
    public abstract String key();

    public abstract String displayName();

    public abstract BukkitRunnable start(PlayerEntropyLabEngine engine, Player player, boolean compare);
}

