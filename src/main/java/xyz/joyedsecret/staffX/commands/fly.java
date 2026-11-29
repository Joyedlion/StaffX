package xyz.joyedsecret.staffX.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import xyz.joyedsecret.staffX.StaffX;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class fly {
    private final StaffX plugin;
    public static List<UUID> flight = new ArrayList<>();
    public fly(StaffX plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> fly() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("fly")
                .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.fly") == true) {
                                if (player.hasPermission("staffx.command.fly")) {
                                    if (!(player instanceof Player p)) {
                                        return 0;
                                    }
                                    if (flight.contains(p.getUniqueId())) {
                                        p.setAllowFlight(false);
                                        flight.remove(p.getUniqueId());
                                        String text = msgconfig.getString("fly.fly_disabled").replace("%prefix%", msgconfig.getString("prefix"));
                                        String text2 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                        String text3 = text2.replace("%player%", player.getName());
                                        player.sendMessage(mm.deserialize(text3));
                                    } else {
                                        p.setAllowFlight(true);
                                        flight.add(p.getUniqueId());
                                        String text = msgconfig.getString("fly.fly_enabled").replace("%prefix%", msgconfig.getString("prefix"));
                                        String text2 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                        String text3 = text2.replace("%player%", player.getName());
                                        player.sendMessage(mm.deserialize(text3));
                                    }
                                }
                            } else {
                                String text = msgconfig.getString("feature_disabled").replace("%prefix%", msgconfig.getString("prefix"));
                                player.sendMessage(mm.deserialize(text));
                            }
                            return 1;
                        }
                )
                .then(Commands.argument("player", StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            for (Player player : Bukkit.getOnlinePlayers()) {
                                builder.suggest(player.getName());
                            }
                            return builder.buildFuture();
                        })
                        .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.fly") == true) {
                                if (player.hasPermission("staffx.command.fly.others")) {
                                    String ps = StringArgumentType.getString(context, "player");
                                    Player p = Bukkit.getPlayerExact(ps);
                                    if (flight.contains(p.getUniqueId())) {
                                        String text = msgconfig.getString("fly.fly_disabled_others").replace("%prefix%", msgconfig.getString("prefix"));
                                        String text2 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                        String text3 = text2.replace("%player%", player.getName());
                                        String text4 = text3.replace("%target%", p.getName());

                                        String notify = msgconfig.getString("fly.fly_disabled_others_notify").replace("%prefix%", msgconfig.getString("prefix"));
                                        String notify2 = notify.replace("%prefix%", msgconfig.getString("prefix"));
                                        String notify3 = notify2.replace("%player%", p.getName());
                                        String notify4 = notify3.replace("%executor%", player.getName());
                                        player.sendMessage(mm.deserialize(text4));
                                        p.sendMessage(mm.deserialize(notify4));
                                        flight.remove(p.getUniqueId());
                                        p.setAllowFlight(false);
                                } else {
                                    String text = msgconfig.getString("fly.fly_enabled_others").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                    String text3 = text2.replace("%player%", player.getName());
                                    String text4 = text3.replace("%target%", p.getName());

                                    String notify = msgconfig.getString("fly.fly_enabled_others_notify").replace("%prefix%", msgconfig.getString("prefix"));
                                    String notify2 = notify.replace("%prefix%", msgconfig.getString("prefix"));
                                    String notify3 = notify2.replace("%player%", p.getName());
                                    String notify4 = notify3.replace("%executor%", player.getName());
                                    player.sendMessage(mm.deserialize(text4));
                                    p.sendMessage(mm.deserialize(notify4));
                                    flight.add(p.getUniqueId());
                                    p.setAllowFlight(true);
                                }
                                }
                            } else {
                                String text = msgconfig.getString("feature_disabled").replace("%prefix%", msgconfig.getString("prefix"));
                                player.sendMessage(mm.deserialize(text));
                            }
                            return 1;
                        }))

                .build();
    }


}
