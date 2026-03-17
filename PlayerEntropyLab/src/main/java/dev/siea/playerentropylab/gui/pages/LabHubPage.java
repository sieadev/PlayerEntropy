package dev.siea.playerentropylab.gui.pages;

import dev.siea.playerentropylab.gui.GuiItems;
import dev.siea.playerentropylab.gui.GuiPage;
import dev.siea.playerentropylab.gui.GuiSession;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.List;

public final class LabHubPage implements GuiPage {
    @Override
    public String title(GuiSession session) {
        return "§6§lPlayerEntropyLab";
    }

    @Override
    public int size(GuiSession session) {
        return 27;
    }

    @Override
    public void render(GuiSession session, Inventory inv) {
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, GuiItems.item(Material.BLACK_STAINED_GLASS_PANE, " ", List.of()));
        }

        // Bottom-left navigation
        inv.setItem(18, GuiItems.item(
                Material.CRAFTING_TABLE,
                "§eSmall tests",
                List.of(
                        "§7Quick single-shot tests.",
                        "§8",
                        "§aClick to open"
                )
        ));

        // Real tests centered
        inv.setItem(12, GuiItems.item(
                Material.COMPASS,
                "§eπ experiments",
                List.of(
                        "§7Monte Carlo + Buffon’s Needle.",
                        "§8",
                        "§aClick to open"
                )
        ));

        inv.setItem(13, GuiItems.item(
                Material.FEATHER,
                "§eWalks & flights",
                List.of(
                        "§7Random walk + Lévy flight.",
                        "§8",
                        "§aClick to open"
                )
        ));

        inv.setItem(14, GuiItems.item(
                Material.SNOWBALL,
                "§eBrownian cloud",
                List.of(
                        "§7Many walkers at once.",
                        "§8",
                        "§aClick to start"
                )
        ));

        inv.setItem(26, GuiItems.item(Material.BARRIER, "§cClose", List.of("§7Closes the lab GUI.")));
    }

    @Override
    public void onClick(GuiSession session, InventoryClickEvent e) {
        int slot = e.getSlot();
        if (slot == 26) {
            session.player().closeInventory();
            return;
        }

        if (slot == 18) {
            session.registry().open(session.player(), new SmallTestsPage());
            return;
        }

        if (slot == 12) {
            session.registry().open(session.player(), new PiExperimentsPage());
            return;
        }

        if (slot == 13) {
            session.registry().open(session.player(), new WalksAndFlightsPage());
            return;
        }

        if (slot == 14) {
            boolean compare = e.isRightClick();
            session.engine().startTest(session.player(), "brownian_cloud", compare);
            session.player().closeInventory();
        }
    }
}

