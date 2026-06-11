package com.openradar.api.source;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SourceRequest(
        @NotBlank @Size(max = 160) String name,
        @NotBlank @Size(max = 1024) String url,
        @NotBlank @Size(max = 80) String category,
        @NotBlank @Size(max = 80) String groupName,
        boolean enabled
) {
}
