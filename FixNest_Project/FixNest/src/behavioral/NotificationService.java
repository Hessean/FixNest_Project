package behavioral;

import java.util.ArrayList;
import java.util.List;

public class NotificationService {
    private List<Observer> observers = new ArrayList<>();
    private List<String> allNotifications = new ArrayList<>();

    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }

    public void notifyAll(String requestId, String newStatus, String message) {
        String notif = "[" + requestId + "] Status: " + newStatus + " - " + message;
        allNotifications.add(notif);
        for (Observer o : observers) {
            o.update(requestId, newStatus, message);
        }
    }

    public List<String> getAllNotifications() { return new ArrayList<>(allNotifications); }
}
