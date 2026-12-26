package com.nityam.attendancesystem.leave.service.impl;

import com.nityam.attendancesystem.common.service.CurrentUserService;
import com.nityam.attendancesystem.employee.entity.Employee;
import com.nityam.attendancesystem.leave.dto.ApplyLeaveRequest;
import com.nityam.attendancesystem.leave.dto.LeaveBalanceResponse;
import com.nityam.attendancesystem.leave.dto.LeaveResponse;
import com.nityam.attendancesystem.leave.entity.LeaveRequest;
import com.nityam.attendancesystem.leave.entity.LeaveStatus;
import com.nityam.attendancesystem.leave.entity.LeaveType;
import com.nityam.attendancesystem.leave.repository.LeaveRepository;
import com.nityam.attendancesystem.leave.service.LeaveService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRepository leaveRepository;
    private final CurrentUserService currentUserService;

    public LeaveServiceImpl(LeaveRepository leaveRepository, CurrentUserService currentUserService) {
        this.leaveRepository = leaveRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    @Override
    public LeaveResponse applyLeave(ApplyLeaveRequest request) {
        Employee employee = currentUserService.getCurrentEmployee();

        LeaveRequest leave = new LeaveRequest();
        leave.setEmployee(employee);
        leave.setLeaveType(request.getLeaveType());
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setStatus(LeaveStatus.PENDING);

        LeaveRequest saved = leaveRepository.save(leave);
        return mapToResponse(saved);
    }

    @Override
    public List<LeaveResponse> getMyLeaves() {
        Employee employee = currentUserService.getCurrentEmployee();
        List<LeaveRequest> list = leaveRepository.findByEmployeeOrderByCreatedAtDesc(employee);
        List<LeaveResponse> responses = new ArrayList<>();
        for (LeaveRequest req : list) {
            responses.add(mapToResponse(req));
        }
        return responses;
    }

    @Override
    public LeaveBalanceResponse getLeaveBalance() {
        Employee employee = currentUserService.getCurrentEmployee();
        List<LeaveRequest> approved = leaveRepository.findByEmployeeOrderByCreatedAtDesc(employee)
                .stream()
                .filter(l -> l.getStatus() == LeaveStatus.APPROVED)
                .toList();

        int casualUsed = 0;
        int sickUsed = 0;
        int paidUsed = 0;

        for (LeaveRequest req : approved) {
            int days = (int) ChronoUnit.DAYS.between(req.getStartDate(), req.getEndDate()) + 1;
            if (req.getLeaveType() == LeaveType.CASUAL) casualUsed += days;
            else if (req.getLeaveType() == LeaveType.SICK) sickUsed += days;
            else if (req.getLeaveType() == LeaveType.PAID) paidUsed += days;
        }

        LeaveBalanceResponse balance = new LeaveBalanceResponse();
        balance.setCasualLeaveUsed(casualUsed);
        balance.setSickLeaveUsed(sickUsed);
        balance.setPaidLeaveUsed(paidUsed);
        return balance;
    }

    private LeaveResponse mapToResponse(LeaveRequest request) {
        int days = (int) ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;
        return new LeaveResponse(
                request.getId(),
                request.getLeaveType(),
                request.getStartDate(),
                request.getEndDate(),
                request.getReason(),
                request.getStatus(),
                days
        );
    }
}
