//package org.devlion.mcp.server;
//
//import org.devlion.mcp.server.config.ToolConfigLoader;
//import org.devlion.mcp.server.schema.Tool;
//import org.junit.jupiter.api.Test;
//
//import java.util.List;
//
///**
// * ToolConfigLoader 테스트
// */
//public class ToolConfigLoaderTest {
//
//    @Test
//    public void testLoadAllTools() {
//        List<Tool> tools = ToolConfigLoader.loadAllTools();
//
//        System.out.println("로드된 도구 수: " + tools.size());
//
//        for (Tool tool : tools) {
//            System.out.println("도구: " + tool.getName());
//            System.out.println("설명: " + tool.getDescription());
//            System.out.println("스키마: " + tool.getInputSchema());
//            System.out.println("---");
//        }
//    }
//
//    @Test
//    public void testLoadSpecificTool() {
//        try {
//            Tool calculator = ToolConfigLoader.loadToolFromFile("calculator.json");
//            System.out.println("계산기 도구 로드 성공:");
//            System.out.println("이름: " + calculator.getName());
//            System.out.println("설명: " + calculator.getDescription());
//        } catch (Exception e) {
//            System.err.println("도구 로드 실패: " + e.getMessage());
//        }
//    }
//}
