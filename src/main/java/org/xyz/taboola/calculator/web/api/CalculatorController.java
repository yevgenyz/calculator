package org.xyz.taboola.calculator.web.api;

import io.javalin.http.Context;
import io.javalin.openapi.HttpMethod;
import io.javalin.openapi.OpenApi;
import io.javalin.openapi.OpenApiContent;
import io.javalin.openapi.OpenApiRequestBody;
import io.javalin.openapi.OpenApiResponse;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.xyz.taboola.calculator.CalculatorService;
import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;
import org.xyz.taboola.calculator.parser.ParseException;
import org.xyz.taboola.calculator.renderer.Renderer;

import java.util.Map;

@Singleton
public class CalculatorController {
    private final CalculatorService calculatorService;
    private final Renderer renderer;

    @Inject
    public CalculatorController(CalculatorService calculatorService, Renderer renderer) {
        this.calculatorService = calculatorService;
        this.renderer = renderer;
    }

    @OpenApi(
            path = "/api/calculate",
            methods = HttpMethod.POST,
            summary = "Calculate expressions",
            description = "Evaluates a list of calculator expressions and returns variable values",
            tags = {"Calculator"},
            requestBody = @OpenApiRequestBody(
                    required = true,
                    content = {
                            @OpenApiContent(
                                    from = CalculateRequest.class,
                                    mimeType = "application/json"
                            )
                    }
            ),
            responses = {
                    @OpenApiResponse(
                            status = "200",
                            description = "Successful calculation",
                            content = {
                                    @OpenApiContent(
                                            from = CalculateResponse.class,
                                            mimeType = "application/json"
                                    )
                            }
                    ),
                    @OpenApiResponse(
                            status = "400",
                            description = "Parse error or invalid syntax"
                    ),
                    @OpenApiResponse(
                            status = "500",
                            description = "Evaluation error"
                    )
            }
    )
    public void handleCalculate(Context ctx) {
        try {
            CalculateRequest request = ctx.bodyAsClass(CalculateRequest.class);

            if (request.expressions() == null || request.expressions().isEmpty()) {
                ctx.status(400).json(Map.of(
                        "error", "No expressions provided",
                        "message", "Please provide an array of expressions in the request body"
                ));
                return;
            }

            ReadOnlyEvaluationContext result = calculatorService.evaluate(request.expressions());

            CalculateResponse response = new CalculateResponse(
                    renderer.render(result),
                    result.getAllVariables()
            );

            ctx.json(response);

        } catch (ParseException e) {
            ctx.status(400).json(Map.of(
                    "error", "Parse error",
                    "message", e.getMessage()
            ));
        } catch (IllegalStateException e) {
            ctx.status(400).json(Map.of(
                    "error", "Variable error",
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            ctx.status(500).json(Map.of(
                    "error", "Evaluation error",
                    "message", e.getMessage()
            ));
        }
    }
}
