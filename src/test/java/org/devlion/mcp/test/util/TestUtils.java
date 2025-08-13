package org.devlion.mcp.test.util;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class TestUtils {

    public static String JAR_PATH = "";

    public static String readFileContent(String filePath) throws IOException {
        try {
            return Files.readString(Paths.get(getResourcePath(filePath)));
        } catch (IOException e) {
            System.err.println("JSON 파일 읽기 실패: " + filePath);
            throw e;
        }
    }

    public static String getResourcePath(String filePath) throws IOException {
        try {
            return Paths.get(Objects.requireNonNull(TestUtils.class.getClassLoader()
                    .getResource(filePath)).toURI()).toString();
        } catch (URISyntaxException e) {
            throw new RuntimeException(e);
        }
    }

    public static String executeMcpServer(String jsonInput) throws IOException, InterruptedException {

        // JAR 파일 존재 확인
        if (!Files.exists(Paths.get(JAR_PATH))) {
            throw new FileNotFoundException("JAR 파일을 찾을 수 없습니다: " + JAR_PATH);
        }

        ProcessBuilder processBuilder = new ProcessBuilder("java", "-jar", JAR_PATH);
        processBuilder.redirectErrorStream(true);

        Process process = processBuilder.start();

        // STDIN으로 JSON 전송
        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(process.getOutputStream()))) {
            writer.println(jsonInput);
            writer.flush();
        }

        // STDOUT 읽기
        StringBuilder output = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), "UTF-8") )) {
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
        }

        // 프로세스 종료 대기 (타임아웃 설정)
        boolean finished = process.waitFor(10, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new InterruptedException("프로세스 실행이 시간 초과되었습니다.");
        }

        int exitCode = process.exitValue();
        if (exitCode != 0) {
            System.err.println("경고: 프로세스가 비정상 종료되었습니다. Exit code: " + exitCode);
        }

        return output.toString().trim();
    }

}
