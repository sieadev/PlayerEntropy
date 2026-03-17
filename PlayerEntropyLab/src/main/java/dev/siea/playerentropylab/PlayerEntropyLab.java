package dev.siea.playerentropylab;

import dev.siea.playerentropy.PlayerEntropy;
import dev.siea.playerentropy.adapters.server.SpigotServer;
import dev.siea.playerentropy.source.EntropySourceProfile;
import dev.siea.playerentropylab.commands.PlayerEntropyLabCommand;
import dev.siea.playerentropylab.engine.PlayerEntropyLabEngine;
import dev.siea.playerentropylab.gui.GuiRegistry;
import dev.siea.playerentropylab.engine.tests.RunningTestsRegistry;
import dev.siea.playerentropylab.engine.tests.TestCatalogue;
import dev.siea.playerentropylab.ui.PoolSizeBossBarOverlay;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerEntropyLab extends JavaPlugin {
    private PlayerEntropy entropy;
    private PlayerEntropyLabEngine engine;
    private GuiRegistry gui;
    private RunningTestsRegistry runningTests;
    private PoolSizeBossBarOverlay poolOverlay;

    @Override
    public void onEnable() {
        this.entropy = PlayerEntropy.of(new SpigotServer(this, EntropySourceProfile.custom()
                .enableAll()
                .maxPoolSizeBytes(8192)
                .build())
        );
        this.runningTests = new RunningTestsRegistry();
        this.engine = new PlayerEntropyLabEngine(this, runningTests, new TestCatalogue());
        this.gui = new GuiRegistry(this, engine);
        this.poolOverlay = new PoolSizeBossBarOverlay(this);

        getServer().getPluginManager().registerEvents(gui, this);
        var cmd = getCommand("playerentropylab");
        var exec = new PlayerEntropyLabCommand(this, gui, poolOverlay);
        cmd.setExecutor(exec);
        cmd.setTabCompleter(exec);
    }

    public PlayerEntropy entropy() {
        return entropy;
    }

    public RunningTestsRegistry runningTests() {
        return runningTests;
    }

    public PlayerEntropyLabEngine engine() {
        return engine;
    }

    public PoolSizeBossBarOverlay poolOverlay() {
        return poolOverlay;
    }
}
