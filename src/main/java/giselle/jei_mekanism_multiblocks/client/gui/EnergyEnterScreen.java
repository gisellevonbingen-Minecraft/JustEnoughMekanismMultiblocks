package giselle.jei_mekanism_multiblocks.client.gui;

import java.math.BigDecimal;
import java.util.function.LongConsumer;

import giselle.jei_mekanism_multiblocks.common.util.VolumeTextHelper;
import giselle.jei_mekanism_multiblocks.common.util.VolumeUnit;
import mekanism.common.MekanismLang;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class EnergyEnterScreen extends WidgetScreen
{
	private static final Component COMPONENT_ENTER = Component.translatable("text.jei_mekanism_multiblocks.enter");
	private static final Component COMPONENT_EXAMPLE = Component.translatable("text.jei_mekanism_multiblocks.example");
	private static final Component COMPONENT_EXAMPLES = Component.literal("1000, 100_000, 10.5K, 400MFE, 1.5GJ");

	private final LongConsumer doneHandler;

	private int boxWidth;
	private int boxHeight;
	private int boxX;
	private int boxY;
	private EditBox editBox;
	private String lastText;

	private long energy;

	private boolean energyChanged;
	private long lastEnergy;
	private Component displayText;

	public EnergyEnterScreen(Component title, LongConsumer doneHandler)
	{
		super(title);
		this.doneHandler = doneHandler;

		this.energy = 0L;
	}

	@Override
	public boolean isPauseScreen()
	{
		return false;
	}

	@Override
	protected void init()
	{
		super.init();

		this.boxWidth = 180;
		this.boxHeight = 120;

		this.boxX = (this.width - this.boxWidth) / 2;
		this.boxY = (this.height - this.boxHeight) / 2;

		this.editBox = new EditBox(this.font, this.boxX, this.boxY + this.font.lineHeight, this.boxWidth, 20, this.editBox, Component.empty());
		this.addRenderableWidget(this.editBox);
		this.setFocused(this.editBox);

		ButtonWidget doneButton = new ButtonWidget(this.editBox.getX() + this.editBox.getWidth() - 40, this.editBox.getY() + this.editBox.getHeight() + 2, 40, 20, COMPONENT_ENTER);
		doneButton.addPressHandler(_ -> this.onDone());
		this.addRenderableWidget(doneButton);
	}

	@Override
	public void tick()
	{
		super.tick();

		if (this.energyChanged)
		{
			this.energyChanged = false;
			this.editBox.setValue(Component.translatable("%s %s", BigDecimal.valueOf(this.energy).stripTrailingZeros().toPlainString(), MekanismLang.ENERGY_FORGE.translate()).getString());
			this.editBox.moveCursorToEnd(false);
			this.editBox.setHighlightPos(0);
		}

		this.updateEnergy();
	}

	private boolean updateEnergy()
	{
		String text = this.editBox.getValue();

		if (this.lastText != null && this.lastText.equals(text))
		{
			return false;
		}

		this.lastText = text;
		VolumeUnit volumeUnit = VolumeUnit.ONE;
		text = text.replaceAll("[\\s_]", "");

		for (VolumeUnit unit : VolumeUnit.values())
		{
			if (unit.getMultiplier() <= 0)
			{
				continue;
			}

			String shortName = unit.getShortName();

			if (text.length() < shortName.length())
			{
				continue;
			}

			String substring = text.substring(text.length() - shortName.length());

			if (substring.equalsIgnoreCase(shortName))
			{
				volumeUnit = unit;
				text = text.substring(0, text.length() - shortName.length());
				break;
			}

		}

		long parsedValue = 0L;

		try
		{
			double raw = Long.parseLong(text);
			parsedValue = (long) (raw * Math.pow(1000.0D, volumeUnit.getMultiplier()));
		}
		catch (Exception e)
		{
			parsedValue = 0L;
		}

		this.energy = parsedValue;
		return true;
	}

	@Override
	public void renderForeground(GuiGraphicsExtractor guiGraphics)
	{
		super.renderForeground(guiGraphics);

		if (this.displayText == null || this.lastEnergy != this.energy)
		{
			this.lastEnergy = this.energy;
			this.displayText = Component.translatable("=> %s", VolumeTextHelper.formatFE(this.energy));
		}

		int titleWidth = this.font.width(this.title);
		guiGraphics.text(this.font, this.title, this.editBox.getX() + (this.editBox.getWidth() - titleWidth) / 2, this.editBox.getY() - this.font.lineHeight - 4, 0xFFFFFFFF, true);

		int textX = this.editBox.getX();
		int textY = this.editBox.getY() + this.editBox.getHeight() + 2;
		guiGraphics.text(this.font, this.displayText, textX, textY, 0xFFFFFFFF, true);

		int exampleX = this.boxX;
		int exampleY = this.boxY + this.boxHeight - this.font.lineHeight * 2;
		guiGraphics.text(this.font, COMPONENT_EXAMPLE, exampleX, exampleY, 0xFFFFFFFF, true);
		guiGraphics.text(this.font, COMPONENT_EXAMPLES, exampleX + 5, exampleY + this.font.lineHeight, 0xFFFFFFFF, true);
	}

	protected void onDone()
	{
		if (this.doneHandler != null)
		{
			this.doneHandler.accept(this.energy);
		}

		this.onClose();
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		if (event.isConfirmation())
		{
			this.onDone();
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		if (event.isRightMouse())
		{
			if (this.editBox.isMouseOver(event.x(), event.y()))
			{
				this.editBox.setValue("");
				return true;
			}

		}

		return super.mouseClicked(event, doubleClick);
	}

	public void setEnergy(long energy)
	{
		this.energy = Math.max(0, energy);
		this.energyChanged = true;
	}

	public double getJules()
	{
		return this.energy;
	}

}
