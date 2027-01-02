package giselle.jei_mekanism_multiblocks.client.jei.category;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import giselle.jei_mekanism_multiblocks.client.gui.CheckBoxWidget;
import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWidget;
import giselle.jei_mekanism_multiblocks.client.gui.IntSliderWithButtons;
import giselle.jei_mekanism_multiblocks.client.jei.CostWidget;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockCategory;
import giselle.jei_mekanism_multiblocks.client.jei.MultiblockWidget;
import giselle.jei_mekanism_multiblocks.client.jei.ResultWidget;
import giselle.jei_mekanism_multiblocks.client.preview.IPreviewBuilder;
import giselle.jei_mekanism_multiblocks.client.preview.PreviewSelectors;
import giselle.jei_mekanism_multiblocks.common.util.VolumeTextHelper;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalIds;
import mekanism.api.datamaps.IMekanismDataMapTypes;
import mekanism.api.datamaps.chemical.attribute.HeatedCoolant;
import mekanism.api.heat.HeatAPI;
import mekanism.api.math.MathUtils;
import mekanism.common.Mekanism;
import mekanism.common.MekanismLang;
import mekanism.common.config.MekanismConfig;
import mekanism.common.content.boiler.BoilerMultiblockData;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.util.HeatUtils;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public class BoilerCategory extends MultiblockCategory<BoilerCategory.BoilerWidget>
{
	public static final IRecipeType<BoilerCategory.BoilerWidget> RECIPE_TYPE = createRecipeType(Mekanism.rl("boiler"), BoilerWidget.class);

	public BoilerCategory(IGuiHelper helper)
	{
		super(helper, RECIPE_TYPE, MekanismLang.BOILER.translate(), new ItemStack(MekanismBlocks.BOILER_VALVE));
	}

	@Override
	protected void getRecipeCatalystItemStacks(Consumer<ItemStack> consumer)
	{
		super.getRecipeCatalystItemStacks(consumer);
		consumer.accept(new ItemStack(MekanismBlocks.BOILER_CASING));
		consumer.accept(new ItemStack(MekanismBlocks.BOILER_VALVE));
		consumer.accept(new ItemStack(MekanismBlocks.PRESSURE_DISPERSER));
		consumer.accept(new ItemStack(MekanismBlocks.SUPERHEATING_ELEMENT));
		consumer.accept(new ItemStack(MekanismBlocks.STRUCTURAL_GLASS));
	}

	public static class BoilerWidget extends MultiblockWidget
	{
		protected CheckBoxWidget forSodiumCoolingCheckBox;
		protected IntSliderWithButtons valvesWidget;
		protected IntSliderWithButtons steamHeightWidget;
		protected IntSliderWithButtons heatingElementsWidget;

		private boolean needMoreHeatingElements;

		@Override
		protected void collectOtherConfigs(Consumer<AbstractWidget> consumer)
		{
			super.collectOtherConfigs(consumer);

			consumer.accept(this.forSodiumCoolingCheckBox = new CheckBoxWidget(0, 0, 0, 0, Component.translatable("text.jei_mekanism_multiblocks.specs.for_sodium_cooling"), false));
			this.forSodiumCoolingCheckBox.addSelectedChangedHandler(this::onForSodiumCoolingChanged);

			consumer.accept(this.valvesWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.valves", 0, 0, 0));
			this.valvesWidget.getSlider().addValueChangeHanlder(this::onValvesChanged);
			consumer.accept(this.steamHeightWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.steam_height", 0, 1, 0));
			this.steamHeightWidget.getSlider().addValueChangeHanlder(this::onSteamHeightChanged);
			this.steamHeightWidget.setTooltipMessage(Component.translatable("text.jei_mekanism_multiblocks.tooltip.steam_height", MekanismBlocks.PRESSURE_DISPERSER.getTextComponent()));
			consumer.accept(this.heatingElementsWidget = new IntSliderWithButtons(0, 0, 0, 0, "text.jei_mekanism_multiblocks.specs.heating_elements", 0, 1, 0));
			this.heatingElementsWidget.getSlider().addValueChangeHanlder(this::onHeatingElementsChanged);

			this.updateSlidersLimit();
		}

		@Override
		public void load(CompoundTag tag)
		{
			super.load(tag);

			this.setForSodiumCooling(tag.getBooleanOr("ForSodiumCooling", false));
			this.setValveCount(tag.getIntOr("ValveCount", 0));
			this.setSteamHeight(tag.getIntOr("SteamHeight", 0));
			this.setHeatingElementCount(tag.getIntOr("HeatingElementCount", 0));
		}

		@Override
		public void save(CompoundTag tag)
		{
			super.save(tag);

			tag.putBoolean("ForSodiumCooling", this.isForSodiumCooling());
			tag.putInt("ValveCount", this.getValveCount());
			tag.putInt("SteamHeight", this.getSteamHeight());
			tag.putInt("HeatingElementCount", this.getHeatingElementCount());
		}

		@Override
		protected void onDimensionChanged()
		{
			super.onDimensionChanged();

			this.updateSlidersLimit();

			if (this.isForSodiumCooling())
			{
				this.calculatePreferredSodiumCoolingLayout();
			}

		}

		public void calculatePreferredSodiumCoolingLayout()
		{
			IntSliderWidget steamHeightSlider = this.steamHeightWidget.getSlider();
			IntSliderWidget heatingElementsSlider = this.heatingElementsWidget.getSlider();
			double maxBoil = 0.0D;
			int preferredSteamHeight = 0;
			int preferredHeatingElementCount = 0;

			// long nano = System.nanoTime();
			int steamHeight = steamHeightSlider.getMinValue();
			int heatingElementCount = heatingElementsSlider.getMinValue();

			while (true)
			{
				if (steamHeight > steamHeightSlider.getMaxValue() || heatingElementCount > this.getMaxHeatingElements(steamHeight))
				{
					break;
				}

				BoilerCoolingSimulation simulation = this.simulateSodiumCooling(steamHeight, heatingElementCount);

				if (simulation.boilRate > maxBoil)
				{
					maxBoil = simulation.boilRate;
					preferredSteamHeight = steamHeight;
					preferredHeatingElementCount = heatingElementCount;
				}

				if (simulation.needMoreSuperHeatingElements)
				{
					heatingElementCount++;
				}
				else if (simulation.needMoreSteamVolume)
				{
					steamHeight++;
				}
				else
				{
					break;
				}

			}

			// System.out.println("Simulation for " + (System.nanoTime() - nano) / 1000_000D + "ms");

			if (preferredSteamHeight > 0)
			{
				this.setSteamHeight(preferredSteamHeight);
				this.setHeatingElementCount(preferredHeatingElementCount);
			}
		}

		public void updateSlidersLimit()
		{
			IntSliderWidget valvesSlider = this.valvesWidget.getSlider();
			int minValves = valvesSlider.getMinValue();
			int valves = valvesSlider.getValue();
			valvesSlider.setMinValue(this.isForSodiumCooling() ? 4 : 2);
			valvesSlider.setMaxValue(this.getSideBlocks());
			valvesSlider.setValue(valves + (valvesSlider.getMinValue() - minValves));

			IntSliderWidget steamHeightSlider = this.steamHeightWidget.getSlider();
			int steamHeight = steamHeightSlider.getValue();
			steamHeightSlider.setMaxValue(this.getInnerAdjustableHeight() + steamHeightSlider.getMinValue());
			steamHeightSlider.setValue(steamHeight);

			this.updateHeatingHeightSliderLimit();
		}

		protected void onValvesChanged(int valves)
		{
			this.markNeedUpdate();
		}

		protected void onSteamHeightChanged(int height)
		{
			this.updateHeatingHeightSliderLimit();
			this.markNeedUpdate();
		}

		public void updateHeatingHeightSliderLimit()
		{
			IntSliderWidget heatingElementsSlider = this.heatingElementsWidget.getSlider();
			int heatingElements = heatingElementsSlider.getValue();
			heatingElementsSlider.setMaxValue(this.getMaxHeatingElements(this.getSteamHeight()));
			heatingElementsSlider.setValue(heatingElements);
		}

		public int getMaxHeatingElements(int steamHeight)
		{
			Vec3i inner = this.getDimensionInner();
			return (this.getInnerAdjustableHeight() - steamHeight + 2) * (inner.getX() * inner.getZ());
		}

		protected void onHeatingElementsChanged(int elements)
		{
			this.markNeedUpdate();
		}

		protected void onForSodiumCoolingChanged(boolean forSodiumCooling)
		{
			this.updateSlidersLimit();

			if (forSodiumCooling)
			{
				this.calculatePreferredSodiumCoolingLayout();
			}

			this.markNeedUpdate();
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

			Vec3i dimension = this.getDimension();
			int pressureDispenserY = dimension.getY() - 1 - this.getSteamHeight();
			int superheatingElementY = dimension.getY() - 2 - this.getSteamHeight();

			BlockState edgeState = MekanismBlocks.BOILER_CASING.defaultState();
			BlockState valveState = MekanismBlocks.BOILER_VALVE.defaultState();
			BlockState sideState = this.isUseGlass() ? this.getGlassBlock().defaultBlockState() : edgeState;

			builder.setBlockShell(edgeState, sideState);
			builder.replaceBlock(PreviewSelectors.shellSidesCCW(), sideState, valveState, this.getValveCount());
			builder.setBlock(PreviewSelectors.innerPlane(_ -> pressureDispenserY), MekanismBlocks.PRESSURE_DISPERSER.defaultState());
			builder.setBlock(PreviewSelectors.innerCube(_ -> 1, _ -> superheatingElementY), MekanismBlocks.SUPERHEATING_ELEMENT.defaultState(), this.getHeatingElementCount());
		}

		@Override
		protected void collectCost(ICostConsumer consumer)
		{
			super.collectCost(consumer);

			int edges = this.getEdgeBlocks();
			int sides = this.getSideBlocks();
			int valves = this.getValveCount();
			sides -= valves;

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
			}

			consumer.accept(new ItemStack(MekanismBlocks.BOILER_CASING, casings));
			consumer.accept(new ItemStack(MekanismBlocks.BOILER_VALVE, valves));
			consumer.accept(new ItemStack(this.getGlassBlock(), glasses));

			consumer.accept(new ItemStack(MekanismBlocks.PRESSURE_DISPERSER, this.getPressureDispenserCount()));
			CostWidget heatingElements = consumer.accept(new ItemStack(MekanismBlocks.SUPERHEATING_ELEMENT, this.getHeatingElementCount()));

			if (this.needMoreHeatingElements)
			{
				heatingElements.setLabelTextColor(0xFF8000);
				heatingElements.setHeadTooltip(Component.translatable("text.jei_mekanism_multiblocks.tooltip.value_limited", Component.translatable("text.jei_mekanism_multiblocks.result.boil_rate_with", new FluidStack(Fluids.WATER, 1).getHoverName())).withStyle(ChatFormatting.RED),
						Component.translatable("text.jei_mekanism_multiblocks.tooltip.need_more", MekanismBlocks.SUPERHEATING_ELEMENT.getTextComponent()).withStyle(ChatFormatting.RED));
			}

		}

		@Override
		protected void collectResult(Consumer<AbstractWidget> consumer)
		{
			super.collectResult(consumer);

			int steamHeight = this.getSteamHeight();
			int heatingElementCount = this.getHeatingElementCount();

			if (this.isForSodiumCooling())
			{
				BoilerCoolingSimulation simulation = this.simulateSodiumCooling(steamHeight, heatingElementCount);
				// System.out.println("needMoreSteamVolume: " + simulation.needMoreSteamVolume);
				// System.out.println("needMoreSuperHeatingElemetns: " + simulation.needMoreSuperHeatingElemetns);

				ResultWidget boilRateWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.boil_rate_with", new FluidStack(Fluids.WATER, 1).getHoverName()), VolumeTextHelper.formatMBt(simulation.boilRate));
				ResultWidget coolingRateWidget = new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.cooling_rate_with", Chemical.getTranslatedName(ChemicalIds.SODIUM)), VolumeTextHelper.formatMBt(simulation.coolingRate));

				this.needMoreHeatingElements = false;

				if (simulation.needMoreSuperHeatingElements)
				{
					IntSliderWidget heatingElementsSlider = this.heatingElementsWidget.getSlider();
					int testHeatingElementCount = Math.min(heatingElementCount + 1, heatingElementsSlider.getMaxValue());
					BoilerCoolingSimulation simulation2 = this.simulateSodiumCooling(steamHeight, testHeatingElementCount);

					if (simulation2.boilRate > simulation.boilRate)
					{
						this.needMoreHeatingElements = true;
						boilRateWidget.getValueLabel().setLabelTextColor(0xFF8000);
						boilRateWidget.setTooltipMessage(//
								Component.translatable("text.jei_mekanism_multiblocks.tooltip.limited").withStyle(ChatFormatting.RED), //
								Component.translatable("text.jei_mekanism_multiblocks.tooltip.need_more", MekanismBlocks.SUPERHEATING_ELEMENT.getTextComponent()).withStyle(ChatFormatting.RED)//
						);
					}

				}

				consumer.accept(boilRateWidget);
				consumer.accept(coolingRateWidget);
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.water_tank"), VolumeTextHelper.formatMB(simulation.waterTank)));
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.steam_tank"), VolumeTextHelper.formatMB(simulation.steamTank)));
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.heated_coolant_tank"), VolumeTextHelper.formatMB(simulation.heatedCoolantTank)));
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.cooled_coolant_tank"), VolumeTextHelper.formatMB(simulation.cooledCoolantTank)));
			}
			else
			{
				int steamVolume = this.getSteamVolume(steamHeight);
				int waterVolume = this.getWaterVolume(steamHeight, heatingElementCount);

				double boilCapacity = MekanismConfig.general.superheatingHeatTransfer.get() * this.getHeatingElementCount() / HeatUtils.getWaterThermalEnthalpy();
				boilCapacity = MathUtils.clampToLong(boilCapacity * HeatUtils.getSteamEnergyEfficiency());

				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.boil_capacity"), VolumeTextHelper.formatMBt(boilCapacity)));
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.water_tank"), VolumeTextHelper.formatMB(this.getWaterTank(waterVolume))));
				consumer.accept(new ResultWidget(Component.translatable("text.jei_mekanism_multiblocks.result.steam_tank"), VolumeTextHelper.formatMB(this.getSteamTank(steamVolume))));
			}

		}

		public BoilerCoolingSimulation simulateSodiumCooling(int steamHeight, int heatingElementCount)
		{
			BoilerCoolingSimulation simulation = this.createSodiumCoolingSimulation(steamHeight, heatingElementCount, getHeatedCoolant().conductivity(), getHeatedCoolant().thermalEnthalpy());
			simulation.cycleForStableBoil();

			return simulation;
		}

		public BoilerCoolingSimulation createSodiumCoolingSimulation(int steamHeight, int heatingElementCount, double coolantConductivity, double coolantThermalEnthalpy)
		{
			int steamVolume = this.getSteamVolume(steamHeight);
			int waterVolume = this.getWaterVolume(steamHeight, heatingElementCount);

			BoilerCoolingSimulation simulation = new BoilerCoolingSimulation();
			simulation.heatCapacity = this.getHeatCapacity();
			simulation.steamTank = this.getSteamTank(steamVolume);
			simulation.heatedCoolantTank = this.getHeatedCoolantTank(waterVolume);
			simulation.waterTank = this.getWaterTank(waterVolume);
			simulation.cooledCoolantTank = this.getCooledCoolantTank(steamVolume);
			simulation.superHeatingElements = heatingElementCount;

			simulation.coolantConductivity = coolantConductivity;
			simulation.coolantThermalEnthalpy = coolantThermalEnthalpy;

			return simulation;
		}

		public double getHeatCapacity()
		{
			return BoilerMultiblockData.CASING_HEAT_CAPACITY * this.getDimensionCasingBlocks();
		}

		public int getWaterVolume(int steamHeight, int heatingElenmentCount)
		{
			Vec3i outer = this.getDimension();
			int outerSquare = outer.getX() * outer.getZ();
			Vec3i inner = this.getDimensionInner();
			int innerSquare = inner.getX() * inner.getZ();
			return (outerSquare * inner.getY()) - (this.getSteamVolume(steamHeight) - outerSquare + innerSquare) - (heatingElenmentCount - innerSquare);
		}

		public int getSteamVolume(int steamHeight)
		{
			Vec3i outer = this.getDimension();
			return outer.getX() * outer.getZ() * steamHeight;
		}

		public long getWaterTank(int waterVolume)
		{
			return waterVolume * MekanismConfig.general.boilerWaterPerTank.get();
		}

		public long getSteamTank(int steamVolume)
		{
			return steamVolume * MekanismConfig.general.boilerSteamPerTank.get();
		}

		public long getHeatedCoolantTank(int steamVolume)
		{
			return steamVolume * MekanismConfig.general.boilerHeatedCoolantPerTank.get();
		}

		public long getCooledCoolantTank(int waterVolume)
		{
			return waterVolume * MekanismConfig.general.boilerCooledCoolantPerTank.get();
		}

		public int getPressureDispenserCount()
		{
			Vec3i inner = this.getDimensionInner();
			return inner.getX() * inner.getZ();
		}

		public int getInnerAdjustableHeight()
		{
			return this.getDimensionInner().getY() - 2;
		}

		public int getValveCount()
		{
			return this.valvesWidget.getSlider().getValue();
		}

		public void setValveCount(int valveCount)
		{
			this.valvesWidget.getSlider().setValue(valveCount);
		}

		public boolean isForSodiumCooling()
		{
			return this.forSodiumCoolingCheckBox.isSelected();
		}

		public void setForSodiumCooling(boolean forSodiumCooling)
		{
			this.forSodiumCoolingCheckBox.setSelected(forSodiumCooling);
		}

		public int getSteamHeight()
		{
			return this.steamHeightWidget.getSlider().getValue();
		}

		public void setSteamHeight(int height)
		{
			this.steamHeightWidget.getSlider().setValue(height);
		}

		public int getHeatingElementCount()
		{
			return this.heatingElementsWidget.getSlider().getValue();
		}

		public void setHeatingElementCount(int heatingElementCount)
		{
			this.heatingElementsWidget.getSlider().setValue(heatingElementCount);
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
			return 4;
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

	public static @Nullable HeatedCoolant getHeatedCoolant()
	{
		RegistryAccess registryAccess = Minecraft.getInstance().level.registryAccess();
		return registryAccess.holderOrThrow(ChemicalIds.SUPERHEATED_SODIUM).getData(IMekanismDataMapTypes.INSTANCE.heatedChemicalCoolant());
	}

	public static class BoilerCoolingSimulation
	{
		public double heatCapacity;
		public long heatedCoolantTank;
		public long cooledCoolantTank;
		public long waterTank;
		public long steamTank;
		public double coolantConductivity;
		public double coolantThermalEnthalpy;
		public int superHeatingElements;

		public double heat;
		public double thermalHeat;
		public double boilHeat;
		public double heatOnTemp;
		public boolean needMoreSteamVolume;
		public boolean needMoreSuperHeatingElements;
		public long coolingRate;
		public long boilRate;

		public BoilerCoolingSimulation()
		{

		}

		public void reset()
		{
			this.heat = HeatAPI.AMBIENT_TEMP * this.heatCapacity;
		}

		public void cycleForStableBoil()
		{
			this.reset();

			long prevBoil = -1L;

			while (true)
			{
				this.tick();

				if (prevBoil > -1L && prevBoil >= this.boilRate)
				{
					break;
				}

				prevBoil = this.boilRate;
			}

		}

		public void cycleForStableTemp()
		{
			this.reset();

			double prevHeat = -1.0D;

			while (true)
			{
				this.tick();

				if (prevHeat > -1.0D && prevHeat >= this.heat)
				{
					break;
				}

				prevHeat = this.heat;
			}

		}

		public void tick()
		{
			double temp = this.heat / this.heatCapacity;

			double portionToCool = this.heatedCoolantTank * this.coolantConductivity;
			this.coolingRate = Math.round(portionToCool * (1.0D - (temp / getHeatedCoolant().temperature())));

			if (this.coolingRate > this.cooledCoolantTank)
			{
				this.coolingRate = this.cooledCoolantTank;
				this.needMoreSteamVolume = true;
			}
			else
			{
				this.needMoreSteamVolume = false;
			}

			this.thermalHeat = Math.max(this.coolingRate * this.coolantThermalEnthalpy, 0.0D);

			if (this.thermalHeat > 0.0D)
			{
				this.heat += this.thermalHeat;
			}

			double boilTemp = this.heat / this.heatCapacity;
			this.heatOnTemp = (boilTemp - HeatUtils.BASE_BOIL_TEMP) * (this.heatCapacity * MekanismConfig.general.boilerWaterConductivity.get());
			double boilingHeat = this.heatOnTemp;
			double heatingCapacity = MekanismConfig.general.superheatingHeatTransfer.get() * this.superHeatingElements;

			if (this.heatOnTemp > heatingCapacity)
			{
				boilingHeat = heatingCapacity;
				this.needMoreSuperHeatingElements = true;
			}
			else
			{
				this.needMoreSuperHeatingElements = false;
			}

			this.boilRate = Mth.floor(HeatUtils.getSteamEnergyEfficiency() * boilingHeat / HeatUtils.getWaterThermalEnthalpy());
			this.boilRate = Math.min(this.boilRate, Math.min(this.waterTank, this.steamTank));
			this.boilHeat = this.boilRate * HeatUtils.getWaterThermalEnthalpy() / HeatUtils.getSteamEnergyEfficiency();

			if (this.boilHeat > 0)
			{
				this.heat -= this.boilHeat;
			}

		}

	}

}
