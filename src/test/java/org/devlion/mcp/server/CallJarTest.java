package org.devlion.mcp.server;

import org.devlion.mcp.test.util.TestUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.devlion.mcp.test.util.TestUtils.readFileContent;
import static org.devlion.mcp.test.util.TestUtils.executeMcpServer;

class CallJarTest {

    @BeforeEach
    void setUp() {
        // setProperty();
        TestUtils.JAR_PATH = "F:/Dev/Git/refactoring/MyMcpServer/target/mcp-server-example-1.0.0.jar";
    }

    @Test
    @DisplayName("JAR 호출 테스트 - initialize")
    void initialize() throws Exception{
        // 현재 인코딩 설정 확인
        getProperty();

        String jsonRequest = readFileContent("request/initialize.json");
        System.out.println("요청 JSON: " + jsonRequest);

        String response = executeMcpServer(jsonRequest);
        System.out.println("\n=== 응답 ===");
        System.out.println(response);
    }

    @Test
    @DisplayName("JAR 호출 테스트 - toolsList")
    void toolsList() throws Exception{
        // 현재 인코딩 설정 확인
        getProperty();

        String jsonRequest = readFileContent("request/toolsList.json");
        System.out.println("요청 JSON: " + jsonRequest);

        String response = executeMcpServer(jsonRequest);
        System.out.println("\n=== 응답 ===");
        System.out.println(response);
    }

    void setProperty(){
        // 시스템 인코딩 설정
        System.setProperty("file.encoding", "UTF-8");
        System.setProperty("console.encoding", "UTF-8");
        System.setProperty("stdout.encoding", "UTF-8");
        System.setProperty("stderr.encoding", "UTF-8");
    }

    void getProperty(){
        System.out.println("=== 인코딩 설정 확인 ===");
        System.out.println("file.encoding: " + System.getProperty("file.encoding"));
        System.out.println("console.encoding: " + System.getProperty("console.encoding"));
        System.out.println("Default Charset: " + java.nio.charset.Charset.defaultCharset());
    }
}
