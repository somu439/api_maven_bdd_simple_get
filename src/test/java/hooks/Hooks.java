package hooks;

import com.example.api.core.TestContext;
import io.cucumber.java.After;
import io.cucumber.java.Before;

import java.util.HashMap;
import java.util.Map;

public class Hooks {
    private final TestContext context;

    public Hooks(TestContext context) {
        this.context = context;
    }

    @Before
    public void beforeScenario() {
        String baseUrl = System.getProperty("api.baseUrl", "https://dummyjson.com");
        String token = System.getProperty("api.jwtToken", "dummy-jwt-token");

        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Accept", "application/json");

        context.initialize(baseUrl, headers);
    }

    @After
    public void afterScenario() {
        context.close();
    }
}
