package com.example.hazelcast.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SettingChangedEvent implements Serializable {
    private String userId;
    private long timestamp;
}