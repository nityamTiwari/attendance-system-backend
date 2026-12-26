package com.nityam.attendancesystem.leave.service;

import com.nityam.attendancesystem.leave.dto.ApplyLeaveRequest;
import com.nityam.attendancesystem.leave.dto.LeaveBalanceResponse;
import com.nityam.attendancesystem.leave.dto.LeaveResponse;

import java.util.List;

public interface LeaveService {

    LeaveResponse applyLeave(ApplyLeaveRequest request);
    List<LeaveResponse> getMyLeaves();
    LeaveBalanceResponse getLeaveBalance();
}
