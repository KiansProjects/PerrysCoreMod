package space.perrys.core.geo;

/**
 * A point on a planet in degrees: latitude from -90 (south pole) to 90 (north pole), longitude from -180 (west) to
 * 180 (east).
 */
public record GeoPoint(double latitude, double longitude) {

    public GeoPoint {
        if (!(latitude >= -90 && latitude <= 90)) {
            throw new IllegalArgumentException("Latitude out of range: " + latitude);
        }
        if (!(longitude >= -180 && longitude <= 180)) {
            throw new IllegalArgumentException("Longitude out of range: " + longitude);
        }
    }
}
