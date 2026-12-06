package net.lopymine.patpat.mixin;

//? if >=1.20.1 {
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.lopymine.patpat.emote.EmoteClient;
import net.lopymine.patpat.emote.clap.ClapClient;
import net.lopymine.patpat.emote.clap.ClapTiming;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class EmoteHandMixin {
	@Inject(method = "renderPlayerArm", at = @At("HEAD"))
	private void animateEmoteHand(PoseStack pose,
			/*? if >=1.21.9 {*/net.minecraft.client.renderer.SubmitNodeCollector/*?} else {*/ /*net.minecraft.client.renderer.MultiBufferSource*//*?}*/ buffers,
			int light, float equip, float swing, HumanoidArm arm, CallbackInfo ci) {
		float side = arm == HumanoidArm.RIGHT ? 1F : -1F;
		if (!EmoteClient.charging()) {
			float kiss = EmoteClient.kissProgress();
			if (kiss >= 0F) {
				float lift = kiss * kiss;
				pose.translate(-side * 0.14F * lift, 0.22F * lift, 0.08F * lift);
				pose.mulPose(Axis.XP.rotationDegrees(-24F * lift));
			}
			return;
		}
		float progress = Math.min(1F, ClapClient.elapsed() / (float) ClapTiming.CHARGE_MS);
		float raise = Math.min(1F, progress * 4F);
		pose.translate(-side * 0.19F * raise, 0.24F * raise, -0.07F * progress);
		pose.mulPose(Axis.ZP.rotationDegrees(side * (15F * raise + 18F * progress)));
		pose.mulPose(Axis.XP.rotationDegrees(-24F * progress));
	}
}
//?}
