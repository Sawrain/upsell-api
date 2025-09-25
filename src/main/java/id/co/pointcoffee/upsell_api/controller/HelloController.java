package id.co.pointcoffee.upsell_api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/hello")
public class HelloController {
    @GetMapping
    public Map<String, String> hi() {
        return Map.of("msg", "Hello from Upsell API");
    }
}
