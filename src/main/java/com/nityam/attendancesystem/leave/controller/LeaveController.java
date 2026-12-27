package com.nityam.attendancesystem.leave.controller;

import com.nityam.attendancesystem.leave.dto.ApplyLeaveRequest;
import com.nityam.attendancesystem.leave.dto.LeaveBalanceResponse;
import com.nityam.attendancesystem.leave.dto.LeaveResponse;
import com.nityam.attendancesystem.leave.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/v1/leaves")
@RequiredArgsConstructor
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping("/apply")
    public ResponseEntity<LeaveResponse> applyLeave(@RequestBody ApplyLeaveRequest request) {
        return ResponseEntity.ok(leaveService.applyLeave(request));
    }

    @GetMapping("/my-leaves")
    public ResponseEntity<List<LeaveResponse>> getMyLeaves() {
        return ResponseEntity.ok(leaveService.getMyLeaves());
    }

    @GetMapping("/balance")
    public ResponseEntity<LeaveBalanceResponse> getLeaveBalance() {
        return ResponseEntity.ok(leaveService.getLeaveBalance());
    }
}
