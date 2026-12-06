package net.lopymine.patpat.emote.clap;

import net.lopymine.patpat.emote.clap.ClapTiming.Grade;
import net.lopymine.patpat.emote.EmoteOverlay;
import net.lopymine.patpat.utils.RLUtils;
import net.minecraft.resources.Identifier;
import net.lopymine.patpat.emote.EmoteSounds;
import net.lopymine.patpat.emote.EmoteVolume;
import net.lopymine.patpat.utils.SoundUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class ClapClient {
	private static long chargeAt = -1;
	private static boolean sound;
	private static int playedNote;
	private static final int LAST_NOTE = 6;
	private static final Identifier[] IMAGES = {
			RLUtils.modId("textures/emotes/clap/1.png"), RLUtils.modId("textures/emotes/clap/2.png"),
			RLUtils.modId("textures/emotes/clap/3.png"), RLUtils.modId("textures/emotes/clap/4.png")
	};
	private static Identifier image;
	private static long imageUntil;

	private ClapClient() {}

	public static long elapsed() {
		return chargeAt < 0 ? -1 : System.nanoTime() / 1_000_000 - chargeAt;
	}

	public static void begin(boolean playSound) {
		chargeAt = System.nanoTime() / 1_000_000;
		sound = playSound;
		playedNote = -1;
	}

	public static void reset() {
		chargeAt = -1;
		sound = false;
	}

	public static void tick(LocalPlayer player) {
		long elapsed = elapsed();
		if (elapsed < 0) {
			return;
		}
		int note = (int) Math.min(elapsed * LAST_NOTE / ClapTiming.CHARGE_MS, LAST_NOTE);
		if (note > playedNote) {
			playedNote = note;
			if (sound) {
				EmoteSounds.play(SoundUtils.getSoundEvent("clap/charge"), EmoteVolume.CLAP,
						null, 0.4F, 0.6F + note * 0.17F);
			}
			if (note == LAST_NOTE) {
				player.swing(InteractionHand.MAIN_HAND, false);
			}
		}
	}

	public static void finish(LocalPlayer player, Entity partner, Grade grade) {
		reset();
		player.swing(InteractionHand.MAIN_HAND, false);
		Minecraft minecraft = Minecraft.getInstance();
		ParticleOptions particle;
		int count;
		switch (grade) {
			case WEAK -> { particle = ParticleTypes.POOF; count = 5; }
			case GOOD -> { particle = ParticleTypes.CRIT; count = 10; }
			case GREAT -> { particle = ParticleTypes.HAPPY_VILLAGER; count = 16; }
			case LEGENDARY -> { particle = ParticleTypes.TOTEM_OF_UNDYING; count = 30; }
			default -> { return; }
		}

		preview(grade);
		if (partner == null || minecraft.level == null) {
			return;
		}
		Vec3 center = player.getEyePosition().lerp(partner.getEyePosition(), 0.5).add(0, -0.25, 0);
		var random = player.getRandom();
		for (int i = 0; i < count; i++) {
			minecraft.level.addParticle(particle, center.x, center.y, center.z,
					random.nextGaussian() * 0.14, random.nextGaussian() * 0.14, random.nextGaussian() * 0.14);
		}
	}

	public static void preview(Grade grade) {
		String name = grade.name().toLowerCase(java.util.Locale.ROOT);
		EmoteSounds.play(SoundUtils.getSoundEvent("clap/" + name), EmoteVolume.CLAP, null, 0.85F, 1F);
		image = IMAGES[grade.ordinal()];
		imageUntil = System.nanoTime() / 1_000_000 + 1500;
	}

	public static void clearImage() {
		image = null;
	}

	//? if >=1.20.1 {
	public static void render(net.minecraft.client.gui.GuiGraphics graphics) {
		long remaining = imageUntil - System.nanoTime() / 1_000_000;
		if (image == null || remaining <= 0) {
			return;
		}
		int size = Math.min(148, Math.min(graphics.guiWidth(), graphics.guiHeight()) * 2 / 3);
		EmoteOverlay.draw(graphics, image, (graphics.guiWidth() - size) / 2, (graphics.guiHeight() - size) / 2,
				size, 0, Math.min(1F, remaining / 180F));
	}
	//?}
}
