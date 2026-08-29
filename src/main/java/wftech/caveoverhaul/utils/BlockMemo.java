package wftech.caveoverhaul.utils;

import java.util.Arrays;

/**
 * Per-chunk memo for the position-keyed predicates in NoiseChunkMixinUtils.
 *
 * Measured on one chunk before this existed (32,256 blocks):
 *
 *     shouldSetToWater      190,385 calls    5.9 per block
 *     shouldSetToLava       191,108 calls    5.9 per block
 *     isWater             2,564,581 calls   79.5 per block
 *     isLava              1,058,367 calls   32.8 per block
 *
 * isBoundaryTail runs only 0.6 times per block, but each run asks about nine
 * positions -- (x, y-0..y-4, z) plus the four horizontal neighbours -- and each of
 * those fans out across eleven river layers. Consecutive blocks in a column overlap
 * on four of those five vertical positions, and horizontal neighbours are re-asked by
 * the adjacent column's own sweep, so the same (x, y, z) is recomputed many times.
 *
 * The memo is thread-local and scoped to one chunk: worldgen runs one chunk per worker
 * thread, so there is no locking and no cross-chunk coherence problem. The region is
 * the chunk plus a one-block skirt, which covers every neighbour these predicates
 * reach. Anything outside the region is computed directly rather than cached, so
 * correctness never depends on that claim being exhaustive.
 */
public final class BlockMemo {

	/** Predicate slots. Two bits each: "computed" and "value". */
	public static final int WATER = 0;
	public static final int LAVA_RIVERS = 1;

	private static final int MARGIN = 1;
	private static final int WIDTH = 16 + 2 * MARGIN;

	private static final ThreadLocal<BlockMemo> LOCAL = ThreadLocal.withInitial(BlockMemo::new);

	private byte[] cells;
	private int originX;
	private int originZ;
	private int minY;
	private int height;
	private boolean active;

	private BlockMemo() {
	}

	public static BlockMemo get() {
		return LOCAL.get();
	}

	/**
	 * Point this thread's memo at a new chunk. blockX/blockZ are the chunk's origin.
	 */
	public static void beginChunk(int blockX, int blockZ, int minY, int height) {
		BlockMemo m = get();

		if (height <= 0) {
			m.active = false;
			return;
		}

		m.originX = blockX - MARGIN;
		m.originZ = blockZ - MARGIN;
		m.minY = minY;
		m.height = height;

		int needed = WIDTH * WIDTH * height;
		if (m.cells == null || m.cells.length < needed) {
			m.cells = new byte[needed];
		} else {
			Arrays.fill(m.cells, 0, needed, (byte) 0);
		}

		m.active = true;
	}

	/** Index for this position, or -1 if it is outside the cached region. */
	public int slot(int x, int y, int z) {
		if (!this.active) {
			return -1;
		}

		int dx = x - this.originX;
		int dz = z - this.originZ;
		int dy = y - this.minY;

		if (dx < 0 || dx >= WIDTH || dz < 0 || dz >= WIDTH || dy < 0 || dy >= this.height) {
			return -1;
		}

		return (dy * WIDTH + dx) * WIDTH + dz;
	}

	private static int computedBit(int predicate) {
		return 1 << (predicate * 2);
	}

	private static int valueBit(int predicate) {
		return 1 << (predicate * 2 + 1);
	}

	public boolean isComputed(int slot, int predicate) {
		return (this.cells[slot] & computedBit(predicate)) != 0;
	}

	public boolean value(int slot, int predicate) {
		return (this.cells[slot] & valueBit(predicate)) != 0;
	}

	public void store(int slot, int predicate, boolean result) {
		int bits = this.cells[slot] | computedBit(predicate);
		if (result) {
			bits |= valueBit(predicate);
		}
		this.cells[slot] = (byte) bits;
	}
}
