package org.devlion.mcp.server;

import org.devlion.mcp.server.tool.PhilipsHueTool;
import org.devlion.mcp.server.schema.McpMessage;

import java.util.HashMap;
import java.util.Map;

/**
 * 필립스 휴 도구 사용 예제
 */
public class PhilipsHueExample {
    
    public static void main(String[] args) {
        PhilipsHueTool hueTool = new PhilipsHueTool();
        
        System.out.println("=== 필립스 휴 도구 테스트 ===");
        System.out.println("도구 이름: " + hueTool.getName());
        System.out.println("도구 설명: " + hueTool.definition().getDescription());
        
        // 예제 1: 조명 켜기 (기본 설정)
        System.out.println("\n--- 예제 1: 조명 켜기 ---");
        Map<String, Object> args1 = new HashMap<>();
        args1.put("lightId", 3);
        args1.put("on", true);
        
        McpMessage result1 = hueTool.execute("example-1", args1);
        printResult(result1);
        
        // 예제 2: 밝고 따뜻한 색상으로 설정
        System.out.println("\n--- 예제 2: 밝고 따뜻한 색상 ---");
        Map<String, Object> args2 = new HashMap<>();
        args2.put("lightId", 3);
        args2.put("on", true);
        args2.put("brightness", 254);
        args2.put("saturation", 254);
        args2.put("hue", 10000); // 따뜻한 오렌지색
        
        McpMessage result2 = hueTool.execute("example-2", args2);
        printResult(result2);
        
        // 예제 3: 파란색 분위기 조명
        System.out.println("\n--- 예제 3: 파란색 분위기 조명 ---");
        Map<String, Object> args3 = new HashMap<>();
        args3.put("lightId", 3);
        args3.put("on", true);
        args3.put("brightness", 100);
        args3.put("saturation", 254);
        args3.put("hue", 46920); // 파란색
        
        McpMessage result3 = hueTool.execute("example-3", args3);
        printResult(result3);
        
        // 예제 4: 조명 끄기
        System.out.println("\n--- 예제 4: 조명 끄기 ---");
        Map<String, Object> args4 = new HashMap<>();
        args4.put("lightId", 3);
        args4.put("on", false);
        
        McpMessage result4 = hueTool.execute("example-4", args4);
        printResult(result4);
        
        // 예제 5: 잘못된 파라미터 테스트
        System.out.println("\n--- 예제 5: 잘못된 파라미터 ---");
        Map<String, Object> args5 = new HashMap<>();
        args5.put("lightId", 3);
        args5.put("brightness", 300); // 잘못된 값
        
        McpMessage result5 = hueTool.execute("example-5", args5);
        printResult(result5);
    }
    
    @SuppressWarnings("unchecked")
    private static void printResult(McpMessage result) {
        if (result.getResult() != null) {
            Map<String, Object> resultMap = (Map<String, Object>) result.getResult();
            Boolean isError = (Boolean) resultMap.get("isError");
            java.util.List<Map<String, Object>> content = (java.util.List<Map<String, Object>>) resultMap.get("content");
            
            if (content != null && !content.isEmpty()) {
                String text = (String) content.get(0).get("text");
                System.out.println("결과 (" + (isError ? "오류" : "성공") + "): " + text);
            }
        } else {
            System.out.println("결과: null");
        }
    }
}
