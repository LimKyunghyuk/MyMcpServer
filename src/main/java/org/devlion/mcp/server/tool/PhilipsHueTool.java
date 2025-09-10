package org.devlion.mcp.server.tool;

import org.devlion.mcp.server.common.processor.Capability;
import org.devlion.mcp.server.schema.McpMessage;
import org.devlion.mcp.server.schema.Tool;
import org.devlion.mcp.server.util.FileLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PhilipsHueTool implements Capability<Tool> {
    private static final Logger logger = LoggerFactory.getLogger(PhilipsHueTool.class);

    private final Tool tool = FileLoader.loadToolFromFile("/tools/philips-hue.json", Tool.class);
    
    // 필립스 휴 브리지 설정
    private static final String HOSTNAME = "http://192.168.0.201";
    private static final String USERNAME = "PHILIPSHUE_KEY";
    
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    @Override
    public String getName() {
        return tool.getName();
    }

    @Override
    public Tool definition() {
        return tool;
    }

    @Override
    public McpMessage execute(Object id, Map<String, Object> arguments) {
        try {
            int lightId = ((Number) arguments.get("lightId")).intValue();
            
            // 조명 상태 설정을 위한 JSON 바디 구성
            Map<String, Object> state = new HashMap<>();
            
            // 켜기/끄기 설정
            if (arguments.containsKey("on")) {
                state.put("on", arguments.get("on"));
            }
            
            // 밝기 설정
            if (arguments.containsKey("brightness")) {
                int brightness = ((Number) arguments.get("brightness")).intValue();
                if (brightness < 0 || brightness > 254) {
                    throw new IllegalArgumentException("밝기는 0-254 사이의 값이어야 합니다");
                }
                state.put("bri", brightness);
            }
            
            // 채도 설정
            if (arguments.containsKey("saturation")) {
                int saturation = ((Number) arguments.get("saturation")).intValue();
                if (saturation < 0 || saturation > 254) {
                    throw new IllegalArgumentException("채도는 0-254 사이의 값이어야 합니다");
                }
                state.put("sat", saturation);
            }
            
            // 색상 설정
            if (arguments.containsKey("hue")) {
                int hue = ((Number) arguments.get("hue")).intValue();
                if (hue < 0 || hue > 65535) {
                    throw new IllegalArgumentException("색상은 0-65535 사이의 값이어야 합니다");
                }
                state.put("hue", hue);
            }
            
            // 설정할 상태가 없으면 기본값으로 조명 켜기
            if (state.isEmpty()) {
                state.put("on", true);
            }
            
            // JSON 문자열 생성
            String jsonBody = buildJsonString(state);
            
            // HTTP PUT 요청 생성
            String url = String.format("%s/api/%s/lights/%d/state", HOSTNAME, USERNAME, lightId);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .PUT(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .timeout(Duration.ofSeconds(30))
                    .build();
            
            // HTTP 요청 실행
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            String resultText;
            boolean isError = false;
            
            if (response.statusCode() == 200) {
                resultText = String.format("조명 ID %d 설정이 성공적으로 변경되었습니다.\n설정값: %s\n응답: %s", 
                    lightId, jsonBody, response.body());
                logger.info("필립스 휴 조명 제어 성공: lightId={}, state={}", lightId, jsonBody);
            } else {
                resultText = String.format("조명 제어 실패: HTTP %d\n응답: %s", 
                    response.statusCode(), response.body());
                isError = true;
                logger.error("필립스 휴 조명 제어 실패: lightId={}, status={}, response={}", 
                    lightId, response.statusCode(), response.body());
            }
            
            Map<String, Object> resultMap = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", resultText
                    )),
                    "isError", isError
            );

            return McpMessage.response(id, resultMap);

        } catch (IllegalArgumentException e) {
            logger.error("필립스 휴 파라미터 오류", e);
            Map<String, Object> resultMap = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", "파라미터 오류: " + e.getMessage()
                    )),
                    "isError", true
            );
            return McpMessage.response(id, resultMap);
        } catch (IOException | InterruptedException e) {
            logger.error("필립스 휴 네트워크 오류", e);
            Map<String, Object> resultMap = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", "네트워크 오류가 발생했습니다: " + e.getMessage()
                    )),
                    "isError", true
            );
            return McpMessage.response(id, resultMap);
        } catch (Exception e) {
            logger.error("필립스 휴 제어 중 예상치 못한 오류 발생", e);
            Map<String, Object> resultMap = Map.of(
                    "content", List.of(Map.of(
                            "type", "text",
                            "text", "예상치 못한 오류가 발생했습니다: " + e.getMessage()
                    )),
                    "isError", true
            );
            return McpMessage.response(id, resultMap);
        }
    }
    
    /**
     * Map을 JSON 문자열로 변환하는 간단한 헬퍼 메소드
     */
    private String buildJsonString(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (!first) {
                json.append(",");
            }
            first = false;
            
            json.append("\"").append(entry.getKey()).append("\":");
            
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(value).append("\"");
            } else if (value instanceof Boolean) {
                json.append(value.toString().toLowerCase());
            } else {
                json.append(value.toString());
            }
        }
        
        json.append("}");
        return json.toString();
    }
}
