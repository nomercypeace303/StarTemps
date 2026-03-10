package me.mercy.starTemps.Commands;

import me.mercy.starTemps.Managing.Yml;
import me.mercy.starTemps.StarTemps;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.stream.Stream;

//TODO: Implement commands
public class Commands implements CommandExecutor, TabCompleter{

    private static final Plugin plugin = StarTemps.getPlugin();
    private static final Yml language = StarTemps.getLanguage();

    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {

        // /startemps
        if (args.length == 0){
            language.getSection("Commands").getStringList("Help").forEach(line -> {
                sendMessage(commandSender, line);
            });
        }

        if (args.length>=1){

            // /startemps reload
            if (args[0].equalsIgnoreCase("reload")){
                if (commandSender.hasPermission("startemps.reload")||commandSender.isOp()){
                    try {
                       StarTemps.getLanguage().reload();
                       StarTemps.getConfiguration().reload();
                       sendMessage(commandSender, language.getString("Commands.Reload","<green>Reloaded successfully."));
                    } catch (Exception e) {
                        sendMessage(commandSender, "<red>Failed to reload configuration files.");
                        plugin.getLogger().severe("Error reloading configuration files:");
                        e.printStackTrace();
                    }
                } else {
                    sendMessage(commandSender, language.getString("Commands.NoPerm","<red>You do not have permission to execute this command."));
                }
                return true;
            }

            // /startemps help
            if (args[0].equalsIgnoreCase("help")){
                language.getSection("Commands").getStringList("Help").forEach(line -> {
                    sendMessage(commandSender, line);
                });
            }
        }
        return false;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] args) {
        if (args.length == 1) {
            return List.of("reload", "help");
        }
        return List.of();
    }

    private void sendMessage(CommandSender sender, String message){
        Component componentmessage = MiniMessage.miniMessage().deserialize(message);
        sender.sendMessage(componentmessage);
    }
}
