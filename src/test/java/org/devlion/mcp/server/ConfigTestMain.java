//package org.devlion.mcp.server;
//
//import org.devlion.mcp.server.config.ToolConfigLoader;
//import org.devlion.mcp.server.schema.Tool;
//import org.devlion.mcp.server.tool.ToolRegistry;
//
//import java.util.List;
//
///**
// * 설정 로더 테스트용 메인 클래스
// */
//public class ConfigTestMain {
//
//    public static void main(String[] args) {
//        System.out.println("=== 도구 설정 로더 테스트 ===");
//
//        try {
//            // 1. 직접 로더 테스트
//            System.out.println("\n1. ToolConfigLoader 직접 테스트:");
//            List<Tool> tools = ToolConfigLoader.loadAllTools();
//
//            for (Tool tool : tools) {
//                System.out.println("- 도구: " + tool.getName());
//                System.out.println("  설명: " + tool.getDescription());
//                System.out.println("  스키마: " + tool.getInputSchema());
//                System.out.println();
//            }
//
//            // 2. ToolRegistry 테스트
//            System.out.println("2. ToolRegistry 테스트:");
//            ToolRegistry registry = new ToolRegistry();
//            List<Tool> registryTools = registry.getToolList();
//
//            System.out.println("등록된 도구 수: " + registryTools.size());
//            for (Tool tool : registryTools) {
//                System.out.println("- " + tool.getName() + ": " + tool.getDescription());
//            }
//
//            // 3. 특정 도구 재로드 테스트
//            System.out.println("\n3. 도구 재로드 테스트:");
//            boolean reloaded = registry.reloadTool("calculator");
//            System.out.println("calculator 재로드 결과: " + reloaded);
//
//        } catch (Exception e) {
//            System.err.println("테스트 실행 중 오류: " + e.getMessage());
//            e.printStackTrace();
//        }
//    }
//}
