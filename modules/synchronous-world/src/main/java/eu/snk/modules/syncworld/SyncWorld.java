/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.modules.syncworld;

import de.dytanic.cloudnet.driver.CloudNetDriver;
import de.dytanic.cloudnet.driver.service.ServiceTemplate;
import eu.snk.api.lang.Lang;
import eu.snk.tools.ToolsFile;
import eu.snk.tools.json.JsonLib;
import lombok.Getter;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Saves the worlds on the web API and loads them into the templates of the servers.
 */
public class SyncWorld extends JavaPlugin implements CommandExecutor, TabExecutor {
    private static final String TEMPLATES_FOLDER = System.getenv().getOrDefault("SNK_TEMPLATES_FOLDER", "local/templates");

    private static final List<String> SUB_COMMANDS = List.of("save", "load", "last", "info");

    private static final List<String> WORLD_TYPES = Arrays.stream(WorldType.values()).map(Enum::toString).collect(Collectors.toList());

    /** Running plugin. */
    @Getter private static SyncWorld instance;

    private WorldApi worldApi;

    @Override
    public void onEnable() {
        instance = this;
        this.worldApi = new WorldApi();

        PluginCommand pluginCommand = this.getCommand("syncworld");
        if (pluginCommand == null) return;

        pluginCommand.setExecutor(this);
        pluginCommand.setTabCompleter(this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sender.sendMessage(Lang.get("syncworld.usage"));
            return false;
        }

        try {
            switch (args[0]) {
                case "spawntitan":
                    return spawnTitan(sender);
                case "load":
                    return loadWorld(sender, args);
                case "info":
                    return sendInfo(sender, args);
                case "save":
                    return saveWorld(sender, args);
                case "last":
                    return sendLastWorld(sender, args);
                default:
                    return false;
            }
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Unable to execute /syncworld " + args[0], e);
            sender.sendMessage(Lang.get("syncworld.error", "error", e.getMessage()));
            return false;
        }
    }

    private boolean spawnTitan(CommandSender sender) {
        if (!(sender instanceof Player)) return false;

        Location location = ((Player) sender).getLocation();
        new TestTitan(location.getWorld(), Lang.get("syncworld.test-titan"), 100f, 0.57, 2, 15, false, true).spawn(location.add(0, 1, 0));

        return true;
    }

    /**
     * Download a world and put it in the template of a server.
     */
    private boolean loadWorld(CommandSender sender, String[] args) throws IOException {
        if (args.length != 4) {
            sender.sendMessage(Lang.get("syncworld.load.usage"));
            return false;
        }

        String worldId = args[1];
        String templatePath = args[2];

        JSONObject world = worldApi.findWorld(worldId);
        if (world == null) {
            sender.sendMessage(Lang.get("syncworld.load.invalid-id"));
            return true;
        }

        if (getTemplatePaths().noneMatch(templatePath::equals)) {
            sender.sendMessage(Lang.get("syncworld.load.invalid-template"));
            return false;
        }

        File archive = new File(createDataFolder(), "import_" + worldId + ".zip");
        worldApi.download(worldId, archive);
        sender.sendMessage(Lang.get("syncworld.load.downloaded"));

        File template = new File(TEMPLATES_FOLDER, templatePath);
        File worldFolder = new File(template, args[3]);
        FileUtils.deleteDirectory(worldFolder);
        WorldArchive.unzip(archive, worldFolder);
        sender.sendMessage(Lang.get("syncworld.load.unzipped"));

        FileUtils.writeStringToFile(new File(worldFolder, "world-info.txt"), world + "\nLoaded on: " + new Date(), StandardCharsets.UTF_8);
        this.registerWorld(template, world.getString("world_name"));

        return true;
    }

    /**
     * Add a world to the list of the worlds loaded by a template.
     */
    private void registerWorld(File template, String worldName) {
        ToolsFile loaderFile = new ToolsFile(new File(template, "world_loader.json"));

        TemplateWorldData worldData =
                loaderFile.getFile().exists() ? new JsonLib().read(TemplateWorldData.class, loaderFile) : new TemplateWorldData();
        if (!worldData.getWorldLoader().contains(worldName)) {
            worldData.getWorldLoader().add(worldName);
        }

        new JsonLib().save(worldData, loaderFile, true);
    }

    private boolean sendInfo(CommandSender sender, String[] args) throws IOException {
        if (args.length != 2) {
            sender.sendMessage(Lang.get("syncworld.info.usage"));
            return false;
        }

        JSONObject world = worldApi.getWorld(args[1]);
        sender.sendMessage(Lang.get("syncworld.info.title", "world", args[1]));
        send(sender, world);

        return true;
    }

    /**
     * Upload a world of this server.
     */
    private boolean saveWorld(CommandSender sender, String[] args) throws IOException {
        if (args.length != 4) {
            sender.sendMessage(Lang.get("syncworld.save.usage"));
            return false;
        }

        WorldType worldType = findWorldType(sender, args[2]);
        if (worldType == null) return false;

        World world = Bukkit.getWorld(args[1]);
        if (world == null) {
            sender.sendMessage(Lang.get("syncworld.save.invalid-name"));
            return false;
        }

        world.save();

        File archive = new File(createDataFolder(), world.getName() + ".zip");
        WorldArchive.zip(world.getWorldFolder(), archive);
        getLogger().info("Successfully built zip!");

        try {
            send(sender, worldApi.upload(archive, worldType.toString(), args[3]));
        } finally {
            Files.deleteIfExists(archive.toPath());
        }

        return true;
    }

    private boolean sendLastWorld(CommandSender sender, String[] args) throws IOException {
        if (args.length != 2) {
            sender.sendMessage(Lang.get("syncworld.last.usage"));
            return false;
        }

        WorldType worldType = findWorldType(sender, args[1]);
        if (worldType == null) return false;

        JSONObject worlds = worldApi.getLastWorlds();
        sender.sendMessage(Lang.get("syncworld.last.title", "type", worldType));
        send(sender, worlds.getJSONObject(worldType.getApiRoutes()));

        return true;
    }

    private static WorldType findWorldType(CommandSender sender, String name) {
        try {
            return WorldType.valueOf(name);
        } catch (IllegalArgumentException e) {
            sender.sendMessage(Lang.get("syncworld.last.invalid-type"));
            return null;
        }
    }

    private File createDataFolder() throws IOException {
        Files.createDirectories(getDataFolder().toPath());

        return getDataFolder();
    }

    /**
     * Paths of the CloudNet templates used by the permanent tasks.
     */
    private static Stream<String> getTemplatePaths() {
        return CloudNetDriver.getInstance()
                .getServiceTaskProvider()
                .getPermanentServiceTasks()
                .stream()
                .flatMap(task -> task.getTemplates().stream())
                .map(ServiceTemplate::getTemplatePath)
                .distinct();
    }

    /**
     * Send every value of a JSON object. A value is copied when the player clicks on it.
     *
     * @param commandSender player who reads the values
     * @param jsonObject object to display
     */
    public void send(CommandSender commandSender, JSONObject jsonObject) {
        commandSender.sendMessage(" ");

        for (String key : jsonObject.keySet()) {
            String value = jsonObject.get(key).toString();

            TextComponent textComponent = new TextComponent(Lang.get("syncworld.value", "name", key, "value", value));
            textComponent.setHoverEvent(
                    new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(Lang.get("syncworld.copy")).create()));
            textComponent.setClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, value));
            commandSender.spigot().sendMessage(textComponent);
        }

        commandSender.sendMessage(" ");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length > 1 && args[0].equals("last")) return WORLD_TYPES;
        if (args.length == 3 && args[0].equals("load")) return getTemplatePaths().collect(Collectors.toList());

        return SUB_COMMANDS;
    }

    /** Kinds of worlds saved on the web API. */
    @Getter
    public enum WorldType {
        /** World used by the players. */
        MAIN("last_main"),
        /** World in preparation. */
        TEST("last_test");

        /** Name of this kind of world in the answers of the web API. */
        final String apiRoutes;

        WorldType(String apiRoutes) {
            this.apiRoutes = apiRoutes;
        }
    }
}
