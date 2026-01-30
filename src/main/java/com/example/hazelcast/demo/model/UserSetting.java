package com.example.hazelcast.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserSetting implements Serializable {
    private String userId;
    private boolean featureAEnabled;
    private int maxLimit;
}
