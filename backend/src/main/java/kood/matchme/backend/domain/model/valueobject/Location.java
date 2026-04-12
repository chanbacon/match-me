package kood.matchme.backend.domain.model.valueobject;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * Geographic coordinate with latitude and longitude
 */
public record Location(
    @Min(LATITUDE_MIN) @Max(LATITUDE_MAX) double latitude,
    @Min(LONGITUDE_MIN) @Max(LONGITUDE_MAX) double longitude) {

  public static final long LATITUDE_MIN = -90;
  public static final long LATITUDE_MAX = 90;
  public static final long LONGITUDE_MIN = -180;
  public static final long LONGITUDE_MAX = 180;

  public Location move(double angle, double km) {
    return Location.move(this, angle, km);
  }

  public double distance(Location other) {
    return Location.distance(this, other);
  }

  public static double distance(Location source, Location target) {
    var a = Math.cos(Math.toRadians(source.latitude())) * Math.cos(Math.toRadians(target.latitude()));
    var b = Math.cos(Math.toRadians(target.longitude()) - Math.toRadians(source.longitude()));
    var c = Math.sin(Math.toRadians(source.latitude())) * Math.sin(Math.toRadians(target.latitude()));
    return 6371 * Math.acos(a * b + c);
  }

  public static Location move(Location source, double angle, double km) {
    double earthRadius = 6371.01;

    double lat1 = Math.toRadians(source.latitude());
    double lon1 = Math.toRadians(source.longitude());

    // Angular distance
    double ad = km / earthRadius;

    double lat2 = Math.asin(Math.sin(lat1) * Math.cos(ad) +
        Math.cos(lat1) * Math.sin(ad) * Math.cos(angle));

    double lon2 = lon1 + Math.atan2(Math.sin(angle) * Math.sin(ad) * Math.cos(lat1),
        Math.cos(ad) - Math.sin(lat1) * Math.sin(lat2));

    return new Location(Math.toDegrees(lat2), Math.toDegrees(lon2));
  }
}
