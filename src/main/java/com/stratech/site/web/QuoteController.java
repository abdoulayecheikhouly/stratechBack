package com.stratech.site.web;

import com.stratech.site.dto.QuoteCreateRequest;
import com.stratech.site.dto.QuoteCreatedResponse;
import com.stratech.site.service.QuoteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/quotes")
public class QuoteController {

    private final QuoteService service;

    public QuoteController(QuoteService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    QuoteCreatedResponse submit(@Valid @RequestBody QuoteCreateRequest request) {
        return service.submit(request);
    }
}
