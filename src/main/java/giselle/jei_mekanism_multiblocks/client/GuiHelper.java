package giselle.jei_mekanism_multiblocks.client;

import org.joml.Matrix3x2fStack;

import giselle.jei_mekanism_multiblocks.client.gui.TextAlignment;
import giselle.jei_mekanism_multiblocks.common.JEI_MekanismMultiblocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class GuiHelper
{
	public static final Identifier WIDGETS_LOCATION = JEI_MekanismMultiblocks.rl("textures/gui/widgets.png");

	public static void fillRectagleBlack(GuiGraphicsExtractor pGuiGraphics, int x, int y, int width, int height)
	{
		pGuiGraphics.fill(x, y, x + width, y + height, 0xFF000000);
	}

	public static void fillRectagle(GuiGraphicsExtractor pGuiGraphics, int x, int y, int width, int height, float r, float g, float b, float a)
	{
		int color = ARGB.colorFromFloat(a, r, g, b);
		fillRectagle(pGuiGraphics, x, y, width, height, color);
	}

	public static void fillRectagle(GuiGraphicsExtractor pGuiGraphics, int x, int y, int width, int height, int color)
	{
		pGuiGraphics.fill(x, y, x + width, y + height, color);
	}

	public static void drawScaledText(GuiGraphicsExtractor pGuiGraphics, Component text, float x, float y, float width, int color, boolean shadow)
	{
		drawScaledText(pGuiGraphics, text, x, y, width, color, shadow, TextAlignment.LEFT);
	}

	public static void drawScaledText(GuiGraphicsExtractor pGuiGraphics, Component text, float x, float y, float width, int color, boolean shadow, TextAlignment alignment)
	{
		Minecraft minecraft = Minecraft.getInstance();
		Font font = minecraft.font;
		int textWidth = font.width(text);
		float scale = Math.min(width / textWidth, 1.0F);
		Matrix3x2fStack pose = pGuiGraphics.pose();
		pose.pushMatrix();
		pose.scale(scale, scale);

		float scaledX = (x + (float) alignment.align(width, textWidth * scale)) / scale;
		float scaledY = y / scale + (1.0F - scale) * font.lineHeight;

		pGuiGraphics.text(font, text, (int) scaledX, (int) scaledY, color, shadow);

		pose.popMatrix();
	}

	public static void blitButton(GuiGraphicsExtractor pGuiGraphics, int x, int y, int width, int height, boolean active, boolean hovered)
	{
		int i = active ? hovered ? 2 : 1 : 0;
		GuiHelper.blit9Patch(pGuiGraphics, WIDGETS_LOCATION, x, y, width, height, i * 20, 52, 20, 20, 2, 2, 2, 2);
	}

	public static void blit9Patch(GuiGraphicsExtractor pGuiGraphics, Identifier pAtlasLocation, int x, int y, int width, int height, int textureX, int textureY, int textureW, int textureH, int uL, int vT, int uR, int vB)
	{
		blit9Patch(pGuiGraphics, pAtlasLocation, x, y, width, height, textureX, textureY, textureW, textureH, uL, vT, uR, vB, 256, 256);
	}

	public static void blit9Patch(GuiGraphicsExtractor pGuiGraphics, Identifier pAtlasLocation, int x, int y, int width, int height, int textureX, int textureY, int textureW, int textureH, int uL, int vT, int uR, int vB, int textureWidth, int textureHeight)
	{
		uL = Math.min(uL, width / 2);
		uR = Math.min(uR, width / 2);
		vT = Math.min(vT, height / 2);
		vB = Math.min(vB, height / 2);

		int inL = x + uL;
		int inR = x + width - uR;
		int inT = y + vT;
		int inB = y + height - vB;
		int inW = width - uL - uR;
		int inH = height - vT - vB;

		int textureInL = textureX + uL;
		int textureInR = textureX + textureW - uR;
		int textureInT = textureY + vT;
		int textureInB = textureY + textureH - vB;
		int textureInW = textureInR - textureInL;
		int textureInH = textureInB - textureInT;

		// Left - Top
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, x, y, textureX, textureY, uL, vT, uL, vT, textureWidth, textureHeight);
		// Right - Top
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, inR, y, textureInR, textureY, uR, vT, uR, vT, textureWidth, textureHeight);
		// Left - Bottom
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, x, inB, textureX, textureInB, uL, vB, uL, vB, textureWidth, textureHeight);
		// Right - Bottom
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, inR, inB, textureInR, textureInB, uR, vB, uR, vB, textureWidth, textureHeight);

		// Top
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, inL, y, textureInL, textureY, inW, vT, textureInW, vT, textureWidth, textureHeight);
		// Right
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, inR, inT, textureInR, textureInT, uR, inH, uR, textureInH, textureWidth, textureHeight);
		// Bottom
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, inL, inB, textureInL, textureInB, inW, vB, textureInW, vB, textureWidth, textureHeight);
		// Left
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, x, inT, textureX, textureInT, uL, inH, uL, textureInH, textureWidth, textureHeight);

		// Inner
		pGuiGraphics.blit(GuiPipeline.TEXTURED, pAtlasLocation, inL, inT, textureInL, textureInT, inW, inH, textureInW, textureInH, textureWidth, textureHeight);
	}

	private GuiHelper()
	{

	}

}
