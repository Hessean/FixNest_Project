package structural;
import model.ServiceRequest;

// PATTERN: Decorator - Base abstract class
public abstract class ServiceDecorator {
    protected ServiceRequest request;

    public ServiceDecorator(ServiceRequest request) {
        this.request = request;
    }

    public abstract void applyFeature();
    public abstract String getFeatureName();
}
