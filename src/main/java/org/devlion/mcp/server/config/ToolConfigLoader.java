//package org.devlion.mcp.server.config;
//
//import com.fasterxml.jackson.databind.ObjectMapper;
//import org.devlion.mcp.server.schema.InputSchema;
//import org.devlion.mcp.server.schema.Tool;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import java.io.IOException;
//import java.io.InputStream;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Map;
//
///**
// * JSON 파일에서 도구 설정을 로드하는 클래스
// */
//public class ToolConfigLoader {
//    private static final Logger logger = LoggerFactory.getLogger(ToolConfigLoader.class);
//    private static final ObjectMapper objectMapper = new ObjectMapper();
//
//    /**
//     * 리소스 폴더의 tools 디렉토리에서 모든 도구 설정을 로드합니다.
//     *
//     * @return 로드된 도구 목록
//     */
//    public static List<Tool> loadAllTools() {
//        List<Tool> tools = new ArrayList<>();
//
//        // 도구 파일 목록 (실제로는 디렉토리 스캔을 하거나 설정 파일에서 관리할 수 있음)
//        String[] toolFiles = {
//            "calculator.json",
//            "current_time.json",
//            "greeting.json"
//        };
//
//        for (String toolFile : toolFiles) {
//            try {
//                Tool tool = loadToolFromFile(toolFile);
//                if (tool != null) {
//                    tools.add(tool);
//                    logger.info("도구 로드 성공: {}", tool.getName());
//                }
//            } catch (Exception e) {
//                logger.error("도구 파일 로드 실패: {}", toolFile, e);
//            }
//        }
//
//        logger.info("총 {}개의 도구가 로드되었습니다", tools.size());
//        return tools;
//    }
//
//    /**
//     * 특정 JSON 파일에서 도구 설정을 로드합니다.
//     *
//     * @param fileName 도구 설정 파일명
//     * @return 로드된 도구 객체
//     * @throws IOException 파일 읽기 실패 시
//     */
//    public static Tool loadToolFromFile(String fileName) throws IOException {
//        String resourcePath = "/tools/" + fileName;
//
//        try (InputStream inputStream = ToolConfigLoader.class.getResourceAsStream(resourcePath)) {
//            if (inputStream == null) {
//                throw new IOException("도구 설정 파일을 찾을 수 없습니다: " + resourcePath);
//            }
//
//            // JSON을 Map으로 파싱
//            @SuppressWarnings("unchecked")
//            Map<String, Object> toolConfig = objectMapper.readValue(inputStream, Map.class);
//
//            // Tool 객체 생성
//            String name = (String) toolConfig.get("name");
//            String description = (String) toolConfig.get("description");
//            @SuppressWarnings("unchecked")
//            Map<String, Object> inputSchema = (Map<String, Object>) toolConfig.get("inputSchema");
//
//            if (name == null || description == null) {
//                throw new IOException("도구 설정에 필수 필드가 없습니다: " + fileName);
//            }
//
//            return new Tool(name, description, inputSchema);
////            return null; // 실제로는 InputSchema를 채워야 함
//
//        } catch (Exception e) {
//            logger.error("도구 설정 파일 파싱 실패: {}", fileName, e);
//            throw e;
//        }
//    }
//
//    /**
//     * 특정 도구 이름으로 설정을 다시 로드합니다.
//     *
//     * @param toolName 도구 이름
//     * @return 로드된 도구 객체, 없으면 null
//     */
//    public static Tool reloadTool(String toolName) {
//        try {
//            return loadToolFromFile(toolName + ".json");
//        } catch (Exception e) {
//            logger.error("도구 재로드 실패: {}", toolName, e);
//            return null;
//        }
//    }
//}
