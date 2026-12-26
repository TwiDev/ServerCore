/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.commands.builder;

import eu.snk.api.SnkAPI;
import eu.snk.api.lang.Lang;
import eu.snk.api.players.SnkPlayer;
import eu.snk.api.utils.TimerUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;

/**
 * Base of the Spigot commands. It checks the rank, the number of arguments and the waiting time before executing the command.
 *
 * <p>The subclass is annotated with {@link CommandInfo}, and the command must be declared in {@code plugin.yml}:
 *
 * <pre>{@code
 * @CommandInfo(name = "pack", cooldown = 10)
 * public class PackCommand extends CommandBuilder {
 *     @Override
 *     public void execute(CommandSender sender, Command cmd, String label, String[] args) {
 *         sender.sendMessage("Hello!");
 *     }
 * }
 * }</pre>
 */
public abstract class CommandBuilder implements CommandExecutor {
    /** Plugin which owns the command. */
    protected JavaPlugin plugin;
    /** Description of the command. */
    protected CommandInfo info;

    /** Sender name -> timestamp (ms) at which the command can be used again. */
    private final Map<String, Long> cooldowns = new HashMap<>();

    /**
     * Register the command.
     *
     * @param plugin plugin which declares the command in its {@code plugin.yml}
     */
    public CommandBuilder(JavaPlugin plugin) {
        this.plugin = plugin;

        this.info = this.getClass().getAnnotation(CommandInfo.class);

        plugin.getCommand(info.name()).setExecutor(this);
    }

    /**
     * Execute the command. The rank, the arguments and the waiting time are already checked.
     *
     * @param sender player or console who typed the command
     * @param cmd Bukkit command
     * @param label name typed by the sender
     * @param args words typed after the name
     */
    public abstract void execute(CommandSender sender, Command cmd, String label, String[] args);

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!hasPermission(sender)) {
            sender.sendMessage(Lang.get(info.noPermissionMessage()));
            return false;
        }

        if (args.length < info.args().length) {
            sender.sendMessage(Lang.get("command.syntax-error", "command", info.name(), "arguments", String.join(" ", info.args())));
            return false;
        }

        if (info.cooldown() == 0) {
            execute(sender, cmd, label, args);
            return true;
        }

        long now = System.currentTimeMillis();
        long availableAt = cooldowns.getOrDefault(sender.getName(), 0L);

        if (availableAt > now) {
            int seconds = Math.toIntExact((availableAt - now) / 1000);
            sender.sendMessage(Lang.get("command.cooldown", "time", TimerUtils.getTimeCooldown(seconds)));
            return true;
        }

        execute(sender, cmd, label, args);
        cooldowns.put(sender.getName(), System.currentTimeMillis() + info.cooldown() * 1000L);

        return true;
    }

    private boolean hasPermission(CommandSender sender) {
        if (info.permission() == 0 || !(sender instanceof Player)) return true;

        SnkPlayer snkPlayer = SnkAPI.get().getPlayerManager().getPlayer(sender.getName());
        return snkPlayer != null && snkPlayer.getPower() >= info.permission();
    }

    /** {@return the name of the command} */
    public String getName() {
        return info.name();
    }

    /** {@return the description of the command} */
    public String getDescription() {
        return info.description();
    }

    /** {@return the power needed to use the command} */
    public int getPower() {
        return info.permission();
    }

    /** {@return the other names of the command} */
    public String[] getAliases() {
        return info.aliases();
    }

    /**
     * Check if a text is an integer.
     *
     * @param s text to check, or null
     * @return if the text can be read as an int
     */
    public static boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
        } catch (NumberFormatException | NullPointerException e) {
            return false;
        }
        return true;
    }

    /**
     * Check if a text only contains digits.
     *
     * @param str text to check, or null
     * @return if every character is a digit
     */
    public static boolean isNumeric(String str) {
        if (str == null) {
            return false;
        }
        int sz = str.length();
        for (int i = 0; i < sz; i++) {
            if (!Character.isDigit(str.charAt(i))) {
                return false;
            }
        }
        return true;
    }
}
