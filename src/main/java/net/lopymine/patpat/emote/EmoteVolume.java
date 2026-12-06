package net.lopymine.patpat.emote;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Properties;
import net.lopymine.patpat.client.PatPatClient;
import net.lopymine.patpat.common.config.PatPatConfigManager;

public enum EmoteVolume {
	PAT, SAFE, KISS, CLAP;

	private static final Path FILE = PatPatConfigManager.CONFIG_PATH.resolve("zpat-volume.properties");
	private static final EnumMap<EmoteVolume, Integer> VALUES = load();

	public String key() {
		return name().toLowerCase(Locale.ROOT);
	}

	public float multiplier() {
		return VALUES.getOrDefault(this, 100) / 100F;
	}

	public static boolean set(EmoteVolume channel, int percent) {
		EnumMap<EmoteVolume, Integer> updated = new EnumMap<>(VALUES);
		for (EmoteVolume volume : values()) {
			if (channel == null || channel == volume) {
				updated.put(volume, percent);
			}
		}

		Properties properties = new Properties();
		updated.forEach((volume, value) -> properties.setProperty(volume.key(), value.toString()));
		try {
			Files.createDirectories(FILE.getParent());
			try (var output = Files.newOutputStream(FILE)) {
				properties.store(output, "Local volume for /zpat");
			}
		} catch (IOException e) {
			PatPatClient.LOGGER.error("Could not save /zpat volume", e);
			return false;
		}
		VALUES.putAll(updated);
		return true;
	}

	private static EnumMap<EmoteVolume, Integer> load() {
		EnumMap<EmoteVolume, Integer> values = new EnumMap<>(EmoteVolume.class);
		if (!Files.isRegularFile(FILE)) {
			return values;
		}

		Properties properties = new Properties();
		try (var input = Files.newInputStream(FILE)) {
			properties.load(input);
		} catch (IOException | IllegalArgumentException e) {
			PatPatClient.LOGGER.error("Could not read /zpat volume", e);
			return values;
		}

		for (EmoteVolume volume : values()) {
			try {
				int value = Integer.parseInt(properties.getProperty(volume.key(), "100"));
				values.put(volume, Math.max(0, Math.min(100, value)));
			} catch (NumberFormatException ignored) {
				// Keep the default for this channel.
			}
		}
		return values;
	}
}
