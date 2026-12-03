package io.github.forgestove.mlog.content.processor.logic;
/**
 * 仅实现 2D 且种子固定为 0。
 * 同一坐标必须得到同一个值，否则逻辑处理器无法复现。
 */
public class SimplexNoise {
	/** 这里定义了 12 个梯度，2D 噪声只用到前两个分量。 */
	private static final int[][] GRAD3 = {
		{1, 1, 0},
		{-1, 1, 0},
		{1, -1, 0},
		{-1, -1, 0},
		{1, 0, 1},
		{-1, 0, 1},
		{1, 0, -1},
		{-1, 0, -1},
		{0, 1, 1},
		{0, -1, 1},
		{0, 1, -1},
		{0, -1, -1}
	};
	/** 返回值的量级大约在 -1 到 1 之间。 */
	public static double raw2d(double x, double y) {
		// 将输入空间斜切到网格上，定位所在的三角形格子
		var s = (x + y) * (0.5 * (Math.sqrt(3.0) - 1.0));
		var i = floor(x + s);
		var j = floor(y + s);
		var t = (i + j) * ((3.0 - Math.sqrt(3.0)) / 6.0);
		var x0 = x - (i - t);
		var y0 = y - (j - t);
		// 三角形朝向决定先沿 x 还是先沿 y 前进
		var i1 = 0;
		var j1 = 1;
		if (x0 > y0) {
			i1 = 1;
			j1 = 0;
		}
		var g = (3.0 - Math.sqrt(3.0)) / 6.0;
		var ii = i & 255;
		var jj = j & 255;
		// 三个角点各自的梯度下标，三者之和即该格的噪声值
		return 70.0 * (
			corner(perm(ii + perm(jj)) % 12, x0, y0) + corner(perm(ii + i1 + perm(jj + j1)) % 12, x0 - i1 + g, y0 - j1 + g) + corner(
				perm(ii
					+ 1
					+ perm(jj + 1)) % 12, x0 - 1.0 + 2.0 * g, y0 - 1.0 + 2.0 * g
			)
		);
	}
	/** 负整数会下偏一格（{@code -1.0} 记为 -2），为保持数值一致不作修正。 */
	private static int floor(double x) {
		return x > 0 ? (int) x : (int) x - 1;
	}
	/** 落在衰减半径之外则为 0。 */
	private static double corner(int gradient, double x, double y) {
		var t = 0.5 - x * x - y * y;
		if (t < 0) return 0;
		t *= t;
		return t * t * (GRAD3[gradient][0] * x + GRAD3[gradient][1] * y);
	}
	/** 坐标压到 0-255 再打散，seed 固定为 0 并折算进常数。 */
	private static int perm(int x) {
		x = (x & 255) * 0x45d9f3b;
		var hi = x >>> 16;
		x = (hi ^ x) * 0x45d9f3b;
		hi = x >>> 16;
		return (hi ^ x) & 0xff;
	}
}
