package dev.siea.playerentropylab.commands;

import dev.siea.playerentropy.PlayerEntropy;
import dev.siea.playerentropylab.PlayerEntropyLab;
import dev.siea.playerentropylab.gui.GuiRegistry;
import dev.siea.playerentropylab.engine.tests.RunningTest;
import dev.siea.playerentropylab.ui.PoolSizeBossBarOverlay;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PlayerEntropyLabCommand implements CommandExecutor, TabCompleter {
    private final PlayerEntropyLab plugin;
    private final GuiRegistry gui;
    private final PoolSizeBossBarOverlay poolOverlay;

    public PlayerEntropyLabCommand(PlayerEntropyLab plugin, GuiRegistry gui, PoolSizeBossBarOverlay poolOverlay) {
        this.plugin = plugin;
        this.gui = gui;
        this.poolOverlay = poolOverlay;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player p) {
                gui.openMain(p);
            } else {
                sendHelp(sender, label);
            }
            return true;
        }

        String arg = args[0].toLowerCase();

        switch (arg) {
            case "help" -> {
                sendHelp(sender, label);
                return true;
            }
            case "gui" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§cThis command can only be used in-game.");
                    return true;
                }
                gui.openMain(p);
                return true;
            }
            case "version" -> {
                sendHeader(sender);
                sender.sendMessage(line("PlayerEntropyLab", plugin.getDescription().getVersion()));
                sender.sendMessage(line("PlayerEntropy-core", versionOf()));
                return true;
            }
            case "tests" -> {
                sendHeader(sender);
                var all = plugin.runningTests().all();
                if (all.isEmpty()) {
                    sender.sendMessage("§7No tests currently running.");
                    return true;
                }
                sender.sendMessage("§eRunning tests §8(" + all.size() + "§8)");
                for (RunningTest rt : all) {
                    sender.sendMessage("§8- §f#" + rt.id4() + " §e" + rt.testName() + " §7by §f" + rt.playerName() + (rt.compare() ? " §8(§ccompare§8)" : ""));
                }
                return true;
            }
            case "stop" -> {
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: §f/" + label + " stop <id>");
                    return true;
                }
                int id;
                try {
                    id = Integer.parseInt(args[1]);
                } catch (NumberFormatException ex) {
                    sender.sendMessage("§cInvalid id. Use a number like §f0042§c.");
                    return true;
                }
                boolean stopped = plugin.engine().stopById(id);
                if (stopped) sender.sendMessage("§aStopped test §f#" + String.format(java.util.Locale.ROOT, "%04d", id) + "§a.");
                else sender.sendMessage("§cNo running test with id §f#" + String.format(java.util.Locale.ROOT, "%04d", id) + "§c.");
                return true;
            }
            case "poolsize" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§cThis command can only be used in-game.");
                    return true;
                }
                boolean on;
                if (args.length >= 2) {
                    String v = args[1].toLowerCase(Locale.ROOT);
                    if (v.equals("on")) on = true;
                    else if (v.equals("off")) on = false;
                    else {
                        sender.sendMessage("§cUsage: §f/" + label + " poolsize <on|off>");
                        return true;
                    }
                    poolOverlay.setEnabled(p, on);
                } else {
                    poolOverlay.toggle(p);
                    on = poolOverlay.isEnabled(p);
                }

                sender.sendMessage("§ePool size bossbar §8→ " + (on ? "§aON" : "§cOFF"));
                return true;
            }
            case "run" -> {
                if (!(sender instanceof Player p)) {
                    sender.sendMessage("§cThis command can only be used in-game.");
                    return true;
                }
                if (args.length < 2) {
                    sender.sendMessage("§cUsage: §f/" + label + " run <test> [compare]");
                    return true;
                }
                String testKey = args[1].toLowerCase(Locale.ROOT);
                boolean compare = args.length >= 3 && args[2].equalsIgnoreCase("compare");
                try {
                    plugin.engine().startTest(p, testKey, compare);
                } catch (IllegalArgumentException ex) {
                    sender.sendMessage("§cUnknown test §f" + testKey + "§c. Try §f/" + label + " listtests§c.");
                }
                return true;
            }
            case "listtests" -> {
                sendHeader(sender);
                sender.sendMessage("§eAvailable tests");
                for (var t : plugin.engine().catalogue().all()) {
                    long total = t.estimatedBytesTotal(false);
                    int perTick = t.estimatedBytesPerTick(false);
                    sender.sendMessage("§8- §f" + t.key() + " §7(" + t.displayName() + ") §8→ §e~" + perTick + "§7 B/tick §8(§e~" + total + "§7 B)");
                }
                return true;
            }
            default -> {
                sender.sendMessage("§cUnknown subcommand. Try §f/" + label + " help§c.");
                return true;
            }
        }
    }

    private void sendHelp(CommandSender sender, String label) {
        sendHeader(sender);
        sender.sendMessage("§f/" + label + " §egui §7- Open the lab GUI");
        sender.sendMessage("§f/" + label + " §epoolsize [on|off] §7- Toggle pool size bossbar");
        sender.sendMessage("§f/" + label + " §elisttests §7- List available runnable tests");
        sender.sendMessage("§f/" + label + " §erun <test> [compare] §7- Run a test");
        sender.sendMessage("§f/" + label + " §etests §7- List running tests");
        sender.sendMessage("§f/" + label + " §estop <id> §7- Stop a running test");
        sender.sendMessage("§f/" + label + " §eversion §7- Show versions");
        sender.sendMessage("§f/" + label + " §ehelp §7- Show this help");
    }

    private void sendHeader(CommandSender sender) {
        sender.sendMessage("§6§lPlayerEntropyLab§7 by §fsieadev");
        sender.sendMessage("§8----------------------------------------");
    }

    private String line(String name, String version) {
        return "§e" + name + " §8→ §a" + version;
    }

    private String versionOf() {
        Package p = PlayerEntropy.class.getPackage();
        if (p == null) return "unknown";

        String v = p.getImplementationVersion();
        if (v == null || v.isBlank()) v = p.getSpecificationVersion();
        if (v == null || v.isBlank()) v = "dev";

        return v;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            String p = args[0].toLowerCase(Locale.ROOT);
            return prefixMatches(p, List.of("help", "gui", "version", "poolsize", "listtests", "run", "tests", "stop"));
        }
        if (args.length == 2) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            String p = args[1].toLowerCase(Locale.ROOT);
            if (sub.equals("poolsize")) {
                return prefixMatches(p, List.of("on", "off"));
            }
            if (sub.equals("run")) {
                ArrayList<String> keys = new ArrayList<>();
                for (var t : plugin.engine().catalogue().all()) {
                    keys.add(t.key());
                }
                return prefixMatches(p, keys);
            }
            if (sub.equals("stop")) {
                ArrayList<String> ids = new ArrayList<>();
                for (RunningTest rt : plugin.runningTests().all()) {
                    ids.add(rt.id4());
                }
                return prefixMatches(p, ids);
            }
        }
        if (args.length == 3) {
            String sub = args[0].toLowerCase(Locale.ROOT);
            String p = args[2].toLowerCase(Locale.ROOT);
            if (sub.equals("run")) {
                return prefixMatches(p, List.of("compare"));
            }
        }
        return List.of();
    }

    private List<String> prefixMatches(String prefix, List<String> options) {
        if (prefix.isEmpty()) return options;
        ArrayList<String> out = new ArrayList<>();
        for (String o : options) {
            if (o.toLowerCase(Locale.ROOT).startsWith(prefix)) out.add(o);
        }
        return out;
    }
}
