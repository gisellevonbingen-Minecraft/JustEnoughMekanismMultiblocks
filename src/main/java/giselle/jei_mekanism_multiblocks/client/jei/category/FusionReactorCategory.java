package giselle.jei_mekanism_multiblocks.client.jei.category;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

import giselle.jei_mekanism_multiblocks.client.gui.CheckBoxWidget;
import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWidget;
import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWithButtons;
import giselle.jei_mekanism_multiblocks.client.gui.Mod2IntSliderWidget;
import giselle.jei_mekanism_multiblocks.client.jei.JEI_MekanismMultiblocks_JeiPlugin;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockCategory;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockWidget;
import giselle.jei_mekanism_multiblocks.client.jei.ResultWidget;
import giselle.jei_mekanism_multiblocks.client.jei.category.LasersCategory.LaserWidget;
import giselle.jei_mekanism_multiblocks.client.preview.IPreviewBuilder;
import giselle.jei_mekanism_multiblocks.client.preview.PreviewSelector;
import giselle.jei_mekanism_multiblocks.client.preview.PreviewSelectors;
import giselle.jei_mekanism_multiblocks.common.util.VolumeTextHelper;
import mekanism.api.MekanismRegistries;
import mekanism.api.chemical.Chemical;
import mekanism.api.math.MathUtils;
import mekanism.common.component.containers.type.ContainerType;
import mekanism.common.util.HeatUtils;
import mekanism.generators.common.GeneratorTags;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.MekanismGenerators;
import mekanism.generators.common.config.GeneratorsConfig;
import mekanism.generators.common.config.MekanismGeneratorsConfig;
import mekanism.generators.common.content.fusion.FusionReactorMultiblockData;
import mekanism.generators.common.registries.GeneratorsBlocks;
import mekanism.generators.common.registries.GeneratorsItems;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidInstance;

public class FusionReactorCategory extends MultiblockCategory<FusionReactorCategory.FusionReactorCategoryWidget>
{
	public static final IRecipeType<FusionReactorCategory.FusionReactorCategoryWidget> RECIPE_TYPE = createRecipeType(MekanismGenerators.rl("fusion_reactor"), FusionReactorCategoryWidget.class);

	public FusionReactorCategory(IGuiHelper helper)
	{
		super(helper, RECIPE_TYPE, GeneratorsLang.FUSION_REACTOR.translate(), new ItemStack(GeneratorsBlocks.FUSION_REACTOR_CONTROLLER));
	}

	@Override
	protected void getRecipeCatalystItemStacks(Consumer<ItemStack> consumer)
	{
		super.getRecipeCatalystItemStacks(consumer);
		consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_CONTROLLER));
		consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_FRAME));
		consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_PORT));
		consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_LOGIC_ADAPTER));
		consumer.accept(new ItemStack(GeneratorsBlocks.LASER_FOCUS_MATRIX));
		consumer.accept(new ItemStack(GeneratorsBlocks.REACTOR_GLASS));

		Registry<Chemical> chemicals = Minecraft.getInstance().level.registryAccess().lookupOrThrow(MekanismRegistries.Keys.CHEMICAL);
		List<Holder<Chemical>> fusionFuelChemicals = chemicals.getOrThrow(GeneratorTags.Chemicals.FUSION_FUEL).stream().toList();

		for (Holder<Chemical> chemical : fusionFuelChemicals)
		{
			consumer.accept(ContainerType.CHEMICAL.getFilledVariant(GeneratorsItems.HOHLRAUM, chemical, null));
		}

	}

	public static class FusionReactorCategoryWidget extends MultiblockWidget
	{
		private static final byte[][] PREVIEW_SHELL_PATTERN = {//
				{0, 0, 1, 0, 0}, //
				{0, 1, 2, 1, 0}, //
				{1, 2, 2, 2, 1}, //
				{0, 1, 2, 1, 0}, //
				{0, 0, 1, 0, 0}//
		};

		private static final double plasmaHeatCapacity = 100.0D;
		private static final double caseHeatCapacity = 1.0D;
		private static final double noBurningFactor = 10.0D;

		private static final double burnRatio = 1.0D;
		private static final double plasmaCaseConductivity = 0.2D;
		private static final double defaultAirCoolMaxThermocoupleAt98 = 980_000_001.0D * GeneratorsConfig.DEFAULT_FUSION_THERMOCOUPLE_EFFICIENCY;

		protected CheckBoxWidget waterCooledCheckBox;
		protected IntSliderWithButtons portsWidget;
		protected IntSliderWithButtons logicAdaptersWidget;
		protected IntSliderWithButtons injectionRateWidget;

		public FusionReactorCategoryWidget()
		{

		}

		@Override
		protected void collectOtherConfigs(Consumer<AbstractWidget> consumer)
		{
			super.collectOtherConfigs(consumer);

			consumer.accept(this.waterCooledCheckBox = new CheckBoxWidget(0, 0, 0, 0, Component.translatable("text.jei_mekanism_multiblocks.specs.water_cooled"), false));
			this.waterCooledCheckBox.addSelectedChangedHandler(this::onWaterCooledChanged);
			consumer.accept(this.portsWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.ports", 0, 0, 0));
			this.portsWidget.getSlider().addValueChangeHanlder(this::onPortsChanged);
			consumer.accept(this.logicAdaptersWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.logic_adapters", 0, 0, 0));
			this.logicAdaptersWidget.getSlider().addValueChangeHanlder(this::onLogicAdaptersChanged);
			consumer.accept(this.injectionRateWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.injection_rate", new Mod2IntSliderWidget(0, 0, 0, 0, Component.empty(), 0, 0, FluidInstance.BUCKET_VOLUME, 1)));
			this.injectionRateWidget.getSlider().addValueChangeHanlder(this::onInjectionRateChanged);

			this.updatePortsSliderLimit();
			this.updateInjectionRateSliderLimit();
		}

		@Override
		public void load(CompoundTag tag)
		{
			super.load(tag);

			this.setWaterCooled(tag.getBooleanOr("WaterCooled", false));
			this.setPortCount(tag.getIntOr("PortCount", 0));
			this.setLogicAdapterCount(tag.getIntOr("LogicAdapterCount", 0));
			this.setInjectionRate(tag.getIntOr("InjectionRate", 0));
		}

		@Override
		public void save(CompoundTag tag)
		{
			super.save(tag);

			tag.putBoolean("WaterCooled", this.isWaterCooled());
			tag.putInt("PortCount", this.getPortCount());
			tag.putInt("LogicAdapterCount", this.getLogicAdapterCount());
			tag.putInt("InjectionRate", this.getInjectionRate());
		}

		@Override
		protected void onDimensionChanged()
		{
			super.onDimensionChanged();

			this.updatePortsSliderLimit();
		}

		@Override
		public int getEdgeBlocks()
		{
			// 36 Totals
			return 8 + 8 + 4 + 8 + 8;
		}

		@Override
		public int getSideBlocks()
		{
			// 30 Totals
			// 1 Controller
			// 1 Laser Focus Matrix
			return 5 + 4 + 12 + 4 + 5 - 2;
		}

		public void updatePortsSliderLimit()
		{
			IntSliderWidget portsSlider = this.portsWidget.getSlider();
			int minPorts = portsSlider.getMinValue();
			int ports = portsSlider.getValue();
			portsSlider.setMinValue(this.isWaterCooled() ? 4 : 2);
			portsSlider.setMaxValue(this.getSideBlocks());
			portsSlider.setValue(ports + (portsSlider.getMinValue() - minPorts));

			this.updateLogicAdaptersSliderLimit();
		}

		public void updateLogicAdaptersSliderLimit()
		{
			IntSliderWidget adaptersSlider = this.logicAdaptersWidget.getSlider();
			int adapters = adaptersSlider.getValue();
			adaptersSlider.setMaxValue(this.getSideBlocks() - this.getPortCount());
			adaptersSlider.setValue(adapters);
		}

		public void updateInjectionRateSliderLimit()
		{
			IntSliderWidget injectionRateSlider = this.injectionRateWidget.getSlider();
			int injectionRate = injectionRateSlider.getValue();
			injectionRateSlider.setMinValue(this.getMinInjectionRate(this.isWaterCooled()));
			injectionRateSlider.setValue(injectionRate);

			this.updateInjectionRateInfoMessage();
		}

		protected void onPortsChanged(int ports)
		{
			this.updateLogicAdaptersSliderLimit();
			this.markNeedUpdate();
		}

		protected void onLogicAdaptersChanged(int logicAdapters)
		{
			this.markNeedUpdate();
		}

		protected void onInjectionRateChanged(int injectionRate)
		{
			this.markNeedUpdate();
			this.updateInjectionRateInfoMessage();
		}

		protected void onWaterCooledChanged(boolean waterCooled)
		{
			this.updatePortsSliderLimit();
			this.updateInjectionRateSliderLimit();

			this.markNeedUpdate();
		}

		public int getMinInjectionRate(boolean waterCooled)
		{
			double k = waterCooled ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0.0D;
			double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
			double burnTemperature = FusionReactorMultiblockData.burnTemperature();
			double aMin = burnTemperature * burnRatio * plasmaCaseConductivity * (k + caseAirConductivity) / (MekanismGeneratorsConfig.generators.energyPerFusionFuel.get() * burnRatio * (plasmaCaseConductivity + k + caseAirConductivity) - plasmaCaseConductivity * (k + caseAirConductivity));
			return 2 * Mth.ceil(aMin / 2.0D);
		}

		public void updateInjectionRateInfoMessage()
		{
			if (this.isWaterCooled())
			{
				int limitedInjectionRate = Math.min(this.getInjectionRate(), FusionReactorMultiblockData.MAX_INJECTION);
				Component tooltip = Component.translatable("text.jei_mekanism_multiblocks.tooltip.need_set_injection_rate", limitedInjectionRate);
				this.waterCooledCheckBox.setTooltipMessage(tooltip);
				this.injectionRateWidget.setTooltipMessage(tooltip);
			}
			else
			{
				this.waterCooledCheckBox.setTooltipMessage();
				this.injectionRateWidget.setTooltipMessage();
			}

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

			BlockPos controllerPos = new BlockPos(2, 4, 2);
			BlockPos laserFocusMatrixPos = new BlockPos(2, 2, 4);

			BlockState frameState = GeneratorsBlocks.FUSION_REACTOR_FRAME.defaultState();
			BlockState sideState = this.isUseGlass() ? this.getGlassBlock().defaultBlockState() : frameState;
			PreviewSelector framePositions = PreviewSelectors.shellPattern(PREVIEW_SHELL_PATTERN, value -> value == 1);
			PreviewSelector sidePositions = PreviewSelectors.shellPattern(PREVIEW_SHELL_PATTERN, value -> value == 2);
			PreviewSelector portPositions = PreviewSelectors.shellSidesCCW().and(sidePositions);

			builder.setBlock(framePositions, frameState);
			builder.setBlock(sidePositions, sideState);
			builder.setBlock(controllerPos, GeneratorsBlocks.FUSION_REACTOR_CONTROLLER.defaultState());
			builder.setBlock(laserFocusMatrixPos, GeneratorsBlocks.LASER_FOCUS_MATRIX.defaultState());
			builder.replaceBlock(portPositions, sideState, GeneratorsBlocks.FUSION_REACTOR_PORT.defaultState(), this.getPortCount());
			builder.replaceBlock(portPositions, sideState, GeneratorsBlocks.FUSION_REACTOR_LOGIC_ADAPTER.defaultState(), this.getLogicAdapterCount());
		}

		@Override
		protected void collectCost(ICostConsumer consumer)
		{
			super.collectCost(consumer);

			int edges = this.getEdgeBlocks();
			int sides = this.getSideBlocks();
			int ports = this.getPortCount();
			sides -= ports;
			int logicAdapter = this.getLogicAdapterCount();
			sides -= logicAdapter;

			int frames = 0;
			int glasses = 0;

			if (this.isUseGlass())
			{
				frames = edges;
				glasses = sides;
			}
			else
			{
				frames = edges + sides;
				glasses = 0;
			}

			consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_CONTROLLER));
			consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_FRAME, frames));
			consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_PORT, ports));
			consumer.accept(new ItemStack(GeneratorsBlocks.FUSION_REACTOR_LOGIC_ADAPTER, logicAdapter));
			consumer.accept(new ItemStack(GeneratorsBlocks.LASER_FOCUS_MATRIX));
			consumer.accept(new ItemStack(this.getGlassBlock(), glasses));
		}

		@Override
		protected void collectResult(Consumer<AbstractWidget> consumer)
		{
			super.collectResult(consumer);

			int injectionRate = this.getInjectionRate();
			int limitedInjectionRate = Math.min(injectionRate, FusionReactorMultiblockData.MAX_INJECTION);
			long waterTank = MekanismGeneratorsConfig.generators.fusionWaterPerInjection.get() * limitedInjectionRate;
			long steamTank = MekanismGeneratorsConfig.generators.fusionSteamPerInjection.get() * limitedInjectionRate;
			long fuelTank = MekanismGeneratorsConfig.generators.fusionFuelCapacity.get();

			int energyFusionFuel = MekanismGeneratorsConfig.generators.energyPerFusionFuel.get();
			int plazmaHeatGain = MathUtils.multiplyClamped(energyFusionFuel, injectionRate);
			double casingConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
			double tempOffset = plazmaHeatGain / casingConductivity;
			int vaporized = 0;

			if (this.isWaterCooled())
			{
				double waterHeatingRatio = MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get();
				double effectiveConductivity = waterHeatingRatio + (casingConductivity * (1.0D - (waterHeatingRatio / caseHeatCapacity)));
				tempOffset = plazmaHeatGain / effectiveConductivity;

				double caseWaterHeat = tempOffset * waterHeatingRatio;
				int waterToVaporize = (int) (HeatUtils.getSteamEnergyEfficiency() * caseWaterHeat / HeatUtils.getWaterThermalEnthalpy());
				vaporized = Math.min(waterToVaporize, MathUtils.clampToInt(waterTank));

				double lostToWater = vaporized * HeatUtils.getWaterThermalEnthalpy() / HeatUtils.getSteamEnergyEfficiency();
				tempOffset = (plazmaHeatGain - lostToWater) / casingConductivity;
			}

			double caseAirHeat = tempOffset * casingConductivity;
			double passiveGeneration = calculatePassiveGen(caseAirHeat);
			consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.passive_generation"), Component.translatable("%s/t", VolumeTextHelper.formatFE(MathUtils.clampToLong(passiveGeneration)))));

			if (vaporized > 0L)
			{
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.steam_production"), VolumeTextHelper.formatMBt(vaporized)));
			}

			ResultWidget requiredLaserEnergyWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.required_laser_energy"), VolumeTextHelper.formatFE(getRequiredLaserEnergy()));
			MultiblockCategory<? extends LaserWidget> lasersCategory = JEI_MekanismMultiblocks_JeiPlugin.instance().getCategory(LasersCategory.RECIPE_TYPE);

			if (lasersCategory != null)
			{
				requiredLaserEnergyWidget.setTooltipMessage(Component.translatable("text.jei_mekanism_multiblocks.tooltip.click_to_simulate", lasersCategory.getName()));
				requiredLaserEnergyWidget.addPressHandler(this::onResultWidgetPress);
			}

			consumer.accept(requiredLaserEnergyWidget);
			consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.fuel_tank"), VolumeTextHelper.formatMB(fuelTank)));

			if (this.isWaterCooled())
			{
				Component injectionRateTooltip = Component.translatable("text.jei_mekanism_multiblocks.tooltip.need_set_injection_rate", limitedInjectionRate);
				ResultWidget watTankWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.water_tank"), VolumeTextHelper.formatMB(waterTank));
				watTankWidget.setTooltipMessage(injectionRateTooltip);
				consumer.accept(watTankWidget);
				ResultWidget steamTankWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.steam_tank"), VolumeTextHelper.formatMB(steamTank));
				steamTankWidget.setTooltipMessage(injectionRateTooltip);
				consumer.accept(steamTankWidget);
			}

			consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.energy_capacity"), VolumeTextHelper.formatFE(MekanismGeneratorsConfig.generators.fusionEnergyCapacity.get())));
		}

		private void onResultWidgetPress(ResultWidget widget)
		{
			LaserWidget lasers = JEI_MekanismMultiblocks_JeiPlugin.instance().getWidget(LasersCategory.RECIPE_TYPE);
			lasers.setTargetEnergy(getRequiredLaserEnergy());
			lasers.showResultPanel();

			JEI_MekanismMultiblocks_JeiPlugin.instance().getJeiRuntime().getGuiRuntime().getRecipesGui().showTypes(Arrays.asList(LasersCategory.RECIPE_TYPE));
		}

		public static int calculatePassiveGen(double lostToAir)
		{
			double thermocoupleHandledHeat = lostToAir * MekanismGeneratorsConfig.generators.fusionThermocoupleEfficiency.get();
			double ratioTo98Burn = thermocoupleHandledHeat / defaultAirCoolMaxThermocoupleAt98;
			return MathUtils.clampToInt(ratioTo98Burn * MekanismGeneratorsConfig.generators.fusionMaxPassiveGen.get());
		}

		public static long getRequiredLaserEnergy()
		{
			double burnTemperature = FusionReactorMultiblockData.burnTemperature();
			return MathUtils.clampToLong(Math.ceil(burnTemperature * plasmaHeatCapacity / noBurningFactor / MekanismGeneratorsConfig.generators.fusionJoulesPerEnergy.get()));
		}

		public int getPortCount()
		{
			return this.portsWidget.getSlider().getValue();
		}

		public void setPortCount(int portCount)
		{
			this.portsWidget.getSlider().setValue(portCount);
		}

		public int getLogicAdapterCount()
		{
			return this.logicAdaptersWidget.getSlider().getValue();
		}

		public void setLogicAdapterCount(int logicAdapterCount)
		{
			this.logicAdaptersWidget.getSlider().setValue(logicAdapterCount);
		}

		public int getInjectionRate()
		{
			return this.injectionRateWidget.getSlider().getValue();
		}

		public void setInjectionRate(int injectionRate)
		{
			this.injectionRateWidget.getSlider().setValue(injectionRate);
		}

		public boolean isWaterCooled()
		{
			return this.waterCooledCheckBox.isSelected();
		}

		public void setWaterCooled(boolean waterCooled)
		{
			this.waterCooledCheckBox.setSelected(waterCooled);
		}

		@Override
		public int getDimensionWidthMin()
		{
			return 5;
		}

		@Override
		public int getDimensionWidthMax()
		{
			return 5;
		}

		@Override
		public int getDimensionLengthMin()
		{
			return 5;
		}

		@Override
		public int getDimensionLengthMax()
		{
			return 5;
		}

		@Override
		public int getDimensionHeightMin()
		{
			return 5;
		}

		@Override
		public int getDimensionHeightMax()
		{
			return 5;
		}

		@Override
		public Block getGlassBlock()
		{
			return GeneratorsBlocks.REACTOR_GLASS.get();
		}

	}

}
