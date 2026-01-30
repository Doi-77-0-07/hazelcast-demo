package com.example.hazelcast.demo.service;

import com.example.hazelcast.demo.model.SettingChangedEvent;
import com.example.hazelcast.demo.model.UserSetting;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.map.IMap;
import com.hazelcast.topic.ITopic;
import org.springframework.stereotype.Service;

@Service
public class UserSettingService {
    private final IMap<String, UserSetting> settingsMap;
    private final ITopic<SettingChangedEvent> settingTopic;

    public UserSettingService(HazelcastInstance hazelcastInstance) {
        this.settingsMap = hazelcastInstance.getMap("user-settings");
        this.settingTopic = hazelcastInstance.getTopic("settings-changed-topic");
    }

    public UserSetting getSetting(String userId) {
        // 1. Check Near Cache (automatic)
        // 2. If miss -> check cluster
        return settingsMap.get(userId);
    }

    public void updateSetting(UserSetting setting) {
        // Step 1: Update Hazelcast
        settingsMap.put(setting.getUserId(), setting);
        // Step 2: Broadcast event
        settingTopic.publish(new SettingChangedEvent(
                setting.getUserId(),
                System.currentTimeMillis()
        ));
    }
}
