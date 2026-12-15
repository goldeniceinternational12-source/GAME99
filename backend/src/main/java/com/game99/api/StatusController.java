package com.game99.api;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController public class StatusController { @GetMapping("/api/health") public Map<String,String> status(){ return Map.of("application","GAME99","status","running","stage","development"); } }

