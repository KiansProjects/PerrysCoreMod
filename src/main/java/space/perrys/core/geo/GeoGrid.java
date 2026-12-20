package space.perrys.core.geo;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferUShort;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

import javax.imageio.ImageIO;

/**
 * Values over a whole planet from an equirectangular grid: west to east from longitude -180, north to south from
 * latitude 90, the value of each cell at its center. Sampled bilinearly, wrapping around at ±180 and held at the last
 * row near the poles.
 */
public final class GeoGrid {

    private final int width;
    private final int height;
    private final short[] values;

    public GeoGrid(int width, int height, short[] values) {
        if (width <= 0 || height <= 0 || values.length != width * height) {
            throw new IllegalArgumentException("Grid of " + values.length + " values is not " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.values = values;
    }

    /**
     * Loads a grayscale png from the resources of {@code owner}: 16-bit pngs hold the value plus {@code offset}, 8-bit
     * pngs the value itself (0 to 255).
     */
    public static GeoGrid load(Class<?> owner, String resource, int offset) {
        try (InputStream in = owner.getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Missing map " + resource);
            }
            BufferedImage image = ImageIO.read(in);
            short[] values;
            if (image != null && image.getType() == BufferedImage.TYPE_USHORT_GRAY) {
                short[] raw = ((DataBufferUShort) image.getRaster().getDataBuffer()).getData();
                values = new short[raw.length];
                for (int i = 0; i < raw.length; i++) {
                    values[i] = (short) (Short.toUnsignedInt(raw[i]) - offset);
                }
            } else if (image != null && image.getType() == BufferedImage.TYPE_BYTE_GRAY) {
                byte[] raw = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
                values = new short[raw.length];
                for (int i = 0; i < raw.length; i++) {
                    values[i] = (short) Byte.toUnsignedInt(raw[i]);
                }
            } else {
                throw new IllegalStateException("Map " + resource + " is no grayscale png");
            }
            return new GeoGrid(image.getWidth(), image.getHeight(), values);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read map " + resource, e);
        }
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /**
     * The value at a point, interpolated between the four nearest cell centers.
     */
    public double sample(GeoPoint point) {
        double x = (point.longitude() + 180) / 360 * width - 0.5;
        double y = (90 - point.latitude()) / 180 * height - 0.5;
        int x0 = (int) Math.floor(x);
        int y0 = (int) Math.floor(y);
        double fx = x - x0;
        double fy = y - y0;
        double top = lerp(fx, at(x0, y0), at(x0 + 1, y0));
        double bottom = lerp(fx, at(x0, y0 + 1), at(x0 + 1, y0 + 1));
        return lerp(fy, top, bottom);
    }

    private int at(int x, int y) {
        return values[Math.clamp(y, 0, height - 1) * width + Math.floorMod(x, width)];
    }

    private static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }
}
