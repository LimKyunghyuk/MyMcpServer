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
            tools.add(new PhilipsHueTool());

//            List<Tool> loadedTools = ToolConfigLoader.loadAllTools();
//            tools.addAll(loadedTools);
            logger.info("JSON 파일에서 도구 로드 완료. 총 {}개", tools.size());
        } catch (Exception e) {
            logger.error("도구 로드 중 오류 발생", e);
        }
    }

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
//    private McpMessage handleCurrentTime(Object id, Map<String, Object> arguments) {
//        try {
//            String format = (String) arguments.getOrDefault("format", "yyyy-MM-dd HH:mm:ss");
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
//            String currentTime = LocalDateTime.now().format(formatter);
//
//            logger.info("현재 시간을 요청했습니다: {}", currentTime);
//
//            Map<String, Object> result = Map.of(
//                "content", List.of(Map.of(
//                    "type", "text",
//                    "text", "현재 시간: " + currentTime
//                )),
//                "isError", false
//            );
//
//            return McpMessage.response(id, result);
//
//        } catch (Exception e) {
//            logger.error("현재 시간 조회 중 오류 발생", e);
//            Map<String, Object> result = Map.of(
//                "content", List.of(Map.of(
//                    "type", "text",
//                    "text", "시간 조회 중 오류가 발생했습니다: " + e.getMessage()
//                )),
//                "isError", true
//            );
//            return McpMessage.response(id, result);
//        }
//    }
//
//
//
//    /**
//     * 인사 도구 핸들러
//     */
//    private McpMessage handleGreeting(Object id, Map<String, Object> arguments) {
//        try {
//            String name = (String) arguments.get("name");
//            String language = (String) arguments.getOrDefault("language", "korean");
//
//            String greeting;
//            if ("english".equalsIgnoreCase(language)) {
//                greeting = "Hello, " + name + "! Nice to meet you!";
//            } else {
//                greeting = "안녕하세요, " + name + "님! 만나서 반갑습니다!";
//            }
//
//            logger.info("인사를 전송했습니다: {}", name);
//
//            Map<String, Object> result = Map.of(
//                "content", List.of(Map.of(
//                    "type", "text",
//                    "text", greeting
//                )),
//                "isError", false
//            );
//
//            return McpMessage.response(id, result);
//
//        } catch (Exception e) {
//            logger.error("인사 처리 중 오류 발생", e);
//            Map<String, Object> result = Map.of(
//                "content", List.of(Map.of(
//                    "type", "text",
//                    "text", "인사 처리 중 오류가 발생했습니다: " + e.getMessage()
//                )),
//                "isError", true
//            );
//            return McpMessage.response(id, result);
//        }
//    }
}