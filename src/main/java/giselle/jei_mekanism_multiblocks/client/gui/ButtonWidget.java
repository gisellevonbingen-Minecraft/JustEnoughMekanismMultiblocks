package giselle.jei_mekanism_multiblocks.client.gui;

import java.util.ArrayList;
import java.util.List;

import giselle.jei_mekanism_multiblocks.client.GuiHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class ButtonWidget extends ElementWidget
{
	private final List<IPressHandler> pressHandlers;

	public ButtonWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage)
	{
		super(pX, pY, pWidth, pHeight, pMessage);
		this.pressHandlers = new ArrayList<>();
		this.playDownSound = true;
	}

	public void addPressHandler(IPressHandler handler)
	{
		this.pressHandlers.add(handler);
	}

	public void onPress()
	{
		for (IPressHandler handler : this.pressHandlers)
		{
			handler.onPress(this);
		}

	}

	@Override
	public void onClick(MouseButtonEvent pEvent, boolean pDoubleClick)
	{
		this.onPress();
	}

	@Override
	public boolean keyPressed(KeyEvent pEvent)
	{
		if (this.active && this.visible)
		{
			if (pEvent.isSelection())
			{
				this.playDownSound(Minecraft.getInstance().getSoundManager());
				this.onPress();
				return true;
			}

		}

		return false;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics)
	{
		GuiHelper.blitButton(pGuiGraphics, this.getX(), this.getY(), this.width, this.height, this.active, this.isHighlighted());

		int j = getLabelTextColor();
		GuiHelper.drawScaledText(pGuiGraphics, this.getMessage(), this.getX(), this.getY() + (this.height - 8) / 2, this.width, ARGB.color(Mth.ceil(this.alpha * 255.0F), j), true, TextAlignment.CENTER);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput)
	{
		this.defaultButtonNarrationText(pNarrationElementOutput);
	}

	public interface IPressHandler
	{
		void onPress(ButtonWidget pButton);
	}

}
