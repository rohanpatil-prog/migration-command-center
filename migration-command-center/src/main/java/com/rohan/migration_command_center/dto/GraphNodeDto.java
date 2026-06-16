package com.rohan.migration_command_center.dto;

import java.util.Map;

public class GraphNodeDto {

    private String id;
    private String type;
    private Map<String, String> data;
    private Map<String, Integer> position;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map<String, String> getData() {
        return data;
    }

    public void setData(Map<String, String> data) {
        this.data = data;
    }

    public Map<String, Integer> getPosition() {
        return position;
    }

    public void setPosition(Map<String, Integer> position) {
        this.position = position;
    }
}