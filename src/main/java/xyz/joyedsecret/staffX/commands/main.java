package xyz.joyedsecret.staffX.commands;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import xyz.joyedsecret.staffX.StaffX;

import java.io.File;
import java.io.IOException;

public class main {
    private final Plugin plugin;
    public main(StaffX plugin) {
        this.plugin = plugin;
    }


    public LiteralCommandNode<CommandSourceStack> staffx() {
        MiniMessage mm = MiniMessage.miniMessage();
        return Commands.literal("staffx")
                .then(Commands.literal("reload")
                        .executes(context -> {
                            var source = context.getSource();
                            plugin.reloadConfig();
                            plugin.saveResource("messages.yml", false);
                            plugin.saveResource("chat-filter.yml", false);
                            plugin.saveResource("format.yml", false);
                            var msg = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
                            YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "chat-filter.yml"));
                            String reload = msg.getString("reload").replace("%prefix%", msg.getString("prefix"));
                            source.getExecutor().sendMessage(mm.deserialize(reload));
                            return 1;

                        }))
                .then(Commands.literal("version")
                        .executes(context -> {
                            var source = context.getSource();
                            source.getExecutor().sendMessage(mm.deserialize(plugin.getConfig().getString("prefix") + "<reset><gray>StaffX is currently on version 2.0"));
                            return 1;
                        }))
                .build();
    }


}
