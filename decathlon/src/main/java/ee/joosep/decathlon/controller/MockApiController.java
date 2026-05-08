package ee.joosep.decathlon.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/mock")
public class MockApiController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String BASE_URL = "https://69fd6d2730ad0a6fd1c0db68.mockapi.io";

    @GetMapping("/kohtunikud")
    public String getKohtunikud() {
        return restTemplate.getForObject(BASE_URL + "/kohtunikud", String.class);
    }

    @GetMapping("/asukohad")
    public String getAsukohad() {
        return restTemplate.getForObject(BASE_URL + "/asukohad", String.class);
    }
}
