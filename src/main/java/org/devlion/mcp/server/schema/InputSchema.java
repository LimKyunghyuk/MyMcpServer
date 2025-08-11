package org.devlion.mcp.server.schema;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor(force = true)
public class InputSchema {
    private final String type;
    private final Map<String, Property> properties;
    private final List<String> required;
}
