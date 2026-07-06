package stepdefinitions;

import com.example.api.core.EnumRegistry;
import com.example.api.core.JsonUtils;
import com.example.api.core.TestContext;
import com.microsoft.playwright.APIResponse;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.List;

/**
 * Generic, response-shape-agnostic step definitions shared by every feature
 * file. New feature files should reuse these steps for standard request /
 * assertion patterns; only add new Java here for genuinely new behavior.
 */
public class CommonApiSteps {
    private final TestContext context;

    public CommonApiSteps(TestContext context) {
        this.context = context;
    }

    @When("I send a GET request to {string}")
    public void sendGetRequest(String path) {
        APIResponse response = context.getApiClient().get(path);
        context.setLastResponse(response);
    }

    @Then("the response status should be {int}")
    public void assertStatus(int expectedStatus) {
        Assert.assertEquals(currentResponse().status(), expectedStatus, "Unexpected HTTP status code");
    }

    @Then("the response body should contain {string}")
    public void assertBodyContains(String expectedValue) {
        String body = currentResponse().text();
        Assert.assertTrue(body.contains(expectedValue),
                "Expected response body to contain: " + expectedValue + " but it was: " + body);
    }

    @Then("the response body field {string} should be {string}")
    public void assertBodyFieldEqualsString(String jsonPath, String expectedValue) {
        String actualValue = JsonUtils.readPathAsString(currentResponse().text(), jsonPath);
        Assert.assertEquals(actualValue, expectedValue, "Unexpected value at JSON path: " + jsonPath);
    }

    @Then("the response body field {string} should be {int}")
    public void assertBodyFieldEqualsInt(String jsonPath, int expectedValue) {
        Object actualValue = JsonUtils.readPath(currentResponse().text(), jsonPath);
        Assert.assertEquals(String.valueOf(actualValue), String.valueOf(expectedValue),
                "Unexpected value at JSON path: " + jsonPath);
    }

    @Then("the response should contain field {string}")
    public void assertFieldExists(String fieldName) {
        Assert.assertTrue(JsonUtils.fieldExists(currentResponse().text(), fieldName),
                "Expected response to contain field: " + fieldName);
    }

    @Then("the response element {string} should contain {string}")
    public void assertElementContains(String jsonPath, String expectedValue) {
        Object actualValue = JsonUtils.readPath(currentResponse().text(), jsonPath);
        Assert.assertNotNull(actualValue, "No value found at JSON path: " + jsonPath);
        Assert.assertTrue(String.valueOf(actualValue).contains(expectedValue),
                "Expected value at " + jsonPath + " to contain '" + expectedValue + "' but was: " + actualValue);
    }

    @Then("each element have non-null field {string}")
    public void assertEachElementFieldNonNull(String jsonPath) {
        List<Object> values = JsonUtils.readAllRecursive(currentResponse().text(), jsonPath);
        Assert.assertFalse(values.isEmpty(), "No values found at JSON path: " + jsonPath);
        for (Object value : values) {
            Assert.assertNotNull(value, "Found null value at JSON path: " + jsonPath);
        }
    }

    @Then("each element field {string} should be within enum values {string}")
    public void assertEachElementFieldWithinEnum(String jsonPath, String enumName) {
        List<Object> values = JsonUtils.readAllRecursive(currentResponse().text(), jsonPath);
        List<String> allowed = EnumRegistry.allowedValues(enumName);
        Assert.assertFalse(values.isEmpty(), "No values found at JSON path: " + jsonPath);
        for (Object value : values) {
            Assert.assertTrue(allowed.contains(String.valueOf(value)),
                    "Value '" + value + "' at " + jsonPath + " is not among allowed enum values: " + allowed);
        }
    }

    private APIResponse currentResponse() {
        APIResponse response = context.getLastResponse();
        Assert.assertNotNull(response, "No response was captured");
        return response;
    }
}
