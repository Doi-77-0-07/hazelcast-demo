package com.example.hazelcast.demo.controller;

import com.example.hazelcast.demo.model.UserSetting;
import com.example.hazelcast.demo.service.UserSettingService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/settings")
public class UserSettingController {
    private final UserSettingService service;

    public UserSettingController(UserSettingService service) {
        this.service = service;
    }

    @GetMapping("/{userId}")
    public UserSetting get(@PathVariable String userId) {
        return service.getSetting(userId);
    }

    @PostMapping
    public void update(@RequestBody UserSetting setting) {
        service.updateSetting(setting);
    }
}
