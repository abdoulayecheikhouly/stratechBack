package com.stratech.site.web;

import com.stratech.site.dto.SettingsDto;
import com.stratech.site.service.SettingsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/settings")
public class AdminSettingsController {

    private final SettingsService service;

    public AdminSettingsController(SettingsService service) {
        this.service = service;
    }

    @GetMapping
    SettingsDto get() {
        return service.get();
    }

    @PutMapping
    SettingsDto update(@Valid @RequestBody SettingsDto values) {
        return service.update(values);
    }
}
