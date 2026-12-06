package net.lopymine.patpat.emote;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class EmoteReach {
	private EmoteReach() {}

	public static boolean contains(Player player, LivingEntity target) {
		double reach = /*? if >=1.20.5 {*/player.entityInteractionRange()/*?} else {*/ /*player.isCreative() ? 5 : 3*//*?}*/;
		return player.isAlive() && !player.isSpectator() && target.isAlive() && !target.isSpectator()
				&& target.getBoundingBox().distanceToSqr(player.getEyePosition()) <= reach * reach
				&& player.hasLineOfSight(target);
	}
}
