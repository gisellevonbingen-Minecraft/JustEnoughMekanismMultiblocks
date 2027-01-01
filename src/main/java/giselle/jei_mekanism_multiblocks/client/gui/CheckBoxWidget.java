package giselle.jei_mekanism_multiblocks.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import giselle.jei_mekanism_multiblocks.client.GuiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class CheckBoxWidget extends ButtonWidget
{
	private final List<Consumer<Boolean>> selectedChangedHandlers;
	private boolean selected;
	private boolean shadow;

	public CheckBoxWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage, boolean pSelected)
	{
		super(pX, pY, pWidth, pHeight, pMessage);
		this.selectedChangedHandlers = new ArrayList<>();
		this.selected = pSelected;
		this.setLabelTextColor(0x404040);
		this.shadow = false;
	}

	public void addSelectedChangedHandler(Consumer<Boolean> handler)
	{
		this.selectedChangedHandlers.add(handler);
	}

	@Override
	public void onPress()
	{
		this.setSelected(!this.isSelected());

		super.onPress();
	}

	public boolean isSelected()
	{
		return this.selected;
	}

	public void setSelected(boolean selected)
	{
		if (this.isSelected() != selected)
		{
			this.selected = selected;

			for (Consumer<Boolean> handler : this.selectedChangedHandlers)
			{
				handler.accept(selected);
			}

		}

	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics)
	{
		int checkerLength = this.height;
		pGuiGraphics.blit(GuiPipeline.TEXTURED, GuiHelper.WIDGETS_LOCATION, this.getX(), this.getY(), this.isHighlighted() ? 10.0F : 0.0F, this.selected ? 26.0F : 16.0F, checkerLength, checkerLength, 10, 10, 256, 256, ARGB.white(this.alpha));

		int j = getLabelTextColor();
		GuiHelper.drawScaledText(pGuiGraphics, this.getMessage(), this.getX() + checkerLength + 1, this.getY(), this.width - checkerLength - 1, ARGB.color(Mth.ceil(this.alpha * 255.0F), j), this.isShadow());
	}

	public boolean isShadow()
	{
		return this.shadow;
	}

	public void setShadow(boolean shadow)
	{
		this.shadow = shadow;
	}

}
