package xyz.joyedsecret.staffX.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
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

public class staffchat {

    private final StaffX plugin;
    public staffchat(StaffX plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> staffchat() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("staffchat")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.staffchat") == true) {
                                if (player.hasPermission("staffx.command.staffchat")) {
                                    for (Player p : Bukkit.getOnlinePlayers()) {
                                        if (p.hasPermission("staffx.staffchat.view")) {
                                            String text = msgconfig.getString("staff_chat").replace("%prefix%", msgconfig.getString("prefix"));
                                            String text2 = text.replace("%msg%", StringArgumentType.getString(context, "message"));
                                            String text3 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                            String text4 = text2.replace("%player%", player.getName());
                                            p.sendMessage(mm.deserialize(text3));
                                        }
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
    public LiteralCommandNode<CommandSourceStack> sc() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("sc")
                .then(Commands.argument("message", StringArgumentType.greedyString())
                        .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.staffchat") == true) {
                                if (player.hasPermission("staffx.command.staffchat")) {
                                    for (Player p : Bukkit.getOnlinePlayers()) {
                                        if (p.hasPermission("staffx.staffchat.view")) {
                                            String text = msgconfig.getString("staff_chat").replace("%prefix%", msgconfig.getString("prefix"));
                                            String text2 = text.replace("%msg%", StringArgumentType.getString(context, "message"));
                                            String text3 = text2.replace("%player%", player.getName());
                                            p.sendMessage(mm.deserialize(text3));
                                        }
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
