package giselle.jei_mekanism_multiblocks.client.gui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.ibm.icu.text.DecimalFormat;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;

public abstract class SliderWithButtons<SLIDER extends SliderWidget> extends ElementWidget
{
	public static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("+#;-#");
	public static int SHIFT_DELTA = 5;
	public static int NORMAL_DELTA = 1;

	private String translationKey;

	private final SLIDER slider;
	private final Map<ButtonWidget, Integer> button2DirectionMap;
	private final ButtonWidget minusButton;
	private final ButtonWidget plusButton;

	public SliderWithButtons(int pX, int pY, int pWidth, int pHeight, String translationKey, SLIDER slider)
	{
		super(pX, pY, pWidth, pHeight);
		this.translationKey = translationKey;

		this.addChild(this.slider = slider);
		this.button2DirectionMap = new HashMap<>();
		this.minusButton = this.createAdjustButton(new StringTextComponent("-"), -1);
		this.plusButton = this.createAdjustButton(new StringTextComponent("+"), +1);

		this.updateMessage();
		this.onHeightChanged();
	}

	@Override
	protected void onTooltipMessageChanged()
	{
		super.onTooltipMessageChanged();

		this.getSlider().setTooltipMessage(this.getTooltipMessage());

		for (Entry<ButtonWidget, Integer> entry : this.button2DirectionMap.entrySet())
		{
			this.updateAdjustButtonTooltip(entry.getKey(), entry.getValue());
		}

	}

	protected abstract String getDisplayValue();

	protected void updateMessage()
	{
		this.getSlider().setMessage(new TranslationTextComponent(this.translationKey, this.getDisplayValue()));
	}

	private ButtonWidget createAdjustButton(ITextComponent message, int direction)
	{
		ButtonWidget button = new ButtonWidget(0, 0, 0, 0, message);
		this.updateAdjustButtonTooltip(button, direction);
		button.addPressHandler(b ->
		{
			int delta = Screen.hasShiftDown() ? SHIFT_DELTA : NORMAL_DELTA;
			this.onAdjustButtonPress(delta * direction);
		});
		this.button2DirectionMap.put(button, direction);
		this.addChild(button);
		return button;
	}

	private void updateAdjustButtonTooltip(ButtonWidget button, int direction)
	{
		List<ITextComponent> tooltip = new ArrayList<>();
		tooltip.addAll(this.getSlider().getTooltipMessage());
		tooltip.add(new TranslationTextComponent("text.jei_mekanism_multiblocks.tooltip.click_normal", DECIMAL_FORMAT.format(direction * NORMAL_DELTA)));
		tooltip.add(new TranslationTextComponent("text.jei_mekanism_multiblocks.tooltip.click_shift", DECIMAL_FORMAT.format(direction * SHIFT_DELTA)));
		button.setTooltipMessage(tooltip);
	}

	protected void onAdjustButtonPress(int delta)
	{

	}

	@Override
	protected void onWidthChanged()
	{
		super.onWidthChanged();

		this.updateChildrenBounds();
	}

	@Override
	protected void onHeightChanged()
	{
		super.onHeightChanged();

		int height = this.getHeight();

		SLIDER slider = this.getSlider();
		slider.setHeight(height);

		ButtonWidget minusButton = this.getMinusButton();
		minusButton.setWidth(height);
		minusButton.setHeight(height);

		ButtonWidget plusButton = this.getPlusButton();
		plusButton.setWidth(height);
		plusButton.setHeight(height);

		this.updateChildrenBounds();
	}

	protected void updateChildrenBounds()
	{
		ButtonWidget plusButton = this.getPlusButton();
		plusButton.setX(this.x + this.getWidth() - plusButton.getWidth());
		plusButton.setY(this.y);

		ButtonWidget minusButton = this.getMinusButton();
		minusButton.setX(plusButton.x - minusButton.getWidth());
		minusButton.setY(plusButton.y);

		SLIDER slider = this.getSlider();
		slider.setX(this.x);
		slider.setY(minusButton.y);
		slider.setWidth(minusButton.x - slider.x);
	}

	public void setTranslationKey(String translationKey)
	{
		this.translationKey = translationKey;
		this.updateMessage();
	}

	public String getTranslationKey()
	{
		return this.translationKey;
	}

	public ButtonWidget getMinusButton()
	{
		return this.minusButton;
	}

	public ButtonWidget getPlusButton()
	{
		return this.plusButton;
	}

	public SLIDER getSlider()
	{
		return this.slider;
	}

}
