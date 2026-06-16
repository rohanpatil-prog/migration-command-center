package com.rohan.repository_scanner_service.service;

import com.rohan.repository_scanner_service.dto.ApplicationDto;
import com.rohan.repository_scanner_service.dto.DependencyDto;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import org.yaml.snakeyaml.Yaml;

import java.io.InputStream;
import java.io.IOException;

import java.nio.file.*;

import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

@Service
public class RepositoryScannerService {

    private final RestTemplate restTemplate =
            new RestTemplate();

    public void scanRepositories(
            String rootFolder
    ) throws IOException {

        Path rootPath =
                Paths.get(rootFolder);

        if (!Files.exists(rootPath)) {

            System.out.println(
                    "Root folder not found"
            );

            return;
        }

        System.out.println(
                "Starting repository scan..."
        );

        try (
                Stream<Path> paths =
                        Files.list(rootPath)
        ) {

            paths
                    .filter(Files::isDirectory)
                    .forEach(this::scanFolder);
        }

        System.out.println(
                "Repository scanning completed"
        );
    }

    private void scanFolder(Path folder) {

        try {

            System.out.println(
                    "\nScanning folder: "
                            + folder.getFileName()
            );

            Path pomFile =
                    folder.resolve("pom.xml");

            Path gradleFile =
                    folder.resolve("build.gradle");

            boolean hasBuildFile =
                    Files.exists(pomFile)
                            ||
                            Files.exists(gradleFile);

            Path ymlFile =
                    folder.resolve(
                            "src/main/resources/application.yml"
                    );

            Path yamlFile =
                    folder.resolve(
                            "src/main/resources/application.yaml"
                    );

            Path propertiesFile =
                    folder.resolve(
                            "src/main/resources/application.properties"
                    );

            if (!hasBuildFile) {

                System.out.println(
                        "Skipped: No build file"
                );

                return;
            }

            if (Files.exists(ymlFile)) {

                parseYamlFile(
                        ymlFile,
                        "application.yml"
                );
            }
            else if (Files.exists(yamlFile)) {

                parseYamlFile(
                        yamlFile,
                        "application.yaml"
                );
            }
            else if (Files.exists(propertiesFile)) {

                parsePropertiesFile(
                        propertiesFile
                );
            }
            else {

                System.out.println(
                        "Skipped: No config file"
                );
            }

        } catch (Exception ex) {

            System.out.println(
                    "Error scanning folder: "
                            + folder.getFileName()
            );

            ex.printStackTrace();
        }
    }

    private void parseYamlFile(
            Path filePath,
            String configType
    ) throws Exception {

        System.out.println(
                "Config Type: " + configType
        );

        Yaml yaml = new Yaml();

        InputStream inputStream =
                Files.newInputStream(filePath);

        Object loadedObject =
                yaml.load(inputStream);

        if (loadedObject == null) {

            System.out.println(
                    "Empty or invalid YAML file"
            );

            return;
        }

        Map<String, Object> data =
                (Map<String, Object>) loadedObject;

        Map<String, Object> spring =
                (Map<String, Object>)
                        data.get("spring");

        String serviceName = null;

        if (spring != null) {

            Map<String, Object> application =
                    (Map<String, Object>)
                            spring.get("application");

            if (application != null) {

                serviceName =
                        application.get("name")
                                .toString();

                System.out.println(
                        "Service Name: "
                                + serviceName
                );

                registerApplication(
                        serviceName
                );
            }
        }

        Map<String, Object> services =
                (Map<String, Object>)
                        data.get("services");

        if (services != null) {

            System.out.println(
                    "Dependencies:"
            );

            Set<String> dependencies =
                    services.keySet();

            for (
                    String dependency :
                    dependencies
            ) {

                System.out.println(
                        "- " + dependency
                );

                registerDependency(
                        serviceName,
                        dependency,
                        configType
                );
            }
        }
        else {

            System.out.println(
                    "No dependencies found"
            );
        }
    }

    private void parsePropertiesFile(
            Path filePath
    ) throws Exception {

        System.out.println(
                "Config Type: application.properties"
        );

        Properties properties =
                new Properties();

        InputStream inputStream =
                Files.newInputStream(filePath);

        properties.load(inputStream);

        String serviceName =
                properties.getProperty(
                        "spring.application.name"
                );

        System.out.println(
                "Service Name: "
                        + serviceName
        );

        registerApplication(
                serviceName
        );

        System.out.println(
                "Dependencies:"
        );

        for (
                Object key :
                properties.keySet()
        ) {

            String property =
                    key.toString();

            if (
                    property.startsWith(
                            "services."
                    )
            ) {

                String dependency =
                        property.replace(
                                "services.",
                                ""
                        );

                dependency =
                        dependency.substring(
                                0,
                                dependency.indexOf(".")
                        );

                System.out.println(
                        "- " + dependency
                );

                registerDependency(
                        serviceName,
                        dependency,
                        "application.properties"
                );
            }
        }
    }

    private void registerApplication(
            String serviceName
    ) {

        try {

            ApplicationDto dto =
                    new ApplicationDto();

            dto.setName(serviceName);

            dto.setStatus(
                    "DISCOVERED"
            );

            restTemplate.postForObject(
                    "http://localhost:8080/applications",
                    dto,
                    Object.class
            );

            System.out.println(
                    "Application registered: "
                            + serviceName
            );

        } catch (Exception ex) {

            System.out.println(
                    "Failed to register application: "
                            + serviceName
            );
        }
    }

    private void registerDependency(
            String sourceService,
            String targetService,
            String configType
    ) {

        try {

            DependencyDto dto =
                    new DependencyDto();

            dto.setSourceService(
                    sourceService
            );

            dto.setTargetService(
                    targetService
            );

            dto.setDependencyType(
                    "CONFIG"
            );

            dto.setDiscoveredFrom(
                    configType
            );

            restTemplate.postForObject(
                    "http://localhost:8080/dependencies",
                    dto,
                    Object.class
            );

            System.out.println(
                    "Dependency registered: "
                            + sourceService
                            + " -> "
                            + targetService
            );

        } catch (Exception ex) {

            System.out.println(
                    "Failed to register dependency"
            );
        }
    }
}
