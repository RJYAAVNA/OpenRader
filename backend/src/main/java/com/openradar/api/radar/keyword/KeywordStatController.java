package com.openradar.api.radar.keyword;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/radar/keywords")
public class KeywordStatController{
    private final KeywordStatService service; public KeywordStatController(KeywordStatService s){service=s;}
    @PostMapping("/analyze") public List<KeywordStatResponse> analyze(@RequestParam(defaultValue="30")int days){return service.analyze(days);}
    @GetMapping public List<KeywordStatResponse> list(@RequestParam(defaultValue="30")int days,@RequestParam(defaultValue="20")int limit){return service.list(days,limit);}
}
