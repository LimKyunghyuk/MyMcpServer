package org.devlion.mcp.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.devlion.mcp.server.schema.McpMessage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.net.URISyntaxException;
import java.util.concurrent.ExecutorService;

import static org.devlion.mcp.test.util.TestUtils.readFileContent;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UnitTest {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    static {
        objectMapper.configure(com.fasterxml.jackson.core.JsonGenerator.Feature.ESCAPE_NON_ASCII, false);
    }

    @Test
    @DisplayName("initialize")
    void initialize() throws IOException, URISyntaxException {

        // given
        String jsonRequest = readFileContent("request/initialize.json");
        System.out.println("요청 JSON: " + jsonRequest);


        McpServerMain mcpServer = new McpServerMain();

        McpMessage response = mcpServer.handleInitialize(1, null);

        String json = objectMapper.writeValueAsString(response);
        System.out.println("읃답 JSON: " + json);
    }

}
