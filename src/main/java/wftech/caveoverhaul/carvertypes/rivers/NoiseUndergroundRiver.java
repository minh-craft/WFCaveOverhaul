package wftech.caveoverhaul.carvertypes.rivers;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import wftech.caveoverhaul.fastnoise.FastNoiseLite;
import wftech.caveoverhaul.fastnoise.FastNoiseLite.FractalType;
import wftech.caveoverhaul.fastnoise.FastNoiseLite.NoiseType;
import wftech.caveoverhaul.utils.ColumnCache;
import wftech.caveoverhaul.utils.FabricUtils;
import wftech.caveoverhaul.utils.NoiseChunkMixinUtils;

public class NoiseUndergroundRiver {

	public static int MAX_CAVE_SIZE_Y = 20;
	public static float NOISE_CUTOFF_RIVER = 0.92f;
	public static volatile FastNoiseLite domainWarp = null;
	public static volatile FastNoiseLite noise = null;
	public static volatile FastNoiseLite noiseShouldCarveBase = null;
	public static volatile FastNoiseLite noiseYLevelBase = null;

	public static final Direction[] HORIZONTAL_DIRECTIONS = {Direction.EAST, Direction.NORTH, Direction.SOUTH, Direction.WEST};

	protected void initNoise() {
		
		if(noise != null) {
			return;
		}		

		FastNoiseLite tnoise = new FastNoiseLite();
		tnoise.SetSeed((int) FabricUtils.server.getWorldData().worldGenOptions().seed());
		tnoise.SetNoiseType(NoiseType.OpenSimplex2); //SimplexFractal
		tnoise.SetFrequency(0.003f); //CHANGED was 0.003
		tnoise.SetFractalType(FractalType.Ridged);
		//Fractal gain = 0.2, but I think it does nothing for this use case
		tnoise.SetFractalOctaves(1);
		
		/*
		tnoise.SetDomainWarpType(DomainWarpType.OpenSimplex2);
		tnoise.SetDomainWarpAmp(75f);
		tnoise.SetDomainWarpGain(0.4f);
		tnoise.SetDomainWarpOctaves(2);
		tnoise.SetDomainWarpLacunarity(2.7f);
		tnoise.SetDomainWarpFrequency(0.018f);
		*/
		
		/*
		 * Is domain warp broken? WTF?
		 * ^ Yup. It's not true domain warp. Time to use my own solution.
		 */
		/*
		tnoise.SetDomainWarpType(DomainWarpType.OpenSimplex2);
		tnoise.SetDomainWarpAmp(75f); //lowered from 75f to 35f //CHANGED
		//noise.SetDomainWarpGain(0.4f);
		//tnoise.SetDomainWarpOctaves(2);
		tnoise.SetDomainWarpLacunarity(2.7f);
		tnoise.SetDomainWarpFrequency(0.045f); //increased to 0.045 //0.018 is minimum for labarynthine canals //CHANGED
		*/
				
		noise = tnoise;
	}
	
	protected void initNoiseYLevel() {
		
		if(noise != null) {
			return;
		}		

		FastNoiseLite tnoise = new FastNoiseLite();
		tnoise.SetSeed((int) FabricUtils.server.getWorldData().worldGenOptions().seed() + 51);
		tnoise.SetNoiseType(NoiseType.OpenSimplex2); //SimplexFractal
		tnoise.SetFrequency(0.002f);
				
		noiseYLevelBase = tnoise;
	}
	
	
	protected int getCaveY(float noiseValue) {
		float min = -3;
		float max = 0;
		float diffSize = max - min;
		return (int) (noiseValue * (diffSize)) + (int) min;
	}
	
	protected void initDomainWarp() {
		
		FastNoiseLite tnoise = new FastNoiseLite();
		tnoise.SetSeed((int) FabricUtils.server.getWorldData().worldGenOptions().seed());
		tnoise.SetNoiseType(NoiseType.OpenSimplex2);
		tnoise.SetFrequency(0.025f);
		tnoise.SetFractalLacunarity(1.1f);
		tnoise.SetFractalGain(1.6f);
		domainWarp = tnoise;
	}
	
	protected void initShouldCarveNoise() {
		
		FastNoiseLite tnoise = new FastNoiseLite();
		tnoise.SetSeed((int) FabricUtils.server.getWorldData().worldGenOptions().seed() + 50);
		tnoise.SetNoiseType(NoiseType.OpenSimplex2);
		tnoise.SetFrequency(0.0015f);
		noiseShouldCarveBase = tnoise;
	}
	
	/**
	 * Eagerly builds every noise instance this layer owns.
	 *
	 * Called once at server start so the lazy null-checks in the getters below are
	 * never reached from a chunk worker, and so a second world in the same JVM
	 * session re-seeds instead of silently reusing the previous world's noise.
	 *
	 * Note the ordering: the base initNoiseYLevel() guards on `noise` rather than
	 * `noiseYLevelBase` (a pre-existing quirk), so the y-level noise is built first.
	 * Every concrete layer overrides these with unguarded versions, so the order is
	 * otherwise irrelevant.
	 */
	public void initAllNoise() {
		this.initNoiseYLevel();
		this.initShouldCarveNoise();
		this.initNoise();
		this.initDomainWarp();
	}

	protected float getShouldCarveNoise(int x, int z) {
		if(noiseShouldCarveBase == null) {
			initShouldCarveNoise();
		}
		
		return noiseShouldCarveBase.GetNoise(x, z);
	}
	
	protected float getCaveYNoise(int x, int z) {
		if(noiseYLevelBase == null) {
			initNoiseYLevel();
		}
		
		return noiseYLevelBase.GetNoise(x, z);
	}
	
	protected Block getLiquidType() {
		return Blocks.WATER;
	}
	
	protected boolean isOutOfBounds(int x, int z) {
		float shouldCarveNoise = this.getShouldCarveNoise(x, z);
		return shouldCarveNoise < 0f;
	}

	public float norm(float f) {
		return (1f + f) / 2f;
	}
	
    public int getCaveY(RandomSource p_230361_1_) {
	    return p_230361_1_.nextInt(p_230361_1_.nextInt(p_230361_1_.nextInt(120 + 64) + 1) + 1) - 64;
    }

	
	protected float getWarpedNoise(int xPos, int zPos) {
			
		if(domainWarp == null) {
			initDomainWarp();
		}
		
		float warpX = xPos;
		float warpZ = zPos;
		for(int i = 0; i < 2; i++) {
			//CHANGED
			//Not applying an offset to warpX is intentional.
			//The location for warpX can be anywhere, so it's ok that there's no offset. It hsould have no skew change or anything.
			warpX += domainWarp.GetNoise(warpX + 20, warpZ + 20) * 2f; //was 5 with pretty incredible results
			warpZ += domainWarp.GetNoise(warpX - 20, warpZ - 20) * 2f;
		}
		
		return this.getNoise2D((int) warpX, (int) warpZ);
	}
	
	public float getNoise2D(int xPos, int zPos) {
		return this.getCaveDetailsNoise2D(xPos, zPos);
	}

	protected float getCaveDetailsNoise2D(float x, float z) {
		if(noise == null) {
			initNoise();
		}
		
		return noise.GetNoise(x, z);
	}

	public boolean isNearbyRiver(BlockPos bPos) {
		if(this.cachedIsOutOfBounds(bPos.getX(), bPos.getZ())) {
			return false;
		}

		if(this.cachedNoise2D(bPos.getX(), bPos.getZ()) < 0.75){
			return false;
		}

		return true;
	}

	
	/*
	 * Column cache: every value below depends only on (x, z), never on y, so it is
	 * resolved once per column per layer instead of once per block per layer.
	 *
	 * The wrappers call the virtual methods on a miss, so every per-subclass override
	 * of isOutOfBounds / getCaveY / getCaveDetailsNoise2D keeps working untouched.
	 */
	protected final int layerIndex = ColumnCache.nextRiverIndex();

	protected final boolean cachedIsOutOfBounds(int x, int z) {
		return this.cachedIsOutOfBounds(ColumnCache.get().column(x, z), x, z);
	}

	protected final boolean cachedIsOutOfBounds(ColumnCache.Column col, int x, int z) {
		if ((col.riverFlags[layerIndex] & ColumnCache.F_OUT_OF_BOUNDS) == 0) {
			col.riverOutOfBounds[layerIndex] = this.isOutOfBounds(x, z);
			col.riverFlags[layerIndex] |= ColumnCache.F_OUT_OF_BOUNDS;
		}
		return col.riverOutOfBounds[layerIndex];
	}

	protected final float cachedNoise2D(int x, int z) {
		return this.cachedNoise2D(ColumnCache.get().column(x, z), x, z);
	}

	protected final float cachedNoise2D(ColumnCache.Column col, int x, int z) {
		if ((col.riverFlags[layerIndex] & ColumnCache.F_NOISE_2D) == 0) {
			col.riverNoise2D[layerIndex] = this.getNoise2D(x, z);
			col.riverFlags[layerIndex] |= ColumnCache.F_NOISE_2D;
		}
		return col.riverNoise2D[layerIndex];
	}

	protected final int cachedCaveY(int x, int z) {
		return this.cachedCaveY(ColumnCache.get().column(x, z), x, z);
	}

	protected final int cachedCaveY(ColumnCache.Column col, int x, int z) {
		if ((col.riverFlags[layerIndex] & ColumnCache.F_CAVE_Y) == 0) {
			col.riverCaveY[layerIndex] = this.getCaveY(this.getCaveYNoise(x, z));
			col.riverFlags[layerIndex] |= ColumnCache.F_CAVE_Y;
		}
		return col.riverCaveY[layerIndex];
	}

	protected final float cachedWarpedNoise(int x, int z) {
		return this.cachedWarpedNoise(ColumnCache.get().column(x, z), x, z);
	}

	protected final float cachedWarpedNoise(ColumnCache.Column col, int x, int z) {
		if ((col.riverFlags[layerIndex] & ColumnCache.F_WARPED) == 0) {
			col.riverWarped[layerIndex] = this.getWarpedNoise(x, z);
			col.riverFlags[layerIndex] |= ColumnCache.F_WARPED;
		}
		return col.riverWarped[layerIndex];
	}

	/*
	 * Do not edit below
	 */
	/*
	 * Column-taking forms. NoiseChunkMixinUtils asks all eleven layers about the same
	 * (x, z), and every internal probe below stays in that column -- only y moves --
	 * so the caller resolves the column once and threads it through instead of each
	 * layer re-resolving it. Neighbour columns (x+-1, z+-1) still resolve their own.
	 */
	public boolean isLava(int x, int y, int z) {
		if(this.getLiquidType() != Blocks.LAVA) {
			return false;
		}
		return this.isLava(ColumnCache.get().column(x, z), x, y, z);
	}

	public boolean isLava(ColumnCache.Column col, int x, int y, int z) {
		if(this.getLiquidType() != Blocks.LAVA) {
			return false;
		}

		// The column gates and caveY collapse into a single y; the warped-noise
		// test stays behind it so it is still only evaluated on that one y.
		if(y != this.cachedLiquidY(col, x, z)) {
			return false;
		}

		return this.cachedWarpedNoise(col, x, z) > NOISE_CUTOFF_RIVER;
	}
	
	public boolean isWater(int x, int y, int z) {
		if(this.getLiquidType() != Blocks.WATER) {
			return false;
		}
		return this.isWater(ColumnCache.get().column(x, z), x, y, z);
	}

	public boolean isWater(ColumnCache.Column col, int x, int y, int z) {
		if(this.getLiquidType() != Blocks.WATER) {
			return false;
		}

		// The column gates and caveY collapse into a single y; the warped-noise
		// test stays behind it so it is still only evaluated on that one y.
		if(y != this.cachedLiquidY(col, x, z)) {
			return false;
		}

		return this.cachedWarpedNoise(col, x, z) > NOISE_CUTOFF_RIVER;
	}
	
	/**
	 * The per-layer half of isBoundary(): does this layer's column qualify at all?
	 *
	 * Depends only on (x, z) -- never on y -- and every value it reads is already in
	 * the column cache, so this is a handful of array lookups.
	 */
	public boolean isBoundaryColumn(int x, int z) {
		return this.isBoundaryColumn(ColumnCache.get().column(x, z), x, z);
	}

	public boolean isBoundaryColumn(ColumnCache.Column col, int x, int z) {
		if(this.cachedIsOutOfBounds(col, x, z)) {
			return false;
		}

		//was 0.75
		if(this.cachedNoise2D(col, x, z) < 0.75){
			return false;
		}

		float noise = this.cachedWarpedNoise(col, x, z);
		boolean shouldCarveRiver = noise > NOISE_CUTOFF_RIVER;
		if(shouldCarveRiver) {
			return false;
		}

		return true;
	}

	/**
	 * The layer-independent half of isBoundary().
	 *
	 * Nothing below reads `this` -- it is a pure function of (x, y, z) -- yet
	 * shouldSetToStone() used to re-run it once per river layer, computing the same
	 * answer up to eleven times per block. Callers should evaluate it once, after
	 * establishing that at least one layer's isBoundaryColumn() matched.
	 */
	public static boolean isBoundaryTail(int x, int y, int z) {

		//float yLevelNoise_o = this.getCaveYNoise(x, z);
		//int y_o = this.getCaveY(yLevelNoise_o);
		
		/*
		MutableBlockPos mbPos = new MutableBlockPos();
		mbPos.set(bPos.getX() + 1, bPos.getY(), bPos.getZ());
		if(this.getWarpedNoise(mbPos.getX(), mbPos.getZ()) > NOISE_CUTOFF_RIVER) {
			float yLevelNoise1 = this.getCaveYNoise(mbPos.getX(), mbPos.getZ());
			int y1 = this.getCaveY(yLevelNoise1);
			return y == y1;
		}
		mbPos.set(bPos.getX() - 1, bPos.getY(), bPos.getZ());
		if(this.getWarpedNoise(mbPos.getX(), mbPos.getZ()) > NOISE_CUTOFF_RIVER) {
			float yLevelNoise1 = this.getCaveYNoise(mbPos.getX(), mbPos.getZ());
			int y1 = this.getCaveY(yLevelNoise1);
			return y == y1;
		}
		mbPos.set(bPos.getX(), bPos.getY(), bPos.getZ() + 1);
		if(this.getWarpedNoise(mbPos.getX(), mbPos.getZ()) > NOISE_CUTOFF_RIVER) {
			float yLevelNoise1 = this.getCaveYNoise(mbPos.getX(), mbPos.getZ());
			int y1 = this.getCaveY(yLevelNoise1);
			return y == y1;
		}
		mbPos.set(bPos.getX(), bPos.getY(), bPos.getZ() - 1);
		if(this.getWarpedNoise(mbPos.getX(), mbPos.getZ()) > NOISE_CUTOFF_RIVER) {
			float yLevelNoise1 = this.getCaveYNoise(mbPos.getX(), mbPos.getZ());
			int y1 = this.getCaveY(yLevelNoise1);
			return y == y1;
		}
		*/
		
		boolean shouldCheckBoundary = true;
		for(int i = 0; i < 5; i++) {
			if(shouldCheckBoundary) {
				shouldCheckBoundary = !NoiseChunkMixinUtils.shouldSetToLava(128, x, y - i, z) && 
						!NoiseChunkMixinUtils.shouldSetToWater(128, x, y - i, z);
			}
		}
		
		// /tp 4383 -18 3784
		if(shouldCheckBoundary) {
			if(NoiseChunkMixinUtils.shouldSetToLava(128, x + 1, y, z) || NoiseChunkMixinUtils.shouldSetToWater(128, x + 1, y, z)) {
				return true;
			} else if(NoiseChunkMixinUtils.shouldSetToLava(128, x - 1, y, z) || NoiseChunkMixinUtils.shouldSetToWater(128, x - 1, y, z)) {
				return true;
			} else if(NoiseChunkMixinUtils.shouldSetToLava(128, x, y, z + 1) || NoiseChunkMixinUtils.shouldSetToWater(128, x, y, z + 1)) {
				return true;
			} else if(NoiseChunkMixinUtils.shouldSetToLava(128, x, y, z - 1) || NoiseChunkMixinUtils.shouldSetToWater(128, x, y, z - 1)) {
				return true;
			}
		}
		
		return false;
	}

	/**
	 * Original single-layer entry point, kept for callers outside shouldSetToStone().
	 *
	 * checkIfInRiver = true for the noise mixin, false = if it's called by waterfall
	 * function. (It has never been read.)
	 */
	public boolean isBoundary(int x, int y, int z, boolean checkIfInRiver) {
		return this.isBoundaryColumn(x, z) && isBoundaryTail(x, y, z);
	}

	//checkIfInRiver = true for the noise mixin, false = if it's called by waterfall function
	/**
	 * Everything this predicate reads apart from the final comparison depends only on
	 * (x, z), so the whole thing collapses to a single y per column per layer.
	 *
	 * The original returned, for the first neighbour direction whose warped noise
	 * cleared the cutoff:
	 *
	 *     y == neighborY && y_o != y && neighborY < y_o
	 *
	 * Given y == neighborY, the middle clause says y_o != neighborY, which is already
	 * implied by neighborY < y_o -- so it reduces to y == neighborY && neighborY < y_o.
	 * That makes neighborY (when it beats y_o) the one and only y that can succeed.
	 */
	public boolean isBelowWaterfallSupport(int x, int y, int z) {
		return y == this.cachedWaterfallSupportY(x, z);
	}

	public boolean isBelowWaterfallSupport(ColumnCache.Column col, int x, int y, int z) {
		return y == this.cachedWaterfallSupportY(col, x, z);
	}

	/**
	 * The single y at which this layer could place liquid here, or NO_LIQUID_Y.
	 *
	 * isWater/isLava were four column-constant tests plus one y test; only caveY
	 * depends on y, so at most one y per column per layer can ever succeed.
	 * Deliberately excludes the warped-noise test: leaving that to the caller keeps
	 * getWarpedNoise() as lazy as it was, rather than forcing it for every column.
	 */
	protected final int cachedLiquidY(ColumnCache.Column col, int x, int z) {
		if ((col.riverFlags[layerIndex] & ColumnCache.F_LIQUID_Y) == 0) {
			col.riverLiquidY[layerIndex] = this.computeLiquidY(col, x, z);
			col.riverFlags[layerIndex] |= ColumnCache.F_LIQUID_Y;
		}
		return col.riverLiquidY[layerIndex];
	}

	private int computeLiquidY(ColumnCache.Column col, int x, int z) {
		if(this.cachedIsOutOfBounds(col, x, z)) {
			return ColumnCache.NO_LIQUID_Y;
		}

		if(this.cachedNoise2D(col, x, z) < 0.75){
			return ColumnCache.NO_LIQUID_Y;
		}

		return this.cachedCaveY(col, x, z);
	}

	protected final int cachedWaterfallSupportY(int x, int z) {
		return this.cachedWaterfallSupportY(ColumnCache.get().column(x, z), x, z);
	}

	protected final int cachedWaterfallSupportY(ColumnCache.Column col, int x, int z) {
		if ((col.riverFlags[layerIndex] & ColumnCache.F_WATERFALL) == 0) {
			col.riverWaterfallSupportY[layerIndex] = this.computeWaterfallSupportY(col, x, z);
			col.riverFlags[layerIndex] |= ColumnCache.F_WATERFALL;
		}
		return col.riverWaterfallSupportY[layerIndex];
	}

	private int computeWaterfallSupportY(ColumnCache.Column col, int x, int z) {
		if(this.cachedIsOutOfBounds(col, x, z)) {
			return ColumnCache.NO_WATERFALL_SUPPORT;
		}

		if(this.cachedNoise2D(col, x, z) < 0.75){
			return ColumnCache.NO_WATERFALL_SUPPORT;
		}

		int y_o = this.cachedCaveY(col, x, z);

		// First matching direction wins, in the original's order.
		int neighborY;
		if(this.cachedWarpedNoise(x + 1, z) > NOISE_CUTOFF_RIVER) {
			neighborY = this.cachedCaveY(x + 1, z);
		} else if(this.cachedWarpedNoise(x - 1, z) > NOISE_CUTOFF_RIVER) {
			neighborY = this.cachedCaveY(x - 1, z);
		} else if(this.cachedWarpedNoise(x, z + 1) > NOISE_CUTOFF_RIVER) {
			neighborY = this.cachedCaveY(x, z + 1);
		} else if(this.cachedWarpedNoise(x, z - 1) > NOISE_CUTOFF_RIVER) {
			neighborY = this.cachedCaveY(x, z - 1);
		} else {
			return ColumnCache.NO_WATERFALL_SUPPORT;
		}

		return neighborY < y_o ? neighborY : ColumnCache.NO_WATERFALL_SUPPORT;
	}

	
	public boolean isBelowRiverSupport(int x, int y, int z) {
		return this.isBelowRiverSupport(ColumnCache.get().column(x, z), x, y, z);
	}

	// y+1 and y+2 are in the same column, so one resolution covers both.
	public boolean isBelowRiverSupport(ColumnCache.Column col, int x, int y, int z) {
		if(this.getLiquidType() == Blocks.LAVA) {
			if(this.isLava(col, x, y + 1, z)) {
				return true;
			}
			if(this.isLava(col, x, y + 2, z)) {
				return true;
			}
		} else {
			if(this.isWater(col, x, y + 1, z)) {
				return true;
			}
			if(this.isWater(col, x, y + 2, z)) {
				return true;
			}
		}
		
		return false;
	}
	
	public boolean isAir(int x, int y, int z) {
		return this.isAir(ColumnCache.get().column(x, z), x, y, z);
	}

	// The roof probes only move y, so they stay in this column too.
	public boolean isAir(ColumnCache.Column col, int x, int y, int z) {
		if(this.cachedIsOutOfBounds(col, x, z)) {
			return false;
		}

		if(this.cachedNoise2D(col, x, z) < 0.75){
			return false;
		}
		
		float noise = this.cachedWarpedNoise(col, x, z);
		if(noise <= NOISE_CUTOFF_RIVER) {
			return false;
		}

		if (y <= (-64 + 9)) {
			return false;
		}
		
		if(isRiver(col, x, y - 1, z)) {
			return true;
		} else if(isRiver(col, x, y - 2, z)) {
			return true;
		}

		float noiseDiff = noise - NOISE_CUTOFF_RIVER;
		
		//Carve roof
		float noiseDelta = noiseDiff;
		int noiseCutoffCeiling = (int) (noiseDelta * 100);
		noiseCutoffCeiling /= 2;
		int topDelta = noiseCutoffCeiling + 2;
		for(int i = 1; i < noiseCutoffCeiling; i++) {
			//level.setBlockState(curPos.above(2 + i), Blocks.AIR.defaultBlockState(), false);
			if(isRiver(col, x, y - (2 + i), z)) {
				return true;
			}
		}
		
		return false;
	}
	
	protected boolean isRiver(int x, int y, int z) {
		return this.isRiver(ColumnCache.get().column(x, z), x, y, z);
	}

	protected boolean isRiver(ColumnCache.Column col, int x, int y, int z) {
		if(this.getLiquidType() == Blocks.LAVA) {
			return this.isLava(col, x, y, z);
		} else {
			return this.isWater(col, x, y, z);
		}
	}
}
