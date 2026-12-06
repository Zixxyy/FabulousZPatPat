package net.lopymine.patpat.emote.clap;

import net.lopymine.patpat.utils.TextUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class ClapPractice {
	private static boolean enabled;

	private ClapPractice() {}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void enable() {
		ClapPeer.cancel();
		enabled = true;
	}

	public static void disable() {
		if (enabled) {
			ClapClient.reset();
			enabled = false;
		}
	}

	public static void start() {
		ClapClient.begin(true);
	}

	public static void tick(LocalPlayer player, boolean down, long releaseElapsed) {
		long elapsed = releaseElapsed >= 0 ? releaseElapsed : ClapClient.elapsed();
		if (elapsed < 0) {
			return;
		}
		if (down && releaseElapsed < 0 && elapsed <= ClapTiming.CHARGE_MS + ClapTiming.RELEASE_GRACE_MS) {
			ClapClient.tick(player);
			return;
		}

		ClapClient.reset();
		long offset = elapsed - ClapTiming.CHARGE_MS;
		String timing = "%+d ms".formatted(offset);
		if (ClapPeer.validRelease(elapsed)) {
			var grade = ClapTiming.grade(elapsed, ClapTiming.CHARGE_MS);
			ClapClient.finish(player, null, grade);
			feedback("Tier " + (grade.ordinal() + 1) + "  ·  " + timing);
		} else {
			feedback("Too late  ·  " + timing);
		}
	}

	private static void feedback(String message) {
		Minecraft.getInstance().gui.setOverlayMessage(TextUtils.literal(message), false);
	}
}
