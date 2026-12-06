package net.lopymine.patpat.mixin;

//? if >=1.20.1 {
import net.lopymine.patpat.emote.EmoteClient;
import net.lopymine.patpat.emote.clap.ClapClient;
import net.lopymine.patpat.emote.clap.ClapTiming;
import net.lopymine.patpat.emote.kiss.Kiss;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
//? if >=26.1 {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
*///?} else {
import net.minecraft.client.gui.GuiGraphics;
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public abstract class EmoteHudMixin {
	@Inject(method = /*? if >=26.1 {*/ /*"extractRenderState"*//*?} else {*/"render"/*?}*/, at = @At("TAIL"))
	private void renderEmotes(/*? if >=26.1 {*/ /*GuiGraphicsExtractor*//*?} else {*/GuiGraphics/*?}*/ graphics,
			/*? if >=1.21 {*/net.minecraft.client.DeltaTracker delta/*?} else {*/ /*float delta*//*?}*/, CallbackInfo ci) {
		//? if >=1.21.11 {
		if (Minecraft.getInstance().screen == null) {
			Kiss.render(graphics);
		}
		//?} else {
		/*Kiss.render(graphics);
		*///?}
		ClapClient.render(graphics);
		boolean clap = EmoteClient.charging();
		float progress = clap ? Math.min(1F, ClapClient.elapsed() / (float) ClapTiming.CHARGE_MS)
				: EmoteClient.kissProgress();
		if (progress < 0F) {
			return;
		}
		int left = graphics.guiWidth() / 2 - 25;
		int top = graphics.guiHeight() / 2 + 13;
		graphics.fill(left - 1, top - 1, left + 51, top + 4, 0xA0000000);
		graphics.fill(left, top, left + (int) (50 * progress), top + 3,
				clap ? (progress >= 1F ? 0xFF81EF8A : 0xFFFFCB60) : 0xFFFF789D);
	}
}
//?}
