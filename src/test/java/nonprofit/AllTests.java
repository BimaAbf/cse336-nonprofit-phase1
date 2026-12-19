package nonprofit;

import junit.framework.Test;
import junit.framework.TestSuite;

/** All tests: one class per pattern (Phase 1 and 2), plus MVC/smoke and look-up table CRUD. */
public final class AllTests {

    private AllTests() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("CSE336 Non-profit - Phase 1 and 2");
        suite.addTestSuite(SingletonTest.class);
        suite.addTestSuite(ObserverTest.class);
        suite.addTestSuite(StrategyTest.class);
        suite.addTestSuite(DecoratorTest.class);
        suite.addTestSuite(FactoryTest.class);
        suite.addTestSuite(MvcSmokeTest.class);
        suite.addTestSuite(LookupCrudTest.class);
        // Phase 2
        suite.addTestSuite(StateTest.class);
        suite.addTestSuite(TemplateMethodTest.class);
        suite.addTestSuite(AdapterTest.class);
        suite.addTestSuite(CommandTest.class);
        suite.addTestSuite(FacadeTest.class);
        suite.addTestSuite(ProxyTest.class);
        suite.addTestSuite(AdminPagesTest.class);
        return suite;
    }
}
