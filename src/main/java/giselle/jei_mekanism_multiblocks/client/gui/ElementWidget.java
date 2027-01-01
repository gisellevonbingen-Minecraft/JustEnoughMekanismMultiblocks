package giselle.jei_mekanism_multiblocks.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.MouseButtonEvent;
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
	protected void extractWidgetRenderState(GuiGraphicsExtractor pGuiGraphics)
	{
		for (AbstractWidget widget : this.getChildren())
		{
			this.onRenderWidgetBackground(widget, pGuiGraphics);
		}

		for (AbstractWidget widget : this.getChildren())
		{
			this.onRenderWidgetForeground(widget, pGuiGraphics);
		}

	}

	protected void onRenderWidgetBackground(AbstractWidget widget, GuiGraphicsExtractor pGuiGraphics)
	{

	}

	protected void onRenderWidgetForeground(AbstractWidget widget, GuiGraphicsExtractor pGuiGraphics)
	{
		widget.extractRenderState(pGuiGraphics);
	}

	public void renderToolTip(GuiGraphicsExtractor pGuiGraphics)
	{
		if (this.visible && this.isHighlighted())
		{
			pGuiGraphics.setTooltipForNextFrame(Minecraft.getInstance().font, this.getTooltipMessage(), Optional.empty(), pGuiGraphics.mouseX(), pGuiGraphics.mouseY());

			for (AbstractWidget widget : this.getChildren())
			{
				if (widget instanceof ElementWidget elementWidget)
				{
					elementWidget.renderToolTip(pGuiGraphics);
				}

			}

		}

	}

	@Override
	public boolean mouseClicked(MouseButtonEvent pEvent, boolean pDoubleClick)
	{
		if (this.active && this.visible)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				if (widget.mouseClicked(pEvent, pDoubleClick))
				{
					this.focused = widget;
					return true;
				}

			}

		}

		return super.mouseClicked(pEvent, pDoubleClick);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent pEvent)
	{
		AbstractWidget focused = this.getFocused();
		this.focused = null;

		if (focused != null && this.active && this.visible)
		{
			return focused.mouseReleased(pEvent);
		}

		return super.mouseReleased(pEvent);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent pEvent, double pDragX, double pDragY)
	{
		AbstractWidget focused = this.getFocused();

		if (focused != null && this.active && this.visible)
		{
			return focused.mouseDragged(pEvent, pDragX, pDragY);
		}

		return super.mouseDragged(pEvent, pDragX, pDragY);
	}

	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY)
	{
		if (this.active && this.visible)
		{
			for (AbstractWidget widget : this.getChildren())
			{
				if (widget.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY))
				{
					return true;
				}

			}

		}

		return super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY);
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
