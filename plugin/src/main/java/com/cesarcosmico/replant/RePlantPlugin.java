package com.cesarcosmico.replant;

import com.cesarcosmico.replant.command.RePlantCommand;
import com.cesarcosmico.replant.config.ConfigFiles;
import com.cesarcosmico.replant.config.ConfigHolder;
import com.cesarcosmico.replant.config.ConfigReader;
import com.cesarcosmico.replant.config.ConfigValidator;
import com.cesarcosmico.replant.config.RePlantSettings;
import com.cesarcosmico.replant.item.HarvestToggleCodec;
import com.cesarcosmico.replant.item.Keys;
import com.cesarcosmico.replant.listener.HarvestListener;
import com.cesarcosmico.replant.service.HarvestService;
import com.cesarcosmico.replant.text.Messages;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.logging.Level;

public final class RePlantPlugin extends JavaPlugin {

    private static final String COMMAND_DESCRIPTION = "RePlant commands";

    private record Loaded(RePlantSettings settings, Messages messages) {
    }

    @Override
    public void onEnable() {
        Consumer<String> warn = getLogger()::warning;
        // Locals, not fields: a failed start would leave fields null, and only onEnable and its reload use them.
        ConfigHolder<RePlantSettings> settings;
        ConfigHolder<Messages> messages;
        try {
            settings = new ConfigHolder<>(loadSettings(warn));
            messages = new ConfigHolder<>(Messages.load(this, settings.get().language(), warn));
        } catch (Exception e) {
            getLogger().log(Level.SEVERE, "RePlant could not start: " + e.getMessage(), e);
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        HarvestService harvest = new HarvestService(settings, new HarvestToggleCodec(Keys.create(this)), getServer());
        getServer().getPluginManager().registerEvents(new HarvestListener(harvest, messages), this);
        RePlantCommand command = new RePlantCommand(messages, harvest, () -> reload(settings, messages),
                this::replies, getLogger());
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event ->
                event.registrar().register(command.build(), COMMAND_DESCRIPTION, List.of()));
    }

    // Every file loads before anything is swapped, so a broken one keeps the old state; files are read off the main
    // thread, as Paper's docs ask, and parsing (it reads the server) and the swap on it.
    private CompletableFuture<Integer> reload(ConfigHolder<RePlantSettings> settings,
                                             ConfigHolder<Messages> messages) {
        List<String> warnings = new CopyOnWriteArrayList<>();
        Consumer<String> warn = warning -> {
            warnings.add(warning);
            getLogger().warning(warning);
        };
        Executor files = task -> getServer().getScheduler().runTaskAsynchronously(this, task);
        Executor main = getServer().getScheduler().getMainThreadExecutor(this);
        return CompletableFuture.supplyAsync(io(() -> readConfig(warn)), files)
                .thenApplyAsync(yaml -> RePlantSettings.parse(new ConfigReader(yaml, "config.yml", warn)), main)
                .thenApplyAsync(newSettings -> io(() -> new Loaded(newSettings,
                        Messages.load(this, newSettings.language(), warn))).get(), files)
                .thenApplyAsync(loaded -> {
                    settings.set(loaded.settings());
                    messages.set(loaded.messages());
                    return warnings.size();
                }, main);
    }

    // A player hears back through its own scheduler, which drops the reply if it quit; anyone else on the main thread.
    private Executor replies(CommandSender sender) {
        return sender instanceof Player player
                ? task -> player.getScheduler().run(this, scheduled -> task.run(), null)
                : getServer().getScheduler().getMainThreadExecutor(this);
    }

    private RePlantSettings loadSettings(Consumer<String> warn) throws IOException, InvalidConfigurationException {
        return RePlantSettings.parse(new ConfigReader(readConfig(warn), "config.yml", warn));
    }

    private YamlConfiguration readConfig(Consumer<String> warn) throws IOException, InvalidConfigurationException {
        YamlConfiguration yaml = ConfigFiles.load(this, "config.yml");
        ConfigValidator.check(this, yaml, "config.yml", warn);
        return yaml;
    }

    // A stage of a future cannot throw a checked exception; the reload command reports the cause.
    private static <T> Supplier<T> io(Callable<T> call) {
        return () -> {
            try {
                return call.call();
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        };
    }
}
