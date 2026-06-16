package com.rohan.migration_command_center.repository;

import com.rohan.migration_command_center.entity.DependencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DependencyRepository
        extends JpaRepository<DependencyEntity, Long> {
}