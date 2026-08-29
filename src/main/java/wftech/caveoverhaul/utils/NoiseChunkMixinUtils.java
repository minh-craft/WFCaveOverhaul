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
	
	/**
	 * topY is not read by this predicate, so the result is a pure function of
	 * (x, y, z) and can be memoised per chunk. isBoundaryTail asks about nine
	 * positions per call, overlapping heavily with its neighbours' nine.
	 */
	public static boolean shouldSetToWater(int topY, int x, int y, int z) {
		BlockMemo memo = BlockMemo.get();
		int slot = memo.slot(x, y, z);

		if (slot < 0) {
			return shouldSetToWaterUncached(x, y, z);
		}
		if (memo.isComputed(slot, BlockMemo.WATER)) {
			return memo.value(slot, BlockMemo.WATER);
		}

		boolean result = shouldSetToWaterUncached(x, y, z);
		memo.store(slot, BlockMemo.WATER, result);
		return result;
	}

	private static boolean shouldSetToWaterUncached(int x, int y, int z) {

		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isWater(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isWater(x, y, z)) {
			return true;
		}
		
		return false;		
	}
	
	/**
	 * Only the leading cavern check reads topY, and only below y = -55. The river
	 * half underneath is a pure function of (x, y, z), so that half is memoised and
	 * the topY-dependent half is left alone -- evaluated first, exactly as before.
	 */
	public static boolean shouldSetToLava(int topY, int x, int y, int z) {

		if(y <= -55 && shouldSetToAirCaverns(topY, x, y, z)) {
			return true;
		}

		return shouldSetToLavaRivers(x, y, z);
	}

	/** The river half of shouldSetToLava: lava placed by a river layer, memoised. */
	public static boolean shouldSetToLavaRivers(int x, int y, int z) {
		BlockMemo memo = BlockMemo.get();
		int slot = memo.slot(x, y, z);

		if (slot < 0) {
			return shouldSetToLavaRiversUncached(x, y, z);
		}
		if (memo.isComputed(slot, BlockMemo.LAVA_RIVERS)) {
			return memo.value(slot, BlockMemo.LAVA_RIVERS);
		}

		boolean result = shouldSetToLavaRiversUncached(x, y, z);
		memo.store(slot, BlockMemo.LAVA_RIVERS, result);
		return result;
	}

	private static boolean shouldSetToLavaRiversUncached(int x, int y, int z) {

		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isLava(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isLava(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isLava(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isLava(x, y, z)) {
			return true;
		}
		
		return false;
		
	}
	
	public static boolean shouldSetToStone(int topY, int x, int y, int z) {

		/*
		 * isBelowRiverSupport(x, y, z) for one layer is just
		 *
		 *     L.isRiver(x, y+1, z) || L.isRiver(x, y+2, z)
		 *
		 * where isRiver dispatches to isLava for the lava layers and isWater for the
		 * water layers. OR-ing that across every layer therefore equals
		 *
		 *     (any river liquid at y+1) || (any river liquid at y+2)
		 *
		 * and "any river liquid" is exactly shouldSetToLavaRivers || shouldSetToWater --
		 * both memoised. Eleven layers x two probes collapses to four memo lookups.
		 */
		if(shouldSetToLavaRivers(x, y + 1, z) || shouldSetToWater(topY, x, y + 1, z)
				|| shouldSetToLavaRivers(x, y + 2, z) || shouldSetToWater(topY, x, y + 2, z)) {
			return true;
		}

		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isBelowWaterfallSupport(x, y, z)) {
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
		boolean anyBoundaryColumn =
				NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer3_Water.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer5_Water.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer6_Water.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer7_Water.INSTANCE.isBoundaryColumn(x, z)
				|| NoiseUndergroundRiver_Layer8_Water.INSTANCE.isBoundaryColumn(x, z);

		if(anyBoundaryColumn && NoiseUndergroundRiver.isBoundaryTail(x, y, z)) {
			return true;
		}
		
		return false;
	}
	
	public static boolean shouldSetToAirRivers(int topY, int x, int y, int z) {
		if(NoiseUndergroundRiver_Layer1_Lava1.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer1_Lava2.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer2_Lava.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Lava.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer3_Water.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water1.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer4_Water2.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer5_Water.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer6_Water.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer7_Water.INSTANCE.isAir(x, y, z)) {
			return true;
		} else if(NoiseUndergroundRiver_Layer8_Water.INSTANCE.isAir(x, y, z)) {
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
}
