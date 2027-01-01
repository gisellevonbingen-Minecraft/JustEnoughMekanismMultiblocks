package giselle.jei_mekanism_multiblocks.client.jei;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import org.joml.Matrix3x2fStack;

import giselle.jei_mekanism_multiblocks.common.JEI_MekanismMultiblocks;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public abstract class MultiblockCategory<WIDGET extends MultiblockWidget> implements IRecipeCategory<WIDGET>
{
	public static <W extends MultiblockWidget> IRecipeType<W> createRecipeType(Identifier name, Class<? extends W> clazz)
	{
		return IRecipeType.create(JEI_MekanismMultiblocks.MODID, "multiblock." + name.getNamespace() + "." + name.getPath(), clazz);
	}

	private final IRecipeType<WIDGET> type;
	private final IDrawable icon;
	private final Component name;
	private final Component title;

	public MultiblockCategory(IGuiHelper helper, IRecipeType<WIDGET> type, Component multiblockName, ItemStack icon)
	{
		this(helper, type, multiblockName, helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, icon));
	}

	public MultiblockCategory(IGuiHelper helper, IRecipeType<WIDGET> type, Component multiblockName, IDrawable icon)
	{
		this.type = type;
		this.icon = icon;
		this.name = multiblockName;
		this.title = Component.translatable("text.jei_mekanism_multiblocks.recipe_category.title", multiblockName);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder recipeLayout, WIDGET widget, IFocusGroup focuses)
	{
		widget.initialize();
		widget.setWidth(this.getWidth());
		widget.setHeight(this.getHeight());

		for (ItemStack cost : widget.getCosts())
		{
			this.addSlots(recipeLayout, cost);
		}

		recipeLayout.addSlot(RecipeIngredientRole.OUTPUT, 9999, 9999).add(ItemStack.EMPTY);
	}

	private void addSlots(IRecipeLayoutBuilder recipeLayout, ItemStack cost)
	{
		int maxStackSize = cost.getMaxStackSize();
		int count = cost.getCount();

		while (count > 0)
		{
			ItemStack item = cost.copy();
			item.setCount(Math.min(maxStackSize, count));
			count -= item.getCount();

			recipeLayout.addSlot(RecipeIngredientRole.INPUT, 9999, 9999).add(item);
		}

	}

	protected void getRecipeCatalystItemStacks(Consumer<ItemStack> consumer)
	{

	}

	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration)
	{
		IRecipeType<WIDGET> type = this.getRecipeType();
		List<ItemStack> list = new ArrayList<>();
		this.getRecipeCatalystItemStacks(list::add);

		for (ItemStack itemStack : list)
		{
			registration.addCraftingStation(type, itemStack);
		}

	}

	@Override
	public void draw(WIDGET widget, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor pGuiGraphics, double mouseX, double mouseY)
	{
		// The extractor tests hover against screen coordinates.
		Matrix3x2fStack pose = pGuiGraphics.pose();
		int x = Math.round(pose.m20());
		int y = Math.round(pose.m21());
		widget.setPosition(x, y);
		widget.updateInput(mouseX + x, mouseY + y);

		pose.pushMatrix();
		try
		{
			pose.translate(-x, -y);
			widget.extractRenderState(pGuiGraphics);
		}
		finally
		{
			pose.popMatrix();
		}
	}

	@Override
	public void getTooltip(ITooltipBuilder tooltip, WIDGET widget, IRecipeSlotsView recipeSlotsView, double mouseX, double mouseY)
	{
		tooltip.addAll(widget.getTooltip(mouseX + widget.getX(), mouseY + widget.getY()));
	}

	@Override
	public IRecipeType<WIDGET> getRecipeType()
	{
		return this.type;
	}

	@Override
	public IDrawable getIcon()
	{
		return this.icon;
	}

	@Override
	public int getWidth()
	{
		return 180;
	}

	@Override
	public int getHeight()
	{
		return 120;
	}

	public Component getName()
	{
		return this.name;
	}

	@Override
	public Component getTitle()
	{
		return this.title;
	}

}
