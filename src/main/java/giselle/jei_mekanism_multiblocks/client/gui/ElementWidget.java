package giselle.jei_mekanism_multiblocks.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableList;

import giselle.jei_mekanism_multiblocks.client.GuiHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;

public class ElementWidget extends AbstractWidget
{
	private final List<AbstractWidget> children;
	private final List<AbstractWidget> unmodifiableChildren;

	private ElementWidget parent;
	private List<Component> tooltipMessage;

	private AbstractWidget focused;

	protected boolean playDownSound;

	public ElementWidget(int pX, int pY, int pWidth, int pHeight)
	{
		this(pX, pY, pWidth, pHeight, Component.empty());
	}

	public ElementWidget(int pX, int pY, int pWidth, int pHeight, Component pMessage)
	{
		super(pX, pY, pWidth, pHeight, pMessage);

		this.children = new ArrayList<>();
		this.unmodifiableChildren = Collections.unmodifiableList(this.children);

		this.tooltipMessage = Collections.emptyList();
	}

	@Override
	public void visitWidgets(Consumer<AbstractWidget> consumer)
	{
		super.visitWidgets(consumer);
		this.getChildren().forEach(consumer);
	}

	public boolean contains(AbstractWidget widget)
	{
		return this.children.contains(widget);
	}

	public AbstractWidget getChildUnderMouse(double pMouseX, double pMouseY)
	{
		for (AbstractWidget widget : this.getChildren())
		{
			if (widget.isMouseOver(pMouseX, pMouseY))
			{
				return widget;
			}

		}

		return null;
	}

	public List<Component> getTooltip(double pMouseX, double pMouseY)
	{
		if (this.isMouseOver(pMouseX, pMouseY))
		{
			for (AbstractWidget widget : this.getChildren())
			{
				if (widget.isMouseOver(pMouseX, pMouseY))
				{
					if (widget instanceof ElementWidget elementWidget)
					{
						List<Component> tooltip = elementWidget.getTooltip(pMouseX, pMouseY);

						if (tooltip.size() > 0)
						{
							return tooltip;
						}

					}

				}

			}

			return this.getTooltipMessage();
		}

		return Collections.emptyList();
	}

	public List<AbstractWidget> getChildren()
	{
		return this.unmodifiableChildren;
	}

	public <WIDGET extends AbstractWidget> WIDGET addChild(WIDGET widget)
	{
		if (widget instanceof ElementWidget elementWidget)
		{
			if (elementWidget.getParent() != null)
			{
				throw new IllegalStateException("Widget already has a parent. Remove it before adding it again.");
			}

		}

		this.children.add(widget);
		this.onChildAdded(widget);
		return widget;
	}

	public boolean removeChild(AbstractWidget widget)
	{
		if (this.children.remove(widget))
		{
			this.onChildRemoved(widget);
			return true;
		}
		else
		{
			return false;
		}

	}

	protected void onChildAdded(AbstractWidget widget)
	{
		if (widget instanceof ElementWidget elementWidget)
		{
			elementWidget.onParentChanged(this);
		}

	}

	protected void onChildRemoved(AbstractWidget widget)
	{
		if (widget instanceof ElementWidget elementWidget)
		{
			elementWidget.onParentChanged(null);
		}

		if (this.getFocused() == widget)
		{
			this.focused = null;
		}

	}

	public void clearChildren()
	{
		new ArrayList<>(this.getChildren()).forEach(this::removeChild);
	}

	public AbstractWidget getFocused()
	{
		return this.focused;
	}

	public Rect2i getBounds()
	{
		return new Rect2i(this.getX(), this.getY(), this.getWidth(), this.getHeight());
	}

	@Override
	public void setX(int value)
	{
		int delta = value - this.getX();
		super.setX(value);

		if (delta != 0)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				widget.setX(widget.getX() + delta);
			}

		}

	}

	@Override
	public void setY(int value)
	{
		int delta = value - this.getY();
		super.setY(value);

		if (delta != 0)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				widget.setY(widget.getY() + delta);
			}

		}

	}

	@Override
	public void setWidth(int value)
	{
		int prev = this.getWidth();
		super.setWidth(value);
		int next = this.getWidth();

		if (prev != next)
		{
			this.onWidthChanged();
		}

	}

	protected void onWidthChanged()
	{
		this.onSizeChanged();
	}

	@Override
	public void setHeight(int value)
	{
		int prev = this.getHeight();
		super.setHeight(value);
		int next = this.getHeight();

		if (prev != next)
		{
			this.onHeightChanged();
		}

	}

	protected void onHeightChanged()
	{
		this.onSizeChanged();
	}

	protected void onSizeChanged()
	{

	}

	@Override
	public void render(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{
		super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTicks);

		if (this.visible)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				this.onRenderWidgetBackground(widget, pGuiGraphics, pMouseX, pMouseY, pPartialTicks);
			}

			for (AbstractWidget widget : this.getChildren())
			{
				this.onRenderWidgetForeground(widget, pGuiGraphics, pMouseX, pMouseY, pPartialTicks);
			}

		}

	}

	protected void onRenderWidgetBackground(AbstractWidget widget, GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{

	}

	protected void onRenderWidgetForeground(AbstractWidget widget, GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{
		widget.render(pGuiGraphics, pMouseX, pMouseY, pPartialTicks);
	}

	@Override
	public void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{

	}

	public void renderToolTip(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY)
	{
		if (this.visible && this.isHoveredOrFocused())
		{
			GuiHelper.renderComponentTooltip(pGuiGraphics, pMouseX, pMouseY, this.getTooltipMessage());

			for (AbstractWidget widget : this.getChildren())
			{
				if (widget instanceof ElementWidget elementWidget)
				{
					elementWidget.renderToolTip(pGuiGraphics, pMouseX, pMouseY);
				}

			}

		}

	}

	@Override
	public boolean mouseClicked(double pMouseX, double pMouseY, int pButton)
	{
		if (this.active && this.visible)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				if (widget.mouseClicked(pMouseX, pMouseY, pButton))
				{
					this.focused = widget;
					return true;
				}

			}

		}

		return super.mouseClicked(pMouseX, pMouseY, pButton);
	}

	@Override
	public boolean mouseReleased(double pMouseX, double pMouseY, int pButton)
	{
		AbstractWidget focused = this.getFocused();
		this.focused = null;

		if (focused != null && this.active && this.visible)
		{
			return focused.mouseReleased(pMouseX, pMouseY, pButton);
		}

		return super.mouseReleased(pMouseX, pMouseY, pButton);
	}

	@Override
	public boolean mouseDragged(double pMouseX, double pMouseY, int pButton, double pDragX, double pDragY)
	{
		AbstractWidget focused = this.getFocused();

		if (focused != null && this.active && this.visible)
		{
			return focused.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
		}

		return super.mouseDragged(pMouseX, pMouseY, pButton, pDragX, pDragY);
	}

	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pDelta)
	{
		if (this.active && this.visible)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				if (widget.mouseScrolled(pMouseX, pMouseY, pDelta))
				{
					return true;
				}

			}

		}

		return super.mouseScrolled(pMouseX, pMouseY, pDelta);
	}

	@Override
	public void playDownSound(SoundManager pHandler)
	{
		if (this.playDownSound)
		{
			super.playDownSound(pHandler);
		}

	}

	protected void playDownSound()
	{
		super.playDownSound(Minecraft.getInstance().getSoundManager());
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput pNarrationElementOutput)
	{

	}

	public void setTooltipMessage(Component... tooltip)
	{
		if (tooltip == null || tooltip.length == 0)
		{
			this.tooltipMessage = Collections.emptyList();
		}
		else
		{
			this.tooltipMessage = ImmutableList.copyOf(tooltip);
		}

		this.onTooltipMessageChanged();
	}

	public void setTooltipMessage(List<Component> tooltip)
	{
		if (tooltip == null || tooltip.size() == 0)
		{
			this.tooltipMessage = Collections.emptyList();
		}
		else
		{
			this.tooltipMessage = ImmutableList.copyOf(tooltip);
		}

		this.onTooltipMessageChanged();
	}

	protected void onTooltipMessageChanged()
	{

	}

	public List<Component> getTooltipMessage()
	{
		return new ArrayList<>(this.tooltipMessage);
	}

	public void onParentChanged(ElementWidget parent)
	{
		this.parent = parent;
	}

	public ElementWidget getParent()
	{
		return this.parent;
	}

}
