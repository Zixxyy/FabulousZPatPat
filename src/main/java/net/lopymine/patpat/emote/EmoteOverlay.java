package net.lopymine.patpat.emote;

//? if >=1.20.1 {
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.Identifier;

public final class EmoteOverlay {
	private EmoteOverlay() {}

	public static void draw(GuiGraphics graphics, Identifier texture, int x, int y, int size, float angle, float opacity) {
		//? if >=1.21.6 {
		var pose = graphics.pose();
		pose.pushMatrix();
		pose.translate(x + size / 2F, y + size / 2F);
		pose.rotate((float) Math.toRadians(angle));
		int tint = ((int) (opacity * 255) << 24) | 0xFFFFFF;
		graphics.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, texture,
				-size / 2, -size / 2, 0F, 0F, size, size, size, size, tint);
		pose.popMatrix();
		//?} elif <=1.21.1 {
		/*var pose = graphics.pose();
		pose.pushPose();
		pose.translate(x + size / 2F, y + size / 2F, 0);
		pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(angle));
		com.mojang.blaze3d.systems.RenderSystem.enableBlend();
		com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1F, 1F, 1F, opacity);
		graphics.blit(texture, -size / 2, -size / 2, 0F, 0F, size, size, size, size);
		com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
		com.mojang.blaze3d.systems.RenderSystem.disableBlend();
		pose.popPose();
		*///?}
	}
}
//?}
