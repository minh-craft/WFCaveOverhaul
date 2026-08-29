package wftech.caveoverhaul;

import net.minecraft.core.BlockPos;
import net.minecraft.core.QuartPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ColumnPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.Aquifer.NoiseBasedAquifer;
import net.minecraft.world.level.levelgen.DensityFunction.FunctionContext;
import net.minecraft.world.level.levelgen.DensityFunction.SinglePointContext;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.NoiseChunk;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import wftech.caveoverhaul.utils.NoiseChunkMixinUtils;

//public class AirOnlyAquifer implements Aquifer {
public class AirOnlyAquifer implements Aquifer {

	protected ChunkAccess level = null;
	protected boolean exposeToAir = false;
	protected int x = 0;
	protected int y = 0;
	protected int z = 0;
	
	public AirOnlyAquifer(ChunkAccess level, boolean exposeToAir) {
		this.level = level;
		this.exposeToAir = exposeToAir;
	}
	
	public AirOnlyAquifer(ChunkAccess chunkPrimer, boolean b, int blockX, int yIter, int blockZ) {
		this.level = chunkPrimer;
		this.exposeToAir = b;
		this.x = blockX;
		this.y = yIter;
		this.z = blockZ;
	}

	/**
	 * Scratch position for block lookups. Carving runs single-threaded per chunk and
	 * each carve builds its own aquifers, so one mutable position per instance is
	 * safe and saves an allocation on every neighbour probe.
	 */
	private final BlockPos.MutableBlockPos scratch = new BlockPos.MutableBlockPos();

	/*
	 * The carver's inner loop already rules out water and stone at the block it is
	 * about to carve -- it skips the block otherwise -- and both of those predicates
	 * ignore topY, so re-asking here with a different topY cannot change the answer.
	 * (shouldSetToLava does consult topY below y = -55, so it is still re-checked.)
	 *
	 * The carver marks the exact position it verified and clears it immediately
	 * afterwards, so a query about any other position falls back to the full checks.
	 */
	private int clearedX = Integer.MIN_VALUE;
	private int clearedY = Integer.MIN_VALUE;
	private int clearedZ = Integer.MIN_VALUE;

	public void markWaterAndStoneRuledOut(int x, int y, int z) {
		this.clearedX = x;
		this.clearedY = y;
		this.clearedZ = z;
	}

	public void clearRuledOut() {
		this.clearedX = Integer.MIN_VALUE;
		this.clearedY = Integer.MIN_VALUE;
		this.clearedZ = Integer.MIN_VALUE;
	}

	private BlockState stateAt(int x, int y, int z) {
		return this.level.getBlockState(this.scratch.set(x, y, z));
	}

	public boolean isLiquid(BlockState state) {
		return state.getBlock() == Blocks.LAVA || state.getBlock() == Blocks.WATER || state.liquid();
	}

	@Override
	public BlockState computeSubstance(FunctionContext ctx, double p_208159_) {
		
		if(this.level == null) {
			return Blocks.AIR.defaultBlockState();
		}
		
		int bx = ctx.blockX();
		int by = ctx.blockY();
		int bz = ctx.blockZ();

		BlockState state = this.stateAt(bx, by, bz);

		if (ctx.blockY() <= (-64 + 9) && state != null && state.getBlock() == Blocks.LAVA) {
			return state;
		}

		///tp -656 60 138
		if(state.getBlock() == Blocks.LAVA || state.getBlock() == Blocks.WATER) {
			return state;
		}
		
		int topHeight = this.level.getHeight(Types.WORLD_SURFACE_WG, ctx.blockX(), ctx.blockZ());
		if(ctx.blockY() >= (topHeight - 1) && !this.exposeToAir) {
			return state;
		}
		
		int topHeight_1 = this.level.getHeight(Types.WORLD_SURFACE_WG, ctx.blockX() + 1, ctx.blockZ());
		if(ctx.blockY() >= (topHeight_1 - 2) && !this.exposeToAir) {
			return state;
		}
		
		int topHeight_2 = this.level.getHeight(Types.WORLD_SURFACE_WG, ctx.blockX() - 1, ctx.blockZ());
		if(ctx.blockY() >= (topHeight_2 - 2) && !this.exposeToAir) {
			return state;
		}
		
		int topHeight_3 = this.level.getHeight(Types.WORLD_SURFACE_WG, ctx.blockX(), ctx.blockZ() + 1);
		if(ctx.blockY() >= (topHeight_3 - 2) && !this.exposeToAir) {
			return state;
		}
		
		int topHeight_4 = this.level.getHeight(Types.WORLD_SURFACE_WG, ctx.blockX(), ctx.blockZ() - 1);
		if(ctx.blockY() >= (topHeight_4 - 2) && !this.exposeToAir) {
			return state;
		}

		/*
		 * The neighbour checks below used to allocate eight BlockPos and five ChunkPos
		 * per call, and read all seven neighbour states up front even though the checks
		 * short-circuit. new ChunkPos(pos) is just (pos.getX() >> 4, pos.getZ() >> 4),
		 * so "same chunk" is an integer comparison -- and a horizontal step of one only
		 * ever changes the axis it moves along, so only that axis needs testing.
		 *
		 * getBlockState is a pure read, so deferring each one behind its own guard
		 * changes nothing except how many of them run.
		 */
		int cx = bx >> 4;
		int cz = bz >> 4;

		if(cx == ((bx - 1) >> 4) && this.isLiquid(this.stateAt(bx - 1, by, bz))) {
			return state;
		}
		if(cx == ((bx + 1) >> 4) && this.isLiquid(this.stateAt(bx + 1, by, bz))) {
			return state;
		}
		if(cz == ((bz - 1) >> 4) && this.isLiquid(this.stateAt(bx, by, bz - 1))) {
			return state;
		}

		if(cz == ((bz + 1) >> 4) && this.isLiquid(this.stateAt(bx, by, bz + 1))) {
			return state;
		}

		///tp -1042 63.37 -54.94
		if(this.isLiquid(this.stateAt(bx, by + 1, bz))
				|| this.isLiquid(this.stateAt(bx, by + 2, bz))
				|| this.isLiquid(this.stateAt(bx, by + 3, bz))) {
			return state;
		}
		
		
		boolean ruledOut = bx == this.clearedX && by == this.clearedY && bz == this.clearedZ;

		// Every branch returns the same value, so skipping ones already known false
		// cannot change the outcome -- only how much work runs.
		if(NoiseChunkMixinUtils.shouldSetToLava(topHeight, bx, by, bz)) {
			return state;
		} else if(!ruledOut && NoiseChunkMixinUtils.shouldSetToWater(topHeight, bx, by, bz)) {
			return state;
		} else if(!ruledOut && NoiseChunkMixinUtils.shouldSetToStone(topHeight, bx, by, bz)) {
			return state;
		} else if(NoiseChunkMixinUtils.shouldSetToLava(topHeight, bx, by + 1, bz)) {
			return state;
		} else if(!ruledOut && NoiseChunkMixinUtils.shouldSetToWater(topHeight, bx, by + 1, bz)) {
			return state;
		}

		return Blocks.AIR.defaultBlockState();
	}

	@Override
	public boolean shouldScheduleFluidUpdate() {
		return false;
	}

}
