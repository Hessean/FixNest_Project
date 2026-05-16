package creational;

import model.ServiceRequest;
import java.util.ArrayList;
import java.util.List;

// PATTERN: Singleton
// One and only one database instance for the entire app
public class ServiceDatabase {

    private static ServiceDatabase instance;
    private List<ServiceRequest> requests;
    private int idCounter = 1;

    private ServiceDatabase() {
        requests = new ArrayList<>();
    }

    public static ServiceDatabase getInstance() {
        if (instance == null) {
            instance = new ServiceDatabase();
        }
        return instance;
    }

    public ServiceRequest addRequest(String clientName, String serviceType) {
        String id = "REQ-" + String.format("%03d", idCounter++);
        ServiceRequest req = new ServiceRequest(id, clientName, serviceType);
        requests.add(req);
        return req;
    }

    public boolean removeRequest(String id) {
        return requests.removeIf(r -> r.getId().equals(id));
    }

    public List<ServiceRequest> getAllRequests() {
        return new ArrayList<>(requests);
    }

    public ServiceRequest findById(String id) {
        return requests.stream().filter(r -> r.getId().equals(id)).findFirst().orElse(null);
    }
}
