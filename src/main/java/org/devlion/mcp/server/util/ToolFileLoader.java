package org.devlion.mcp.server.util;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.devlion.mcp.server.schema.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;

public class ToolFileLoader {
    private static final Logger logger = LoggerFactory.getLogger(ToolFileLoader.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public static Tool loadToolFromFile(String fileName){
        String resourcePath = "/tools/" + fileName;

        try (InputStream inputStream = ToolFileLoader.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("도구 설정 파일을 찾을 수 없습니다: " + resourcePath);
            }
            return objectMapper.readValue(inputStream, Tool.class);
        } catch (Exception e) {
            logger.error("도구 설정 파일 파싱 실패: {}", fileName, e);
            return null;
        }
    }
}
