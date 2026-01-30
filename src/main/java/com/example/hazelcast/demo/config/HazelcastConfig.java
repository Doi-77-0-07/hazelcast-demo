package com.example.hazelcast.demo.config;

import com.hazelcast.config.*;
import com.hazelcast.core.Hazelcast;
import com.hazelcast.core.HazelcastInstance;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class HazelcastConfig {
    @Bean
    public HazelcastInstance hazelcastInstance() {
        Config config = new Config();
        config.setClusterName("settings-cluster");

        // ---- Map config for User Settings ----
        MapConfig settingsMap = new MapConfig("user-settings");
        settingsMap.setTimeToLiveSeconds(3600);
        settingsMap.setBackupCount(1);

        // ---- Near Cache for read-heavy ----
        NearCacheConfig nearCacheConfig = new NearCacheConfig();
        nearCacheConfig.setName("user-settings");
        nearCacheConfig.setInvalidateOnChange(true); // when change data then clear near cache
        nearCacheConfig.setTimeToLiveSeconds(300);

        settingsMap.setNearCacheConfig(nearCacheConfig);
        config.addMapConfig(settingsMap);

        // ----
        NetworkConfig network = config.getNetworkConfig();
        network.setPort(5701).setPortAutoIncrement(true);

        JoinConfig join = network.getJoin();
        join.getAutoDetectionConfig().setEnabled(true);
        join.getMulticastConfig().setEnabled(false);
        join.getAutoDetectionConfig().setEnabled(false);
        join.getTcpIpConfig()
                .setEnabled(true)
                .addMember("127.0.0.1");

        return Hazelcast.newHazelcastInstance(config);
    }
}
