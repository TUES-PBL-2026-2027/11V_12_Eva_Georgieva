package com.phagematch.api.controller;

import com.phagematch.api.dto.CreateHospitalRequest;
import com.phagematch.api.dto.HospitalResponse;
import com.phagematch.domain.entities.Hospital;
import com.phagematch.infrastructure.persistence.entity.HospitalJpaEntity;
import com.phagematch.infrastructure.persistence.repository.HospitalJpaRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/hospitals")
@Tag(name = "Hospitals", description = "Hospital registration")
public class HospitalController {

    private final HospitalJpaRepository hospitalRepository;

    public HospitalController(HospitalJpaRepository hospitalRepository) {
        this.hospitalRepository = hospitalRepository;
    }

    @PostMapping
    public ResponseEntity<HospitalResponse> createHospital(@Valid @RequestBody CreateHospitalRequest request) {
        Hospital domainHospital = new Hospital(
            request.name(),
            request.city(),
            request.licenseCode()
        );

        HospitalJpaEntity entity = new HospitalJpaEntity(
            domainHospital.getId(),
            domainHospital.getCreatedAtUtc(),
            domainHospital.getName(),
            domainHospital.getCity(),
            domainHospital.getLicenseCode()
        );

        HospitalJpaEntity saved = hospitalRepository.save(entity);
        HospitalResponse response = new HospitalResponse(
            saved.getId(),
            saved.getName(),
            saved.getCity(),
            saved.getLicenseCode(),
            saved.getCreatedAtUtc()
        );

        return ResponseEntity
            .created(URI.create("/api/hospitals/" + saved.getId()))
            .body(response);
    }
}
