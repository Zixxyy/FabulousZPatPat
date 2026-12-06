package net.lopymine.patpat.emote;

import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

public final class EmoteSounds {
	private EmoteSounds() {}

	public static void play(SoundEvent sound, EmoteVolume channel, Entity source, float strength, float pitch) {
		Minecraft minecraft = Minecraft.getInstance();
		var config = PatPatClientConfig.getInstance().getSoundsConfig();
		float volume = strength * channel.multiplier() * config.getSoundsVolume();
		if (minecraft.level == null || !config.isSoundsEnabled() || volume <= 0) {
			return;
		}
		var samples = minecraft.getSoundManager().getSoundEvent(sound./*? if >=1.21.2 {*/location()/*?} else {*/ /*getLocation()*//*?}*/);
		if (samples == null || samples.getWeight() == 0) {
			return;
		}

		if (source == null) {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
		} else {
			minecraft.level.playLocalSound(source.getX(), source.getY(), source.getZ(), sound,
					SoundSource.PLAYERS, volume, pitch, false);
		}
	}
}
