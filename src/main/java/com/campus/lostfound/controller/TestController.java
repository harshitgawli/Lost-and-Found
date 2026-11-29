
package com.campus.lostfound.controller;

import org.springframework.core.env.Environment;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campus.lostfound.service.DemoService;

@RestController
public class TestController {

    private final DemoService demoService;
    private final Environment environment;

    public TestController(
            DemoService demoService,
            Environment environment) {
        this.demoService = demoService;
        this.environment = environment;
    }

    @GetMapping("/api/test")
    public String test() {
        return demoService.getMessage();
    }

    @GetMapping("/api/config-test")
    public String configTest() {

        String cloudName =
                environment.getProperty("CLOUDINARY_CLOUD_NAME");

        if (cloudName == null || cloudName.isBlank()) {
            return "Cloudinary configuration NOT loaded!";
        }

        return "Cloudinary configuration loaded successfully!";
    }
}
