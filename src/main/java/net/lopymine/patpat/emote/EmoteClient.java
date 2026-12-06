package net.lopymine.patpat.emote;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashSet;
import java.util.Set;
import net.lopymine.patpat.client.keybinding.KeybindingCombination;
import net.lopymine.patpat.client.config.PatPatClientConfig;
import net.lopymine.patpat.client.keybinding.PatPatClientKeybindingManager;
import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.client.packet.PatPatClientPacketManager;
import net.lopymine.patpat.client.config.PatPatClientStatsConfig;
import net.lopymine.patpat.emote.EmotePeer.Action;
import net.lopymine.patpat.emote.clap.ClapClient;
import net.lopymine.patpat.emote.clap.ClapPeer;
import net.lopymine.patpat.emote.clap.ClapPractice;
import net.lopymine.patpat.emote.kiss.Kiss;
import net.lopymine.patpat.emote.safe.SafePat;
import net.lopymine.patpat.entrypoint.ClientMultiLoader;
import net.lopymine.patpat.mixin.KeyMappingAccessor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

public final class EmoteClient {
	private enum Combo { NONE, SAFE, PAT, CLAP }

	private static final Set<Integer> MODIFIERS_DOWN = new HashSet<>();
	private static boolean rightMouseDown;
	private static boolean clapInputHeld;
	private static KeyMapping safeKey;
	private static KeyMapping clapKey;
	private static KeyMapping kissKey;
	private static int safeTarget = -1;
	private static int safeDelay;
	private static int safeCooldown;
	private static long kissSince = -1;
	private static int kissTarget;
	private static boolean kissDone;
	private static boolean clapWasDown;
	private static long clapRelease = -1;
	private static Object world;

	private EmoteClient() {}

	public static void registerKeys() {
		kissKey = registerKey("Kiss", GLFW.GLFW_KEY_SEMICOLON);
		safeKey = registerKey("Gentle pat", GLFW.GLFW_KEY_UNKNOWN);
		clapKey = registerKey("High five", GLFW.GLFW_KEY_UNKNOWN);
		EmotePeer.register();
	}

	private static KeyMapping registerKey(String name, int keyCode) {
		var binding = new KeyMapping(name, keyCode,
				/*? if >=1.21.9 {*/PatPatClientKeybindingManager.CATEGORY/*?} else {*/ /*"PatPat"*//*?}*/);
		ClientMultiLoader.getInstance().registerKeybinding(binding);
		return binding;
	}

	private static boolean matches(KeyMapping binding, InputConstants.Key key) {
		return binding != null && !binding.isUnbound()
				&& ((KeyMappingAccessor) binding).getKeyMappingKey().equals(key);
	}

	private static boolean isDown(KeyMapping binding) {
		return binding != null && binding.isDown();
	}

	private static boolean isUnbound(KeyMapping binding) {
		return binding == null || binding.isUnbound();
	}

	public static void onKeyAction(InputConstants.Key input, boolean pressed) {
		boolean wasClapping = clapWasDown && heldCombo() == Combo.CLAP;
		if (matches(safeKey, input)) {
			safeKey.setDown(pressed);
		}
		if (matches(clapKey, input)) {
			clapKey.setDown(pressed);
		}
		if (matches(kissKey, input)) {
			kissKey.setDown(pressed);
		}
		int code = input.getValue();
		if (input.getType() == InputConstants.Type.MOUSE && code == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			rightMouseDown = pressed;
		} else if (input.getType() == InputConstants.Type.KEYSYM && KeybindingCombination.isAttributeKey(code)) {
			if (pressed) {
				MODIFIERS_DOWN.add(code);
			} else {
				MODIFIERS_DOWN.remove(code);
			}
		}
		if (heldCombo() != Combo.CLAP) {
			clapInputHeld = false;
			if (wasClapping && clapRelease < 0) {
				clapRelease = ClapClient.elapsed();
			}
		}
	}

	public static void releaseKeys() {
		rightMouseDown = false;
		clapInputHeld = false;
		MODIFIERS_DOWN.clear();
		for (KeyMapping binding : new KeyMapping[]{safeKey, clapKey, kissKey}) {
			if (binding != null) {
				binding.setDown(false);
			}
		}
	}

	private static boolean key(int left, int right) {
		return MODIFIERS_DOWN.contains(left) || MODIFIERS_DOWN.contains(right);
	}

	private static Combo combo() {
		if (!key(GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT)) {
			return Combo.NONE;
		}
		boolean control = key(GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL);
		boolean alt = key(GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT);
		if (control && alt) {
			return Combo.NONE;
		}
		if (control) {
			return isUnbound(clapKey) ? Combo.CLAP : Combo.NONE;
		}
		return alt ? Combo.PAT : isUnbound(safeKey) ? Combo.SAFE : Combo.NONE;
	}

	private static Combo heldCombo() {
		if (isDown(clapKey)) {
			return Combo.CLAP;
		}
		if (isDown(safeKey)) {
			return Combo.SAFE;
		}
		return rightMouseDown ? combo() : Combo.NONE;
	}

	public static boolean normalPatDown() {
		if (!active(Minecraft.getInstance())) {
			return false;
		}
		var binding = PatPatClientKeybindingManager.getPatKeybinding();
		if (binding == null) {
			return false;
		}
		Combo held = heldCombo();
		return binding.isDefault() ? held == Combo.PAT : held == Combo.NONE && binding.isDown();
	}

	private static boolean active(Minecraft minecraft) {
		return minecraft.player != null && minecraft.level != null && minecraft.screen == null
				&& minecraft.isWindowActive() && !minecraft.isPaused() && minecraft.player.isAlive()
				&& !minecraft.player.isSpectator() && PatPatClientConfig.getInstance().getMainConfig().isModEnabled();
	}

	public static boolean consumesClick(InputConstants.Key input) {
		Minecraft minecraft = Minecraft.getInstance();
		if (!active(minecraft)) {
			return false;
		}
		if (matches(kissKey, input) && Kiss.target(minecraft.player) != null) {
			return true;
		}
		Combo combo;
		if (matches(clapKey, input)) {
			combo = Combo.CLAP;
		} else if (matches(safeKey, input)) {
			combo = Combo.SAFE;
		} else if (input.getType() == InputConstants.Type.MOUSE && input.getValue() == GLFW.GLFW_MOUSE_BUTTON_RIGHT) {
			combo = combo();
		} else {
			return false;
		}
		if (combo == Combo.NONE || combo == Combo.PAT && !normalPatDown()) {
			return false;
		}
		if (combo == Combo.CLAP && (clapInputHeld || ClapPractice.isEnabled())) {
			return true;
		}
		LivingEntity target = PatPatClientManager.getPatEntityFromHitResult();
		return combo == Combo.CLAP ? target instanceof Player : target != null;
	}

	public static void tick() {
		Minecraft minecraft = Minecraft.getInstance();
		if (world != minecraft.level) {
			ClapPractice.disable();
			resetInput();
			safeCooldown = 0;
			Kiss.reset();
			ClapClient.clearImage();
			world = minecraft.level;
		}
		if (safeCooldown > 0) {
			safeCooldown--;
		}
		if (!active(minecraft)) {
			ClapPeer.cancel();
			resetInput();
			return;
		}

		LocalPlayer player = minecraft.player;
		Combo held = heldCombo();
		LivingEntity target = held == Combo.SAFE || held == Combo.CLAP
				? PatPatClientManager.getPatEntityFromHitResult() : null;
		if (target != null && rightMouseDown && combo() == held) {
			minecraft.options.keyUse.setDown(false);
			minecraft.options.keyUse.clickCount = 0;
		}
		tickSafe(player, held == Combo.SAFE && !clapInputHeld ? target : null);
		tickKiss(player);
		tickClap(player, held == Combo.CLAP, target);
	}

	private static void tickSafe(LocalPlayer player, LivingEntity target) {
		if (target == null || safeCooldown > 0) {
			safeTarget = -1;
			return;
		}
		if (safeTarget != target.getId()) {
			safeTarget = target.getId();
			safeDelay = SafePat.DELAY_TICKS;
			return;
		}
		if (--safeDelay == 0) {
			SafePat.play(player, target);
			player.swing(InteractionHand.MAIN_HAND, false);
			PatPatClientStatsConfig.getInstance().count(target);
			EmotePeer.pat(Action.SAFE, safeTarget);
			safeCooldown = SafePat.COOLDOWN_TICKS;
			safeTarget = -1;
		}
	}

	private static void tickKiss(LocalPlayer player) {
		if (kissKey == null || !kissKey.isDown()) {
			kissSince = -1;
			kissDone = false;
			return;
		}
		if (kissDone) {
			return;
		}

		Player aimed = Kiss.target(player);
		if (aimed == null) {
			kissSince = -1;
			return;
		}
		int target = aimed.getId();
		long now = Kiss.now();
		if (kissSince < 0 || target != kissTarget) {
			kissTarget = target;
			kissSince = now;
		} else if (now - kissSince >= Kiss.HOLD_MS) {
			kissDone = true;
			player.swing(InteractionHand.MAIN_HAND, false);
			Kiss.play(null, false);
			EmotePeer.send(Action.KISS, target, 0, 0);
		}
	}

	private static void tickClap(LocalPlayer player, boolean down, LivingEntity target) {
		if (ClapPractice.isEnabled()) {
			if (down && !clapWasDown && player.getMainHandItem().isEmpty()) {
				ClapPractice.start();
				clapInputHeld = true;
			}
			ClapPractice.tick(player, down, clapRelease);
		} else {
			Player partner = target instanceof Player other ? other : null;
			if (down && !clapWasDown && partner != null && EmoteReach.contains(partner, player)
					&& !PatPatClientPacketManager.isBlocked(partner.getUUID())) {
				clapInputHeld |= ClapPeer.start(player, partner);
			}
			ClapPeer.tick(player, down, clapRelease);
		}
		clapWasDown = down;
		clapRelease = -1;
	}

	public static float kissProgress() {
		if (kissSince < 0 || kissDone || kissKey == null || !kissKey.isDown()) {
			return -1F;
		}
		return Math.min(1F, (Kiss.now() - kissSince) / (float) Kiss.HOLD_MS);
	}

	public static boolean charging() {
		return ClapClient.elapsed() >= 0;
	}

	private static void resetInput() {
		safeTarget = -1;
		kissSince = -1;
		kissDone = false;
		clapWasDown = false;
		clapRelease = -1;
		ClapPeer.reset();
	}
}
