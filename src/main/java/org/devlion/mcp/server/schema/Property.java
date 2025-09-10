package org.devlion.mcp.server.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Data
@SuperBuilder
@NoArgsConstructor(force = true)
@JsonIgnoreProperties(ignoreUnknown = true)
public class Property {
    private final String type;
    private final String description;

    @JsonProperty("enum")
    private final List<String> enumValues; // nullable

    private Integer maximum;
    private Integer minimum;
}
