// package giselle.jei_mekanism_multiblocks.client.jei.category.better_fusion;
//
// import java.util.Arrays;
// import java.util.List;
// import java.util.function.Consumer;
//
// import giselle.jei_mekanism_multiblocks.client.gui.CheckBoxWidget;
// import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWidget;
// import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWithButtons;
// import giselle.jei_mekanism_multiblocks.client.gui.Mod2IntSliderWidget;
// import giselle.jei_mekanism_multiblocks.client.jei.JEI_MekanismMultiblocks_JeiPlugin;
// import giselle.jei_mekanism_multiblocks.client.jei.MultiblockCategory;
// import giselle.jei_mekanism_multiblocks.client.jei.MultiblockWidget;
// import giselle.jei_mekanism_multiblocks.client.jei.ResultWidget;
// import giselle.jei_mekanism_multiblocks.client.jei.category.ICostConsumer;
// import giselle.jei_mekanism_multiblocks.client.jei.category.LasersCategory;
// import giselle.jei_mekanism_multiblocks.client.jei.category.LasersCategory.LaserWidget;
// import giselle.jei_mekanism_multiblocks.client.preview.IPreviewBuilder;
// import giselle.jei_mekanism_multiblocks.client.preview.PreviewSelector;
// import giselle.jei_mekanism_multiblocks.client.preview.PreviewSelectors;
// import giselle.jei_mekanism_multiblocks.common.util.VolumeTextHelper;
// import igentuman.bfr.common.BetterFusionReactor;
// import igentuman.bfr.common.registries.BfrBlocks;
// import mekanism.api.MekanismAPI;
// import mekanism.api.chemical.Chemical;
// import mekanism.api.math.MathUtils;
// import mekanism.common.util.ChemicalUtil;
// import mekanism.common.util.HeatUtils;
// import mekanism.common.util.text.EnergyDisplay;
// import mekanism.generators.common.GeneratorTags;
// import mekanism.generators.common.config.MekanismGeneratorsConfig;
// import mekanism.generators.common.content.fusion.FusionReactorMultiblockData;
// import mekanism.generators.common.registries.GeneratorsBlocks;
// import mekanism.generators.common.registries.GeneratorsItems;
// import mezz.jei.api.helpers.IGuiHelper;
// import mezz.jei.api.recipe.RecipeType;
// import net.minecraft.client.gui.components.AbstractWidget;
// import net.minecraft.core.BlockPos;
// import net.minecraft.core.Holder;
// import net.minecraft.core.HolderSet.Named;
// import net.minecraft.nbt.CompoundTag;
// import net.minecraft.network.chat.Component;
// import net.minecraft.util.Mth;
// import net.minecraft.world.item.ItemStack;
// import net.minecraft.world.level.block.Block;
// import net.minecraft.world.level.block.state.BlockState;
// import net.neoforged.neoforge.fluids.FluidType;
//
// public class BetterFusionReactorCategory extends MultiblockCategory<BetterFusionReactorCategory.FusionReactorCategoryWidget>
// {
// public static final RecipeType<BetterFusionReactorCategory.FusionReactorCategoryWidget> RECIPE_TYPE = createRecipeType(BetterFusionReactor.rl("fusion_reactor"), FusionReactorCategoryWidget.class);
//
// public BetterFusionReactorCategory(IGuiHelper helper)
// {
// super(helper, RECIPE_TYPE, Component.translatable("text.jei_mekanism_multiblocks.building.better_fusion_reactor"), new ItemStack(BfrBlocks.FUSION_REACTOR_CONTROLLER));
// }
//
// @Override
// protected void getRecipeCatalystItemStacks(Consumer<ItemStack> consumer)
// {
// super.getRecipeCatalystItemStacks(consumer);
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_CONTROLLER));
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_FRAME));
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_PORT));
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_LOGIC_ADAPTER));
// consumer.accept(new ItemStack(BfrBlocks.LASER_FOCUS_MATRIX));
// consumer.accept(new ItemStack(GeneratorsBlocks.REACTOR_GLASS));
//
// List<Holder<Chemical>> fusionFuelChemicals = MekanismAPI.CHEMICAL_REGISTRY.getTag(GeneratorTags.Chemicals.FUSION_FUEL).stream().flatMap(Named<Chemical>::stream).toList();
//
// for (Holder<Chemical> chemical : fusionFuelChemicals)
// {
// consumer.accept(ChemicalUtil.getFilledVariant(new ItemStack(GeneratorsItems.HOHLRAUM.get()), chemical));
// }
//
// }
//
// public static class FusionReactorCategoryWidget extends MultiblockWidget
// {
// private static final byte[][] PREVIEW_SHELL_PATTERN = {//
// {0, 0, 1, 0, 0}, //
// {0, 1, 2, 1, 0}, //
// {1, 2, 2, 2, 1}, //
// {0, 1, 2, 1, 0}, //
// {0, 0, 1, 0, 0}//
// };
//
// private static final double burnTemperature = 100_000_000.0D;
// private static final double plasmaHeatCapacity = 100.0D;
// private static final double noBurningFactor = 10.0D;
// private static final long requiredLaserEnergy = MathUtils.clampToLong(burnTemperature * plasmaHeatCapacity / noBurningFactor);
//
// private static final double burnRatio = 1.0D;
// private static final double plasmaCaseConductivity = 0.2D;
//
// protected CheckBoxWidget waterCooledCheckBox;
// protected IntSliderWithButtons portsWidget;
// protected IntSliderWithButtons logicAdaptersWidget;
// protected IntSliderWithButtons injectionRateWidget;
//
// public FusionReactorCategoryWidget()
// {
//
// }
//
// @Override
// protected void collectOtherConfigs(Consumer<AbstractWidget> consumer)
// {
// super.collectOtherConfigs(consumer);
//
// consumer.accept(this.waterCooledCheckBox = new CheckBoxWidget(0, 0, 0, 0, Component.translatable("text.jei_mekanism_multiblocks.specs.water_cooled"), false));
// this.waterCooledCheckBox.addSelectedChangedHandler(this::onWaterCooledChanged);
// consumer.accept(this.portsWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.ports", 0, 0, 0));
// this.portsWidget.getSlider().addValueChangeHanlder(this::onPortsChanged);
// consumer.accept(this.logicAdaptersWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.logic_adapters", 0, 0, 0));
// this.logicAdaptersWidget.getSlider().addValueChangeHanlder(this::onLogicAdaptersChanged);
// consumer.accept(this.injectionRateWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.injection_rate", new Mod2IntSliderWidget(0, 0, 0, 0, Component.empty(), 0, 0,
// FluidInstance.BUCKET_VOLUME, 1)));
// this.injectionRateWidget.getSlider().addValueChangeHanlder(this::onInjectionRateChanged);
//
// this.updatePortsSliderLimit();
// this.updateInjectionRateSliderLimit();
// }
//
// @Override
// public void load(CompoundTag tag)
// {
// super.load(tag);
//
// this.setWaterCooled(tag.getBoolean("WaterCooled"));
// this.setPortCount(tag.getInt("PortCount"));
// this.setLogicAdapterCount(tag.getInt("LogicAdapterCount"));
// this.setInjectionRate(tag.getInt("InjectionRate"));
// }
//
// @Override
// public void save(CompoundTag tag)
// {
// super.save(tag);
//
// tag.putBoolean("WaterCooled", this.isWaterCooled());
// tag.putInt("PortCount", this.getPortCount());
// tag.putInt("LogicAdapterCount", this.getLogicAdapterCount());
// tag.putInt("InjectionRate", this.getInjectionRate());
// }
//
// @Override
// protected void onDimensionChanged()
// {
// super.onDimensionChanged();
//
// this.updatePortsSliderLimit();
// }
//
// @Override
// public int getEdgeBlocks()
// {
// // 36 Totals
// return 8 + 8 + 4 + 8 + 8;
// }
//
// @Override
// public int getSideBlocks()
// {
// // 30 Totals
// // 1 Controller
// // 1 Laser Focus Matrix
// return 5 + 4 + 12 + 4 + 5 - 2;
// }
//
// public void updatePortsSliderLimit()
// {
// IntSliderWidget portsSlider = this.portsWidget.getSlider();
// int minPorts = portsSlider.getMinValue();
// int ports = portsSlider.getValue();
// portsSlider.setMinValue(this.isWaterCooled() ? 4 : 2);
// portsSlider.setMaxValue(this.getSideBlocks());
// portsSlider.setValue(ports + (portsSlider.getMinValue() - minPorts));
//
// this.updateLogicAdaptersSliderLimit();
// }
//
// public void updateLogicAdaptersSliderLimit()
// {
// IntSliderWidget adaptersSlider = this.logicAdaptersWidget.getSlider();
// int adapters = adaptersSlider.getValue();
// adaptersSlider.setMaxValue(this.getSideBlocks() - this.getPortCount());
// adaptersSlider.setValue(adapters);
// }
//
// public void updateInjectionRateSliderLimit()
// {
// IntSliderWidget injectionRateSlider = this.injectionRateWidget.getSlider();
// int injectionRate = injectionRateSlider.getValue();
// injectionRateSlider.setMinValue(this.getMinInjectionRate(this.isWaterCooled()));
// injectionRateSlider.setValue(injectionRate);
//
// this.updateInjectionRateInfoMessage();
// }
//
// protected void onPortsChanged(int ports)
// {
// this.updateLogicAdaptersSliderLimit();
// this.markNeedUpdate();
// }
//
// protected void onLogicAdaptersChanged(int logicAdapters)
// {
// this.markNeedUpdate();
// }
//
// protected void onInjectionRateChanged(int injectionRate)
// {
// this.markNeedUpdate();
// this.updateInjectionRateInfoMessage();
// }
//
// protected void onWaterCooledChanged(boolean waterCooled)
// {
// this.updatePortsSliderLimit();
// this.updateInjectionRateSliderLimit();
//
// this.markNeedUpdate();
// }
//
// public int getMinInjectionRate(boolean waterCooled)
// {
// double k = active ? MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get() : 0.0D;
// double caseAirConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
// double aMin = burnTemperature * burnRatio * plasmaCaseConductivity * (k + caseAirConductivity) / (MekanismGeneratorsConfig.generators.energyPerFusionFuel.get() * burnRatio * (plasmaCaseConductivity
// + k + caseAirConductivity) - plasmaCaseConductivity * (k + caseAirConductivity));
// return 2 * Mth.ceil(aMin / 2.0D);
// }
//
// public void updateInjectionRateInfoMessage()
// {
// if (this.isWaterCooled())
// {
// int limitedInjectionRate = Math.min(this.getInjectionRate(), FusionReactorMultiblockData.MAX_INJECTION);
// Component tooltip = Component.translatable("text.jei_mekanism_multiblocks.tooltip.need_set_injection_rate", limitedInjectionRate);
// this.waterCooledCheckBox.setTooltipMessage(tooltip);
// this.injectionRateWidget.setTooltipMessage(tooltip);
// }
// else
// {
// this.waterCooledCheckBox.setTooltipMessage();
// this.injectionRateWidget.setTooltipMessage();
// }
//
// }
//
// @Override
// public boolean canCreatePreview()
// {
// return true;
// }
//
// @Override
// protected void fillPreview(IPreviewBuilder builder)
// {
// super.fillPreview(builder);
//
// BlockPos controllerPos = new BlockPos(2, 4, 2);
// BlockPos laserFocusMatrixPos = new BlockPos(2, 2, 4);
//
// BlockState frameState = BfrBlocks.FUSION_REACTOR_FRAME.defaultState();
// BlockState sideState = this.isUseGlass() ? this.getGlassBlock().defaultBlockState() : frameState;
// PreviewSelector framePositions = PreviewSelectors.shellPattern(PREVIEW_SHELL_PATTERN, value -> value == 1);
// PreviewSelector sidePositions = PreviewSelectors.shellPattern(PREVIEW_SHELL_PATTERN, value -> value == 2);
// PreviewSelector portPositions = PreviewSelectors.shellSidesCCW().and(sidePositions);
//
// builder.setBlock(framePositions, frameState);
// builder.setBlock(sidePositions, sideState);
// builder.setBlock(controllerPos, BfrBlocks.FUSION_REACTOR_CONTROLLER.defaultState());
// builder.setBlock(laserFocusMatrixPos, BfrBlocks.LASER_FOCUS_MATRIX.defaultState());
// builder.replaceBlock(portPositions, sideState, BfrBlocks.FUSION_REACTOR_PORT.defaultState(), this.getPortCount());
// builder.replaceBlock(portPositions, sideState, BfrBlocks.FUSION_REACTOR_LOGIC_ADAPTER.defaultState(), this.getLogicAdapterCount());
// }
//
// @Override
// protected void collectCost(ICostConsumer consumer)
// {
// super.collectCost(consumer);
//
// int edges = this.getEdgeBlocks();
// int sides = this.getSideBlocks();
// int ports = this.getPortCount();
// sides -= ports;
// int logicAdapter = this.getLogicAdapterCount();
// sides -= logicAdapter;
//
// int frames = 0;
// int glasses = 0;
//
// if (this.isUseGlass())
// {
// frames = edges;
// glasses = sides;
// }
// else
// {
// frames = edges + sides;
// glasses = 0;
// }
//
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_CONTROLLER));
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_FRAME, frames));
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_PORT, ports));
// consumer.accept(new ItemStack(BfrBlocks.FUSION_REACTOR_LOGIC_ADAPTER, logicAdapter));
// consumer.accept(new ItemStack(BfrBlocks.LASER_FOCUS_MATRIX));
// consumer.accept(new ItemStack(this.getGlassBlock(), glasses));
// }
//
// @Override
// protected void collectResult(Consumer<AbstractWidget> consumer)
// {
// super.collectResult(consumer);
//
// int injectionRate = this.getInjectionRate();
// int limitedInjectionRate = Math.min(injectionRate, FusionReactorMultiblockData.MAX_INJECTION);
// long waterTank = MekanismGeneratorsConfig.generators.fusionWaterPerInjection.get() * limitedInjectionRate;
// long steamTank = MekanismGeneratorsConfig.generators.fusionSteamPerInjection.get() * limitedInjectionRate;
// long fuelTank = MekanismGeneratorsConfig.generators.fusionFuelCapacity.get();
//
// // https://github.com/igentuman/Better-Fusion-Reactor/blob/174d3d5b3f6082bbf0951e8d830d69e48980a7eb/src/main/java/igentuman/bfr/common/content/fusion/BFReactorMultiblockData.java#L665C8-L665C9
// long energyFusionFuel = MathUtils.clampToLong(MekanismGeneratorsConfig.generators.energyPerFusionFuel.get() * (2.0D / 3.0D));
// double casingThermalConductivity = MekanismGeneratorsConfig.generators.fusionCasingThermalConductivity.get();
// double casingTemp = MathUtils.multiplyClamped(energyFusionFuel, injectionRate) / casingThermalConductivity;
// long steamProduction = 0L;
//
// if (this.isWaterCooled())
// {
// double waterHeatingRatio = MekanismGeneratorsConfig.generators.fusionWaterHeatingRatio.get();
// double wateredCasingTemp = MathUtils.multiplyClamped(energyFusionFuel, injectionRate) / (casingThermalConductivity + waterHeatingRatio);
// double waterHeat = waterHeatingRatio * wateredCasingTemp;
// steamProduction = (long) (HeatUtils.getSteamEnergyEfficiency() * waterHeat / HeatUtils.getWaterThermalEnthalpy());
// steamProduction = Math.min(steamProduction, waterTank);
//
// double coolingHeat = steamProduction / HeatUtils.getSteamEnergyEfficiency() * HeatUtils.getWaterThermalEnthalpy();
// double coolingCasingTemp = coolingHeat / casingThermalConductivity;
// casingTemp -= coolingCasingTemp;
// }
//
// double fusionThermocoupleEfficiency = MekanismGeneratorsConfig.generators.fusionThermocoupleEfficiency.get();
// double passiveGeneration = fusionThermocoupleEfficiency * casingThermalConductivity * casingTemp;
// consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.passive_generation"), Component.translatable("%s/t",
// VolumeTextHelper.formatFE(MathUtils.clampToLong(passiveGeneration)).getTextComponent())));
//
// if (steamProduction > 0L)
// {
// consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.steam_production"), VolumeTextHelper.formatMBt(steamProduction)));
// }
//
// ResultWidget requiredLaserEnergyWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.required_laser_energy"),
// VolumeTextHelper.formatFE(requiredLaserEnergy).getTextComponent());
// MultiblockCategory<? extends LaserWidget> lasersCategory = JEI_MekanismMultiblocks_JeiPlugin.instance().getCategory(LasersCategory.RECIPE_TYPE);
//
// if (lasersCategory != null)
// {
// requiredLaserEnergyWidget.setTooltipMessage(Component.translatable("text.jei_mekanism_multiblocks.tooltip.click_to_simulate", lasersCategory.getName()));
// requiredLaserEnergyWidget.addPressHandler(this::onResultWidgetPress);
// }
//
// consumer.accept(requiredLaserEnergyWidget);
// consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.fuel_tank"), VolumeTextHelper.formatMB(fuelTank)));
//
// if (this.isWaterCooled())
// {
// Component injectionRateTooltip = Component.translatable("text.jei_mekanism_multiblocks.tooltip.need_set_injection_rate", limitedInjectionRate);
// ResultWidget watTankWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.water_tank"), VolumeTextHelper.formatMB(waterTank));
// watTankWidget.setTooltipMessage(injectionRateTooltip);
// consumer.accept(watTankWidget);
// ResultWidget steamTankWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.steam_tank"), VolumeTextHelper.formatMB(steamTank));
// steamTankWidget.setTooltipMessage(injectionRateTooltip);
// consumer.accept(steamTankWidget);
// }
//
// consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.energy_capacity"),
// VolumeTextHelper.formatFE(MekanismGeneratorsConfig.generators.fusionEnergyCapacity.get()).getTextComponent()));
// }
//
// private void onResultWidgetPress(ResultWidget widget)
// {
// LaserWidget lasers = JEI_MekanismMultiblocks_JeiPlugin.instance().getWidget(LasersCategory.RECIPE_TYPE);
// lasers.setTargetEnergy(requiredLaserEnergy);
// lasers.showResultPanel();
//
// JEI_MekanismMultiblocks_JeiPlugin.instance().getJeiRuntime().getRecipesGui().showTypes(Arrays.asList(LasersCategory.RECIPE_TYPE));
// }
//
// public int getPortCount()
// {
// return this.portsWidget.getSlider().getValue();
// }
//
// public void setPortCount(int portCount)
// {
// this.portsWidget.getSlider().setValue(portCount);
// }
//
// public int getLogicAdapterCount()
// {
// return this.logicAdaptersWidget.getSlider().getValue();
// }
//
// public void setLogicAdapterCount(int logicAdapterCount)
// {
// this.logicAdaptersWidget.getSlider().setValue(logicAdapterCount);
// }
//
// public int getInjectionRate()
// {
// return this.injectionRateWidget.getSlider().getValue();
// }
//
// public void setInjectionRate(int injectionRate)
// {
// this.injectionRateWidget.getSlider().setValue(injectionRate);
// }
//
// public boolean isWaterCooled()
// {
// return this.waterCooledCheckBox.isSelected();
// }
//
// public void setWaterCooled(boolean waterCooled)
// {
// this.waterCooledCheckBox.setSelected(waterCooled);
// }
//
// @Override
// public int getDimensionWidthMin()
// {
// return 5;
// }
//
// @Override
// public int getDimensionWidthMax()
// {
// return 5;
// }
//
// @Override
// public int getDimensionLengthMin()
// {
// return 5;
// }
//
// @Override
// public int getDimensionLengthMax()
// {
// return 5;
// }
//
// @Override
// public int getDimensionHeightMin()
// {
// return 5;
// }
//
// @Override
// public int getDimensionHeightMax()
// {
// return 5;
// }
//
// @Override
// public Block getGlassBlock()
// {
// return GeneratorsBlocks.REACTOR_GLASS.get();
// }
//
// }
//
// }
