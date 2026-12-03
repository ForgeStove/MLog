package io.github.forgestove.mlog.content.processor.logic;
/** Simplex 噪声，支持 2D、3D、4D 与多倍频。 */
@SuppressWarnings("unused")
public class SimplexNoise {
	private static final double PI = Math.PI;
	private static final double PI2 = 2 * PI;
	private static final int[][] GRAD3 = {
		{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1},
		{0, -1, -1}
	};
	private static final int[][] GRAD4 = {
		{0, 1, 1, 1}, {0, 1, 1, -1}, {0, 1, -1, 1}, {0, 1, -1, -1}, {0, -1, 1, 1}, {0, -1, 1, -1}, {0, -1, -1, 1}, {0, -1, -1, -1},
		{1, 0, 1, 1}, {1, 0, 1, -1}, {1, 0, -1, 1}, {1, 0, -1, -1}, {-1, 0, 1, 1}, {-1, 0, 1, -1}, {-1, 0, -1, 1}, {-1, 0, -1, -1},
		{1, 1, 0, 1}, {1, 1, 0, -1}, {1, -1, 0, 1}, {1, -1, 0, -1}, {-1, 1, 0, 1}, {-1, 1, 0, -1}, {-1, -1, 0, 1}, {-1, -1, 0, -1},
		{1, 1, 1, 0}, {1, 1, -1, 0}, {1, -1, 1, 0}, {1, -1, -1, 0}, {-1, 1, 1, 0}, {-1, 1, -1, 0}, {-1, -1, 1, 0}, {-1, -1, -1, 0}
	};
	private static final int[][] SIMPLEX = {
		{0, 1, 2, 3}, {0, 1, 3, 2}, {0, 0, 0, 0}, {0, 2, 3, 1}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {1, 2, 3, 0}, {0, 2, 1, 3},
		{0, 0, 0, 0}, {0, 3, 1, 2}, {0, 3, 2, 1}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {1, 3, 2, 0}, {0, 0, 0, 0}, {0, 0, 0, 0},
		{0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {1, 2, 0, 3}, {0, 0, 0, 0}, {1, 3, 0, 2},
		{0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {2, 3, 0, 1}, {2, 3, 1, 0}, {1, 0, 2, 3}, {1, 0, 3, 2}, {0, 0, 0, 0}, {0, 0, 0, 0},
		{0, 0, 0, 0}, {2, 0, 3, 1}, {0, 0, 0, 0}, {2, 1, 3, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0},
		{0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {2, 0, 1, 3}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {3, 0, 1, 2}, {3, 0, 2, 1},
		{0, 0, 0, 0}, {3, 1, 2, 0}, {2, 1, 0, 3}, {0, 0, 0, 0}, {0, 0, 0, 0}, {0, 0, 0, 0}, {3, 1, 0, 2}, {0, 0, 0, 0}, {3, 2, 0, 1},
		{3, 2, 1, 0}
	};
	/** 逻辑语句 {@code op noise} 使用固定种子 0。 */
	public static double raw2d(double x, double y) {
		return raw2d(0, x, y);
	}
	public static double raw2d(int seed, double x, double y) {
		var f2 = 0.5 * (Math.sqrt(3.0) - 1.0);
		var s = (x + y) * f2;
		var i = fastfloor(x + s);
		var j = fastfloor(y + s);
		var g2 = (3.0 - Math.sqrt(3.0)) / 6.0;
		var t = (i + j) * g2;
		var x0 = x - (i - t);
		var y0 = y - (j - t);
		var i1 = 0;
		var j1 = 1;
		if (x0 > y0) {
			i1 = 1;
			j1 = 0;
		}
		var x1 = x0 - i1 + g2;
		var y1 = y0 - j1 + g2;
		var x2 = x0 - 1.0 + 2.0 * g2;
		var y2 = y0 - 1.0 + 2.0 * g2;
		var ii = i & 255;
		var jj = j & 255;
		var gi0 = perm(seed, ii + perm(seed, jj)) % 12;
		var gi1 = perm(seed, ii + i1 + perm(seed, jj + j1)) % 12;
		var gi2 = perm(seed, ii + 1 + perm(seed, jj + 1)) % 12;
		var n0 = 0.0;
		var n1 = 0.0;
		var n2 = 0.0;
		var t0 = 0.5 - x0 * x0 - y0 * y0;
		if (t0 >= 0) {
			t0 *= t0;
			n0 = t0 * t0 * dot(GRAD3[gi0], x0, y0);
		}
		var t1 = 0.5 - x1 * x1 - y1 * y1;
		if (t1 >= 0) {
			t1 *= t1;
			n1 = t1 * t1 * dot(GRAD3[gi1], x1, y1);
		}
		var t2 = 0.5 - x2 * x2 - y2 * y2;
		if (t2 >= 0) {
			t2 *= t2;
			n2 = t2 * t2 * dot(GRAD3[gi2], x2, y2);
		}
		return 70.0 * (n0 + n1 + n2);
	}
	public static double raw3d(int seed, double x, double y, double z) {
		var s = (x + y + z) / 3.0;
		var i = fastfloor(x + s);
		var j = fastfloor(y + s);
		var k = fastfloor(z + s);
		var t = (i + j + k) / 6.0;
		var x0 = x - (i - t);
		var y0 = y - (j - t);
		var z0 = z - (k - t);
		int i1, j1, k1, i2, j2, k2;
		if (x0 >= y0) if (y0 >= z0) {
			i1 = 1;
			j1 = 0;
			k1 = 0;
			i2 = 1;
			j2 = 1;
			k2 = 0;
		} else if (x0 >= z0) {
			i1 = 1;
			j1 = 0;
			k1 = 0;
			i2 = 1;
			j2 = 0;
			k2 = 1;
		} else {
			i1 = 0;
			j1 = 0;
			k1 = 1;
			i2 = 1;
			j2 = 0;
			k2 = 1;
		}
		else if (y0 < z0) {
			i1 = 0;
			j1 = 0;
			k1 = 1;
			i2 = 0;
			j2 = 1;
			k2 = 1;
		} else if (x0 < z0) {
			i1 = 0;
			j1 = 1;
			k1 = 0;
			i2 = 0;
			j2 = 1;
			k2 = 1;
		} else {
			i1 = 0;
			j1 = 1;
			k1 = 0;
			i2 = 1;
			j2 = 1;
			k2 = 0;
		}
		var g3 = 1.0 / 6.0;
		var x1 = x0 - i1 + g3;
		var y1 = y0 - j1 + g3;
		var z1 = z0 - k1 + g3;
		var x2 = x0 - i2 + 2.0 * g3;
		var y2 = y0 - j2 + 2.0 * g3;
		var z2 = z0 - k2 + 2.0 * g3;
		var x3 = x0 - 1.0 + 3.0 * g3;
		var y3 = y0 - 1.0 + 3.0 * g3;
		var z3 = z0 - 1.0 + 3.0 * g3;
		var ii = i & 255;
		var jj = j & 255;
		var kk = k & 255;
		var gi0 = perm(seed, ii + perm(seed, jj + perm(seed, kk))) % 12;
		var gi1 = perm(seed, ii + i1 + perm(seed, jj + j1 + perm(seed, kk + k1))) % 12;
		var gi2 = perm(seed, ii + i2 + perm(seed, jj + j2 + perm(seed, kk + k2))) % 12;
		var gi3 = perm(seed, ii + 1 + perm(seed, jj + 1 + perm(seed, kk + 1))) % 12;
		var n0 = 0.0;
		var n1 = 0.0;
		var n2 = 0.0;
		var n3 = 0.0;
		var t0 = 0.6 - x0 * x0 - y0 * y0 - z0 * z0;
		if (t0 >= 0) {
			t0 *= t0;
			n0 = t0 * t0 * dot(GRAD3[gi0], x0, y0, z0);
		}
		var t1 = 0.6 - x1 * x1 - y1 * y1 - z1 * z1;
		if (t1 >= 0) {
			t1 *= t1;
			n1 = t1 * t1 * dot(GRAD3[gi1], x1, y1, z1);
		}
		var t2 = 0.6 - x2 * x2 - y2 * y2 - z2 * z2;
		if (t2 >= 0) {
			t2 *= t2;
			n2 = t2 * t2 * dot(GRAD3[gi2], x2, y2, z2);
		}
		var t3 = 0.6 - x3 * x3 - y3 * y3 - z3 * z3;
		if (t3 >= 0) {
			t3 *= t3;
			n3 = t3 * t3 * dot(GRAD3[gi3], x3, y3, z3);
		}
		return 32.0 * (n0 + n1 + n2 + n3);
	}
	public static double raw4d(double x, double y, double z, double w) {
		var f4 = (Math.sqrt(5.0) - 1.0) / 4.0;
		var g4 = (5.0 - Math.sqrt(5.0)) / 20.0;
		var s = (x + y + z + w) * f4;
		var i = fastfloor(x + s);
		var j = fastfloor(y + s);
		var k = fastfloor(z + s);
		var l = fastfloor(w + s);
		var t = (i + j + k + l) * g4;
		var x0 = x - (i - t);
		var y0 = y - (j - t);
		var z0 = z - (k - t);
		var w0 = w - (l - t);
		var c = (x0 > y0 ? 32 : 0) + (x0 > z0 ? 16 : 0) + (y0 > z0 ? 8 : 0) + (x0 > w0 ? 4 : 0) + (y0 > w0 ? 2 : 0) + (z0 > w0 ? 1 : 0);
		var simplex = SIMPLEX[c];
		var i1 = simplex[0] >= 3 ? 1 : 0;
		var j1 = simplex[1] >= 3 ? 1 : 0;
		var k1 = simplex[2] >= 3 ? 1 : 0;
		var l1 = simplex[3] >= 3 ? 1 : 0;
		var i2 = simplex[0] >= 2 ? 1 : 0;
		var j2 = simplex[1] >= 2 ? 1 : 0;
		var k2 = simplex[2] >= 2 ? 1 : 0;
		var l2 = simplex[3] >= 2 ? 1 : 0;
		var i3 = simplex[0] >= 1 ? 1 : 0;
		var j3 = simplex[1] >= 1 ? 1 : 0;
		var k3 = simplex[2] >= 1 ? 1 : 0;
		var l3 = simplex[3] >= 1 ? 1 : 0;
		var x1 = x0 - i1 + g4;
		var y1 = y0 - j1 + g4;
		var z1 = z0 - k1 + g4;
		var w1 = w0 - l1 + g4;
		var x2 = x0 - i2 + 2.0 * g4;
		var y2 = y0 - j2 + 2.0 * g4;
		var z2 = z0 - k2 + 2.0 * g4;
		var w2 = w0 - l2 + 2.0 * g4;
		var x3 = x0 - i3 + 3.0 * g4;
		var y3 = y0 - j3 + 3.0 * g4;
		var z3 = z0 - k3 + 3.0 * g4;
		var w3 = w0 - l3 + 3.0 * g4;
		var x4 = x0 - 1.0 + 4.0 * g4;
		var y4 = y0 - 1.0 + 4.0 * g4;
		var z4 = z0 - 1.0 + 4.0 * g4;
		var w4 = w0 - 1.0 + 4.0 * g4;
		var ii = i & 255;
		var jj = j & 255;
		var kk = k & 255;
		var ll = l & 255;
		var gi0 = (ii + jj + kk + ll) % 32;
		var gi1 = (ii + i1 + jj + j1 + kk + k1 + ll + l1) % 32;
		var gi2 = (ii + i2 + jj + j2 + kk + k2 + ll + l2) % 32;
		var gi3 = (ii + i3 + jj + j3 + kk + k3 + ll + l3) % 32;
		var gi4 = (ii + 1 + jj + 1 + kk + 1 + ll + 1) % 32;
		var n0 = 0.0;
		var n1 = 0.0;
		var n2 = 0.0;
		var n3 = 0.0;
		var n4 = 0.0;
		var t0 = 0.6 - x0 * x0 - y0 * y0 - z0 * z0 - w0 * w0;
		if (t0 >= 0) {
			t0 *= t0;
			n0 = t0 * t0 * dot(GRAD4[gi0], x0, y0, z0, w0);
		}
		var t1 = 0.6 - x1 * x1 - y1 * y1 - z1 * z1 - w1 * w1;
		if (t1 >= 0) {
			t1 *= t1;
			n1 = t1 * t1 * dot(GRAD4[gi1], x1, y1, z1, w1);
		}
		var t2 = 0.6 - x2 * x2 - y2 * y2 - z2 * z2 - w2 * w2;
		if (t2 >= 0) {
			t2 *= t2;
			n2 = t2 * t2 * dot(GRAD4[gi2], x2, y2, z2, w2);
		}
		var t3 = 0.6 - x3 * x3 - y3 * y3 - z3 * z3 - w3 * w3;
		if (t3 >= 0) {
			t3 *= t3;
			n3 = t3 * t3 * dot(GRAD4[gi3], x3, y3, z3, w3);
		}
		var t4 = 0.6 - x4 * x4 - y4 * y4 - z4 * z4 - w4 * w4;
		if (t4 >= 0) {
			t4 *= t4;
			n4 = t4 * t4 * dot(GRAD4[gi4], x4, y4, z4, w4);
		}
		return 27.0 * (n0 + n1 + n2 + n3 + n4);
	}
	public static double rawTiled(double x, double y, double x1, double y1, double w, double h, double scale) {
		x /= scale;
		y /= scale;
		w /= scale;
		h /= scale;
		var x2 = x1 + w;
		var y2 = y1 + h;
		var s = x / w;
		var t = y / h;
		var dx = x2 - x1;
		var dy = y2 - y1;
		var nx = x1 + Math.cos(s * PI2) * dx / PI2;
		var ny = y1 + Math.cos(t * PI2) * dy / PI2;
		var nz = x1 + Math.sin(s * PI2) * dx / PI2;
		var nw = y1 + Math.sin(t * PI2) * dy / PI2;
		return raw4d(nx, ny, nz, nw);
	}
	public static float noise2d(int seed, double octaves, double persistence, double scale, double x, double y) {
		var total = 0.0;
		var frequency = scale;
		var amplitude = 1.0;
		var maxAmplitude = 0.0;
		for (var i = 0; i < octaves; i++) {
			total += (raw2d(seed, x * frequency, y * frequency) + 1) / 2 * amplitude;
			frequency *= 2;
			maxAmplitude += amplitude;
			amplitude *= persistence;
		}
		return (float) (total / maxAmplitude);
	}
	public static float noise3d(int seed, double octaves, double persistence, double scale, double x, double y, double z) {
		var total = 0.0;
		var frequency = scale;
		var amplitude = 1.0;
		var maxAmplitude = 0.0;
		for (var i = 0; i < octaves; i++) {
			total += (raw3d(seed, x * frequency, y * frequency, z * frequency) + 1) / 2 * amplitude;
			frequency *= 2;
			maxAmplitude += amplitude;
			amplitude *= persistence;
		}
		return (float) (total / maxAmplitude);
	}
	public static float noise4d(double octaves, double persistence, double scale, double x, double y, double z, double w) {
		var total = 0.0;
		var frequency = scale;
		var amplitude = 1.0;
		var maxAmplitude = 0.0;
		for (var i = 0; i < octaves; i++) {
			total += raw4d(x * frequency, y * frequency, z * frequency, w * frequency) * amplitude;
			frequency *= 2;
			maxAmplitude += amplitude;
			amplitude *= persistence;
		}
		return (float) (total / maxAmplitude);
	}
	private static int perm(int seed, int x) {
		x = (x & 255) * 0x45d9f3b;
		x = (x >>> 16 ^ x) * (0x45d9f3b + seed);
		x = x >>> 16 ^ x;
		return x & 0xff;
	}
	private static int fastfloor(double x) {
		return x > 0 ? (int) x : (int) x - 1;
	}
	private static double dot(int[] gradient, double x, double y) {
		return gradient[0] * x + gradient[1] * y;
	}
	private static double dot(int[] gradient, double x, double y, double z) {
		return gradient[0] * x + gradient[1] * y + gradient[2] * z;
	}
	private static double dot(int[] gradient, double x, double y, double z, double w) {
		return gradient[0] * x + gradient[1] * y + gradient[2] * z + gradient[3] * w;
	}
}
