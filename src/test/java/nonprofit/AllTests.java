package nonprofit;

import junit.framework.Test;
import junit.framework.TestSuite;

/** All tests: one class per design pattern, plus the MVC pages, look-up tables and admin pages. */
public final class AllTests {

    private AllTests() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("CSE336 Non-profit management system");
        suite.addTestSuite(StrategyTest.class);
        suite.addTestSuite(ObserverTest.class);
        suite.addTestSuite(DecoratorTest.class);
        suite.addTestSuite(FactoryTest.class);
        suite.addTestSuite(SingletonTest.class);
        suite.addTestSuite(StateTest.class);
        suite.addTestSuite(TemplateMethodTest.class);
        suite.addTestSuite(AdapterTest.class);
        suite.addTestSuite(CommandTest.class);
        suite.addTestSuite(FacadeTest.class);
        suite.addTestSuite(ProxyTest.class);
        suite.addTestSuite(MvcSmokeTest.class);
        suite.addTestSuite(LookupCrudTest.class);
        suite.addTestSuite(AdminPagesTest.class);
        return suite;
    }
}
