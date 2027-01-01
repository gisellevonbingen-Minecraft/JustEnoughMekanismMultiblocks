package giselle.jei_mekanism_multiblocks.client.gui;

import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

public class ListWidget extends ElementWidget
{
	private int itemsLeft;
	private int itemsTop;
	private int itemsRight;
	private int itemsBottom;
	private int itemHeight;
	private int itemOffset;
	private boolean itemsHorizontalChanged;
	private boolean itemsVerticalChanged;
	private boolean itemsChanged;

	private int scrollBarWidth;
	private boolean scrollBarHorizontalChanged;
	private boolean scrollBarVerticalChanged;

	private ItemsWidget items;
	private ButtonWidget upButton;
	private ButtonWidget downButton;
	private IntSliderWidget scrollBar;

	private Object2BooleanMap<AbstractWidget> visibleMap;

	public ListWidget(int pX, int pY, int pWidth, int pHeight, int itemHeight)
	{
		super(pX, pY, pWidth, pHeight);

		this.itemsLeft = 0;
		this.itemsTop = 0;
		this.itemsRight = 0;
		this.itemsBottom = 0;
		this.itemHeight = itemHeight;
		this.itemOffset = 0;
		this.scrollBarWidth = 12;

		this.addChild(this.items = new ItemsWidget(this));

		this.addChild(this.upButton = new ButtonWidget(0, 0, 0, 0, Component.literal("▲")));
		this.upButton.addPressHandler(this::onScrollButtonClick);

		this.addChild(this.downButton = new ButtonWidget(0, 0, 0, 0, Component.literal("▼")));
		this.downButton.addPressHandler(this::onScrollButtonClick);

		this.addChild(this.scrollBar = new IntSliderWidget(0, 0, 0, 0, Component.empty(), 0, 0, 0));
		this.scrollBar.addValueChangeHanlder(this::onScrollChanged);

		this.visibleMap = new Object2BooleanOpenHashMap<>();

		this.scrollBar.setVertical();
		this.itemsChanged = true;
		this.updateScrollWidgetsHorizontal();
		this.updateScrollWidgetsVertical();
	}

	public void setVisible(AbstractWidget widget, boolean visible)
	{
		if (this.getItems().contains(widget))
		{
			this.visibleMap.put(widget, visible);
			this.itemsVerticalChanged = true;
		}

	}

	protected void onScrollChanged(int scroll)
	{
		this.itemsVerticalChanged = true;
	}

	protected void onScrollButtonClick(ButtonWidget button)
	{
		if (button == this.upButton)
		{
			this.setScrollAmount(this.getScrollAmount() - 1);
		}
		else if (button == this.downButton)
		{
			this.setScrollAmount(this.getScrollAmount() + 1);
		}

	}

	public int getItemCountInHeight()
	{
		int height = this.getHeight();
		int itemHeight = this.getItemHeight();
		int itemOffset = this.getItemOffset();
		return (height + itemOffset) / (itemHeight + itemOffset);
	}

	@Override
	public boolean mouseScrolled(double pMouseX, double pMouseY, double pScrollX, double pScrollY)
	{
		if (this.active && this.visible)
		{
			if (this.isMouseOver(pMouseX, pMouseY))
			{
				long scrollDelta = Math.round(pScrollY / Math.abs(pScrollY));
				this.setScrollAmount(this.getScrollAmount() - (int) scrollDelta);
			}

		}

		return super.mouseScrolled(pMouseX, pMouseY, pScrollX, pScrollY);
	}

	@Override
	public void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{
		if (this.scrollBarHorizontalChanged)
		{
			this.scrollBarHorizontalChanged = false;
			this.updateScrollWidgetsHorizontal();
		}

		if (this.scrollBarVerticalChanged)
		{
			this.scrollBarVerticalChanged = false;
			this.updateScrollWidgetsVertical();
		}

		if (this.itemsChanged)
		{
			this.itemsChanged = false;

			int scroll = this.scrollBar.getValue();
			int childCount = this.items.getChildren().size();
			this.scrollBar.setMaxValue(Math.max(childCount - this.getItemCountInHeight(), 0));
			this.scrollBar.setValue(scroll);
			this.scrollBar.active = this.scrollBar.getMaxValue() > 0;
			this.upButton.active = this.scrollBar.active;
			this.downButton.active = this.scrollBar.active;
		}

		if (this.itemsHorizontalChanged)
		{
			this.itemsHorizontalChanged = false;
			this.updateItemsHorizontal();
		}

		if (this.itemsVerticalChanged)
		{
			this.itemsVerticalChanged = false;
			this.updateItemsVertical();
		}

		super.renderWidget(pGuiGraphics, pMouseX, pMouseY, pPartialTicks);
	}

	protected void onRenderItemBackground(AbstractWidget widget, GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{

	}

	protected void onRenderItemForeground(AbstractWidget widget, GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
	{

	}

	protected void updateItemsVertical()
	{
		this.items.setY(this.getY() + this.getItemsTop());
		this.items.setHeight(this.getHeight() - this.getItemsBottom());

		int itemHeight = this.getItemHeight();
		int itemOffset = this.getItemOffset();
		int itemY = -this.getScrollAmount() * (itemHeight + itemOffset);

		int top = 0;
		int bottom = this.items.getHeight() - itemHeight;

		for (AbstractWidget widget : this.items.getChildren())
		{
			if (this.visibleMap.getOrDefault(widget, true))
			{
				widget.setY(this.items.getY() + itemY);
				widget.setHeight(itemHeight);
				widget.visible = top <= itemY && itemY <= bottom;
				itemY += itemHeight + itemOffset;
			}
			else
			{
				widget.visible = false;
			}

		}

	}

	protected void updateItemsHorizontal()
	{
		this.items.setX(this.getX() + this.getItemsLeft());
		this.items.setWidth(this.scrollBar.getX() - this.getItemsRight() - this.items.getX());

		for (AbstractWidget widget : this.items.getChildren())
		{
			this.updateItemHorizontal(widget);
		}

	}

	protected void updateItemHorizontal(AbstractWidget widget)
	{
		widget.setX(this.items.getX());
		widget.setWidth(this.items.getWidth());
	}

	private void updateScrollWidgetsHorizontal()
	{
		int scrollBarWidth = this.getScrollBarWidth();
		int x = this.getX() + this.getWidth() - scrollBarWidth;

		this.upButton.setWidth(scrollBarWidth);
		this.upButton.setX(x);

		this.downButton.setWidth(scrollBarWidth);
		this.downButton.setX(this.upButton.getX());

		this.scrollBar.setWidth(scrollBarWidth);
		this.scrollBar.setX(this.downButton.getX());

		this.itemsHorizontalChanged = true;
	}

	private void updateScrollWidgetsVertical()
	{
		int scrollBarWidth = this.getScrollBarWidth();
		this.upButton.setHeight(scrollBarWidth);
		this.upButton.setY(this.getY());

		this.downButton.setHeight(scrollBarWidth);
		this.downButton.setY(this.getY() + this.getHeight() - this.downButton.getHeight());

		this.scrollBar.setY(this.upButton.getY() + this.upButton.getHeight());
		this.scrollBar.setHeight(this.downButton.getY() - this.scrollBar.getY());

		this.itemsVerticalChanged = true;
	}

	@Override
	protected void onWidthChanged()
	{
		super.onWidthChanged();
		this.scrollBarHorizontalChanged = true;
	}

	@Override
	protected void onHeightChanged()
	{
		super.onHeightChanged();
		this.scrollBarVerticalChanged = true;
	}

	public int getItemsLeft()
	{
		return this.itemsLeft;
	}

	public void setItemsLeft(int itemsLeft)
	{
		itemsLeft = Math.max(itemsLeft, 0);

		if (this.getItemsLeft() != itemsLeft)
		{
			this.itemsLeft = itemsLeft;
			this.itemsHorizontalChanged = true;
		}

	}

	public int getItemsRight()
	{
		return this.itemsRight;
	}

	public void setItemsRight(int itemsRight)
	{
		itemsRight = Math.max(itemsRight, 0);

		if (this.getItemsRight() != itemsRight)
		{
			this.itemsRight = itemsRight;
			this.itemsHorizontalChanged = true;
		}

	}

	public int getItemsTop()
	{
		return this.itemsTop;
	}

	public void setItemsTop(int itemsTop)
	{
		itemsTop = Math.max(itemsTop, 0);

		if (this.getItemsTop() != itemsTop)
		{
			this.itemsTop = itemsTop;
			this.itemsVerticalChanged = true;
		}

	}

	public int getItemsBottom()
	{
		return this.itemsBottom;
	}

	public void setItemsBottom(int itemsBottom)
	{
		itemsBottom = Math.max(itemsBottom, 0);

		if (this.getItemsBottom() != itemsBottom)
		{
			this.itemsBottom = itemsBottom;
			this.itemsVerticalChanged = true;
		}

	}

	public void setItemsPadding(int padding)
	{
		this.setItemsLeft(padding);
		this.setItemsTop(padding);
		this.setItemsRight(padding);
		this.setItemsBottom(padding);
	}

	public int getItemHeight()
	{
		return this.itemHeight;
	}

	public void setItemHeight(int itemHeight)
	{
		itemHeight = Math.max(itemHeight, 0);
	}

	public int getItemOffset()
	{
		return this.itemOffset;
	}

	public void setItemOffset(int itemOffset)
	{
		itemOffset = Math.max(itemOffset, 0);

		if (this.getItemOffset() != itemOffset)
		{
			this.itemOffset = Math.max(itemOffset, 0);
			this.itemsVerticalChanged = true;
		}

	}

	public int getScrollBarWidth()
	{
		return this.scrollBarWidth;
	}

	public void setScrollBarWidth(int scrollBarWidth)
	{
		scrollBarWidth = Math.max(scrollBarWidth, 0);

		if (this.getScrollBarWidth() != scrollBarWidth)
		{
			this.scrollBarWidth = scrollBarWidth;
			this.scrollBarHorizontalChanged = true;
		}

	}

	public int getScrollMin()
	{
		return 0;
	}

	public int getScrollAmount()
	{
		return this.scrollBar.getValue();
	}

	public void setScrollAmount(int scrollAmount)
	{
		this.scrollBar.setValue(scrollAmount);
	}

	public ElementWidget getItems()
	{
		return this.items;
	}

	public ButtonWidget getUpButton()
	{
		return this.upButton;
	}

	public ButtonWidget getDownButton()
	{
		return this.downButton;
	}

	private class ItemsWidget extends ElementWidget
	{
		private final ListWidget parent;

		public ItemsWidget(ListWidget parent)
		{
			super(parent.getX(), parent.getY(), 0, 0);
			this.parent = parent;
		}

		@Override
		protected void onRenderWidgetBackground(AbstractWidget widget, GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
		{
			super.onRenderWidgetBackground(widget, pGuiGraphics, pMouseX, pMouseY, pPartialTicks);

			this.parent.onRenderItemBackground(widget, pGuiGraphics, pMouseX, pMouseY, pPartialTicks);
		}

		@Override
		protected void onRenderWidgetForeground(AbstractWidget widget, GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTicks)
		{
			super.onRenderWidgetForeground(widget, pGuiGraphics, pMouseX, pMouseY, pPartialTicks);

			this.parent.onRenderItemForeground(widget, pGuiGraphics, pMouseX, pMouseY, pPartialTicks);
		}

		@Override
		protected void onChildAdded(AbstractWidget widget)
		{
			super.onChildAdded(widget);

			this.parent.updateItemHorizontal(widget);
			this.parent.itemsChanged = true;
			this.parent.itemsVerticalChanged = true;
		}

		@Override
		protected void onChildRemoved(AbstractWidget widget)
		{
			super.onChildRemoved(widget);

			this.parent.itemsChanged = true;
			this.parent.itemsVerticalChanged = true;
			this.parent.visibleMap.removeBoolean(widget);
		}

	}

}
