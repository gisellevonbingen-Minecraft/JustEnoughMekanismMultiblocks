package giselle.jei_mekanism_multiblocks.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class WidgetScreen extends Screen
{
	protected WidgetScreen(Component pTitle)
	{
		super(pTitle);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics)
	{
		super.extractRenderState(graphics);

		this.renderForeground(graphics);

		this.renderTooltip(graphics);
	}

	protected void renderForeground(GuiGraphicsExtractor pGuiGraphics)
	{

	}

	protected void renderTooltip(GuiGraphicsExtractor pGuiGraphics)
	{
		for (GuiEventListener widget : this.children())
		{
			if (widget instanceof ElementWidget)
			{
				((ElementWidget) widget).renderToolTip(pGuiGraphics);
			}

		}

	}

}
