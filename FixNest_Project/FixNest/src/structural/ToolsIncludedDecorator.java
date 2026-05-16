package structural;
import model.ServiceRequest;
public class ToolsIncludedDecorator extends ServiceDecorator {
    public ToolsIncludedDecorator(ServiceRequest request) { super(request); }
    public void applyFeature() {
        String current = request.getExtraFeatures();
        request.setExtraFeatures(current.isEmpty() ? "Tools Included" : current + ", Tools Included");
    }
    public String getFeatureName() { return "Tools Included"; }
}
