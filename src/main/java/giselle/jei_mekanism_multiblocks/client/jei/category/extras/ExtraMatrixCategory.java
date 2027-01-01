package giselle.jei_mekanism_multiblocks.client.jei.category.extras;

import java.util.function.Consumer;

import com.jerry.mekextras.MekanismExtras;
import com.jerry.mekextras.common.registries.ExtraBlocks;

import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWidget;
import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWithButtons;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockCategory;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockWidget;
import giselle.jei_mekanism_multiblocks.client.jei.ResultWidget;
import giselle.jei_mekanism_multiblocks.client.jei.category.ICostConsumer;
import giselle.jei_mekanism_multiblocks.client.preview.IPreviewBuilder;
import giselle.jei_mekanism_multiblocks.client.preview.PreviewSelectors;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.util.text.TextUtils;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class ExtraMatrixCategory extends MultiblockCategory<ExtraMatrixCategory.MatrixWidget>
{
	public static final IRecipeType<ExtraMatrixCategory.MatrixWidget> RECIPE_TYPE = createRecipeType(MekanismExtras.rl("matrix"), MatrixWidget.class);

	public ExtraMatrixCategory(IGuiHelper helper)
	{
		super(helper, RECIPE_TYPE, Component.translatable("text.jei_mekanism_multiblocks.building.extra_matrix"), new ItemStack(ExtraBlocks.REINFORCED_INDUCTION_PORT));
	}

	@Override
	protected void getRecipeCatalystItemStacks(Consumer<ItemStack> consumer)
	{
		super.getRecipeCatalystItemStacks(consumer);
		consumer.accept(new ItemStack(ExtraBlocks.REINFORCED_INDUCTION_CASING));
		consumer.accept(new ItemStack(ExtraBlocks.REINFORCED_INDUCTION_PORT));
		consumer.accept(new ItemStack(MekanismBlocks.STRUCTURAL_GLASS));

		consumer.accept(new ItemStack(ExtraBlocks.ABSOLUTE_INDUCTION_CELL));
		consumer.accept(new ItemStack(ExtraBlocks.ABSOLUTE_INDUCTION_PROVIDER));
		consumer.accept(new ItemStack(ExtraBlocks.SUPREME_INDUCTION_CELL));
		consumer.accept(new ItemStack(ExtraBlocks.SUPREME_INDUCTION_PROVIDER));
		consumer.accept(new ItemStack(ExtraBlocks.COSMIC_INDUCTION_CELL));
		consumer.accept(new ItemStack(ExtraBlocks.COSMIC_INDUCTION_PROVIDER));
		consumer.accept(new ItemStack(ExtraBlocks.INFINITE_INDUCTION_CELL));
		consumer.accept(new ItemStack(ExtraBlocks.INFINITE_INDUCTION_PROVIDER));
	}

	public static class MatrixWidget extends MultiblockWidget
	{
		protected IntSliderWithButtons portsWidget;

		public MatrixWidget()
		{

		}

		@Override
		protected void collectOtherConfigs(Consumer<AbstractWidget> consumer)
		{
			super.collectOtherConfigs(consumer);

			consumer.accept(this.portsWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.ports", 0, 2, 0));
			this.portsWidget.getSlider().addValueChangeHanlder(this::onPortsChanged);

			this.updatePortsSliderLimit();
		}

		@Override
		public void load(CompoundTag tag)
		{
			super.load(tag);

			this.setPortCount(tag.getIntOr("PortCount", 0));
		}

		@Override
		public void save(CompoundTag tag)
		{
			super.save(tag);

			tag.putInt("PortCount", this.getPortCount());
		}

		@Override
		public boolean canCreatePreview()
		{
			return true;
		}

		@Override
		protected void fillPreview(IPreviewBuilder builder)
		{
			super.fillPreview(builder);

			BlockState edgeState = ExtraBlocks.REINFORCED_INDUCTION_CASING.defaultState();
			BlockState valveState = ExtraBlocks.REINFORCED_INDUCTION_PORT.defaultState();
			BlockState sideState = this.isUseGlass() ? this.getGlassBlock().defaultBlockState() : edgeState;

			builder.setBlockShell(edgeState, sideState);
			builder.replaceBlock(PreviewSelectors.shellSidesCCW(), sideState, valveState, this.getPortCount());
		}

		@Override
		protected void collectCost(ICostConsumer consumer)
		{
			super.collectCost(consumer);

			int edges = this.getEdgeBlocks();
			int sides = this.getSideBlocks();

			int ports = this.getPortCount();
			sides -= ports;

			int casings = 0;
			int glasses = 0;

			if (this.isUseGlass())
			{
				casings = edges;
				glasses = sides;
			}
			else
			{
				casings = edges + sides;
				glasses = 0;
			}

			consumer.accept(new ItemStack(ExtraBlocks.REINFORCED_INDUCTION_CASING, casings));
			consumer.accept(new ItemStack(ExtraBlocks.REINFORCED_INDUCTION_PORT, ports));
			consumer.accept(new ItemStack(this.getGlassBlock(), glasses));
		}

		@Override
		protected void collectResult(Consumer<AbstractWidget> consumer)
		{
			super.collectResult(consumer);

			int innerVolume = this.getDimensionInnerVolume();
			consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.inner_volume"), Component.translatable("text.jei_mekanism_multiblocks.result.blocks", TextUtils.format(innerVolume))));
		}

		@Override
		protected void onDimensionChanged()
		{
			super.onDimensionChanged();

			this.updatePortsSliderLimit();
		}

		public void updatePortsSliderLimit()
		{
			IntSliderWidget portsSlider = this.portsWidget.getSlider();
			int ports = portsSlider.getValue();
			portsSlider.setMaxValue(this.getSideBlocks());
			portsSlider.setValue(ports);
		}

		protected void onPortsChanged(int ports)
		{
			this.markNeedUpdate();
		}

		public int getPortCount()
		{
			return this.portsWidget.getSlider().getValue();
		}

		public void setPortCount(int portCount)
		{
			this.portsWidget.getSlider().setValue(portCount);
		}

		@Override
		public int getDimensionWidthMin()
		{
			return 3;
		}

		@Override
		public int getDimensionWidthMax()
		{
			return 18;
		}

		@Override
		public int getDimensionLengthMin()
		{
			return 3;
		}

		@Override
		public int getDimensionLengthMax()
		{
			return 18;
		}

		@Override
		public int getDimensionHeightMin()
		{
			return 3;
		}

		@Override
		public int getDimensionHeightMax()
		{
			return 18;
		}

		@Override
		public Block getGlassBlock()
		{
			return MekanismBlocks.STRUCTURAL_GLASS.get();
		}

	}

}
