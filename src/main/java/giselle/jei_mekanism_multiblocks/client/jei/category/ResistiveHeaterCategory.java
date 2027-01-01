package giselle.jei_mekanism_multiblocks.client.jei.category;

import mekanism.api.heat.HeatAPI;
import mekanism.common.config.MekanismConfig;
import mekanism.common.tile.machine.TileEntityResistiveHeater;
import net.minecraft.core.Direction;

public class ResistiveHeaterCategory
{
	public static double getStableTemp(double heatToTransfer, double sinkTemp, double sinkHeatCapacity, double sinkInverseConduction)
	{
		double heatCapacity = TileEntityResistiveHeater.HEAT_CAPACITY;
		double totalInvConduction = sinkInverseConduction + TileEntityResistiveHeater.INVERSE_CONDUCTION_COEFFICIENT;

		return (heatToTransfer * totalInvConduction) * (heatCapacity + sinkHeatCapacity) / (heatCapacity * sinkHeatCapacity) + sinkTemp;
	}

	public static double getEnvironmentLossHeat(double ambientTemp, double heaterTemp)
	{
		double totalInvConduction = HeatAPI.AIR_INVERSE_COEFFICIENT + TileEntityResistiveHeater.INVERSE_INSULATION_COEFFICIENT + TileEntityResistiveHeater.INVERSE_CONDUCTION_COEFFICIENT;
		double tempToTransfer = (heaterTemp - ambientTemp) / totalInvConduction;
		return Direction.values().length * tempToTransfer * TileEntityResistiveHeater.HEAT_CAPACITY;
	}

	public static double getHeatTransferableEnergy(double heatToTransfer, double ambientTemp, double sinkTemp, double sinkHeatCapacity, double sinkInverseConduction)
	{
		double stableTemp = ResistiveHeaterCategory.getStableTemp(heatToTransfer, sinkTemp, sinkHeatCapacity, sinkInverseConduction);
		double envLossHeat = ResistiveHeaterCategory.getEnvironmentLossHeat(ambientTemp, stableTemp);
		return ResistiveHeaterCategory.getEnergyForHeat(heatToTransfer + envLossHeat);
	}

	public static double getEnergyForHeat(double heat)
	{
		return heat / MekanismConfig.general.resistiveHeaterEfficiency.get();
	}

}
