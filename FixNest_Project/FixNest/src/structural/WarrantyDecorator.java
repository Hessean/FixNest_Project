package structural;
import model.ServiceRequest;
public class WarrantyDecorator extends ServiceDecorator {
    public WarrantyDecorator(ServiceRequest request) { super(request); }
    public void applyFeature() {
        String current = request.getExtraFeatures();
        request.setExtraFeatures(current.isEmpty() ? "3-Month Warranty" : current + ", 3-Month Warranty");
    }
    public String getFeatureName() { return "3-Month Warranty"; }
}
