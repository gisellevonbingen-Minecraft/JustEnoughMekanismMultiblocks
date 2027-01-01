package giselle.jei_mekanism_multiblocks.client.jei;

import giselle.jei_mekanism_multiblocks.client.GuiHelper;
import giselle.jei_mekanism_multiblocks.client.gui.ListWidget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;

public class ListLineWidget extends ListWidget
{
	public boolean drawBG = false;
	public int bgColor = 0x00000000;

	public ListLineWidget(int pX, int pY, int pWidth, int pHeight, int itemHeight)
	{
		super(pX, pY, pWidth, pHeight, itemHeight);
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics)
	{
		if (this.drawBG)
		{
			GuiHelper.fillRectagle(pGuiGraphics, this.getX(), this.getY(), this.getWidth(), this.getHeight(), this.bgColor);
		}

		super.extractWidgetRenderState(pGuiGraphics);
	}

	@Override
	protected void onRenderItemBackground(AbstractWidget widget, GuiGraphicsExtractor pGuiGraphics)
	{
		super.onRenderItemBackground(widget, pGuiGraphics);

		if (widget.isVisible())
		{
			GuiHelper.fillRectagleBlack(pGuiGraphics, this.getX(), widget.getY() + widget.getHeight(), this.getWidth(), 1);
		}

	}

}
