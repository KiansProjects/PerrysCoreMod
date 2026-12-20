package space.perrys.core.geo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GeoGridTest {

    private static final double DELTA = 1e-9;

    /** 4x2 cells of 90° x 90°: centers at lon -135, -45, 45, 135 and lat 45, -45. */
    private static final GeoGrid GRID = new GeoGrid(4, 2, new short[]{ 0, 100, 200, 300, -400, -500, -600, -700 });

    @Test
    void cellCentersGiveTheirValue() {
        assertEquals(0, GRID.sample(new GeoPoint(45, -135)), DELTA);
        assertEquals(300, GRID.sample(new GeoPoint(45, 135)), DELTA);
        assertEquals(-500, GRID.sample(new GeoPoint(-45, -45)), DELTA);
    }

    @Test
    void interpolatesBetweenCells() {
        assertEquals(50, GRID.sample(new GeoPoint(45, -90)), DELTA);
        assertEquals(-200, GRID.sample(new GeoPoint(0, -135)), DELTA);
    }

    @Test
    void wrapsAroundTheDateLine() {
        assertEquals(150, GRID.sample(new GeoPoint(45, 180)), DELTA);
        assertEquals(150, GRID.sample(new GeoPoint(45, -180)), DELTA);
    }

    @Test
    void holdsTheLastRowAtThePoles() {
        assertEquals(100, GRID.sample(new GeoPoint(90, -45)), DELTA);
        assertEquals(-700, GRID.sample(new GeoPoint(-90, 135)), DELTA);
    }

    @Test
    void rejectsWrongSizes() {
        assertThrows(IllegalArgumentException.class, () -> new GeoGrid(3, 2, new short[5]));
    }

    @Test
    void loads16BitPngsWithOffset() {
        GeoGrid grid = GeoGrid.load(GeoGridTest.class, "/geo/grid16.png", 32768);
        assertEquals(4, grid.width());
        assertEquals(2, grid.height());
        assertEquals(300, grid.sample(new GeoPoint(45, 135)), DELTA);
        assertEquals(-700, grid.sample(new GeoPoint(-45, 135)), DELTA);
    }

    @Test
    void loads8BitPngsAsIs() {
        GeoGrid grid = GeoGrid.load(GeoGridTest.class, "/geo/grid8.png", 32768);
        assertEquals(255, grid.sample(new GeoPoint(45, 135)), DELTA);
        assertEquals(1, grid.sample(new GeoPoint(-45, -135)), DELTA);
    }

    @Test
    void missingMapsFail() {
        assertThrows(IllegalStateException.class, () -> GeoGrid.load(GeoGridTest.class, "/geo/none.png", 0));
    }
}
