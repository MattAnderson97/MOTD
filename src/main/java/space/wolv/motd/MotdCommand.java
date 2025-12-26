package space.wolv.motd;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import space.wolv.core.command.Commander;
import space.wolv.core.config.Configurable;
import space.wolv.core.datastore.ExtendedPlayer;
import space.wolv.core.events.ChatMessageEvent;
import space.wolv.core.modules.Module;
import space.wolv.core.util.Message;
import space.wolv.core.util.TextFormatter;
import space.wolv.motd.MOTD.MotdConfig;

import java.util.List;

public class MotdCommand extends Commander {

    private static MotdCommand instance;

    private MotdCommand(Module plugin) {
        super(plugin);
    }

    public static MotdCommand getInstance(Module plugin) {
        if (instance == null) {
            instance = new MotdCommand(plugin);
        }
        return instance;
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> getCommand() {
        return Commands.literal("motd")
                .then(
                    Commands.argument("motd", StringArgumentType.greedyString())
                        .executes(this::setMotd)
                ).executes(this::run);
    }

    @Override
    public List<LiteralArgumentBuilder<CommandSourceStack>> getAliases() {
        return List.of();
    }

    @Override
    public int run(CommandContext<CommandSourceStack> ctx) {
        ((Configurable) plugin).getConfigFile().refresh();
        CommandSender sender = ctx.getSource().getSender();
        if (sender instanceof Player player) {
            ExtendedPlayer extendedPlayer = plugin.core().extendedPlayer(player);
            extendedPlayer.sendMessage(new Message(Component.text("Refreshed MOTD"), null, ChatMessageEvent.MessageSource.SERVER));
        } else {
            sender.sendPlainMessage("Refreshed MOTD");
        }
        return Command.SINGLE_SUCCESS;
    }

    private int setMotd(CommandContext<CommandSourceStack> ctx) {
        String motd = StringArgumentType.getString(ctx, "motd");
        ((MotdConfig) ((Configurable) plugin).getConfigFile()).motd(motd);
        CommandSender sender = ctx.getSource().getSender();
        if (sender instanceof Player player) {
            ExtendedPlayer extendedPlayer = plugin.core().extendedPlayer(player);
            extendedPlayer.sendMessage(new Message(Component.text("Set MOTD To: ").append(new TextFormatter().formatLegacy(motd)), null, ChatMessageEvent.MessageSource.SERVER));
        } else {
            sender.sendPlainMessage("Set MOTD To: " + motd);
        }
        return Command.SINGLE_SUCCESS;
    }
}
