package wftech.caveoverhaul.utils;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Per-(x,z) memo for everything in the cave/river pipeline that doesn't depend on y.
 *
 * Nearly all of the noise this mod samples is 2D and therefore column-constant, but it
 * was being re-evaluated for every block in the column and again for every layer that
 * asked. Caching it per column collapses ~11.3M 2D noise samples per chunk to ~12k.
 *
 * Worldgen runs one chunk per worker thread, so the cache is thread-local: no locking,
 * no false sharing, no cross-chunk coherence problems.
 */
public final class ColumnCache {

	/** Upper bound on layer count. 11 rivers / 8 caverns today; headroom for more. */
	public static final int RIVER_LAYERS = 32;

	/** Sentinel for "this column supports no waterfall" -- outside any real y. */
	public static final int NO_WATERFALL_SUPPORT = Integer.MIN_VALUE;

	/** Sentinel for "this layer places no liquid in this column". */
	public static final int NO_LIQUID_Y = Integer.MIN_VALUE;
	public static final int CAVERN_LAYERS = 32;

	/** 64 x 64 direct-mapped window. */
	private static final int SLOTS = 64 * 64;

	/* Which fields have been filled in, per layer. */
	public static final byte F_OUT_OF_BOUNDS = 1;
	public static final byte F_NOISE_2D = 2;
	public static final byte F_CAVE_Y = 4;
	public static final byte F_WARPED = 8;
	public static final byte F_WATERFALL = 16;
	public static final byte F_LIQUID_Y = 32;

	public static final byte F_CAVERN = 1;

	/** Bump whenever the underlying noise changes (new world / new seed). */
	private static volatile int generation = 0;

	public static void invalidateAll() {
		generation++;
	}

	private static final AtomicInteger NEXT_RIVER_INDEX = new AtomicInteger();

	public static int nextRiverIndex() {
		int i = NEXT_RIVER_INDEX.getAndIncrement();
		if (i >= RIVER_LAYERS) {
			throw new IllegalStateException("More river layers than ColumnCache.RIVER_LAYERS");
		}
		return i;
	}

	public static final class Column {
		private long key;
		private int gen = -1;

		public final boolean[] riverOutOfBounds = new boolean[RIVER_LAYERS];
		public final float[] riverNoise2D = new float[RIVER_LAYERS];
		public final int[] riverCaveY = new int[RIVER_LAYERS];
		public final float[] riverWarped = new float[RIVER_LAYERS];
		public final byte[] riverFlags = new byte[RIVER_LAYERS];

		/**
		 * The single y at which isBelowWaterfallSupport() is true for this layer in this
		 * column, or NO_WATERFALL_SUPPORT. Everything that predicate reads apart from the
		 * final comparison is (x, z)-only, so the per-block test reduces to y == this.
		 */
		public final int[] riverWaterfallSupportY = new int[RIVER_LAYERS];

		/**
		 * The only y at which this layer can place liquid in this column, or
		 * NO_LIQUID_Y if its column gates fail. isWater/isLava differ from a plain
		 * "y == this" only by the warped-noise test, which stays lazy.
		 */
		public final int[] riverLiquidY = new int[RIVER_LAYERS];

		public final int[] cavernCaveHeight = new int[CAVERN_LAYERS];
		public final int[] cavernCaveY = new int[CAVERN_LAYERS];
		public final byte[] cavernFlags = new byte[CAVERN_LAYERS];

		/**
		 * Whether ANY river layer's isBoundaryColumn() holds here. shouldSetToStone ORs
		 * that across all eleven layers, and it cannot change down the column.
		 */
		public boolean anyBoundaryColumn;
		public boolean anyBoundaryColumnComputed;

		private void bind(long key, int gen) {
			this.key = key;
			this.gen = gen;
			Arrays.fill(riverFlags, (byte) 0);
			Arrays.fill(cavernFlags, (byte) 0);
			anyBoundaryColumnComputed = false;
		}
	}

	private final Column[] slots = new Column[SLOTS];

	private static final ThreadLocal<ColumnCache> LOCAL = ThreadLocal.withInitial(ColumnCache::new);

	public static ColumnCache get() {
		return LOCAL.get();
	}

	public Column column(int x, int z) {
		long key = (((long) x) << 32) | (z & 0xFFFFFFFFL);

		// Direct index into a 64x64 window. A chunk plus its neighbourhood is 18x18,
		// so within one chunk's generation this is collision-free by construction.
		// Do NOT replace this with a hash of (x ^ z): inside a single chunk that has
		// only a handful of distinct values and the table thrashes.
		int idx = ((x & 63) << 6) | (z & 63);

		Column c = slots[idx];
		if (c == null) {
			c = new Column();
			slots[idx] = c;
		}

		int g = generation;
		if (c.gen != g || c.key != key) {
			c.bind(key, g);
		}
		return c;
	}
}
