package com.newonecafe.demo.service;

public class LocationUtil {
    private static final double CAFE_LAT = 20.23946663158182;   // example
    private static final double CAFE_LON = 85.72293454614403;
    private static final double MAX_DISTANCE_METERS = 100; // allowed radius

    public static boolean isWithinCafe(double lat, double lon) {
        double distance = distanceInMeters(lat, lon, CAFE_LAT, CAFE_LON);
        return distance <= MAX_DISTANCE_METERS;
    }

    private static double distanceInMeters(
            double lat1, double lon1, double lat2, double lon2
    ) {
        double R = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }
}
