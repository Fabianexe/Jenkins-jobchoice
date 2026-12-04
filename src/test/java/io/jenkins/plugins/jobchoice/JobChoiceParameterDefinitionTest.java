package io.jenkins.plugins.jobchoice;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hudson.model.FreeStyleProject;
import hudson.model.ParametersDefinitionProperty;
import org.htmlunit.html.HtmlPage;
import org.htmlunit.html.HtmlSelect;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.jvnet.hudson.test.JenkinsRule;
import org.jvnet.hudson.test.MockFolder;
import org.jvnet.hudson.test.junit.jupiter.WithJenkins;

@WithJenkins
class JobChoiceParameterDefinitionTest {

    private JenkinsRule j;

    @BeforeEach
    void setUp(JenkinsRule rule) throws Exception {
        j = rule;
        MockFolder builds = j.createFolder("builds");
        builds.createProject(FreeStyleProject.class, "main");
        builds.createProject(FreeStyleProject.class, "feature-x");
        JobChoiceParameterDefinition definition = new JobChoiceParameterDefinition("BUILD_JOB", "builds");
        definition.setDefaultValue("main");
        j.createFreeStyleProject("deploy").addProperty(new ParametersDefinitionProperty(definition));
    }

    @Test
    void buildFormPreselectsJobFromQueryParameter() throws Exception {
        assertEquals("feature-x", selectedChoice("job/deploy/build?BUILD_JOB=feature-x"));
    }

    @Test
    void buildFormPreselectsDefaultWithoutQueryParameter() throws Exception {
        assertEquals("main", selectedChoice("job/deploy/build"));
    }

    @Test
    void buildFormPreselectsDefaultForUnknownJob() throws Exception {
        assertEquals("main", selectedChoice("job/deploy/build?BUILD_JOB=unknown"));
    }

    private String selectedChoice(String url) throws Exception {
        try (JenkinsRule.WebClient client = j.createWebClient()) {
            // The parameters form answers with 405 so scripts do not mistake it for a triggered build.
            client.setThrowExceptionOnFailingStatusCode(false);
            HtmlPage page = client.goTo(url);
            HtmlSelect select = page.getFirstByXPath("//select[@name='value']");
            return select.getSelectedOptions().get(0).getText();
        }
    }
}
