package org.devlion.mcp.server;

import com.sun.tools.javac.Main;
import org.devlion.mcp.server.schema.McpError;
import org.devlion.mcp.server.schema.McpMessage;
import org.devlion.mcp.server.tool.CalculatorTool;
import org.junit.jupiter.api.Test;

import java.io.*;

public class MainTest {


    @Test
    void testStartWithInput() throws IOException {

        CalculatorTool c = new CalculatorTool();
        c.loadToolFromFile("calculator.json");
    }
}
