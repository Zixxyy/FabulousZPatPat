package net.lopymine.patpat.emote.clap;

import java.util.UUID;
import net.lopymine.patpat.emote.EmotePeer;
import net.lopymine.patpat.emote.EmoteReach;
import net.lopymine.patpat.emote.EmotePeer.Action;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;

public final class ClapPeer {
	private static Session session;
	private static Invite invite;
	private static long nextStart;

	private ClapPeer() {}

	public static boolean start(LocalPlayer player, Player partner) {
		long now = now();
		if (session != null || now < nextStart) {
			return false;
		}
		nextStart = now + ClapTiming.START_WINDOW_MS;
		int token = player.getRandom().nextInt();
		if (!EmotePeer.send(Action.CLAP_START, partner.getId(), token, 0)) {
			return false;
		}
		session = new Session(partner.getId(), partner.getUUID(), token, now);
		if (invite != null && invite.partner.equals(partner.getUUID()) && now - invite.received <= ClapTiming.START_WINDOW_MS) {
			pair(player, invite.token);
		}
		return true;
	}

	public static void tick(LocalPlayer player, boolean down, long releaseElapsed) {
		Session current = session;
		if (current == null) {
			return;
		}
		long elapsed = releaseElapsed >= 0 ? releaseElapsed : ClapClient.elapsed();
		if (now() - current.started > ClapTiming.SESSION_TIMEOUT_MS) {
			cancel();
		} else if (current.localRelease < 0 && (!down || releaseElapsed >= 0)) {
			var partner = net.minecraft.client.Minecraft.getInstance().level.getEntity(current.entityId);
			if (!validRelease(elapsed) || !(partner instanceof Player other)
					|| !current.partner.equals(other.getUUID())
					|| !EmoteReach.contains(player, other) || !EmoteReach.contains(other, player)) {
				cancel();
				return;
			}
			current.localRelease = elapsed;
			EmotePeer.send(Action.CLAP_RELEASE, current.entityId, current.token, (int) elapsed);
			ClapClient.reset();
			finish(player);
		} else if (current.localRelease < 0) {
			var partner = net.minecraft.client.Minecraft.getInstance().level.getEntity(current.entityId);
			if (!(partner instanceof Player other) || !current.partner.equals(other.getUUID())
					|| !EmoteReach.contains(player, other) || !EmoteReach.contains(other, player)) {
				cancel();
			} else {
				ClapClient.tick(player);
			}
		}
	}

	public static void receive(LocalPlayer player, Player source, Action action, int token, int elapsed) {
		if (ClapPractice.isEnabled()) {
			return;
		}
		Session current = session;
		switch (action) {
			case CLAP_START -> {
				long now = now();
				if (current == null) {
					invite = new Invite(source.getUUID(), token, now);
				} else if (current.partner.equals(source.getUUID()) && !current.paired
						&& now - current.started <= ClapTiming.START_WINDOW_MS * 2) {
					pair(player, token);
				}
			}
			case CLAP_RELEASE -> {
				if (fromPartner(current, source, token) && current.remoteRelease < 0 && validRelease(elapsed)) {
					current.remoteRelease = elapsed;
					finish(player);
				}
			}
			case CLAP_CANCEL -> {
				if (fromPartner(current, source, token) || current != null && !current.paired
						&& current.partner.equals(source.getUUID())) {
					reset();
				}
				if (invite != null && invite.partner.equals(source.getUUID()) && invite.token == token) {
					invite = null;
				}
			}
			default -> { }
		}
	}

	private static boolean fromPartner(Session current, Player source, int token) {
		return current != null && current.paired && current.remoteToken == token
				&& current.partner.equals(source.getUUID());
	}

	private static void pair(LocalPlayer player, int token) {
		session.paired = true;
		session.remoteToken = token;
		invite = null;
		ClapClient.begin(player.getUUID().compareTo(session.partner) < 0);
	}

	static boolean validRelease(long elapsed) {
		return elapsed >= 0 && elapsed <= ClapTiming.CHARGE_MS + ClapTiming.RELEASE_GRACE_MS;
	}

	private static void finish(LocalPlayer player) {
		if (session.localRelease < 0 || session.remoteRelease < 0) {
			return;
		}
		var grade = ClapTiming.grade(session.localRelease, session.remoteRelease);
		var partner = net.minecraft.client.Minecraft.getInstance().level.getEntity(session.entityId);
		reset();
		ClapClient.finish(player, partner, grade);
	}

	public static void cancel() {
		if (session != null) {
			EmotePeer.send(Action.CLAP_CANCEL, session.entityId, session.token, 0);
		}
		reset();
	}

	public static void reset() {
		session = null;
		invite = null;
		ClapClient.reset();
	}

	private static long now() {
		return System.nanoTime() / 1_000_000;
	}

	private record Invite(UUID partner, int token, long received) {}

	private static final class Session {
		final int entityId;
		final UUID partner;
		final int token;
		final long started;
		boolean paired;
		int remoteToken;
		long localRelease = -1;
		long remoteRelease = -1;

		Session(int entityId, UUID partner, int token, long started) {
			this.entityId = entityId;
			this.partner = partner;
			this.token = token;
			this.started = started;
		}
	}
}
