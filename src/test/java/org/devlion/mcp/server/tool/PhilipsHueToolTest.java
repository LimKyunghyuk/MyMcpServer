package org.devlion.mcp.server.tool;

import org.devlion.mcp.server.schema.McpMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PhilipsHueToolTest {
    
    private PhilipsHueTool philipsHueTool;
    
    @BeforeEach
    void setUp() {
        philipsHueTool = new PhilipsHueTool();
    }

    @Test
    void testObj() {
        assertNotNull(philipsHueTool);
    }

    @Test
    void testGetName() {
        assertEquals("philips-hue", philipsHueTool.getName());
    }
    
    @Test
    void testDefinition() {
        assertNotNull(philipsHueTool.definition());
        assertEquals("philips-hue", philipsHueTool.definition().getName());
    }
    
    @Test
    void testExecuteWithBasicParameters() {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("lightId", 3);
        arguments.put("on", true);
        arguments.put("brightness", 254);
        arguments.put("saturation", 254);
        arguments.put("hue", 10000);
        
        // 실제 네트워크 호출이 발생하므로 테스트는 구조만 확인
        McpMessage result = philipsHueTool.execute("test-id", arguments);
        
        assertNotNull(result);
        assertEquals("test-id", result.getId());
        assertNotNull(result.getResult());
    }
    
    @Test
    void testExecuteWithInvalidBrightness() {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("lightId", 3);
        arguments.put("brightness", 300); // 잘못된 값 (최대 254)
        
        McpMessage result = philipsHueTool.execute("test-id", arguments);
        
        assertNotNull(result);
        assertEquals("test-id", result.getId());
        
        // 결과가 에러를 포함하는지 확인
        Map<String, Object> resultMap = (Map<String, Object>) result.getResult();
        assertTrue((Boolean) resultMap.get("isError"));
    }
    
    @Test
    void testExecuteWithInvalidSaturation() {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("lightId", 3);
        arguments.put("saturation", -1); // 잘못된 값 (최소 0)
        
        McpMessage result = philipsHueTool.execute("test-id", arguments);
        
        assertNotNull(result);
        assertEquals("test-id", result.getId());
        
        // 결과가 에러를 포함하는지 확인
        Map<String, Object> resultMap = (Map<String, Object>) result.getResult();
        assertTrue((Boolean) resultMap.get("isError"));
    }
    
    @Test
    void testExecuteWithInvalidHue() {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("lightId", 3);
        arguments.put("hue", 70000); // 잘못된 값 (최대 65535)
        
        McpMessage result = philipsHueTool.execute("test-id", arguments);
        
        assertNotNull(result);
        assertEquals("test-id", result.getId());
        
        // 결과가 에러를 포함하는지 확인
        Map<String, Object> resultMap = (Map<String, Object>) result.getResult();
        assertTrue((Boolean) resultMap.get("isError"));
    }
    
    @Test
    void testExecuteWithOnlyLightId() {
        Map<String, Object> arguments = new HashMap<>();
        arguments.put("lightId", 3);
        
        // lightId만 있으면 기본적으로 조명을 켜는 동작을 수행
        McpMessage result = philipsHueTool.execute("test-id", arguments);
        
        assertNotNull(result);
        assertEquals("test-id", result.getId());
        assertNotNull(result.getResult());
    }
}
