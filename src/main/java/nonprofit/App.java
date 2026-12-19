package nonprofit;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.sun.net.httpserver.HttpServer;

import nonprofit.controller.AuthController;
import nonprofit.controller.BeneficiaryController;
import nonprofit.controller.CommunicationController;
import nonprofit.controller.CrudController;
import nonprofit.controller.DashboardController;
import nonprofit.controller.DonationController;
import nonprofit.controller.EventController;
import nonprofit.controller.FacadeSource;
import nonprofit.controller.FrontController;
import nonprofit.controller.HistoryController;
import nonprofit.controller.LookupController;
import nonprofit.controller.Router;
import nonprofit.controller.UsersController;
import nonprofit.controller.VolunteerController;
import nonprofit.facade.NonProfitFacade;
import nonprofit.facade.NonProfitFacadeImpl;
import nonprofit.model.repository.DataStore;
import nonprofit.model.service.BeneficiaryService;
import nonprofit.model.service.CommunicationService;
import nonprofit.model.service.DashboardService;
import nonprofit.model.service.DocumentService;
import nonprofit.model.service.DonationService;
import nonprofit.model.service.EventService;
import nonprofit.model.service.LookupService;
import nonprofit.model.service.Outbox;
import nonprofit.model.service.RecordService;
import nonprofit.model.service.UserService;
import nonprofit.model.service.VolunteerService;
import nonprofit.patterns.command.CommandInvoker;
import nonprofit.patterns.factory.channel.ChannelFactory;
import nonprofit.patterns.factory.donation.DonationMethodFactory;
import nonprofit.patterns.observer.DashboardCounters;
import nonprofit.patterns.observer.EventBus;
import nonprofit.patterns.observer.ObserverWiring;
import nonprofit.patterns.proxy.SecuredFacadeProxy;
import nonprofit.patterns.singleton.Configuration;
import nonprofit.patterns.strategy.communication.CommunicationStrategies;
import nonprofit.security.SessionManager;

/**
 * Composition root and entry point. This is the one place where objects are created and
 * connected: data store -> factories -> services -> observers -> controllers -> web server.
 * The fields are the services the controllers use; they are created once and never replaced.
 */
public final class App {

    public final DataStore store;
    public final EventBus bus;
    public final Outbox outbox;
    public final CommunicationService communication;
    public final DashboardCounters counters;
    public final DonationService donations;
    public final EventService events;
    public final VolunteerService volunteers;
    public final BeneficiaryService beneficiaries;
    public final LookupService lookups;
    public final RecordService records;
    public final DashboardService dashboard;
    public final DocumentService documents;
    public final CommandInvoker commands;
    public final UserService users;
    public final SessionManager sessions;
    /** The single entry point the controllers use (Facade pattern). */
    public final NonProfitFacade facade;

    public App(Path dataDir) {
        store = DataStore.open(dataDir.resolve("nonprofit.dat"));
        bus = EventBus.getInstance();
        bus.unsubscribeAll();
        outbox = new Outbox(dataDir.resolve("outbox.txt"));
        communication = new CommunicationService(store, new ChannelFactory(outbox),
                CommunicationStrategies.byRecipientKind());
        counters = ObserverWiring.wire(bus, store, communication);
        donations = new DonationService(store, new DonationMethodFactory(), bus);
        events = new EventService(store, bus);
        volunteers = new VolunteerService(store, bus);
        beneficiaries = new BeneficiaryService(store, bus);
        lookups = new LookupService(store, bus);
        records = new RecordService(store, bus);
        dashboard = new DashboardService(store, counters);
        documents = new DocumentService(donations, volunteers, events);
        commands = new CommandInvoker();
        users = new UserService(store, bus);
        users.ensureDefaultAccounts();
        sessions = new SessionManager(users);
        facade = new NonProfitFacadeImpl(new NonProfitFacadeImpl.Subsystems(store, outbox, donations, events,
                volunteers, beneficiaries, communication, documents, lookups, records, dashboard, users, commands));
    }

    public Router router() {
        Router router = new Router();
        // Proxy: every request gets a protection proxy for its signed-in user, in front of the real facade.
        FacadeSource facades = request -> new SecuredFacadeProxy(facade, request.user());
        new AuthController(sessions).register(router);
        new DashboardController(facades).register(router);
        new CrudController(facades).register(router);
        new DonationController(facades).register(router);
        new EventController(facades).register(router);
        new VolunteerController(facades).register(router);
        new BeneficiaryController(facades).register(router);
        new CommunicationController(facades).register(router);
        new LookupController(facades).register(router);
        new HistoryController(facades).register(router);
        new UsersController(facades).register(router);
        return router;
    }

    /** Start the web server on 127.0.0.1 (port 0 = any free port, used by the tests). */
    public HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", new FrontController(router(), sessions));
        server.start();
        return server;
    }

    /** Usage: java -cp out\classes nonprofit.App [--reset] [port] */
    public static void main(String[] args) throws IOException {
        Configuration config = Configuration.getInstance();
        Path dataDir = config.dataDir();
        List<String> arguments = List.of(args);
        if (arguments.contains("--reset")) {
            Files.deleteIfExists(dataDir.resolve("nonprofit.dat"));
            Files.deleteIfExists(dataDir.resolve("outbox.txt"));
        }
        App app = new App(dataDir);
        if (app.store.donors().count() == 0) {
            SampleData.load(app.store);
            System.out.println("Fictitious sample data loaded into " + app.store.file().toAbsolutePath());
        }
        int port = arguments.stream().filter(a -> a.matches("\\d+")).findFirst().map(Integer::parseInt)
                .orElse(Integer.parseInt(config.get("server.port", "8080")));
        app.start(port);
        System.out.println("Admin pages: http://127.0.0.1:" + port + "   (Ctrl+C to stop)");
    }
}
