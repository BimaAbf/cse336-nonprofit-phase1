package nonprofit;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import nonprofit.controller.BeneficiaryController;
import nonprofit.controller.CommunicationController;
import nonprofit.controller.DashboardController;
import nonprofit.controller.DonationController;
import nonprofit.controller.DonorController;
import nonprofit.controller.EventController;
import nonprofit.controller.FrontController;
import nonprofit.controller.LookupController;
import nonprofit.controller.Router;
import nonprofit.controller.VolunteerController;
import nonprofit.patterns.factory.channel.ChannelFactory;
import nonprofit.patterns.factory.channel.Outbox;
import nonprofit.patterns.factory.donation.DonationMethodFactory;
import nonprofit.patterns.observer.AuditLogObserver;
import nonprofit.patterns.observer.DashboardCounters;
import nonprofit.patterns.observer.DomainEvent;
import nonprofit.patterns.observer.EventBus;
import nonprofit.repository.DataStore;
import nonprofit.service.BeneficiaryService;
import nonprofit.service.CommunicationService;
import nonprofit.service.DashboardService;
import nonprofit.service.DonationService;
import nonprofit.service.EventService;
import nonprofit.service.LookupService;
import nonprofit.service.SampleData;
import nonprofit.service.ThankYouObserver;
import nonprofit.service.VolunteerService;

/** Builds and wires the whole application, then starts the web server. */
public class App {
    public DataStore store = new DataStore();
    public EventBus bus = EventBus.getInstance();
    public Outbox outbox = new Outbox();
    public DashboardCounters counters = new DashboardCounters();
    public LookupService lookups;
    public DonationService donations;
    public EventService events;
    public VolunteerService volunteers;
    public BeneficiaryService beneficiaries;
    public CommunicationService communication;
    public DashboardService dashboard;

    public App() {
        bus.clear();
        lookups = new LookupService(store);
        donations = new DonationService(store, new DonationMethodFactory(), lookups, bus);
        events = new EventService(store, bus);
        volunteers = new VolunteerService(store);
        beneficiaries = new BeneficiaryService(store);
        communication = new CommunicationService(store, new ChannelFactory(outbox));
        dashboard = new DashboardService(store, counters);
        subscribeObservers();
    }

    private void subscribeObservers() {
        String[] types = {DomainEvent.DONATION, DomainEvent.PLEDGE, DomainEvent.RECORD, DomainEvent.EVENT_CHANGED};
        AuditLogObserver audit = new AuditLogObserver(store);
        for (int i = 0; i < types.length; i++) {
            bus.subscribe(types[i], audit);
            bus.subscribe(types[i], counters);
        }
        ThankYouObserver thanks = new ThankYouObserver(communication, store);
        bus.subscribe(DomainEvent.DONATION, thanks);
        bus.subscribe(DomainEvent.PLEDGE, thanks);
    }

    public HttpServer start(int port) throws IOException {
        Router router = new Router();
        router.add("", new DashboardController(this));
        router.add("donors", new DonorController(this));
        router.add("donations", new DonationController(this));
        router.add("volunteers", new VolunteerController(this));
        router.add("events", new EventController(this));
        router.add("beneficiaries", new BeneficiaryController(this));
        router.add("communication", new CommunicationController(this));
        router.add("lookups", new LookupController(this));
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new FrontController(router));
        server.start();
        return server;
    }

    public static void main(String[] args) throws IOException {
        App app = new App();
        SampleData.load(app.store);
        app.start(8080);
        System.out.println("Open http://localhost:8080/");
    }
}
