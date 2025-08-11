package org.devlion.mcp.server.tool;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.devlion.mcp.server.common.processor.Capability;
//import org.devlion.mcp.server.config.ToolConfigLoader;
import org.devlion.mcp.server.schema.InputSchema;
import org.devlion.mcp.server.schema.McpMessage;
import org.devlion.mcp.server.schema.Property;
import org.devlion.mcp.server.schema.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class CalculatorTool implements Capability<Tool> {
    private static final Logger logger = LoggerFactory.getLogger(CalculatorTool.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String getName() {
        return "calculator";
    }

    public Tool loadToolFromFile(String fileName) throws IOException {
        String resourcePath = "/tools/" + fileName;

        try (InputStream inputStream = Capability.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("도구 설정 파일을 찾을 수 없습니다: " + resourcePath);
            }

            return objectMapper.readValue(inputStream, Tool.class);

            /*
            // JSON을 Map으로 파싱
            @SuppressWarnings("unchecked")
            Map<String, Object> toolConfig = objectMapper.readValue(inputStream, Map.class);

            // Tool 객체 생성
            String name = (String) toolConfig.get("name");
            String description = (String) toolConfig.get("description");
            @SuppressWarnings("unchecked")
            Map<String, Object> inputSchema = (Map<String, Object>) toolConfig.get("inputSchema");

            if (name == null || description == null) {
                throw new IOException("도구 설정에 필수 필드가 없습니다: " + fileName);
            }

            return new Tool(name, description, inputSchema);
//            return null; // 실제로는 InputSchema를 채워야 함
*/
        } catch (Exception e) {
            logger.error("도구 설정 파일 파싱 실패: {}", fileName, e);
            throw e;
        }
    }

    @Override
    public Tool definition() {

        try {
            return loadToolFromFile("calculator.json");

        } catch (Exception e) {
            logger.error("도구 파일 로드 실패: {}", "calculator.json", e);
        }

        return null;



//        return Tool.builder()
//            .name("calculator")
//                .description("간단한 수학 계산을 수행합니다 (덧셈, 뺄셈, 곱셈, 나눗셈)")
//                .inputSchema(InputSchema.builder()
//                        .type("object")
//                        .properties(Map.of(
//                                "a", Property.builder()
//                                        .type("number")
//                                        .description("첫 번째 숫자")
//                                        .build(),
//                                "b", Property.builder()
//                                        .type("number")
//                                        .description("두 번째 숫자")
//                                        .build(),
//                                "operation", Property.builder()
//                                        .type("string")
//                                        .description("수행할 연산 (add, subtract, multiply, divide)")
//                                        .enumValues(Arrays.asList("add", "subtract", "multiply", "divide"))
//                                        .build()
//                        ))
//                        .required(Arrays.asList("a", "b", "operation"))
//                        .build())
//                .build();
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
