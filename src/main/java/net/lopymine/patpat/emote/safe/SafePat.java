package net.lopymine.patpat.emote.safe;

import net.lopymine.patpat.client.config.resourcepack.PlayerConfig;
import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.emote.EmoteSounds;
import net.lopymine.patpat.emote.EmoteVolume;
import net.lopymine.patpat.utils.SoundUtils;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public final class SafePat {
	public static final int DELAY_TICKS = 2;
	public static final int COOLDOWN_TICKS = 6;

	private SafePat() {}

	public static void play(Entity actor, LivingEntity target) {
		PatPatClientManager.pat(target, PlayerConfig.of(actor.getName().getString(), actor.getUUID()));
		EmoteSounds.play(SoundUtils.getSoundEvent("safe/pat"), EmoteVolume.SAFE, target, 0.23F, 0.85F);
	}
}
