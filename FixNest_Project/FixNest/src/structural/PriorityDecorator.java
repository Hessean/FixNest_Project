package structural;
import model.ServiceRequest;
public class PriorityDecorator extends ServiceDecorator {
    public PriorityDecorator(ServiceRequest request) { super(request); }
    public void applyFeature() {
        String current = request.getExtraFeatures();
        request.setExtraFeatures(current.isEmpty() ? "Priority Service" : current + ", Priority Service");
    }
    public String getFeatureName() { return "Priority Service"; }
}
