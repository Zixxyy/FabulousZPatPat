package net.lopymine.patpat.emote;

import java.nio.ByteBuffer;
import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.packet.PatPatClientPacketManager;
import net.lopymine.patpat.client.packet.PatPatClientProxLibPacketManager;
import net.lopymine.patpat.client.packet.PatPatClientProxLibPacketRateLimitManager;
import net.lopymine.patpat.compat.LoadedMods;
import net.lopymine.patpat.emote.clap.ClapPeer;
import net.lopymine.patpat.emote.kiss.Kiss;
import net.lopymine.patpat.emote.safe.SafePat;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

//? if proxlib {
import me.enderkill98.proxlib.ProxPacketIdentifier;
import me.enderkill98.proxlib.client.ProxLib;
//?}

public final class EmotePeer {
	public enum Action {
		PAT(5), SAFE(5), KISS(5), CLAP_START(9), CLAP_RELEASE(11), CLAP_CANCEL(9);

		final int size;

		Action(int size) {
			this.size = size;
		}
	}

	private static final Action[] ACTIONS = Action.values();
	private static final int MAX_RECEIVED_EFFECTS_PER_SECOND = 16;
	private static long effectWindowStart = Kiss.now();
	private static int effectsReceived;
	//? if proxlib {
	private static final ProxPacketIdentifier CHANNEL =
			ProxPacketIdentifier.of(PatPatClientProxLibPacketManager.PAT_PAT_PACKETS_ID, 1);
	//?}

	private EmotePeer() {}

	public static void register() {
		//? if proxlib {
		if (LoadedMods.PROX_LIB_MOD_LOADED) {
			ProxLib.addHandlerFor(CHANNEL, (source, id, data) -> receive(source, data));
		}
		//?}
	}

	public static void pat(Action action, int target) {
		send(action, target, 0, 0);
	}

	public static boolean send(Action action, int target, int token, int elapsed) {
		//? if proxlib {
		var minecraft = Minecraft.getInstance();
		if (!PatPatClientProxLibPacketRateLimitManager.isLimitExceeded()
				&& LoadedMods.PROX_LIB_MOD_LOADED && minecraft.getConnection() != null
				&& minecraft.player != null && minecraft.level != null && minecraft.level.players().size() > 1) {
			ByteBuffer packet = ByteBuffer.allocate(action.size).put((byte) action.ordinal()).putInt(target);
			if (action.size >= 9) {
				packet.putInt(token);
			}
			if (action == Action.CLAP_RELEASE) {
				packet.putShort((short) elapsed);
			}
			PatPatClientProxLibPacketRateLimitManager.countPacket();
			return ProxLib.sendPacket(minecraft, CHANNEL, packet.array()) > 0;
		}
		//?}
		return false;
	}

	private static boolean allowEffect() {
		long now = Kiss.now();
		if (now - effectWindowStart >= 1000) {
			effectWindowStart = now;
			effectsReceived = 0;
		}
		if (effectsReceived >= MAX_RECEIVED_EFFECTS_PER_SECOND) {
			return false;
		}
		effectsReceived++;
		return true;
	}

	private static void receive(Player source, byte[] data) {
		Minecraft minecraft = Minecraft.getInstance();
		var local = minecraft.player;
		var level = minecraft.level;
		if (data.length < 5 || data.length > 11 || local == null || level == null || source == local || !source.isAlive()
				|| source.isSpectator() || level.getEntity(source.getId()) != source
				|| !PatPatClientConfig.getInstance().getMainConfig().isModEnabled()
				|| PatPatClientPacketManager.isBlocked(source.getUUID())) {
			return;
		}
		ByteBuffer packet = ByteBuffer.wrap(data);
		int actionId = Byte.toUnsignedInt(packet.get());
		if (actionId >= ACTIONS.length) {
			return;
		}
		Action action = ACTIONS[actionId];
		if (data.length != action.size) {
			return;
		}

		int targetId = packet.getInt();
		switch (action) {
			case PAT, SAFE -> {
				var target = level.getEntity(targetId);
				if (!(target instanceof LivingEntity living) || !EmoteReach.contains(source, living)
						|| target == local && !PatPatClientConfig.getInstance().getMultiPlayerConfig().isPatMeEnabled()
						|| !allowEffect()) {
					return;
				}
				if (action == Action.SAFE) {
					SafePat.play(source, living);
				} else {
					PatPatClientPacketManager.handlePatting(
							new net.lopymine.patpat.packet.s2c.PatEntityS2CPacketV2(targetId, source.getId()), false);
				}
			}
			case KISS -> {
				if (targetId == local.getId() && Kiss.inRange(source, local) && allowEffect()) {
					Kiss.play(source, true);
				}
			}
			case CLAP_START, CLAP_RELEASE, CLAP_CANCEL -> {
				if (targetId == local.getId() && EmoteReach.contains(source, local) && EmoteReach.contains(local, source)) {
					int token = packet.getInt();
					int elapsed = action == Action.CLAP_RELEASE ? Short.toUnsignedInt(packet.getShort()) : 0;
					ClapPeer.receive(local, source, action, token, elapsed);
				}
			}
		}
	}
}
