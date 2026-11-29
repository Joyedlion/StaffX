package xyz.joyedsecret.staffX.commands;

import com.google.errorprone.annotations.Var;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.tree.ArgumentCommandNode;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import xyz.joyedsecret.staffX.StaffX;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
public class vanish {
    private final StaffX plugin;
    public static List<UUID> vanished = new ArrayList<>();

    public vanish(StaffX plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> vanish() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("vanish")
                .executes(context -> {
                    var player = context.getSource().getExecutor();
                    if (plugin.getConfig().getBoolean("features.vanish") == true) {
                        if (player.hasPermission("staffx.command.vanish")) {
                            if (vanished.contains(player.getUniqueId())) { // Player has vanish enabled, turning off vanish
                                for (Player p : Bukkit.getOnlinePlayers()) {
                                    p.showPlayer(p);
                                    String text = msgconfig.getString("vanish.leave").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%player%", player.getName());
                                    String text3 = text2.replace("%prefix%", msgconfig.getString("prefix"));
                                    String quitmsg = msgconfig.getString("vanish.joinmsg").replace("%prefix%", msgconfig.getString("prefix"));
                                    String quitmsg2 = quitmsg.replace("%player%", player.getName());
                                    String quitmsg3 = quitmsg2.replace("%prefix%", msgconfig.getString("prefix"));
                                    vanished.remove(p.getUniqueId());
                                    p.sendMessage(mm.deserialize(text3));
                                    Bukkit.broadcast(mm.deserialize(quitmsg3));
                                }
                            } else if (!vanished.contains(player.getUniqueId())) { // Player has vanish disabled, turning on vanish
                                for (Player p : Bukkit.getOnlinePlayers()) {
                                    p.hidePlayer(p);
                                    String text = msgconfig.getString("vanish.enter").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%player%", player.getName());
                                    String text3 = text2.replace("%prefix%", msgconfig.getString("prefix"));
                                    String joinmsg = msgconfig.getString("vanish.quitmsg").replace("%prefix%", msgconfig.getString("prefix"));
                                    String joinmsg2 = joinmsg.replace("%player%", player.getName());
                                    String joinmsg3 = joinmsg2.replace("%prefix%", msgconfig.getString("prefix"));
                                    vanished.add(p.getUniqueId());
                                    p.sendMessage(mm.deserialize(text3));
                                    Bukkit.broadcast(mm.deserialize(joinmsg3));
                                }
                            }
                        }
                    } else {
                        String text = msgconfig.getString("feature_disabled").replace("%prefix%", msgconfig.getString("prefix"));
                        player.sendMessage(mm.deserialize(text));
                    }
                    return 1;
                    })
                .build();
        }
    public LiteralCommandNode<CommandSourceStack> v() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("v")
                .executes(context -> {
                    var player = context.getSource().getExecutor();
                    if (plugin.getConfig().getBoolean("features.vanish") == true) {
                        if (player.hasPermission("staffx.command.vanish")) {
                            if (vanished.contains(player.getUniqueId())) { // Player has vanish enabled, turning off vanish
                                for (Player p : Bukkit.getOnlinePlayers()) {
                                    p.showPlayer(p);
                                    String text = msgconfig.getString("vanish.leave").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%player%", player.getName());
                                    String quitmsg = msgconfig.getString("vanish.joinmsg").replace("%prefix%", msgconfig.getString("prefix"));
                                    String quitmsg2 = quitmsg.replace("%player%", player.getName());
                                    vanished.remove(p.getUniqueId());
                                    p.sendMessage(mm.deserialize(text2));
                                    Bukkit.broadcast(mm.deserialize(quitmsg2));
                                }
                            } else if (!vanished.contains(player.getUniqueId())) { // Player has vanish disabled, turning on vanish
                                for (Player p : Bukkit.getOnlinePlayers()) {
                                    p.hidePlayer(p);
                                    String text = msgconfig.getString("vanish.enter").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%player%", player.getName());
                                    String joinmsg = msgconfig.getString("vanish.quitmsg").replace("%prefix%", msgconfig.getString("prefix"));
                                    String joinmsg2 = joinmsg.replace("%player%", player.getName());
                                    vanished.add(p.getUniqueId());
                                    p.sendMessage(mm.deserialize(text2));
                                    Bukkit.broadcast(mm.deserialize(joinmsg2));
                                }
                            }
                        }
                    } else {
                        String text = msgconfig.getString("feature_disabled").replace("%prefix%", msgconfig.getString("prefix"));
                        player.sendMessage(mm.deserialize(text));
                    }
                    return 1;
                })
                .build();
    }
}
