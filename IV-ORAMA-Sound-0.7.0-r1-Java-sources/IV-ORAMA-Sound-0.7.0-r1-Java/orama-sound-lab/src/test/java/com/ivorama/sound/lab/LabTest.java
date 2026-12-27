package com.ivorama.sound.lab;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import java.util.stream.Stream;
class LabTest{
    @org.junit.jupiter.api.AfterAll static void cleanup()throws java.io.IOException{LabValidation.cleanup();}
    @TestFactory Stream<DynamicTest> checks(){return LabValidation.cases().stream().map(c->DynamicTest.dynamicTest(c.name(),()->c.test().run()));}
}
