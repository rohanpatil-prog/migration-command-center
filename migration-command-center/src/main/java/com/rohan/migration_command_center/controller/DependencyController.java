package com.rohan.migration_command_center.controller;

import com.rohan.migration_command_center.entity.DependencyEntity;
import com.rohan.migration_command_center.repository.DependencyRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/dependencies")
public class DependencyController {

    private final DependencyRepository repository;

    public DependencyController(DependencyRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public DependencyEntity save(
            @RequestBody DependencyEntity dependency) {

        return repository.save(dependency);
    }

    @GetMapping
    public List<DependencyEntity> getAll() {
        return repository.findAll();
    }
}