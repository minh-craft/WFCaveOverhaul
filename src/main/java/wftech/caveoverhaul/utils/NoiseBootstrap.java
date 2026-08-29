package wftech.caveoverhaul.utils;

import wftech.caveoverhaul.carvertypes.NoiseCavernBaseFixFromNewCaves;
import wftech.caveoverhaul.carvertypes.NoiseCavernBottomLayer1;
import wftech.caveoverhaul.carvertypes.NoiseCavernBottomLayer2;
import wftech.caveoverhaul.carvertypes.NoiseCavernBottomLayerAbsolute;
import wftech.caveoverhaul.carvertypes.NoiseCavernMiddleLayer1;
import wftech.caveoverhaul.carvertypes.NoiseCavernMiddleLayer2;
import wftech.caveoverhaul.carvertypes.NoiseCavernTopLayer1;
import wftech.caveoverhaul.carvertypes.NoiseCavernTopLayer2;
import wftech.caveoverhaul.carvertypes.NoiseCavernTopLayer3;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer1_Lava1;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer1_Lava2;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer2_Lava;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer3_Lava;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer3_Water;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer4_Water1;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer4_Water2;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer5_Water;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer6_Water;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer7_Water;
import wftech.caveoverhaul.carvertypes.rivers.NoiseUndergroundRiver_Layer8_Water;

/**
 * Builds every noise instance up front, at server start.
 *
 * Two problems this solves:
 *
 *  1. Staleness. Every initialiser early-returns on `if (x != null)`, so in a single
 *     JVM session the noise was only ever seeded once. Quit to the title screen, load
 *     a different world, and the second world silently generated with the first
 *     world's seed. Clearing the fields before rebuilding fixes that.
 *
 *  2. Races. The lazy `if (x == null) init()` guards sit on plain static fields that
 *     parallel chunk workers hit simultaneously. The instances are effectively
 *     immutable once built, so the worst case was repeated initialisation rather than
 *     corruption, but it was never actually safe. Building everything before any
 *     worldgen starts means the lazy paths are never reached; the fields are also
 *     declared volatile so the values publish safely to the worker threads.
 *
 * The lazy guards are deliberately left in place as a fallback.
 */
public final class NoiseBootstrap {

	private NoiseBootstrap() {
	}

	/** Every river layer, in registration order. */
	private static NoiseUndergroundRiver[] rivers() {
		return new NoiseUndergroundRiver[] {
			NoiseUndergroundRiver_Layer1_Lava1.INSTANCE,
			NoiseUndergroundRiver_Layer1_Lava2.INSTANCE,
			NoiseUndergroundRiver_Layer2_Lava.INSTANCE,
			NoiseUndergroundRiver_Layer3_Lava.INSTANCE,
			NoiseUndergroundRiver_Layer3_Water.INSTANCE,
			NoiseUndergroundRiver_Layer4_Water1.INSTANCE,
			NoiseUndergroundRiver_Layer4_Water2.INSTANCE,
			NoiseUndergroundRiver_Layer5_Water.INSTANCE,
			NoiseUndergroundRiver_Layer6_Water.INSTANCE,
			NoiseUndergroundRiver_Layer7_Water.INSTANCE,
			NoiseUndergroundRiver_Layer8_Water.INSTANCE,
		};
	}

	/**
	 * Discards all cached noise and rebuilds it against the current world seed.
	 * Safe to call more than once; must be called after FabricUtils.server is set.
	 */
	public static synchronized void reinitAll() {
		clear();
		build();
	}

	private static void clear() {
		NoiseCavernBaseFixFromNewCaves.noise = null;
		NoiseCavernBaseFixFromNewCaves.domainWarp = null;

		NoiseCavernBottomLayer1.yNoise = null;
		NoiseCavernBottomLayer1.caveSizeNoise = null;
		NoiseCavernBottomLayer2.yNoise = null;
		NoiseCavernBottomLayer2.caveSizeNoise = null;
		NoiseCavernBottomLayerAbsolute.yNoise = null;
		NoiseCavernBottomLayerAbsolute.caveSizeNoise = null;
		NoiseCavernMiddleLayer1.yNoise = null;
		NoiseCavernMiddleLayer1.caveSizeNoise = null;
		NoiseCavernMiddleLayer2.yNoise = null;
		NoiseCavernMiddleLayer2.caveSizeNoise = null;
		NoiseCavernTopLayer1.yNoise = null;
		NoiseCavernTopLayer1.caveSizeNoise = null;
		NoiseCavernTopLayer2.yNoise = null;
		NoiseCavernTopLayer2.caveSizeNoise = null;
		NoiseCavernTopLayer3.yNoise = null;
		NoiseCavernTopLayer3.caveSizeNoise = null;

		NoiseUndergroundRiver.domainWarp = null;
		NoiseUndergroundRiver.noise = null;
		NoiseUndergroundRiver.noiseShouldCarveBase = null;
		NoiseUndergroundRiver.noiseYLevelBase = null;

		NoiseUndergroundRiver_Layer1_Lava1.mNoise = null;
		NoiseUndergroundRiver_Layer1_Lava1.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer1_Lava1.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer1_Lava2.mNoise = null;
		NoiseUndergroundRiver_Layer1_Lava2.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer1_Lava2.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer2_Lava.mNoise = null;
		NoiseUndergroundRiver_Layer2_Lava.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer2_Lava.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer3_Lava.mNoise = null;
		NoiseUndergroundRiver_Layer3_Lava.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer3_Lava.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer3_Water.mNoise = null;
		NoiseUndergroundRiver_Layer3_Water.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer3_Water.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer4_Water1.mNoise = null;
		NoiseUndergroundRiver_Layer4_Water1.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer4_Water1.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer4_Water2.mNoise = null;
		NoiseUndergroundRiver_Layer4_Water2.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer4_Water2.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer5_Water.mNoise = null;
		NoiseUndergroundRiver_Layer5_Water.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer5_Water.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer6_Water.mNoise = null;
		NoiseUndergroundRiver_Layer6_Water.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer6_Water.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer7_Water.mNoise = null;
		NoiseUndergroundRiver_Layer7_Water.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer7_Water.mNoiseYLevelBase = null;
		NoiseUndergroundRiver_Layer8_Water.mNoise = null;
		NoiseUndergroundRiver_Layer8_Water.mNoiseShouldCarveBase = null;
		NoiseUndergroundRiver_Layer8_Water.mNoiseYLevelBase = null;
	}

	private static void build() {
		NoiseCavernBaseFixFromNewCaves.initNoiseStatic();
		NoiseCavernBaseFixFromNewCaves.initDomainWarp();

		NoiseCavernBottomLayer1.initYNoiseStatic();
		NoiseCavernBottomLayer1.initCaveHeightMapStatic();
		NoiseCavernBottomLayer2.initYNoiseStatic();
		NoiseCavernBottomLayer2.initCaveHeightMapStatic();
		NoiseCavernBottomLayerAbsolute.initYNoiseStatic();
		NoiseCavernBottomLayerAbsolute.initCaveHeightMapStatic();
		NoiseCavernMiddleLayer1.initYNoiseStatic();
		NoiseCavernMiddleLayer1.initCaveHeightMapStatic();
		NoiseCavernMiddleLayer2.initYNoiseStatic();
		NoiseCavernMiddleLayer2.initCaveHeightMapStatic();
		NoiseCavernTopLayer1.initYNoiseStatic();
		NoiseCavernTopLayer1.initCaveHeightMapStatic();
		NoiseCavernTopLayer2.initYNoiseStatic();
		NoiseCavernTopLayer2.initCaveHeightMapStatic();
		NoiseCavernTopLayer3.initYNoiseStatic();
		NoiseCavernTopLayer3.initCaveHeightMapStatic();

		for (NoiseUndergroundRiver river : rivers()) {
			river.initAllNoise();
		}
	}
}
