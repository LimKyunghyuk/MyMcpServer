package org.devlion.mcp.server;

import org.devlion.mcp.test.util.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.file.Paths;

import static org.devlion.mcp.test.util.TestUtils.readFileContent;
import static org.devlion.mcp.test.util.TestUtils.executeMcpServer;

class CallJarTest {

    @BeforeEach
    void setUp() {
        TestUtils.JAR_PATH = "F:/Dev/Git/refactoring/MyMcpServer/target/mcp-server-example-1.0.0.jar";
    }

    @Test
    @DisplayName("JAR 호출 테스트")
    void callJarTest() throws IOException, InterruptedException, URISyntaxException {
        System.out.println("=== MCP Server 파일 기반 테스트 ===");

        String jsonRequest = readFileContent("request/mcp-request.json");
        System.out.println("요청 JSON: " + jsonRequest);

        String response = executeMcpServer(jsonRequest);
        System.out.println("\n=== 응답 ===");
        System.out.println(response);
    }





}
