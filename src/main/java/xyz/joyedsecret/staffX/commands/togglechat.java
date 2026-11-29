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

public class togglechat {
    private final StaffX plugin;
    public togglechat(StaffX plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> togglechat() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("togglechat")
                        .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.togglechat") == true) {

                                if (plugin.getConfig().getBoolean("toggle.chat") == true) {
                                    plugin.getConfig().set("toggle.chat", false);
                                    plugin.reloadConfig();
                                    String textoff = msgconfig.getString("togglechat.off")
                                            .replace("%prefix%", msgconfig.getString("prefix"))
                                            .replace("%player%", player.getName());
                                    Bukkit.broadcast(mm.deserialize(textoff));
                                } else {
                                    plugin.getConfig().set("toggle.chat", true);
                                    String texton = msgconfig.getString("togglechat.on")
                                            .replace("%prefix%", msgconfig.getString("prefix"))
                                            .replace("%player%", player.getName());
                                    plugin.reloadConfig();
                                    Bukkit.broadcast(mm.deserialize(texton));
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
