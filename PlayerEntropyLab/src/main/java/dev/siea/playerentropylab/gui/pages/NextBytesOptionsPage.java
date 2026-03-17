package dev.siea.playerentropylab.gui.pages;

import dev.siea.playerentropylab.gui.GuiItems;
import dev.siea.playerentropylab.gui.GuiPage;
import dev.siea.playerentropylab.gui.GuiSession;
import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;

import java.util.List;

public final class NextBytesOptionsPage implements GuiPage {
    private final boolean compare;

    public NextBytesOptionsPage() {
        this(false);
    }

    public NextBytesOptionsPage(boolean compare) {
        this.compare = compare;
    }

    @Override
    public String title(GuiSession session) {
        return "§6§lnextBytes §8| §7Options";
    }

    @Override
    public int size(GuiSession session) {
        return 27;
    }

    @Override
    public void render(GuiSession session, Inventory inv) {
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, GuiItems.item(Material.GRAY_STAINED_GLASS_PANE, " ", List.of()));
        }

        inv.setItem(10, option(16));
        inv.setItem(12, option(32));
        inv.setItem(14, option(64));
        inv.setItem(16, option(128));

        inv.setItem(22, GuiItems.item(
                Material.ARROW,
                "§eBack",
                List.of("§7Return to main lab page.")
        ));
    }

    @Override
    public void onClick(GuiSession session, InventoryClickEvent e) {
        int slot = e.getSlot();

        if (slot == 22) {
            session.registry().open(session.player(), new SmallTestsPage());
            return;
        }

        int count = switch (slot) {
            case 10 -> 16;
            case 12 -> 32;
            case 14 -> 64;
            case 16 -> 128;
            default -> -1;
        };

        if (count > 0) {
            if (compare) session.engine().compareNextBytes(session.player(), count);
            else session.engine().testNextBytes(session.player(), count);
            session.player().closeInventory();
        }
    }

    private static org.bukkit.inventory.ItemStack option(int count) {
        return GuiItems.item(
                Material.BOOK,
                "§eBytes: §f" + count,
                List.of(
                        "§7Generates §f" + count + "§7 bytes.",
                        "§8",
                        "§aClick to run"
                )
        );
    }
}
