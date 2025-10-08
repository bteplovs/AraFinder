package acceptancetesting.cucumber;

import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;
import org.junit.runner.RunWith;

@RunWith(Cucumber.class)
@CucumberOptions(
        plugin = {"pretty", "summary", "html:build/reports/tests/cucumber/feature-report.html"},
        glue = "acceptancetesting.cucumber",
        features = "src/test/resources/features",
        snippets = CucumberOptions.SnippetType.CAMELCASE)
public class RunCucumberTest {}
