package org.devlion.mcp.server.common.processor;

import org.devlion.mcp.server.schema.McpMessage;

import java.util.Map;

public interface Capability<T> {

    /**
     * Capability 이름 반환
     */
    String getName();

    /**
     * Capability 명세
     */
    T definition();

    /**
     * Capability 실행하고 결과를 반환
     */
    McpMessage execute(Object id, Map<String, Object> arguments);
}
