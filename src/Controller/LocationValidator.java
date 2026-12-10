package Controller;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

/**
 * Sprint 2 (US-S2-02): Verifies student physical presence using
 * Haversine GPS geofencing and Campus IP subnet fencing.
 */
public class LocationValidator {

    private static final double EARTH_RADIUS_METERS = 6_371_000.0;

    public static class ValidationResult {
        private final boolean allowed;
        private final double distanceMeters;
        private final String message;

        public ValidationResult(boolean allowed, double distanceMeters, String message) {
            this.allowed = allowed;
            this.distanceMeters = distanceMeters;
            this.message = message;
        }

        public boolean isAllowed() {
            return allowed;
        }

        public double getDistanceMeters() {
            return distanceMeters;
        }

        public String getMessage() {
            return message;
        }
    }

    public static double calculateHaversineDistanceMeters(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_METERS * c;
    }

    public static String detectLocalIPAddress() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (!iface.isUp() || iface.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            return "127.0.0.1";
        }
    }

    public static boolean isIpAllowed(String clientIp, String allowedPrefixesCsv) {
        if (clientIp == null || clientIp.trim().isEmpty()) {
            return false;
        }
        if (allowedPrefixesCsv == null || allowedPrefixesCsv.trim().isEmpty()) {
            return true;
        }
        String ip = clientIp.trim();
        for (String prefix : allowedPrefixesCsv.split(",")) {
            String trimmed = prefix.trim();
            if (!trimmed.isEmpty() && ip.startsWith(trimmed)) {
                return true;
            }
        }
        return false;
    }

    public static ValidationResult validatePresence(
            String clientIp,
            double clientLat,
            double clientLng,
            double hallLat,
            double hallLng,
            double allowedRadiusMeters,
            String allowedIpPrefixes
    ) {
        double distance = calculateHaversineDistanceMeters(clientLat, clientLng, hallLat, hallLng);
        boolean ipValid = isIpAllowed(clientIp, allowedIpPrefixes);
        boolean gpsValid = distance <= allowedRadiusMeters;

        if (!ipValid) {
            return new ValidationResult(
                    false,
                    distance,
                    String.format("Blocked: IP '%s' is outside the approved campus network (%s).",
                            clientIp, allowedIpPrefixes)
            );
        }

        if (!gpsValid) {
            return new ValidationResult(
                    false,
                    distance,
                    String.format("Blocked: You are %.1f meters away from the lecture hall (max allowed: %.0f m).",
                            distance, allowedRadiusMeters)
            );
        }

        return new ValidationResult(
                true,
                distance,
                String.format("Verified inside lecture hall (%.1f m away | Campus IP: %s).", distance, clientIp)
        );
    }
}
