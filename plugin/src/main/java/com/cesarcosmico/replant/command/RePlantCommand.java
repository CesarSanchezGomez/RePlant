package com.cesarcosmico.replant.command;

import com.cesarcosmico.replant.service.HarvestService;
import com.cesarcosmico.replant.text.Messages;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.JoinConfiguration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class RePlantCommand {

    private static final String HELP = "replant.command.help";
    private static final String RELOAD = "replant.command.reload";
    private static final String TOGGLE = "replant.command.toggle";

    private record HelpLine(String permission, String key, String usage) {
    }

    // The hoe gesture is not a command, so its line has no usage; it shows only to whoever can use it.
    private static final List<HelpLine> HELP_LINES = List.of(
            new HelpLine(HarvestService.HARVEST_PERMISSION, "command.help.harvest", ""),
            new HelpLine(TOGGLE, "command.help.toggle", "/replant toggle"),
            new HelpLine(RELOAD, "command.help.reload", "/replant reload"));

    private final Supplier<Messages> messages;
    private final HarvestService harvest;
    private final Supplier<CompletableFuture<Integer>> reload;
    private final Function<CommandSender, Executor> replies;
    private final Logger logger;
    private final AtomicBoolean reloading = new AtomicBoolean();

    /**
     * @param reload starts a reload, which completes with how many warnings it logged
     * @param replies where a sender is told the result
     */
    public RePlantCommand(Supplier<Messages> messages, HarvestService harvest,
                          Supplier<CompletableFuture<Integer>> reload, Function<CommandSender, Executor> replies,
                          Logger logger) {
        this.messages = messages;
        this.harvest = harvest;
        this.reload = reload;
        this.replies = replies;
        this.logger = logger;
    }

    public LiteralCommandNode<CommandSourceStack> build() {
        return Commands.literal("replant")
                .requires(source -> allowed(source, HELP) || allowed(source, TOGGLE) || allowed(source, RELOAD))
                .executes(this::help)
                .then(Commands.literal("toggle")
                        .requires(source -> allowed(source, TOGGLE))
                        .executes(this::toggle))
                .then(Commands.literal("reload")
                        .requires(source -> allowed(source, RELOAD))
                        .executes(this::reload))
                .build();
    }

    private int help(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        // A literal hidden by requires hides its subcommands too, so the help checks its permission here.
        if (!sender.hasPermission(HELP)) {
            sender.sendMessage(messages.get().get("command.no-permission"));
            return Command.SINGLE_SUCCESS;
        }
        List<Component> lines = new ArrayList<>();
        for (HelpLine line : HELP_LINES) {
            if (sender.hasPermission(line.permission())) {
                lines.add(messages.get().get(line.key(), Placeholder.unparsed("usage", line.usage())));
            }
        }
        // One message, like a page of a list, so the help stays together in chat.
        sender.sendMessage(messages.get().get("command.help.layout",
                Placeholder.component("entries", Component.join(JoinConfiguration.newlines(), lines))));
        return Command.SINGLE_SUCCESS;
    }

    // It acts on whoever runs the command, which /execute as can change, as Paper's command docs ask.
    private int toggle(CommandContext<CommandSourceStack> context) {
        if (!(context.getSource().getExecutor() instanceof Player player)) {
            context.getSource().getSender().sendMessage(messages.get().get("command.players-only"));
            return Command.SINGLE_SUCCESS;
        }
        player.sendMessage(messages.get().get(harvest.toggle(player) ? "toggle.enabled" : "toggle.disabled"));
        return Command.SINGLE_SUCCESS;
    }

    private int reload(CommandContext<CommandSourceStack> context) {
        CommandSender sender = context.getSource().getSender();
        // Two reloads at once could swap in the older files last.
        if (!reloading.compareAndSet(false, true)) {
            sender.sendMessage(messages.get().get("command.reload-running"));
            return Command.SINGLE_SUCCESS;
        }
        long start = System.nanoTime();
        // Logged here, not in the reply: a player who left gets no reply, and the failure must still be logged.
        CompletableFuture<Integer> done = reload.get().whenComplete((warnings, error) -> {
            reloading.set(false);
            if (error != null) {
                logger.log(Level.WARNING, "RePlant reload failed; the previous configuration is still active.",
                        cause(error));
            }
        });
        done.whenCompleteAsync((warnings, error) -> sender.sendMessage(error != null
                ? messages.get().get("command.reload-failed",
                        Placeholder.unparsed("error", String.valueOf(cause(error).getMessage())))
                : warnings == 0
                        ? messages.get().get("command.reloaded", elapsed(start))
                        : messages.get().get("command.reloaded-with-warnings",
                                Placeholder.unparsed("count", String.valueOf(warnings)), elapsed(start))),
                replies.apply(sender));
        return Command.SINGLE_SUCCESS;
    }

    private static TagResolver elapsed(long start) {
        return Placeholder.unparsed("ms", String.valueOf(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)));
    }

    private static Throwable cause(Throwable error) {
        return error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
    }

    private static boolean allowed(CommandSourceStack source, String permission) {
        return source.getSender().hasPermission(permission);
    }
}
