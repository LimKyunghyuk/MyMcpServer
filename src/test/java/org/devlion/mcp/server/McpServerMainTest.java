package org.devlion.mcp.server;

import org.junit.jupiter.api.*;

import static org.devlion.mcp.test.util.TestUtils.readFileContent;
import static org.junit.jupiter.api.Assertions.*;

import java.io.*;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutorService;

class McpServerMainTest {
    private McpServerMain mcpServer;
    private PipedInputStream inputStream;
    private PipedOutputStream outputStream;
    private Thread serverThread;

    @BeforeEach
    void setUp() throws IOException {
        mcpServer = new McpServerMain();

        // 파이프 스트림 설정
        inputStream = new PipedInputStream();
        outputStream = new PipedOutputStream(inputStream);

        // 서버 스레드 설정
        serverThread = new Thread(() -> {
            try {
                // System.in을 테스트용 입력 스트림으로 변경
                System.setIn(inputStream);
                mcpServer.start();
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    @Test
    @DisplayName("initialize")
    void initialize() throws IOException, URISyntaxException {

        // given
        String jsonRequest = readFileContent("request/initialize.json");
        System.out.println("요청 JSON: " + jsonRequest);

        // when
        serverThread.start();
        //outputStream.write((jsonRequest + "\n").getBytes(StandardCharsets.UTF_8));
        outputStream.write((jsonRequest + "\n").getBytes());
        outputStream.flush();

        // then
        // 응답 확인을 위해 약간의 대기 시간을 줌
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        assertTrue(serverThread.isAlive(), "서버 스레드가 실행 중이어야 합니다");
    }

    @Test
    @DisplayName("toolsList")
    void toolsList() throws IOException, URISyntaxException {

        // given
        String jsonRequest = readFileContent("request/toolsList.json");
        System.out.println("요청 JSON: " + jsonRequest);

        // when
        serverThread.start();
        //outputStream.write((jsonRequest + "\n").getBytes(StandardCharsets.UTF_8));
        outputStream.write((jsonRequest + "\n").getBytes());
        outputStream.flush();

        // then
        // 응답 확인을 위해 약간의 대기 시간을 줌
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        assertTrue(serverThread.isAlive(), "서버 스레드가 실행 중이어야 합니다");
    }

    @AfterEach
    void tearDown() throws IOException {
        // 스트림 정리
        inputStream.close();
        outputStream.close();

        // 서버 스레드 종료
        if (serverThread != null && serverThread.isAlive()) {
            serverThread.interrupt();
        }

        // 실행자 서비스 종료
        ExecutorService executor = mcpServer.getExecutor();
        if (!executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
