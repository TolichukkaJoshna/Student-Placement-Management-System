package com.placement.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.placement.domain.DriveStatus;
import com.placement.dto.DriveRequest;
import com.placement.dto.DriveResponse;
import com.placement.service.DriveService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/drives")
public class DriveController {

    private final DriveService driveService;

    public DriveController(DriveService driveService) {
        this.driveService = driveService;
    }

    @GetMapping
    public List<DriveResponse> list(@RequestParam(required = false) String q,
                                    @RequestParam(required = false) DriveStatus status,
                                    @RequestParam(required = false) Long companyId) {
        return driveService.search(q, status, companyId);
    }

    @GetMapping("/{id}")
    public DriveResponse get(@PathVariable Long id) {
        return driveService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DriveResponse create(@Valid @RequestBody DriveRequest request) {
        return driveService.create(request);
    }

    @PutMapping("/{id}")
    public DriveResponse update(@PathVariable Long id, @Valid @RequestBody DriveRequest request) {
        return driveService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        driveService.delete(id);
    }
}
