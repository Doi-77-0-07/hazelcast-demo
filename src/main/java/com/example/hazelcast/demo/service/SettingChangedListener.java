package com.example.hazelcast.demo.service;

import com.example.hazelcast.demo.model.SettingChangedEvent;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.topic.ITopic;
import com.hazelcast.topic.Message;
import com.hazelcast.topic.MessageListener;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

@Component
public class SettingChangedListener implements MessageListener<SettingChangedEvent> {
    private final HazelcastInstance hazelcastInstance;

    public SettingChangedListener(HazelcastInstance hazelcastInstance) {
        this.hazelcastInstance = hazelcastInstance;
    }

    @Override
    public void onMessage(Message<SettingChangedEvent> message) {
        SettingChangedEvent event = message.getMessageObject();
        System.out.println("[Reload Event] Setting changed for user: " + event.getUserId());
    }

    @PostConstruct
    public void registerListener() {
        ITopic<SettingChangedEvent> topic = hazelcastInstance.getTopic("settings-changed-topic");
        topic.addMessageListener(this);
    }
}
