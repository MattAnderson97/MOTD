package space.wolv.motd;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerListPingEvent;
import space.wolv.core.config.Comments;
import space.wolv.core.config.Config;
import space.wolv.core.config.ConfigException;
import space.wolv.core.config.Key;
import space.wolv.core.modules.Module;
import space.wolv.core.config.Configurable;
import space.wolv.core.util.TextFormatter;

import java.util.List;

public final class MOTD extends Module implements Listener, Configurable {

    private MotdConfig config;

    @Override
    public void onModuleEnable() {
        this.config = MotdConfig.getInstance(this);
        // Plugin startup logic
        register(this);
        registerCommands(List.of(MotdCommand.getInstance(this)));
    }

    @Override
    public void onModuleDisable() {
        // Plugin shutdown logic
        config.save();
    }

    @EventHandler
    public void onServerListPing(ServerListPingEvent event) {
        event.motd(new TextFormatter().formatLegacy(config.motd()));
    }

    @Override
    public Config getConfigFile() {
        return config;
    }

    public static class MotdConfig extends Config {
        private static MotdConfig instance;

        private MotdConfig(Module module) {
            super(module, "motd.yml");
        }

        public static MotdConfig getInstance(Module module) {
            if (instance == null) {
                instance = new MotdConfig(module);
            }
            return instance;
        }

        @Override
        protected String getVersion() {
            return "1";
        }

        @Key
        @Comments("the motd shown in the server list")
        String motd = "Hello, World!";

        public String motd() {
            return yamlConfig.getString("motd", "");
        }

        public void motd(String motd) throws ConfigException{
            yamlConfig.set("motd", motd);
        }
    }
}