package dev.siea.playerentropy.adapters.server;

import dev.siea.playerentropy.adapters.event.EntropyEvent;
import dev.siea.playerentropy.source.EntropySourceProfile;
import dev.siea.playerentropy.source.EntropySourceType;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.*;
import org.bukkit.plugin.Plugin;

import java.util.EnumMap;
import java.util.Map;

public class SpigotServer extends Server {

    private final Plugin plugin;
    private final Map<EntropySourceType, Listener> registeredListeners = new EnumMap<>(EntropySourceType.class);

    public SpigotServer(Plugin plugin) {
        this.plugin = plugin;
        init();
    }

    public SpigotServer(Plugin plugin, EntropySourceProfile profile) {
        super(profile);
        this.plugin = plugin;
        init();
    }

    @Override
    void register(EntropySourceType type) {
        Listener listener = switch (type) {
            case MOVE -> createMoveListener();
            case INTERACT -> createInteractListener();
            case CHAT -> createChatListener();
            case BLOCK_PLACE -> createBlockPlaceListener();
            case BLOCK_BREAK -> createBlockBreakListener();
            case ROTATE -> createRotateListener();
            case INVENTORY_CLICK -> createInventoryClickListener();
        };

        Bukkit.getPluginManager().registerEvents(listener, plugin);
        registeredListeners.put(type, listener);
    }

    @Override
    void unregister(EntropySourceType type) {
        Listener listener = registeredListeners.remove(type);
        if (listener != null) {
            HandlerList.unregisterAll(listener);
        }
    }

    /* ===== Listeners ===== */

    private Listener createMoveListener() {
        return new Listener() {
            @EventHandler
            public void onMove(PlayerMoveEvent event) {
                getListener().onEvent(EntropyEvent.fromDoubles(
                        event.getTo().getX(),
                        event.getTo().getY(),
                        event.getTo().getZ()
                ));
            }
        };
    }

    private Listener createInteractListener() {
        return new Listener() {
            @EventHandler
            public void onInteract(PlayerInteractEvent event) {
                getListener().onEvent(EntropyEvent.fromInts(event.getAction().ordinal()));
            }
        };
    }

    private Listener createChatListener() {
        return new Listener() {
            @EventHandler
            public void onChat(AsyncPlayerChatEvent event) {
                getListener().onEvent(EntropyEvent.fromInts(event.getMessage().hashCode()));
            }
        };
    }

    private Listener createBlockPlaceListener() {
        return new Listener() {
            @EventHandler
            public void onPlace(BlockPlaceEvent event) {
                getListener().onEvent(EntropyEvent.fromInts(event.getBlock().getType().hashCode()));
            }
        };
    }

    private Listener createBlockBreakListener() {
        return new Listener() {
            @EventHandler
            public void onBreak(BlockBreakEvent event) {
                getListener().onEvent(EntropyEvent.fromInts(event.getBlock().getType().hashCode()));
            }
        };
    }

    private Listener createRotateListener() {
        return new Listener() {
            @EventHandler
            public void onRotate(PlayerMoveEvent event) {
                getListener().onEvent(EntropyEvent.fromFloats(
                        event.getTo().getYaw(),
                        event.getTo().getPitch()
                ));
            }
        };
    }

    private Listener createInventoryClickListener() {
        return new Listener() {
            @EventHandler
            public void onClick(InventoryClickEvent event) {
                getListener().onEvent(EntropyEvent.fromInts(event.getSlot(), event.getAction().ordinal()));
            }
        };
    }
}