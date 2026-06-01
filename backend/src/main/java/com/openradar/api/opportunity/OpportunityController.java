package com.openradar.api.opportunity;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {
    private final OpportunityEngine opportunityEngine;

    public OpportunityController(OpportunityEngine opportunityEngine) {
        this.opportunityEngine = opportunityEngine;
    }

    @GetMapping("/today")
    public List<OpportunityResponse> today() {
        return opportunityEngine.today();
    }

    @PostMapping("/generate")
    public List<OpportunityResponse> generate() {
        return opportunityEngine.regenerateToday();
    }
}
