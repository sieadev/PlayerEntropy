package dev.siea.playerentropylab.gui.pages;

import dev.siea.playerentropylab.gui.GuiItems;
import dev.siea.playerentropylab.gui.GuiPage;
import dev.siea.playerentropylab.gui.GuiSession;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.List;

public final class WalksAndFlightsPage implements GuiPage {
    @Override
    public String title(GuiSession session) {
        return "§6§lWalks & flights";
    }

    @Override
    public int size(GuiSession session) {
        return 27;
    }

    @Override
    public void render(GuiSession session, Inventory inv) {
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, GuiItems.item(Material.PURPLE_STAINED_GLASS_PANE, " ", List.of()));
        }

        inv.setItem(12, GuiItems.item(
                Material.LIGHTNING_ROD,
                "§eRandom walk",
                List.of(
                        "§7One step per tick for 30s.",
                        "§7Two walkers in different colors when comparing.",
                        "§8",
                        "§aLeft click§7: PlayerEntropy",
                        "§cRight click§7: compare vs Java Random"
                )
        ));

        inv.setItem(14, GuiItems.item(
                Material.AMETHYST_SHARD,
                "§eLévy flight",
                List.of(
                        "§7Mostly small steps, sometimes huge jumps.",
                        "§7Looks like a constellation drawn in the air.",
                        "§8",
                        "§aLeft click§7: PlayerEntropy",
                        "§cRight click§7: compare vs Java Random"
                )
        ));

        inv.setItem(22, GuiItems.item(Material.ARROW, "§eBack", List.of("§7Return to main menu.")));
    }

    @Override
    public void onClick(GuiSession session, InventoryClickEvent e) {
        int slot = e.getSlot();
        if (slot == 22) {
            session.registry().open(session.player(), new LabHubPage());
            return;
        }

        boolean compare = e.isRightClick();
        if (slot == 12) {
            session.engine().startTest(session.player(), "random_walk", compare);
            session.player().closeInventory();
            return;
        }

        if (slot == 14) {
            session.engine().startTest(session.player(), "levy_flight", compare);
            session.player().closeInventory();
        }
    }
}

