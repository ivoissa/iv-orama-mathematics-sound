package com.ivorama.sound.experiment;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import java.util.stream.Stream;
class MathEngineTest {
    @TestFactory Stream<DynamicTest> validationCases(){
        return ValidationSuite.cases().stream().map(c->DynamicTest.dynamicTest(c.name(),()->c.check().run()));
    }
}
