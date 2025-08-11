package org.devlion.mcp.server.schema;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor(force = true)
public class Property {
    private final String type;
    private final String description;

    @JsonProperty("enum")
    private final List<String> enumValues; // nullable
}
