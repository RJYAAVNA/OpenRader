package com.openradar.api.feed.tag;

import com.openradar.api.feed.tag.dto.AiTagRequest;
import com.openradar.api.feed.tag.dto.AiTagResult;

public interface AiTagClient {
    AiTagResult generateTags(AiTagRequest request);
}
