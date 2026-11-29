package xyz.joyedsecret.staffX.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.BanList;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import xyz.joyedsecret.staffX.StaffX;

import java.io.File;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

public class punish {
    private final StaffX plugin;
    public static List<UUID> banlist = new ArrayList<>();
    public punish(StaffX plugin) {
        this.plugin = plugin;
    }


    public LiteralCommandNode<CommandSourceStack> kick() {
        MiniMessage mm = MiniMessage.miniMessage();
        return Commands.literal("kick")
                .then(Commands.argument("player", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            for (Player player : Bukkit.getOnlinePlayers()) {
                                builder.suggest(player.getName());
                            }
                            return builder.buildFuture();
                        })
                        .then(Commands.argument("reason", StringArgumentType.greedyString())
                            .executes(context -> {
                                var source = context.getSource();
                                var msg = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
                                var format = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "format.yml"));
                                if (plugin.getConfig().getBoolean("features.kick") == true) {
                                    String targ1 = StringArgumentType.getString(context,"player");
                                    Player target = Bukkit.getPlayerExact(targ1);
                                    String reason = StringArgumentType.getString(context, "reason");
                                    List<String> formation = format.getStringList("kick");
                                    String format0 = String.join("\n", formation);
                                    String format01 = format0
                                            .replace("%prefix%", msg.getString("prefix"))
                                            .replace("%player%", target.getName())
                                            .replace("%operator%", context.getSource().getExecutor().getName())
                                            .replace("%reason%", reason);
                                    String format1 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, format01);
                                    Component format2 = mm.deserialize(format1);

                                    target.kick(format2);
                                    for (Player p : Bukkit.getOnlinePlayers()) {
                                        if (p.hasPermission("staffx.notify.kick")) {
                                            String formatstaff = msg.getString("notify.kick");
                                            String formatstaff1 = formatstaff
                                                    .replace("%prefix%", msg.getString("prefix"))
                                                    .replace("%player%", target.getName())
                                                    .replace("%operator%", context.getSource().getExecutor().getName())
                                                    .replace("%reason%", reason);
                                            String formatstaff2 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, formatstaff1);
                                            p.sendMessage(mm.deserialize(formatstaff2));
                                        }
                                    }
                                } else {
                                    String text = msg.getString("feature_disabled").replace("%prefix%", msg.getString("prefix"));
                                    context.getSource().getExecutor().sendMessage(mm.deserialize(text));
                                }

                                return 1;
                            })))
                    .build();
        }

    public LiteralCommandNode<CommandSourceStack> ban() {
        MiniMessage mm = MiniMessage.miniMessage();
        return Commands.literal("ban")
                .then(Commands.argument("player", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            for (Player player : Bukkit.getOnlinePlayers()) {
                                builder.suggest(player.getName());
                            }
                            return builder.buildFuture();
                        })
                        .then(Commands.argument("reason", StringArgumentType.greedyString())
                                .then(Commands.argument("time", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            builder.suggest("1s");
                                            builder.suggest("1m");
                                            builder.suggest("1h");
                                            builder.suggest("1d");
                                            builder.suggest("-0");
                                            return builder.buildFuture();
                                        })
                                .executes(context -> {
                                    var source = context.getSource();
                                    var msg = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
                                    var format = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "format.yml"));
                                    if (plugin.getConfig().getBoolean("features.ban") == true) {
                                        String targ1 = StringArgumentType.getString(context,"player");
                                        Player target = Bukkit.getPlayerExact(targ1);
                                        String reason = StringArgumentType.getString(context, "reason");
                                        String duration = StringArgumentType.getString(context, "time");
                                        String time = duration
                                                .replace("-0", "permanent")
                                                .replace("m", " minutes")
                                                .replace("h", " hours")
                                                .replace("s", " seconds")
                                                .replace("d", " days");
                                        char suffix = duration.charAt(duration.length() - 1);
                                        long amount = Long.parseLong(duration.substring(0, duration.length() - 1));
                                        long ticks = switch (suffix) {
                                            case 's' -> 1L;
                                            case 'm' -> 60L;
                                            case 'h' -> 3600L;
                                            case 'd' -> 86400L;
                                            default -> -1L;
                                        };
                                        Date tempban = new Date(System.currentTimeMillis() + (ticks * 1000L));
                                        List<String> formation = format.getStringList("ban");
                                        String format0 = String.join("\n", formation);
                                        String format01 = format0
                                                .replace("%prefix%", msg.getString("prefix"))
                                                .replace("%player%", target.getName())
                                                .replace("%operator%", context.getSource().getExecutor().getName())
                                                .replace("%reason%", reason)
                                                .replace("%duration%", time);
                                        String format1 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, format01);
                                        Component format2 = mm.deserialize(format1);
                                        String format3 = LegacyComponentSerializer.legacySection().serialize(format2);
                                        if (duration == "-0") {
                                            Bukkit.getBanList(BanList.Type.NAME)
                                                    .addBan(target.getName(), format3, null, source.getExecutor().getName());
                                            target.kick(format2);

                                            for (Player p : Bukkit.getOnlinePlayers()) {
                                                if (p.hasPermission("staffx.notify.ban")) {
                                                    String formatstaff = msg.getString("notify.ban");
                                                    String formatstaff1 = formatstaff
                                                            .replace("%prefix%", msg.getString("prefix"))
                                                            .replace("%player%", target.getName())
                                                            .replace("%operator%", context.getSource().getExecutor().getName())
                                                            .replace("%reason%", reason)
                                                            .replace("%duration%", time);

                                                    String formatstaff2 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, formatstaff1);
                                                    p.sendMessage(mm.deserialize(formatstaff2));
                                                }
                                            }

                                        } else {
                                            Bukkit.getBanList(BanList.Type.NAME)
                                                    .addBan(target.getName(), format3, tempban, source.getExecutor().getName());
                                            target.kick(format2);

                                            for (Player p : Bukkit.getOnlinePlayers()) {
                                                if (p.hasPermission("staffx.notify.tempban")) {
                                                    String formatstaff = msg.getString("notify.tempban");
                                                    String formatstaff1 = formatstaff
                                                            .replace("%prefix%", msg.getString("prefix"))
                                                            .replace("%player%", target.getName())
                                                            .replace("%operator%", context.getSource().getExecutor().getName())
                                                            .replace("%reason%", reason)
                                                            .replace("%duration%", time);

                                                    String formatstaff2 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, formatstaff1);
                                                    p.sendMessage(mm.deserialize(formatstaff2));
                                                }
                                            }

                                        }
                                    } else {
                                        String text = msg.getString("feature_disabled").replace("%prefix%", msg.getString("prefix"));
                                        context.getSource().getExecutor().sendMessage(mm.deserialize(text));
                                    }

                                    return 1;
                                }))))
                .build();
    }
    public LiteralCommandNode<CommandSourceStack> ipban() {
        MiniMessage mm = MiniMessage.miniMessage();
        return Commands.literal("ipban")
                .then(Commands.argument("player", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            for (Player player : Bukkit.getOnlinePlayers()) {
                                builder.suggest(player.getName());
                            }
                            return builder.buildFuture();
                        })
                        .then(Commands.argument("reason", StringArgumentType.greedyString())
                                .then(Commands.argument("time", StringArgumentType.word())
                                        .suggests((context, builder) -> {
                                            builder.suggest("1s");
                                            builder.suggest("1m");
                                            builder.suggest("1h");
                                            builder.suggest("1d");
                                            builder.suggest("-0");
                                            return builder.buildFuture();
                                        })
                                        .executes(context -> {
                                            var source = context.getSource();
                                            var msg = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
                                            var format = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "format.yml"));
                                            if (plugin.getConfig().getBoolean("features.ipban") == true) {
                                                String targ1 = StringArgumentType.getString(context,"player");
                                                Player target = Bukkit.getPlayerExact(targ1);
                                                String reason = StringArgumentType.getString(context, "reason");
                                                String duration = StringArgumentType.getString(context, "time");
                                                String time = duration
                                                        .replace("-0", "permanent")
                                                        .replace("m", " minutes")
                                                        .replace("h", " hours")
                                                        .replace("s", " seconds")
                                                        .replace("d", " days");
                                                char suffix = duration.charAt(duration.length() - 1);
                                                long amount = Long.parseLong(duration.substring(0, duration.length() - 1));
                                                long ticks = switch (suffix) {
                                                    case 's' -> 1L;
                                                    case 'm' -> 60L;
                                                    case 'h' -> 3600L;
                                                    case 'd' -> 86400L;
                                                    default -> -1L;
                                                };
                                                Date tempban = new Date(System.currentTimeMillis() + (ticks * 1000L));
                                                List<String> formation = format.getStringList("ipban");
                                                String format0 = String.join("\n", formation);
                                                String format01 = format0
                                                        .replace("%prefix%", msg.getString("prefix"))
                                                        .replace("%player%", target.getName())
                                                        .replace("%operator%", context.getSource().getExecutor().getName())
                                                        .replace("%reason%", reason)
                                                        .replace("%duration%", time);
                                                String format1 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, format01);
                                                Component format2 = mm.deserialize(format1);
                                                String format3 = LegacyComponentSerializer.legacySection().serialize(format2);
                                                if (duration == "-0") {
                                                    Bukkit.getBanList(BanList.Type.IP)
                                                            .addBan(target.getAddress().getAddress().getHostAddress(), format3, null, source.getExecutor().getName());
                                                    target.kick(format2);

                                                    for (Player p : Bukkit.getOnlinePlayers()) {
                                                        if (p.hasPermission("staffx.notify.ipban")) {
                                                            String formatstaff = msg.getString("notify.ipban");
                                                            String formatstaff1 = formatstaff
                                                                    .replace("%prefix%", msg.getString("prefix"))
                                                                    .replace("%player%", target.getName())
                                                                    .replace("%operator%", context.getSource().getExecutor().getName())
                                                                    .replace("%reason%", reason)
                                                                    .replace("%duration%", time);

                                                            String formatstaff2 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, formatstaff1);
                                                            p.sendMessage(mm.deserialize(formatstaff2));
                                                        }
                                                    }

                                                } else {
                                                    Bukkit.getBanList(BanList.Type.IP)
                                                            .addBan(target.getAddress().getAddress().getHostAddress(), format3, tempban, source.getExecutor().getName());
                                                    target.kick(format2);

                                                    for (Player p : Bukkit.getOnlinePlayers()) {
                                                        if (p.hasPermission("staffx.notify.tempipban")) {
                                                            String formatstaff = msg.getString("notify.tempipban");
                                                            String formatstaff1 = formatstaff
                                                                    .replace("%prefix%", msg.getString("prefix"))
                                                                    .replace("%player%", target.getName())
                                                                    .replace("%operator%", context.getSource().getExecutor().getName())
                                                                    .replace("%reason%", reason)
                                                                    .replace("%duration%", time);

                                                            String formatstaff2 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, formatstaff1);
                                                            p.sendMessage(mm.deserialize(formatstaff2));
                                                        }
                                                    }

                                                }
                                            } else {
                                                String text = msg.getString("feature_disabled").replace("%prefix%", msg.getString("prefix"));
                                                context.getSource().getExecutor().sendMessage(mm.deserialize(text));
                                            }

                                            return 1;
                                        }))))
                .build();
    }
    public LiteralCommandNode<CommandSourceStack> unban() {
        MiniMessage mm = MiniMessage.miniMessage();
        return Commands.literal("unban")
                .then(Commands.argument("player", StringArgumentType.word())
                        .suggests((context, builder) -> {
                            for (Player player : Bukkit.getOnlinePlayers()) {
                                builder.suggest(player.getName());
                            }
                            return builder.buildFuture();
                        })
                        .then(Commands.argument("reason", StringArgumentType.greedyString())
                                .executes(context -> {
                                    var source = context.getSource();
                                    var msg = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
                                    var format = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "format.yml"));
                                    if (plugin.getConfig().getBoolean("features.ban") == true || plugin.getConfig().getBoolean("features.ipban") == true) {
                                        String targ1 = StringArgumentType.getString(context,"player");
                                        Player target = Bukkit.getPlayerExact(targ1);
                                        String reason = StringArgumentType.getString(context, "reason");

                                        Bukkit.getBanList(BanList.Type.NAME).pardon(target.getName());
                                        Bukkit.getBanList(BanList.Type.IP).pardon(target.getAddress().getAddress().getHostAddress());
                                        for (Player p : Bukkit.getOnlinePlayers()) {
                                            if (p.hasPermission("staffx.notify.unban")) {
                                                String formatstaff = msg.getString("notify.unban");
                                                String formatstaff1 = formatstaff
                                                        .replace("%prefix%", msg.getString("prefix"))
                                                        .replace("%player%", target.getName())
                                                        .replace("%operator%", context.getSource().getExecutor().getName())
                                                        .replace("%reason%", reason);
                                                String formatstaff2 = PlaceholderAPI.setPlaceholders((OfflinePlayer) target, formatstaff1);
                                                p.sendMessage(mm.deserialize(formatstaff2));
                                            }
                                        }
                                    } else {
                                        String text = msg.getString("feature_disabled").replace("%prefix%", msg.getString("prefix"));
                                        context.getSource().getExecutor().sendMessage(mm.deserialize(text));
                                    }

                                    return 1;
                                })))
                .build();
    }

}
