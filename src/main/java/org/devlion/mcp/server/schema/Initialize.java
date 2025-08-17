package org.devlion.mcp.server.schema;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class Initialize {
    @JsonProperty("serverInfo")
    private ServerInfo serverInfo;

    @JsonProperty("protocolVersion")
    private String protocolVersion;

    @JsonProperty("capabilities")
    private Capabilities capabilities;

    @Data
    @NoArgsConstructor
    public static class ServerInfo {
        @JsonProperty("name")
        private String name;
        @JsonProperty("version")
        private String version;
    }

    @Data
    @NoArgsConstructor
    public static class Capabilities {
        @JsonProperty("tools")
        private Tools tools;
        @JsonProperty("resources")
        private Resources resources;
        @JsonProperty("prompts")
        private Prompts prompts;
        @JsonProperty("logging")
        private Logging logging;
    }

    @Data
    @NoArgsConstructor
    public static class Tools {
        @JsonProperty("listChanged")
        private boolean listChanged;
    }

    @Data
    @NoArgsConstructor
    public static class Resources {
        @JsonProperty("listChanged")
        private boolean listChanged;
    }

    @Data
    @NoArgsConstructor
    public static class Prompts {
        @JsonProperty("listChanged")
        private boolean listChanged;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Logging {
        // 빈 객체
    }
}
