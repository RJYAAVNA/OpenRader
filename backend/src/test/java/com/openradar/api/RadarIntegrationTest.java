package com.openradar.api;

import com.openradar.api.content.ContentCategory;
import com.openradar.api.content.ContentItem;
import com.openradar.api.content.ContentRepository;
import com.openradar.api.opportunity.OpportunityEngine;
import com.openradar.api.opportunity.OpportunityResponse;
import com.openradar.api.source.Source;
import com.openradar.api.source.SourceRepository;
import com.openradar.api.source.SourceRequest;
import com.openradar.api.source.SourceResponse;
import com.openradar.api.source.SourceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:radar-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.quartz.auto-startup=false"
})
class RadarIntegrationTest {
    @Autowired
    private SourceService sourceService;

    @Autowired
    private SourceRepository sourceRepository;

    @Autowired
    private ContentRepository contentRepository;

    @Autowired
    private OpportunityEngine opportunityEngine;

    @Test
    void sourceGroupingFilteringAndOpportunitySourcesWorkTogether() {
        SourceResponse created = sourceService.create(new SourceRequest(
                "Developer Feed", "https://example.com/dev.xml", "RSS", "技术", true
        ));
        Source source = sourceRepository.findById(created.id()).orElseThrow();
        assertThat(created.groupName()).isEqualTo("技术");

        ContentItem content = new ContentItem();
        content.setSource(source);
        content.setTitle("New open source developer agent framework");
        content.setUrl("https://example.com/articles/agent");
        content.setContent("A new open source API and agent workflow for developers.");
        content.setCategory(ContentCategory.AI);
        contentRepository.save(content);

        assertThat(contentRepository.search(ContentCategory.AI, source.getId(), null, PageRequest.of(0, 10)))
                .hasSize(1);
        assertThat(contentRepository.search(ContentCategory.INVESTMENT, source.getId(), null, PageRequest.of(0, 10)))
                .isEmpty();

        List<OpportunityResponse> opportunities = opportunityEngine.regenerateToday();
        assertThat(opportunities).isNotEmpty();
        assertThat(opportunities.getFirst().sources())
                .anySatisfy(item -> assertThat(item.id()).isEqualTo(source.getId()));

        sourceService.delete(source.getId());
        assertThat(sourceRepository.findById(source.getId())).isEmpty();
    }
}
