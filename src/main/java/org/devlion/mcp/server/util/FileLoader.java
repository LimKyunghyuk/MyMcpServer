package org.devlion.mcp.server.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

public class FileLoader {
    private static final Logger logger = LoggerFactory.getLogger(FileLoader.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static <T> T loadToolFromFile(String resourcePath, Class<T> clazz){

        try (InputStream inputStream = FileLoader.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("설정 파일을 찾을 수 없습니다: " + resourcePath);
            }
            return objectMapper.readValue(inputStream, clazz);
        } catch (Exception e) {
            logger.error("설정 파일 파싱 실패: {}", resourcePath, e);
            return null;
        }
    }
}
