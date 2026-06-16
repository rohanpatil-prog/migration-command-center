package com.rohan.migration_command_center.repository;

import com.rohan.migration_command_center.entity.ApplicationEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository
        extends JpaRepository<ApplicationEntity, Long> {
}