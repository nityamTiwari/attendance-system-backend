package com.nityam.attendancesystem.employee.controller;

import com.nityam.attendancesystem.employee.dto.EmployeeResponse;
import com.nityam.attendancesystem.employee.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final EmployeeService employeeService;

    @GetMapping
    public ResponseEntity<EmployeeResponse> getProfile() {
        return ResponseEntity.ok(employeeService.getMyProfile());
    }
}
