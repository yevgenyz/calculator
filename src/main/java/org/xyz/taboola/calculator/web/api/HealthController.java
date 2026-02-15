package org.xyz.taboola.calculator.web.api;

import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiResponse;
import jakarta.inject.Singleton;

@Singleton
public class HealthController {
    @OpenApi(
            path = "/api/health",
            methods = HttpMethod.GET,
            summary = "Health check",
            description = "Returns the health status of the service",
            tags = {"Health"},
            responses = {
                    @OpenApiResponse(
                            status = "200",
                            description = "Service is healthy",
                            content = {
                                    @OpenApiContent(
                                            from = HealthResponse.class,
                                            mimeType = "application/json"
                                    )
                            }
                    )
            }
    )
    public void handleHealth(Context ctx) {
        ctx.json(new HealthResponse("ok"));
    }
}
