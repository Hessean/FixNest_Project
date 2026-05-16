package behavioral;

import model.ServiceRequest;

// PATTERN: State
// Manages valid state transitions for a service request
// PENDING → ASSIGNED → IN_PROGRESS → COMPLETED
//                    ↘ CANCELLED

public class RequestStateManager {

    public static void setState(ServiceRequest request, String newState) {
        String current = request.getStatus();

        if (isValidTransition(current, newState)) {
            request.setStatus(newState);
        } else {
            System.out.println("Invalid state transition: " + current + " → " + newState);
        }
    }

    private static boolean isValidTransition(String from, String to) {
        switch (from) {
            case "PENDING":     return to.equals("ASSIGNED") || to.equals("CANCELLED");
            case "ASSIGNED":    return to.equals("IN_PROGRESS") || to.equals("CANCELLED");
            case "IN_PROGRESS": return to.equals("COMPLETED") || to.equals("CANCELLED");
            case "COMPLETED":   return false;
            case "CANCELLED":   return false;
            default:            return false;
        }
    }

    public static String getStatusColor(String status) {
        switch (status) {
            case "PENDING":     return "#FFA500";
            case "ASSIGNED":    return "#2196F3";
            case "IN_PROGRESS": return "#9C27B0";
            case "COMPLETED":   return "#4CAF50";
            case "CANCELLED":   return "#F44336";
            default:            return "#757575";
        }
    }
}
