package wftech.caveoverhaul.utils;

import net.minecraft.world.level.block.Blocks;
import wftech.caveoverhaul.carvertypes.NoiseCavernBottomLayer1;
import wftech.caveoverhaul.carvertypes.NoiseCavernBottomLayer2;
import wftech.caveoverhaul.carvertypes.NoiseCavernBottomLayerAbsolute;
import wftech.caveoverhaul.carvertypes.NoiseCavernMiddleLayer1;
import wftech.caveoverhaul.carvertypes.NoiseCavernMiddleLayer2;
import wftech.caveoverhaul.carvertypes.NoiseCavernTopLayer1;
import wftech.caveoverhaul.carvertypes.NoiseCavernTopLayer2;
import wftech.caveoverhaul.carvertypes.NoiseCavernTopLayer3;
import wftech.caveoverhaul.carvertypes.rivers.*;

public class NoiseChunkMixinUtils {
	
	public static boolean shouldSetToWater(int topY, int x, int y, int z) {
		// Resolve the column once; every layer below asks about this same (x, z).
		ColumnCache.Column col = ColumnCache.get().column(x, z);


		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isWater(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isWater(col, x, y, z)) {
			return true;
		}
		
		return false;		
	}
	
	public static boolean shouldSetToLava(int topY, int x, int y, int z) {

		if(y <= -55 && shouldSetToAirCaverns(topY, x, y, z)) {
			return true;
		}
		// Resolve the column once; every layer below asks about this same (x, z).
		ColumnCache.Column col = ColumnCache.get().column(x, z);


		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isLava(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isLava(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isLava(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isLava(col, x, y, z)) {
			return true;
		}
		
		return false;
		
	}
	
	public static boolean shouldSetToStone(int topY, int x, int y, int z) {
		// Resolve the column once; every layer below asks about this same (x, z).
		ColumnCache.Column col = ColumnCache.get().column(x, z);


		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isBelowRiverSupport(col, x, y, z)) {
			return true;
		}

		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isBelowWaterfallSupport(col, x, y, z)) {
			return true;
		}

		/*
		 * isBoundary() splits into a per-layer column test and a layer-independent
		 * tail. Since the tail is the same for every layer,
		 *
		 *     OR_layer (column_layer AND tail)  ==  (OR_layer column_layer) AND tail
		 *
		 * so the expensive tail runs once here instead of up to eleven times.
		 */
		if(anyBoundaryColumn(col, x, z) && NoiseUndergroundRiver.isBoundaryTail(x, y, z)) {
			return true;
		}
		
		return false;
	}
	
	public static boolean shouldSetToAirRivers(int topY, int x, int y, int z) {
		// Resolve the column once; every layer below asks about this same (x, z).
		ColumnCache.Column col = ColumnCache.get().column(x, z);

		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isAir(col, x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isAir(col, x, y, z)) {
			return true;
		}
		
		return false;
	}
	
	public static boolean shouldSetToAirCaverns(int topY, int x, int y, int z) {

		if( NoiseCavernBottomLayer1.shouldCarve(x, y, z) ) {
			return true;
		} else if( NoiseCavernBottomLayer2.shouldCarve(x, y, z) ) {
			return true;
		} else if( NoiseCavernBottomLayerAbsolute.shouldCarve(x, y, z) ) {
			return true;
		} else if( NoiseCavernMiddleLayer1.shouldCarve(x, y, z) ) {
			return true;
		} else if( NoiseCavernMiddleLayer2.shouldCarve(x, y, z) ) {
			return true;
		} else if( y < topY && NoiseCavernTopLayer1.shouldCarve(x, y, z) ) {
			return true;
		} else if( y < topY && NoiseCavernTopLayer2.shouldCarve(x, y, z) ) {
			return true;
		} else if( y < topY && NoiseCavernTopLayer3.shouldCarve(x, y, z) ) {
			return true;
		}
		
		return false;
	}

	public static boolean isAirBlock(int x, int y, int z){
		if(NoiseChunkMixinUtils.shouldSetToAirRivers(9999, x, y, z)) {
			return true;
		} else if(NoiseChunkMixinUtils.shouldSetToAirCaverns(9999, x, y, z)) {
			return true;
		}
		return false;
	}

	public static boolean isStoneBlock(int x, int y, int z){
		if(NoiseChunkMixinUtils.shouldSetToStone(9999, x, y, z)) {
			return true;
		}
		return false;
	}

	/**
	 * Whether any river layer's isBoundaryColumn() holds here.
	 *
	 * Every input is (x, z)-keyed, so this cannot change down a column -- but
	 * shouldSetToStone runs once per block and was re-deriving it across eleven layers
	 * every time. Cached in ColumnCache, which is already resident.
	 */
	private static boolean anyBoundaryColumn(ColumnCache.Column col, int x, int z) {

		if (!col.anyBoundaryColumnComputed) {
			col.anyBoundaryColumn =
					NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer3_Water.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer5_Water.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer6_Water.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer7_Water.INSTANCE.isBoundaryColumn(col, x, z)
					|| NoiseUndergroundRiver_Layer8_Water.INSTANCE.isBoundaryColumn(col, x, z);
			col.anyBoundaryColumnComputed = true;
		}

		return col.anyBoundaryColumn;
	}
}
