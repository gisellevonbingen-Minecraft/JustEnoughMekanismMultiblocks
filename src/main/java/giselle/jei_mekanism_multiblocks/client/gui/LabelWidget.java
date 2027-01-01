package giselle.jei_mekanism_multiblocks.client.gui;

import giselle.jei_mekanism_multiblocks.client.GuiHelper;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

public class LabelWidget extends ElementWidget
{
	private boolean shadow;
	private TextAlignment alignment;

	public LabelWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage)
	{
		this(pX, pY, pWidth, pHeight, pMessage, TextAlignment.CENTER);
	}

	public LabelWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage, TextAlignment alignment)
	{
		super(pX, pY, pWidth, pHeight, pMessage);
		this.shadow = true;
		this.alignment = alignment;
	}

	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics)
	{
		int color = ARGB.color(Mth.ceil(this.alpha * 255.0F), this.getLabelTextColor());
		Component message = this.getMessage();
		GuiHelper.drawScaledText(pGuiGraphics, message, this.getX(), this.getY(), this.width, color, this.isShadow(), this.getAlignment());
	}

	public boolean isShadow()
	{
		return this.shadow;
	}

	public void setShadow(boolean shadow)
	{
		this.shadow = shadow;
	}

	public TextAlignment getAlignment()
	{
		return this.alignment;
	}

	public void setAlignment(TextAlignment alignment)
	{
		if (alignment == null)
		{
			alignment = TextAlignment.CENTER;
		}

		this.alignment = alignment;
	}

}
