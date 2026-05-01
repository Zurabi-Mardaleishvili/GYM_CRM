package edu.epam.rd.autotasks.gymcrm.component;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features/component",
        glue = "edu.epam.rd.autotasks.gymcrm.component.steps",
        plugin = {"pretty", "summary"}
)
public class CucumberTest {
}
