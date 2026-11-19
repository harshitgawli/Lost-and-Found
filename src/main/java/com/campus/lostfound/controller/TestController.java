package com.campus.lostfound.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.campus.lostfound.service.DemoService;

@RestController
public class TestController {

    private final DemoService demoService;

    public TestController(DemoService demoService){
        this.demoService = demoService;
    }

    @GetMapping("/api/test")
    public String test() {

        return demoService.getMessage();

    }
}