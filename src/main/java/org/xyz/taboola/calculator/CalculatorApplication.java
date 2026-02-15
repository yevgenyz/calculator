package org.xyz.taboola.calculator;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.xyz.taboola.calculator.evaluator.ReadOnlyEvaluationContext;
import org.xyz.taboola.calculator.renderer.Renderer;
import org.xyz.taboola.calculator.web.WebServer;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application entry point.
 * Supports both CLI and web modes.
 */
public class CalculatorApplication {
    
    static void main(String[] args) {
        // Create Guice injector
        Injector injector = Guice.createInjector(new CalculatorModule());
        
        // Check for web mode
        if (args.length > 0 && "--web".equals(args[0])) {
            startWebServer(injector);
            return;
        }
        
        // CLI mode
        runCLI(args, injector);
    }
    
    private static void startWebServer(Injector injector) {
        WebServer server = injector.getInstance(WebServer.class);
        server.start(8080);
        
        // Keep the application running
        System.out.println("Press Ctrl+C to stop the server");
        try {
            Thread.currentThread().join();
        } catch (InterruptedException e) {
            server.stop();
        }
    }
    
    private static void runCLI(String[] args, Injector injector) {
        try {
            // Read input
            List<String> expressions = readInput(args);
            
            if (expressions.isEmpty()) {
                System.out.println("No expressions to evaluate");
                return;
            }
            
            // Get services from injector
            CalculatorService service = injector.getInstance(CalculatorService.class);
            Renderer renderer = injector.getInstance(Renderer.class);
            
            // Evaluate
            ReadOnlyEvaluationContext result = service.evaluate(expressions);
            
            // Render output
            System.out.println(renderer.render(result));
            
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private static List<String> readInput(String[] args) throws IOException {
        List<String> expressions = new ArrayList<>();
        BufferedReader reader;
        
        if (args.length > 0) {
            // Read from file
            reader = new BufferedReader(new FileReader(args[0]));
        } else {
            // Read from stdin
            reader = new BufferedReader(new InputStreamReader(System.in));
            System.out.println("Enter expressions (one per line, empty line to finish):");
        }
        
        String line;
        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty() && args.length == 0) {
                break; // Empty line in interactive mode signals end
            }
            if (!line.isEmpty()) {
                expressions.add(line);
            }
        }
        
        reader.close();
        return expressions;
    }
}
