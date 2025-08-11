package org.devlion.mcp.server.tool;

import org.devlion.mcp.server.common.processor.Capability;
//import org.devlion.mcp.server.config.ToolConfigLoader;
import org.devlion.mcp.server.schema.McpError;
import org.devlion.mcp.server.schema.McpMessage;
import org.devlion.mcp.server.schema.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * MCP 서버에서 사용할 도구들을 등록하고 관리하는 클래스
 */
public class ToolRegistry {
    private static final Logger logger = LoggerFactory.getLogger(ToolRegistry.class);

    private final List<Capability<Tool>> tools = new ArrayList<>();

    public ToolRegistry() {

        registerTools();
    }

    /**
     * JSON 파일에서 도구들을 로드하여 등록합니다.
     */
    private void registerTools() {
        try {

            tools.add(new CalculatorTool());

//            List<Tool> loadedTools = ToolConfigLoader.loadAllTools();
//            tools.addAll(loadedTools);
            logger.info("JSON 파일에서 도구 로드 완료. 총 {}개", tools.size());
        } catch (Exception e) {
            logger.error("도구 로드 중 오류 발생", e);
            // fallback으로 기본 도구라도 등록할 수 있음
//            registerFallbackTools();
        }
    }
    
    /**
     * JSON 파일 로드에 실패했을 때 사용할 기본 도구들
     */
   /* private void registerFallbackTools() {
        logger.warn("JSON 파일 로드 실패로 인해 기본 도구를 사용합니다");
        
        // 최소한의 기본 도구만 하드코딩으로 등록
        Tool basicTool = new Tool(
            "current_time",
            "현재 날짜와 시간을 반환합니다",
            Map.of("type", "object", "properties", Map.of())
        );
        tools.add(basicTool);
        
        logger.info("기본 도구 등록 완료. 총 {}개", tools.size());
    }*/

    public List<Tool> getToolList() {

        if (tools.isEmpty()) {
            logger.warn("등록된 도구가 없습니다.");
            return Collections.emptyList();
        }

        // tools에서 Tool 객체의 정의를 추출하여 반환
        List<Tool> toolDefinitions = tools.stream()
                .map(capability -> {
                    Tool tool = capability.definition();
                    if (tool == null) {
                        logger.warn("도구 정의가 null인 도구가 있습니다: {}", capability.getName());
                    }
                    return tool;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        return toolDefinitions;
    }
    
    /**
     * 특정 도구를 다시 로드합니다.
     * 
     * @param toolName 도구 이름
     * @return 성공 여부
     */
//    public boolean reloadTool(String toolName) {
//        try {
//            Tool newTool = ToolConfigLoader.reloadTool(toolName);
//            if (newTool != null) {
//                // 기존 도구 제거
//                tools.removeIf(tool -> tool.getName().equals(toolName));
//                // 새 도구 추가
//                tools.add(newTool);
//                logger.info("도구 재로드 성공: {}", toolName);
//                return true;
//            }
//        } catch (Exception e) {
//            logger.error("도구 재로드 실패: {}", toolName, e);
//        }
//        return false;
//    }
    
    /**
     * 모든 도구를 다시 로드합니다.
     */
    public void reloadAllTools() {
        tools.clear();
        registerTools();
        logger.info("모든 도구 재로드 완료");
    }
    
//    /**
//     * 특정 도구가 등록되어 있는지 확인합니다.
//     *
//     * @param toolName 도구 이름
//     * @return 등록 여부
//     */
//    public boolean isToolRegistered(String toolName) {
//        return tools.stream().anyMatch(tool -> tool.getName().equals(toolName));
//    }

    @SuppressWarnings("unchecked")
    public McpMessage handleToolCall(Object id, Object params) {
        try {
            Map<String, Object> paramsMap = (Map<String, Object>) params;
            String toolName = (String) paramsMap.get("name");
            Map<String, Object> arguments = (Map<String, Object>) paramsMap.get("arguments");

            if (arguments == null) {
                arguments = new HashMap<>();
            }

            // Optional<Tool> ???
            Capability<Tool> foundCapability = tools.stream()
                    .filter(t -> t.getName().equals(toolName))
                    .findFirst()
                    .orElse(null);


            if (foundCapability != null) {

                logger.info("도구 '{}' 호출됨", toolName);
                return foundCapability.execute(id, arguments);
            }

            return null;

        } catch (Exception e) {
            logger.error("도구 호출 중 오류 발생", e);
            return McpMessage.error(id, new McpError(-1, "도구 실행 중 오류가 발생했습니다: " + e.getMessage()));
        }

    }

    /**
     * 현재 시간 도구 핸들러
     */
    private McpMessage handleCurrentTime(Object id, Map<String, Object> arguments) {
        try {
            String format = (String) arguments.getOrDefault("format", "yyyy-MM-dd HH:mm:ss");
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
            String currentTime = LocalDateTime.now().format(formatter);

            logger.info("현재 시간을 요청했습니다: {}", currentTime);

            Map<String, Object> result = Map.of(
                "content", List.of(Map.of(
                    "type", "text",
                    "text", "현재 시간: " + currentTime
                )),
                "isError", false
            );

            return McpMessage.response(id, result);

        } catch (Exception e) {
            logger.error("현재 시간 조회 중 오류 발생", e);
            Map<String, Object> result = Map.of(
                "content", List.of(Map.of(
                    "type", "text",
                    "text", "시간 조회 중 오류가 발생했습니다: " + e.getMessage()
                )),
                "isError", true
            );
            return McpMessage.response(id, result);
        }
    }

    /**
     * 계산기 도구 핸들러
     */
    private McpMessage handleCalculator(Object id, Map<String, Object> arguments) {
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

    /**
     * 인사 도구 핸들러
     */
    private McpMessage handleGreeting(Object id, Map<String, Object> arguments) {
        try {
            String name = (String) arguments.get("name");
            String language = (String) arguments.getOrDefault("language", "korean");

            String greeting;
            if ("english".equalsIgnoreCase(language)) {
                greeting = "Hello, " + name + "! Nice to meet you!";
            } else {
                greeting = "안녕하세요, " + name + "님! 만나서 반갑습니다!";
            }

            logger.info("인사를 전송했습니다: {}", name);

            Map<String, Object> result = Map.of(
                "content", List.of(Map.of(
                    "type", "text",
                    "text", greeting
                )),
                "isError", false
            );

            return McpMessage.response(id, result);

        } catch (Exception e) {
            logger.error("인사 처리 중 오류 발생", e);
            Map<String, Object> result = Map.of(
                "content", List.of(Map.of(
                    "type", "text",
                    "text", "인사 처리 중 오류가 발생했습니다: " + e.getMessage()
                )),
                "isError", true
            );
            return McpMessage.response(id, result);
        }
    }
}