package model;

public class ServiceRequest {
    private String id;
    private String clientName;
    private String serviceType;
    private String workerName;
    private String status;
    private String extraFeatures;

    public ServiceRequest(String id, String clientName, String serviceType) {
        this.id = id;
        this.clientName = clientName;
        this.serviceType = serviceType;
        this.status = "PENDING";
        this.workerName = "Not Assigned";
        this.extraFeatures = "";
    }

    public String getId() { return id; }
    public String getClientName() { return clientName; }
    public String getServiceType() { return serviceType; }
    public String getWorkerName() { return workerName; }
    public String getStatus() { return status; }
    public String getExtraFeatures() { return extraFeatures; }

    public void setWorkerName(String workerName) { this.workerName = workerName; }
    public void setStatus(String status) { this.status = status; }
    public void setExtraFeatures(String extraFeatures) { this.extraFeatures = extraFeatures; }

    @Override
    public String toString() {
        return "[" + id + "] " + serviceType + " | Client: " + clientName +
               " | Worker: " + workerName + " | Status: " + status +
               (extraFeatures.isEmpty() ? "" : " | Extras: " + extraFeatures);
    }
}
