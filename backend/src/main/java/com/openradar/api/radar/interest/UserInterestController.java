package com.openradar.api.radar.interest;

import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/radar/interests")
public class UserInterestController {
    private final UserInterestService service;
    public UserInterestController(UserInterestService service) { this.service = service; }
    @GetMapping public List<InterestResponse> list() { return service.list(); }
    @PostMapping("/analyze") public List<InterestResponse> analyze() { return service.analyze(); }
}
