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

public class feed {
    private final StaffX plugin;
    public feed(StaffX plugin) {
        this.plugin = plugin;
    }

    public LiteralCommandNode<CommandSourceStack> feed() {
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        return Commands.literal("feed")
                .executes(context -> {
                            var player = context.getSource().getExecutor();
                            if (plugin.getConfig().getBoolean("features.feed") == true) {
                                if (player.hasPermission("staffx.command.feed")) {
                                    if (!(player instanceof Player p)) {
                                        return 0;
                                    }
                                    String text = msgconfig.getString("feed.feed_self").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                    String text3 = text2.replace("%player%", player.getName());
                                    player.sendMessage(mm.deserialize(text3));
                                    p.setFoodLevel(100);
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
                            if (plugin.getConfig().getBoolean("features.feed") == true) {
                                if (player.hasPermission("staffx.command.feed.others")) {
                                    String ps = StringArgumentType.getString(context, "player");
                                    Player p = Bukkit.getPlayerExact(ps);
                                    String text = msgconfig.getString("feed.feed_others").replace("%prefix%", msgconfig.getString("prefix"));
                                    String text2 = text.replace("%prefix%", msgconfig.getString("prefix"));
                                    String text3 = text2.replace("%player%", player.getName());
                                    String text4 = text3.replace("%target%", p.getName());

                                    String notify = msgconfig.getString("feed.feed_notify").replace("%prefix%", msgconfig.getString("prefix"));
                                    String notify2 = notify.replace("%prefix%", msgconfig.getString("prefix"));
                                    String notify3 = notify2.replace("%player%", p.getName());
                                    String notify4 = notify3.replace("%executor%", player.getName());
                                    player.sendMessage(mm.deserialize(text4));
                                    p.sendMessage(mm.deserialize(notify4));
                                    p.setFoodLevel(100);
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
