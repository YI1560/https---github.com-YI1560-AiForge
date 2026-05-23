package com.enterprise.aiplatform.controller;

import com.enterprise.aiplatform.model.OverviewSnapshot;
import com.enterprise.aiplatform.service.OverviewService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/overview")
public class OverviewController {

    private final OverviewService overviewService;

    public OverviewController(OverviewService overviewService) {
        this.overviewService = overviewService;
    }

    @GetMapping
    public OverviewSnapshot get() {
        return overviewService.snapshot();
    }
}
