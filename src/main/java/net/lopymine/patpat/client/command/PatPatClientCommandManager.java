//~ client_fabric_commands

package net.lopymine.patpat.client.command;

import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.lopymine.patpat.emote.EmoteVolume;
import net.lopymine.patpat.emote.clap.ClapClient;
import net.lopymine.patpat.emote.clap.ClapPractice;
import net.lopymine.patpat.emote.clap.ClapTiming.Grade;
import net.lopymine.patpat.emote.kiss.Kiss;
import net.minecraft.client.Minecraft;
import net.lopymine.patpat.extension.ClientCommandExtension;
import com.mojang.brigadier.builder.*;
import lombok.experimental.ExtensionMethod;

import net.lopymine.patpat.*;
import net.lopymine.patpat.client.command.ignore.PatPatClientIgnoreCommand;
import net.lopymine.patpat.client.command.info.PatPatClientInfoCommand;
import net.lopymine.patpat.client.command.list.*;
import net.lopymine.patpat.client.command.mod.PatPatClientModEnableCommand;
import net.lopymine.patpat.entrypoint.ClientMultiLoader;
import net.lopymine.patpat.extension.TextExtension;
import net.lopymine.patpat.logger.PatLogger;
//? if forge || neoforge {
/*import net.minecraft.commands.FabricClientCommandSource;
*///?} else {
//? if <1.19 {
/*import net.fabricmc.fabric.api.client.command.v1.FabricClientCommandSource;
*///?} else {
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
 //?}
//?}

@ExtensionMethod(TextExtension.class)
public class PatPatClientCommandManager {

	private PatPatClientCommandManager() {
		throw new IllegalStateException("Manager class");
	}

	public static final PatLogger LOGGER = PatPat.LOGGER.extend("CommandManager");

	public static void register() {
		ClientMultiLoader.getInstance().registerClientCommands((dispatcher) -> {
			var zpat = literal("zpat").then(volumeCommand("all", null)).then(previewCommand()).then(practiceCommand());
			for (EmoteVolume volume : EmoteVolume.values()) {
				zpat.then(volumeCommand(volume.key(), volume));
			}
			dispatcher.register(zpat);
			dispatcher.register(literal("patpat-client")
					.then(PatPatClientListCommand.get())
					.then(PatPatClientModEnableCommand.getOff())
					.then(PatPatClientModEnableCommand.getOn())
					.then(PatPatClientInfoCommand.get())
					.then(PatPatClientIgnoreCommand.get())
			);
		});
	}

	private static boolean hasOperatorPermission() {
		var player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}
		//? if >=1.21.11 {
		return player.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
		//?} else {
		/*return player.hasPermissions(2);
		*///?}
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> practiceCommand() {
		return literal("practice").requires(source -> hasOperatorPermission())
				.then(literal("clap").executes(context -> {
					if (!Minecraft.getInstance().hasSingleplayerServer()) {
						ClientCommandExtension.sendMsg(context, "Clap practice is available in singleplayer.");
						return 0;
					}
					ClapPractice.enable();
					ClientCommandExtension.sendMsg(context, "Hold Ctrl + Shift + RMB with an empty hand. Release when the bar turns green.");
					return 1;
				}))
				.then(literal("off").executes(context -> {
					ClapPractice.disable();
					ClientCommandExtension.sendMsg(context, "Clap practice off.");
					return 1;
				}));
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> kissPreview(String side, boolean showMark) {
		return literal(side).then(argument("sample", IntegerArgumentType.integer(1, 2)).executes(context -> {
			Kiss.play(null, showMark, IntegerArgumentType.getInteger(context, "sample"));
			return 1;
		}));
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> previewCommand() {
		return literal("preview").requires(source -> hasOperatorPermission())
				.then(literal("kiss").executes(context -> {
					Kiss.play(null, true);
					return 1;
				}).then(kissPreview("send", false)).then(kissPreview("receive", true)))
				.then(literal("clap").then(argument("tier", IntegerArgumentType.integer(1, 4)).executes(context -> {
					var player = Minecraft.getInstance().player;
					if (player == null) {
						return 0;
					}
					int tier = IntegerArgumentType.getInteger(context, "tier");
					ClapClient.preview(Grade.values()[tier - 1]);
					return 1;
				})));
	}

	private static LiteralArgumentBuilder<FabricClientCommandSource> volumeCommand(String name, EmoteVolume channel) {
		return literal(name).then(argument("volume", IntegerArgumentType.integer(0, 100)).executes(context -> {
			int volume = IntegerArgumentType.getInteger(context, "volume");
			boolean saved = EmoteVolume.set(channel, volume);
			ClientCommandExtension.sendMsg(context, saved
					? "ZPat " + name + " volume set to " + volume + "%" : "Could not save ZPat volume");
			return saved ? 1 : 0;
		}));
	}

	public static LiteralArgumentBuilder<FabricClientCommandSource> literal(String name) {
		return LiteralArgumentBuilder.literal(name);
	}

	public static <T> RequiredArgumentBuilder<FabricClientCommandSource, T> argument(String name, ArgumentType<T> type) {
		return RequiredArgumentBuilder.argument(name, type);
	}
}
