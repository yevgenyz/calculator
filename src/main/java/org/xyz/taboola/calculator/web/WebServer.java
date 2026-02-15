package org.xyz.taboola.calculator.web;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.openapi.plugin.OpenApiPlugin;
import io.javalin.openapi.plugin.swagger.SwaggerPlugin;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.xyz.taboola.calculator.web.api.CalculatorController;
import org.xyz.taboola.calculator.web.api.HealthController;

/**
 * Web interface with REST API and Swagger UI.
 */
@Singleton
public class WebServer {
    private final CalculatorController calculatorController;
    private final HealthController healthController;
    private final Javalin app;

    @Inject
    public WebServer(CalculatorController calculatorController, HealthController healthController) {
        this.calculatorController = calculatorController;
        this.healthController = healthController;
        this.app = Javalin.create(WebServer::configureApp);
    }

    private static void configureApp(JavalinConfig config) {
        config.http.defaultContentType = "application/json";
        config.staticFiles.add("/static");

        // Register OpenAPI plugin
        config.registerPlugin(new OpenApiPlugin(pluginConfig -> {
            pluginConfig.withDefinitionConfiguration((version, definition) -> {
                definition.withInfo(info -> {
                    info.setTitle("Calculator API");
                    info.setVersion(version);
                    info.setDescription("Text-based expression calculator with Java-like syntax");
                });
            });
        }));

        // Register Swagger UI plugin
        config.registerPlugin(new SwaggerPlugin(swaggerConfig -> {
            swaggerConfig.setTitle("Calculator API");
            swaggerConfig.setUiPath("/swagger");
        }));
    }

    public Javalin start(int port) {

        // API endpoints
        app.post("/api/calculate", calculatorController::handleCalculate);
        app.get("/api/health", healthController::handleHealth);

        // Redirect root to static HTML
        app.get("/", ctx -> ctx.redirect("/index.html"));

        // Start the server
        app.start(port);

        System.out.println("Web server started on http://localhost:" + port);
        System.out.println("Swagger UI: http://localhost:" + port + "/swagger");
        System.out.println("OpenAPI spec: http://localhost:" + port + "/openapi");
        System.out.println("API endpoint: POST http://localhost:" + port + "/api/calculate");

        return app;
    }

    public void stop() {
        if (app != null) {
            app.stop();
        }
    }
}
