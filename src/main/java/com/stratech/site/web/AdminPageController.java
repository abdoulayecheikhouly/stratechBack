package com.stratech.site.web;

import com.stratech.site.dto.PageRequestBody;
import com.stratech.site.dto.SitePageResponse;
import com.stratech.site.service.SitePageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/pages")
public class AdminPageController {

    private final SitePageService service;

    public AdminPageController(SitePageService service) {
        this.service = service;
    }

    @GetMapping
    List<SitePageResponse> list() {
        return service.listAll();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SitePageResponse create(@Valid @RequestBody PageRequestBody request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    SitePageResponse update(@PathVariable Long id, @Valid @RequestBody PageRequestBody request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
