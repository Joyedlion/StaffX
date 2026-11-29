package xyz.joyedsecret.staffX;

import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.joyedsecret.staffX.commands.*;
import xyz.joyedsecret.staffX.events.core;

import java.io.File;
import java.io.IOException;
import java.util.logging.Handler;

public final class StaffX extends JavaPlugin {

    @Override
    public void onEnable() {
        // Plugin startup logic
        saveDefaultConfig();
        getConfig();
        saveConfig();

        saveResource("messages.yml", false);
        var msgconfig = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "messages.yml"));
        saveResource("chat-filter.yml", false);
        var chatfilter = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "chat-filter.yml"));
        saveResource("format.yml", false);
        var format = YamlConfiguration.loadConfiguration(new File(getDataFolder(), "format.yml"));

        getServer().getPluginManager().registerEvents(new core(this), this);

        vanish vanish = new vanish(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(vanish.vanish()));
        vanish v = new vanish(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(v.v()));

        main main = new main(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(main.staffx()));

        feed feed = new feed(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(feed.feed()));

        punish punish = new punish(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(punish.kick()));

        seeechest seeechest = new seeechest(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(seeechest.seeechest()));

        seeinv seeinv = new seeinv(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(seeinv.seeinv()));

        togglechat togglechat = new togglechat(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(togglechat.togglechat()));

        heal heal = new heal(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(heal.heal()));
        fly fly = new fly(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(fly.fly()));

        staffchat staffchat = new staffchat(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(staffchat.staffchat()));
        staffchat sc = new staffchat(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(sc.sc()));

        punish punished = new punish(this);
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(punished.ban()));
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(punished.unban()));
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(punished.kick()));
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> event.registrar().register(punished.ipban()));
    }
}
