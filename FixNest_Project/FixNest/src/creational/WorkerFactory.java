package creational;

// PATTERN: Factory Method
// Factory that creates workers based on service type
public class WorkerFactory {

    public static Worker createWorker(String serviceType, String workerName) {
        switch (serviceType) {
            case "Plumbing":          return new Plumber(workerName);
            case "Electrical":        return new Electrician(workerName);
            case "Carpentry":         return new Carpenter(workerName);
            case "Appliance Repair":  return new ApplianceTechnician(workerName);
            case "Painting":          return new Painter(workerName);
            case "Cleaning":          return new Cleaner(workerName);
            default: throw new IllegalArgumentException("Unknown service type: " + serviceType);
        }
    }

    public static String[] getServiceTypes() {
        return new String[]{"Plumbing", "Electrical", "Carpentry", "Appliance Repair", "Painting", "Cleaning"};
    }
}
