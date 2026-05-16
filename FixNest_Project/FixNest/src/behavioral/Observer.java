package behavioral;

import java.util.ArrayList;
import java.util.List;

// PATTERN: Observer
// Notifies all observers when a request status changes

public interface Observer {
    void update(String requestId, String newStatus, String message);
}

class ClientNotifier implements Observer {
    private String clientName;
    private List<String> notifications;

    public ClientNotifier(String clientName) {
        this.clientName = clientName;
        this.notifications = new ArrayList<>();
    }

    public void update(String requestId, String newStatus, String message) {
        String notif = "📱 [" + clientName + "] " + requestId + " → " + newStatus + ": " + message;
        notifications.add(notif);
        System.out.println(notif);
    }

    public List<String> getNotifications() { return notifications; }
    public String getClientName() { return clientName; }
}

class AdminNotifier implements Observer {
    private List<String> logs;

    public AdminNotifier() {
        this.logs = new ArrayList<>();
    }

    public void update(String requestId, String newStatus, String message) {
        String log = "🔔 [ADMIN LOG] " + requestId + " changed to " + newStatus;
        logs.add(log);
        System.out.println(log);
    }

    public List<String> getLogs() { return logs; }
}
