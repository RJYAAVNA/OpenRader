package com.openradar.api.feed.tag.dto;

import java.util.List;

public record TagStatsResponse(List<TagCount> topicTags, List<TagCount> domainTags, List<TagCount> intentTags) {
}
