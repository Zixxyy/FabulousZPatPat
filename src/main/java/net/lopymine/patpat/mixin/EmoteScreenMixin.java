package net.lopymine.patpat.mixin;

//? if >=1.21.11 {
import net.lopymine.patpat.emote.kiss.Kiss;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class EmoteScreenMixin {
	@Inject(method = /*? if >=26.1 {*/ /*"extractRenderStateWithTooltipAndSubtitles"*//*?} else {*/"renderWithTooltipAndSubtitles"/*?}*/,
			at = @At("TAIL"), require = 0)
	private void renderKissMarks(/*? if >=26.1 {*/ /*net.minecraft.client.gui.GuiGraphicsExtractor*//*?} else {*/net.minecraft.client.gui.GuiGraphics/*?}*/ graphics,
			int mouseX, int mouseY, float delta, CallbackInfo ci) {
		Kiss.render(graphics);
	}
}
//?}
