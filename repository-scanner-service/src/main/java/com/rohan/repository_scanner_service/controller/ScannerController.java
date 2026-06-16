package com.rohan.repository_scanner_service.controller;

import com.rohan.repository_scanner_service.dto.ScanRequest;
import com.rohan.repository_scanner_service.service.RepositoryScannerService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/scanner")
public class ScannerController {

    private final RepositoryScannerService service;

    public ScannerController(
            RepositoryScannerService service
    ) {
        this.service = service;
    }

    @PostMapping("/scan")
    public String scan(
            @RequestBody ScanRequest request
    ) throws Exception {

        service.scanRepositories(
                request.getRootPath()
        );

        return "Scanning completed";
    }
}