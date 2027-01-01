package com.stratech.site.web;

import com.stratech.site.dto.HomeSectionRequest;
import com.stratech.site.dto.HomeSectionResponse;
import com.stratech.site.service.HomeSectionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/admin/settings/home")
public class AdminHomeSectionController {

    private final HomeSectionService service;

    public AdminHomeSectionController(HomeSectionService service) {
        this.service = service;
    }

    @GetMapping
    HomeSectionResponse get() {
        return service.get();
    }

    @PutMapping
    HomeSectionResponse update(@Valid @RequestBody HomeSectionRequest request) {
        return service.update(request);
    }
}
