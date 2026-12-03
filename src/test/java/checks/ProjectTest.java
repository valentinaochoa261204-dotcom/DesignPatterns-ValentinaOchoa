package checks;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import java.util.stream.Stream;

@Execution(ExecutionMode.SAME_THREAD)
public class ProjectTest {
    @TestFactory
    Stream<DynamicTest> projectTests() {
        return ProjectChecks.cases().stream().map(test ->
                DynamicTest.dynamicTest(test.name(), () -> test.check().run()));
    }
}
