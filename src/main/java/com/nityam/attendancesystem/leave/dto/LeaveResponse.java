package com.nityam.attendancesystem.leave.dto;

import com.nityam.attendancesystem.leave.entity.LeaveStatus;
import com.nityam.attendancesystem.leave.entity.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LeaveResponse {

    private Long id;
    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String reason;
    private LeaveStatus status;
    private int totalDays;
}
