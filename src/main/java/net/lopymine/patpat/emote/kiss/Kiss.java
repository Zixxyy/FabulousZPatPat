package net.lopymine.patpat.emote.kiss;

import java.util.ArrayDeque;
import net.lopymine.patpat.emote.EmoteSounds;
import net.lopymine.patpat.emote.EmoteReach;
import net.lopymine.patpat.emote.EmoteVolume;
import net.lopymine.patpat.utils.RLUtils;
import net.lopymine.patpat.utils.SoundUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class Kiss {
	private static final int RANGE = 1;
	public static final long HOLD_MS = 3000;
	private static final long MARK_DURATION_MS = 8500;
	private static final float MARK_FADE_OUT_MS = 1100F;
	private static final int MAX_MARKS = 128;
	public static final net.minecraft.resources.Identifier MARK = RLUtils.modId("textures/emotes/kiss/mark.png");

	private static final ArrayDeque<Mark> marks = new ArrayDeque<>();

	private record Mark(long expiresAt, float x, float y, float angle) {}

	private Kiss() {}

	public static Player target(Player player) {
		Vec3 eye = player.getEyePosition();
		Vec3 end = eye.add(player.getLookAngle().scale(RANGE));
		Player target = null;
		double nearest = Double.POSITIVE_INFINITY;
		for (Player other : player./*? if >=1.20 {*/level()/*?} else {*/ /*level*//*?}*/.players()) {
			if (other == player || other.isSpectator() || other.isInvisible() || !other.isAlive() || !inRange(player, other)) {
				continue;
			}
			var hit = other.getBoundingBox().inflate(0.2).clip(eye, end);
			if (hit.isPresent() && hit.get().distanceToSqr(eye) < nearest && player.hasLineOfSight(other)) {
				nearest = hit.get().distanceToSqr(eye);
				target = other;
			}
		}
		return target;
	}

	public static boolean inRange(Player source, Player target) {
		return source.distanceToSqr(target) <= RANGE * RANGE && EmoteReach.contains(source, target);
	}

	public static void play(Entity source, boolean showMark) {
		play(source, showMark, 0);
	}

	public static void play(Entity source, boolean showMark, int sample) {
		String event = sample == 0 ? "kiss/kiss" : "kiss/sample_" + sample;
		EmoteSounds.play(SoundUtils.getSoundEvent(event), EmoteVolume.KISS, source, 0.8F, 1F);
		if (showMark) {
			var player = Minecraft.getInstance().player;
			if (player != null) {
				long now = now();
				removeExpiredMarks(now);
				if (marks.size() == MAX_MARKS) {
					marks.removeFirst();
				}
				var random = player.getRandom();
				marks.addLast(new Mark(now + MARK_DURATION_MS, random.nextFloat(), random.nextFloat(),
						(random.nextFloat() - 0.5F) * 55F));
			}
		}
	}

	public static long now() {
		return System.nanoTime() / 1_000_000;
	}

	public static void reset() {
		marks.clear();
	}

	private static void removeExpiredMarks(long now) {
		while (!marks.isEmpty() && marks.getFirst().expiresAt() <= now) {
			marks.removeFirst();
		}
	}

	//? if >=1.20.1 {
	public static void render(/*? if >=26.1 {*/ /*net.minecraft.client.gui.GuiGraphicsExtractor*//*?} else {*/net.minecraft.client.gui.GuiGraphics/*?}*/ graphics) {
		long now = now();
		removeExpiredMarks(now);
		if (marks.isEmpty()) {
			return;
		}

		//? if >=1.21.11 {
		graphics.nextStratum();
		//?}
		int size = Math.min(80, Math.min(graphics.guiWidth(), graphics.guiHeight()) / 3);
		for (Mark mark : marks) {
			long remaining = mark.expiresAt() - now;
			int left = (int) (mark.x() * (graphics.guiWidth() - size * 1.5F) + size * 0.25F);
			int top = (int) (mark.y() * (graphics.guiHeight() - size * 1.5F) + size * 0.25F);
			float opacity = Math.min(1F, Math.min(remaining / MARK_FADE_OUT_MS, (MARK_DURATION_MS - remaining) / 180F));
			net.lopymine.patpat.emote.EmoteOverlay.draw(graphics, MARK, left, top, size, mark.angle(), opacity);
		}
	}
	//?}
}
