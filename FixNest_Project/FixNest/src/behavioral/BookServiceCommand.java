package behavioral;
import model.ServiceRequest;
import structural.ServiceFacade;

public class BookServiceCommand implements Command {
    private ServiceFacade facade;
    private String clientName;
    private String serviceType;
    private ServiceRequest bookedRequest;
    private NotificationService notificationService;

    public BookServiceCommand(ServiceFacade facade, String clientName, String serviceType, NotificationService ns) {
        this.facade = facade;
        this.clientName = clientName;
        this.serviceType = serviceType;
        this.notificationService = ns;
    }

    public void execute() {
        bookedRequest = facade.bookService(clientName, serviceType);
        notificationService.notifyAll(bookedRequest.getId(), "ASSIGNED",
            "Worker " + bookedRequest.getWorkerName() + " has been assigned.");
    }

    public void undo() {
        if (bookedRequest != null) {
            facade.cancelService(bookedRequest.getId());
            notificationService.notifyAll(bookedRequest.getId(), "CANCELLED", "Booking cancelled (Undo).");
        }
    }

    public String getDescription() { return "Book " + serviceType + " for " + clientName; }
    public ServiceRequest getBookedRequest() { return bookedRequest; }
}
