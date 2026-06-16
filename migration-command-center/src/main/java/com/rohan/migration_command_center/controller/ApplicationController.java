package com.rohan.migration_command_center.controller;

import com.rohan.migration_command_center.entity.ApplicationEntity;
import com.rohan.migration_command_center.repository.ApplicationRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/applications")
public class ApplicationController {

    private final ApplicationRepository repository;

    public ApplicationController(ApplicationRepository repository) {
        this.repository = repository;
    }

    @PostMapping
    public ApplicationEntity register(
            @RequestBody ApplicationEntity app) {

        return repository.save(app);
    }

    @GetMapping
    public List<ApplicationEntity> getAll() {
        return repository.findAll();
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repository.deleteById(id);
    }
}