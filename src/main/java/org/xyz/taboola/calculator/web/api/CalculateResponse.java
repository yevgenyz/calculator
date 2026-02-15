package org.xyz.taboola.calculator.web.api;

import java.util.Map;

public record CalculateResponse(String result, Map<String, Integer> variables) {
}
