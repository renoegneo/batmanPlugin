package maxut.batman;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BatmanCommand implements CommandExecutor, TabCompleter {

    private final Batman plugin;

    public BatmanCommand(Batman plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission("batman.admin")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }

        if (args.length < 1) {
            sender.sendMessage("§cUsage: /batman <player> [mob] [freq 1-5]");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            sender.sendMessage("§cPlayer not found.");
            return true;
        }

        // По умолчанию спавним летучую мышь
        EntityType type = EntityType.BAT;
        if (args.length >= 2) {
            try {
                type = EntityType.valueOf(args[1].toUpperCase());
            } catch (Exception e) {
                sender.sendMessage("§cInvalid mob type.");
                return true;
            }
        }

        // Частота (1-5)
        int freq = 3;
        if (args.length >= 3) {
            try {
                freq = Math.max(1, Math.min(5, Integer.parseInt(args[2])));
            } catch (NumberFormatException ignored) {}
        }

        plugin.getTrollManager().toggleTroll(target, type, freq);
        return true;
    }

    // Подсказки при нажатии Tab
    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) return null; // Список игроков
        if (args.length == 2) {
            return Arrays.stream(EntityType.values())
                    .filter(EntityType::isSpawnable)
                    .map(Enum::name)
                    .filter(name -> name.startsWith(args[1].toUpperCase()))
                    .collect(Collectors.toList());
        }
        if (args.length == 3) return Arrays.asList("1", "2", "3", "4", "5");
        return new ArrayList<>();
    }
}
