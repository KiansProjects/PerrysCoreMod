package space.perrys.core.geo;

/**
 * Maps the surface of a cube planet onto a round planet by pushing each point of the cube out onto a sphere around its
 * center (gnomonic cube map). The cube's top face (+Y) holds the north pole, the bottom face the south pole and the
 * four side faces the equator; latitude 0, longitude 0 lies in the middle of the north face (-Z), and longitude 90 east
 * in the middle of the west face (-X), so the planet is rotated onto the cube, never mirrored.
 * <p>
 * Faces are not equal in area on the sphere: a block near a face's corner covers less of the planet than one in the
 * middle (about 5x at the corners).
 */
public final class CubeProjection {

    private CubeProjection() { }

    /**
     * The point of the planet for a point relative to the cube's center (any distance from the center, only the
     * direction counts).
     */
    public static GeoPoint toGeo(double x, double y, double z) {
        if (x == 0 && y == 0 && z == 0) {
            throw new IllegalArgumentException("The center of the cube has no point on the planet");
        }
        double latitude = Math.toDegrees(Math.atan2(y, Math.hypot(x, z)));
        double longitude = Math.toDegrees(Math.atan2(-x, -z));
        return new GeoPoint(latitude, longitude);
    }

    /**
     * The direction from the cube's center for a point of the planet, scaled so that it lies on the cube with the given
     * half edge length.
     */
    public static double[] toCube(GeoPoint point, double radius) {
        double latitude = Math.toRadians(point.latitude());
        double longitude = Math.toRadians(point.longitude());
        double x = -Math.cos(latitude) * Math.sin(longitude);
        double y = Math.sin(latitude);
        double z = -Math.cos(latitude) * Math.cos(longitude);
        double scale = radius / Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)));
        return new double[]{ x * scale, y * scale, z * scale };
    }
}
