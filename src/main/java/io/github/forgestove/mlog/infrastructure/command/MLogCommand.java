package io.github.forgestove.mlog.infrastructure.command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import io.github.forgestove.mlog.foundation.utility.MLogLang;
import io.github.forgestove.mlog.infrastructure.rule.MLogRules;
import io.github.forgestove.mlog.infrastructure.rule.MLogRules.Rule;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
public class MLogCommand {
	public static void register(RegisterCommandsEvent event) {
		event.getDispatcher()
			.register(Commands.literal("mlog")
				.then(Commands.literal("gamerule")
					.requires(source -> source.hasPermission(2))
					.then(Commands.argument("rule", StringArgumentType.word())
						.suggests((context, builder) -> SharedSuggestionProvider.suggest(
							Arrays.stream(Rule.values())
								.map(Rule::name)
								.toList(), builder
						))
						.executes(context -> query(context.getSource(), StringArgumentType.getString(context, "rule")))
						.then(Commands.argument("value", BoolArgumentType.bool()).executes(context -> set(
							context.getSource(),
							StringArgumentType.getString(context, "rule"),
							BoolArgumentType.getBool(context, "value")
						))))));
	}
	private static int query(CommandSourceStack source, String name) {
		var rule = Rule.byName(name);
		if (rule == null) return unknown(source, name);
		var value = MLogRules.get(source.getServer()).get(rule);
		source.sendSuccess(() -> MLogLang.translatable("command.gamerule.query", Component.translatable(rule.key()), value), false);
		return value ? 1 : 0;
	}
	private static int set(CommandSourceStack source, String name, boolean value) {
		var rule = Rule.byName(name);
		if (rule == null) return unknown(source, name);
		MLogRules.get(source.getServer()).set(rule, value);
		source.sendSuccess(() -> MLogLang.translatable("command.gamerule.set", Component.translatable(rule.key()), value), true);
		return value ? 1 : 0;
	}
	private static int unknown(CommandSourceStack source, String name) {
		source.sendFailure(MLogLang.translatable("command.gamerule.unknown", name));
		return 0;
	}
}
