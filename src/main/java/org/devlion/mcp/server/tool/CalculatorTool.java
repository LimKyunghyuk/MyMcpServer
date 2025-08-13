package org.devlion.mcp.server.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.devlion.mcp.server.common.processor.Capability;
//import org.devlion.mcp.server.config.ToolConfigLoader;
import org.devlion.mcp.server.schema.InputSchema;
import org.devlion.mcp.server.schema.McpMessage;
import org.devlion.mcp.server.schema.Property;
import org.devlion.mcp.server.schema.Tool;
import org.devlion.mcp.server.util.ToolFileLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class CalculatorTool implements Capability<Tool> {
    private static final Logger logger = LoggerFactory.getLogger(CalculatorTool.class);

    private final Tool tool = ToolFileLoader.loadToolFromFile("calculator.json");

    @Override
    public String getName() {
        return tool.getName();
    }

    @Override
    public Tool definition() {
        return tool;
    }

    @Override
    public McpMessage execute(Object id, Map<String, Object> arguments){
        try {
            double a = ((Number) arguments.get("a")).doubleValue();
            double b = ((Number) arguments.get("b")).doubleValue();
            String operation = (String) arguments.get("operation");

            double result;
            String operationSymbol;

            switch (operation.toLowerCase()) {
                case "add":
                    result = a + b;
                    operationSymbol = "+";
                    break;
                case "subtract":
                    result = a - b;
                    operationSymbol = "-";
                    break;
                case "multiply":
                    result = a * b;
                    operationSymbol = "*";
                    break;
                case "divide":
                    if (b == 0) {
                        throw new IllegalArgumentException("0으로 나눌 수 없습니다");
                    }
                    result = a / b;
                    operationSymbol = "/";
                    break;
                default:
                    throw new IllegalArgumentException("지원하지 않는 연산입니다: " + operation);
            }

            String resultText = String.format("%.2f %s %.2f = %.2f", a, operationSymbol, b, result);

            logger.info("계산을 수행했습니다: {}", resultText);

            Map<String, Object> resultMap = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", resultText
                    )),
                    "isError", false
            );

            return McpMessage.response(id, resultMap);

        } catch (Exception e) {
            logger.error("계산 중 오류 발생", e);
            Map<String, Object> resultMap = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", "계산 중 오류가 발생했습니다: " + e.getMessage()
                    )),
                    "isError", true
            );
            return McpMessage.response(id, resultMap);
        }
    }
}
