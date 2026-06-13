package com.openradar.api.opportunity;
import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/opportunities")
public class OpportunityController{private final OpportunityEngine engine;public OpportunityController(OpportunityEngine e){engine=e;}
 @GetMapping("/today")public List<OpportunityResponse> today(){return engine.today();}@PostMapping("/generate")public List<OpportunityResponse> generate(){return engine.regenerateToday();}}
