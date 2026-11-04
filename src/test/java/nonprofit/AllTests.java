package nonprofit;

import junit.framework.Test;
import junit.framework.TestSuite;

/** All tests: one class per Phase 1 pattern, plus MVC/smoke and look-up table CRUD. */
public final class AllTests {

    private AllTests() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("CSE336 Non-profit - Phase 1");
        suite.addTestSuite(SingletonTest.class);
        suite.addTestSuite(ObserverTest.class);
        suite.addTestSuite(StrategyTest.class);
        suite.addTestSuite(DecoratorTest.class);
        suite.addTestSuite(FactoryTest.class);
        suite.addTestSuite(MvcSmokeTest.class);
        suite.addTestSuite(LookupCrudTest.class);
        return suite;
    }
}
