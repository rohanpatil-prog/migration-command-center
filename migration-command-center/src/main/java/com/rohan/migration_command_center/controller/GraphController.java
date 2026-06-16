package com.rohan.migration_command_center.controller;

import com.rohan.migration_command_center.dto.GraphEdgeDto;
import com.rohan.migration_command_center.dto.GraphNodeDto;
import com.rohan.migration_command_center.dto.GraphResponseDto;

import com.rohan.migration_command_center.entity.ApplicationEntity;
import com.rohan.migration_command_center.entity.DependencyEntity;

import com.rohan.migration_command_center.repository.ApplicationRepository;
import com.rohan.migration_command_center.repository.DependencyRepository;

import org.springframework.cloud.client.discovery.DiscoveryClient;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/graph")
public class GraphController {

    private final DiscoveryClient discoveryClient;

    private final ApplicationRepository applicationRepository;

    private final DependencyRepository dependencyRepository;

    public GraphController(
            DiscoveryClient discoveryClient,
            ApplicationRepository applicationRepository,
            DependencyRepository dependencyRepository
    ) {

        this.discoveryClient =
                discoveryClient;

        this.applicationRepository =
                applicationRepository;

        this.dependencyRepository =
                dependencyRepository;
    }

    @GetMapping
    public GraphResponseDto getGraph() {

        List<ApplicationEntity> applications =
                applicationRepository.findAll();

        List<DependencyEntity> dependencies =
                dependencyRepository.findAll();

        List<String> runningServices =
                discoveryClient.getServices();

        List<GraphNodeDto> nodes =
                new ArrayList<>();

        List<GraphEdgeDto> edges =
                new ArrayList<>();

        int x = 100;
        int y = 100;

        for (ApplicationEntity app : applications) {

            GraphNodeDto node =
                    new GraphNodeDto();

            node.setId(
                    app.getName()
            );

            node.setType(
                    "default"
            );

            String status = "DOWN";

            boolean isRunning =
                    runningServices.contains(
                            app.getName()
                    );

            if (isRunning) {

                status = "UP";
            }

            for (
                    DependencyEntity dependency :
                    dependencies
            ) {

                boolean dependsOnService =

                        dependency
                                .getSourceService()
                                .equals(
                                        app.getName()
                                );

                boolean targetRunning =

                        runningServices.contains(
                                dependency
                                        .getTargetService()
                        );

                if (
                        dependsOnService
                                &&
                                !targetRunning
                                &&
                                isRunning
                ) {

                    status = "IMPACTED";
                }
            }

            Map<String, String> data =
                    new HashMap<>();

            data.put(
                    "label",
                    app.getName()
            );

            data.put(
                    "status",
                    status
            );

            node.setData(data);

            Map<String, Integer> position =
                    new HashMap<>();

            position.put("x", x);

            position.put("y", y);

            node.setPosition(position);

            nodes.add(node);

            x += 250;
        }

        int edgeCount = 1;

        for (DependencyEntity dependency :
                dependencies) {

            GraphEdgeDto edge =
                    new GraphEdgeDto();

            edge.setId(
                    "e" + edgeCount++
            );

            edge.setSource(
                    dependency.getSourceService()
            );

            edge.setTarget(
                    dependency.getTargetService()
            );

            edges.add(edge);
        }

        GraphResponseDto response =
                new GraphResponseDto();

        response.setNodes(nodes);

        response.setEdges(edges);

        return response;
    }
}