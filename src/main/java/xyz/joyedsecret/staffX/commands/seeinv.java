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

public class seeinv {
    private final StaffX plugin;
    public seeinv(StaffX plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> seeinv() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("seeinv")
                .then(Commands.argument("player", StringArgumentType.greedyString())
                        .suggests((context, builder) -> {
                            for (Player player : Bukkit.getOnlinePlayers()) {
                                builder.suggest(player.getName());
                            }
                            return builder.buildFuture();
                        })
                        .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.seeinv") == true) {
                                if (!(player instanceof Player p)) {
                                    return 0;
                                }
                                String text = msgconfig.getString("commands.seeinv")
                                        .replace("%prefix%", msgconfig.getString("prefix"))
                                        .replace("%player%", context.getSource().getExecutor().getName())
                                        .replace("%target%", StringArgumentType.getString(context, "player"));
                                p.sendMessage(mm.deserialize(text));
                                String targets = StringArgumentType.getString(context, "player");
                                Player target = Bukkit.getPlayerExact(targets);
                                p.openInventory(target.getInventory());
                            } else {
                                String text = msgconfig.getString("feature_disabled").replace("%prefix%", msgconfig.getString("prefix"));
                                player.sendMessage(mm.deserialize(text));
                            }
                            return 1;
                        }))

                .build();
    }


}
