package com.gauntletbot;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class GauntletCommand implements TabExecutor {

    private final GauntletBot plugin;

    public GauntletCommand(GauntletBot plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        LanguageManager lang = plugin.getLanguageManager();

        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            lang.send(sender, "help.header");
            lang.send(sender, "help.language");
            return true;
        }

        if (args[0].equalsIgnoreCase("language")) {
            handleLanguage(sender, args);
            return true;
        }

        lang.send(sender, "unknown-command", Placeholder.unparsed("label", label));
        return true;
    }

    private void handleLanguage(CommandSender sender, String[] args) {
        LanguageManager lang = plugin.getLanguageManager();

        if (!(sender instanceof Player player)) {
            lang.send(sender, "players-only");
            return;
        }

        if (!player.hasPermission("gauntletbot.language")) {
            lang.send(player, "no-permission");
            return;
        }

        if (args.length < 2) {
            LanguageManager.Language current = lang.get(lang.languageOf(player));
            lang.send(player, "language.current",
                    Placeholder.unparsed("language", current.nativeName()));
            lang.send(player, "language.usage",
                    Placeholder.unparsed("languages", lang.availableNames()));
            return;
        }

        Optional<String> code = lang.resolve(args[1]);
        if (code.isEmpty()) {
            lang.send(player, "language.unknown",
                    Placeholder.unparsed("input", args[1]),
                    Placeholder.unparsed("languages", lang.availableNames()));
            return;
        }

        lang.setLanguage(player, code.get());
        lang.send(player, "language.changed",
                Placeholder.unparsed("language", lang.get(code.get()).nativeName()));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("help", "language"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("language")) {
            List<String> options = new ArrayList<>();
            for (LanguageManager.Language language : plugin.getLanguageManager().all()) {
                options.add(language.englishName().toLowerCase(Locale.ROOT));
            }
            return filter(options, args[1]);
        }
        return List.of();
    }

    private static List<String> filter(List<String> options, String typed) {
        String lower = typed.toLowerCase(Locale.ROOT);
        return options.stream().filter(option -> option.startsWith(lower)).toList();
    }
}
