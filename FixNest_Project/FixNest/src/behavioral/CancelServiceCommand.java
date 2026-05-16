package behavioral;
import creational.ServiceDatabase;
import model.ServiceRequest;
import structural.ServiceFacade;

public class CancelServiceCommand implements Command {
    private ServiceFacade facade;
    private String requestId;
    private String previousStatus;
    private NotificationService notificationService;

    public CancelServiceCommand(ServiceFacade facade, String requestId, String currentStatus, NotificationService ns) {
        this.facade = facade;
        this.requestId = requestId;
        this.previousStatus = currentStatus;
        this.notificationService = ns;
    }

    public void execute() {
        facade.cancelService(requestId);
        notificationService.notifyAll(requestId, "CANCELLED", "Service has been cancelled.");
    }

    public void undo() {
        ServiceRequest req = ServiceDatabase.getInstance().findById(requestId);
        if (req != null) {
            req.setStatus(previousStatus);
            notificationService.notifyAll(requestId, previousStatus, "Cancellation undone.");
        }
    }

    public String getDescription() { return "Cancel request " + requestId; }
}
