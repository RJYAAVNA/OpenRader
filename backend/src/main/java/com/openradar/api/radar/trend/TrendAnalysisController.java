package com.openradar.api.radar.trend;
import com.openradar.api.radar.keyword.KeywordStatResponse;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/radar/trends")
public class TrendAnalysisController{
    private final TrendAnalysisService service;public TrendAnalysisController(TrendAnalysisService s){service=s;}
    @PostMapping("/analyze")public List<KeywordStatResponse> analyze(@RequestParam(defaultValue="7")int days){return service.analyze(days);}
    @GetMapping public List<KeywordStatResponse> list(@RequestParam(defaultValue="7")int days,@RequestParam(defaultValue="20")int limit){return service.list(days,limit);}
}
