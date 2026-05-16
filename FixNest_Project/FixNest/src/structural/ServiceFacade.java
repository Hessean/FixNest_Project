package structural;

import creational.ServiceDatabase;
import creational.Worker;
import creational.WorkerFactory;
import behavioral.RequestStateManager;
import model.ServiceRequest;

// PATTERN: Facade
// Provides a simple interface hiding all internal complexity
public class ServiceFacade {

    private ServiceDatabase db;

    public ServiceFacade() {
        this.db = ServiceDatabase.getInstance();
    }

    public ServiceRequest bookService(String clientName, String serviceType) {
        // Internally: creates request in DB, assigns worker, sets state
        ServiceRequest req = db.addRequest(clientName, serviceType);
        Worker worker = WorkerFactory.createWorker(serviceType, getAvailableWorker(serviceType));
        req.setWorkerName(worker.getName());
        RequestStateManager.setState(req, "ASSIGNED");
        return req;
    }

    public boolean cancelService(String requestId) {
        ServiceRequest req = db.findById(requestId);
        if (req != null) {
            RequestStateManager.setState(req, "CANCELLED");
            return true;
        }
        return false;
    }

    public boolean completeService(String requestId) {
        ServiceRequest req = db.findById(requestId);
        if (req != null) {
            // If ASSIGNED, move to IN_PROGRESS first then COMPLETED
            if (req.getStatus().equals("ASSIGNED")) {
                RequestStateManager.setState(req, "IN_PROGRESS");
            }
            RequestStateManager.setState(req, "COMPLETED");
            return true;
        }
        return false;
    }

    private String getAvailableWorker(String serviceType) {
        switch (serviceType) {
            case "Plumbing":         return "Ahmed Hassan";
            case "Electrical":       return "Mohamed Ali";
            case "Carpentry":        return "Khaled Omar";
            case "Appliance Repair": return "Samir Farouk";
            case "Painting":         return "Tarek Nabil";
            case "Cleaning":         return "Hossam Adel";
            default:                 return "Available Worker";
        }
    }
}
