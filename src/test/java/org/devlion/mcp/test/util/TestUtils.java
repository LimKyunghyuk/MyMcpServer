package org.devlion.mcp.test.util;

import java.io.*;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class TestUtils {

    public static String JAR_PATH = "";

    public static String readFileContent(String filePath) throws IOException {
        try {
            return Files.readString(Paths.get(getResourcePath(filePath)), StandardCharsets.UTF_8);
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

    public static String executeMcpServer(String jsonRequest) throws IOException, InterruptedException {
        // ProcessBuilder를 사용하여 더 안정적인 프로세스 실행
        ProcessBuilder processBuilder = new ProcessBuilder(
            "java", 
//            "-Dfile.encoding=UTF-8",
//            "-Dconsole.encoding=UTF-8",
//            "-Dstdout.encoding=UTF-8",
//            "-Dstderr.encoding=UTF-8",
//            "-Dsun.stdout.encoding=UTF-8",
//            "-Dsun.stderr.encoding=UTF-8",
            "-jar", 
            JAR_PATH
        );
        
        // 환경변수 설정
//        processBuilder.environment().put("LANG", "ko_KR.UTF-8");
//        processBuilder.environment().put("LC_ALL", "ko_KR.UTF-8");
        
//        // Windows 환경에서 추가 설정
//        if (System.getProperty("os.name").toLowerCase().contains("windows")) {
//            processBuilder.environment().put("JAVA_TOOL_OPTIONS", "-Dfile.encoding=UTF-8");
//        }
        
        Process process = processBuilder.start();

        // 출력 스트림에 UTF-8 인코딩 적용
        try (OutputStreamWriter writer = new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8);
             PrintWriter printWriter = new PrintWriter(writer)) {
            printWriter.println(jsonRequest);
            printWriter.flush();
        }

        // 응답 읽기 - 모든 라인을 읽어서 조합
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (response.length() > 0) {
                    response.append("\n");
                }
                response.append(line);
            }
        }
        
        // 에러 스트림도 확인
        try (BufferedReader errorReader = new BufferedReader(new InputStreamReader(process.getErrorStream(), StandardCharsets.UTF_8))) {
            String errorLine;
            while ((errorLine = errorReader.readLine()) != null) {
                System.err.println("Error: " + errorLine);
            }
        }

        // 프로세스 종료 대기
        boolean finished = process.waitFor(10, TimeUnit.SECONDS);
        if (!finished) {
            process.destroyForcibly();
            throw new InterruptedException("프로세스 실행이 시간 초과되었습니다.");
        }

        return response.toString();
    }
    /*
    public static String executeMcpServer(String jsonInput) throws IOException, InterruptedException {

        // JAR 파일 존재 확인
        if (!Files.exists(Paths.get(JAR_PATH))) {
            throw new FileNotFoundException("JAR 파일을 찾을 수 없습니다: " + JAR_PATH);
        }

        ProcessBuilder processBuilder = new ProcessBuilder("java", "-jar -Dfile.encoding=UTF-8 " + JAR_PATH);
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
*/
}
