package space.perrys.core.geo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CubeProjectionTest {

    private static final double DELTA = 1e-9;

    @Test
    void topFaceIsTheNorthPole() {
        assertEquals(90, CubeProjection.toGeo(0, 100, 0).latitude(), DELTA);
        assertEquals(-90, CubeProjection.toGeo(0, -100, 0).latitude(), DELTA);
    }

    @Test
    void sideFacesAreTheEquator() {
        assertGeo(0, 0, CubeProjection.toGeo(0, 0, -100));
        assertGeo(0, 90, CubeProjection.toGeo(-100, 0, 0));
        assertGeo(0, -90, CubeProjection.toGeo(100, 0, 0));
        assertEquals(180, Math.abs(CubeProjection.toGeo(0, 0, 100).longitude()), DELTA);
    }

    @Test
    void edgeBetweenTopAndNorthFaceIsAt45Degrees() {
        assertGeo(45, 0, CubeProjection.toGeo(0, 100, -100));
    }

    @Test
    void cornerLatitudeIsBetweenEdgeAndPole() {
        GeoPoint corner = CubeProjection.toGeo(-100, 100, -100);
        assertEquals(Math.toDegrees(Math.atan(1 / Math.sqrt(2))), corner.latitude(), DELTA);
        assertEquals(45, corner.longitude(), DELTA);
    }

    @Test
    void onlyTheDirectionCounts() {
        GeoPoint near = CubeProjection.toGeo(-3, 5, -7);
        GeoPoint far = CubeProjection.toGeo(-300, 500, -700);
        assertEquals(near.latitude(), far.latitude(), DELTA);
        assertEquals(near.longitude(), far.longitude(), DELTA);
    }

    @Test
    void toCubeIsTheInverse() {
        for (GeoPoint point : new GeoPoint[]{ new GeoPoint(52.5, 13.4), new GeoPoint(-33.9, 151.2),
                new GeoPoint(89, -120), new GeoPoint(-60, 179) }) {
            double[] cube = CubeProjection.toCube(point, 1024);
            double max = Math.max(Math.abs(cube[0]), Math.max(Math.abs(cube[1]), Math.abs(cube[2])));
            assertEquals(1024, max, DELTA);
            assertGeo(point.latitude(), point.longitude(), CubeProjection.toGeo(cube[0], cube[1], cube[2]));
        }
    }

    @Test
    void equatorPointLiesOnTheNorthFace() {
        assertArrayEquals(new double[]{ 0, 0, -512 }, CubeProjection.toCube(new GeoPoint(0, 0), 512), DELTA);
    }

    @Test
    void centerHasNoPoint() {
        assertThrows(IllegalArgumentException.class, () -> CubeProjection.toGeo(0, 0, 0));
    }

    private static void assertGeo(double latitude, double longitude, GeoPoint actual) {
        assertEquals(latitude, actual.latitude(), DELTA, "latitude");
        assertEquals(longitude, actual.longitude(), DELTA, "longitude");
    }
}
