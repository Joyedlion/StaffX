package xyz.joyedsecret.staffX.events;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import xyz.joyedsecret.staffX.StaffX;
import xyz.joyedsecret.staffX.commands.vanish;

import java.io.File;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.*;

public class core implements Listener {
    private final StaffX plugin;
    public core(StaffX plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void OnPickup(EntityPickupItemEvent event) {
        List<UUID> vanished = vanish.vanished;
        if (vanished.contains(event.getEntity().getUniqueId())) {
            event.setCancelled(true);
        }
    }
    @EventHandler
    public void OnQuit(PlayerQuitEvent event) {
        List<UUID> vanished = vanish.vanished;
        if (vanished.contains(event.getPlayer().getUniqueId())) {
            vanished.remove(event.getPlayer().getUniqueId());
        }
    }
    @EventHandler

    public void OnJoin(PlayerJoinEvent event) {
        plugin.saveResource("messages.yml", false);
        MiniMessage mm = MiniMessage.miniMessage();
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        if (plugin.getConfig().getBoolean("features.client_notify") == true) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (p.hasPermission("staffx.notify.client")) {
                    String format = msgconfig.getString("client_join").replace("%player%", event.getPlayer().getName());
                    String format2 = format.replace("%client%", event.getPlayer().getClientBrandName());
                    String format3 = format2.replace("%prefix%", msgconfig.getString("prefix"));
                    p.sendMessage(mm.deserialize(format3));
                }
            }
        }
        if (plugin.getConfig().getBoolean("features.alt_detection") == true) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                InetSocketAddress online = p.getPlayer().getAddress();
                String target = event.getPlayer().getAddress().getAddress().getHostAddress();
                if (online.getAddress().getHostAddress().equals(target)) {
                    if (!p.getUniqueId().equals(event.getPlayer().getUniqueId())) {
                        for (Player staff : Bukkit.getOnlinePlayers()) {
                            if (staff.hasPermission("staffx.notify.alt")) {
                                String format = msgconfig.getString("alt_detected").replace("%player%", p.getPlayer().getName());
                                String format2 = format.replace("%alt%", event.getPlayer().getName());
                                String format3 = format2.replace("%prefix%", msgconfig.getString("prefix"));
                                staff.sendMessage(mm.deserialize(format3));
                            }
                        }
                    }
                }
            }
        }
    }
    @EventHandler
    public void OnChat(AsyncPlayerChatEvent event) {
        plugin.saveResource("messages.yml", false);
        MiniMessage mm = MiniMessage.miniMessage();
        plugin.saveResource("chat-filter.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "messages.yml"));
        var chatfilter = YamlConfiguration.loadConfiguration(new File(plugin.getDataFolder(), "chat-filter.yml"));

        if (plugin.getConfig().getBoolean("features.togglechat") == true) {

            if (plugin.getConfig().getBoolean("toggle.chat") == false) {
                event.setCancelled(true);
            }
        }
        if (plugin.getConfig().getBoolean("features.chat-filter") == true) {
            List<String> blocked = chatfilter.getStringList("blocked-words");
            Player player = event.getPlayer();
            String filter = event.getMessage().toLowerCase();
            for (String word : chatfilter.getStringList("blocked-words")) {
                if (filter.contains(word.toLowerCase())) {
                    event.setCancelled(true);
                    String text = msgconfig.getString("block_word_detected")
                            .replace("%prefix%", msgconfig.getString("prefix"))
                            .replace("%player%", event.getPlayer().getName())
                            .replace("%message%", filter);
                    event.getPlayer().sendMessage(mm.deserialize(text));
                }
            }
        }
    }
}
