package com.nityam.attendancesystem.leave.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LeaveBalanceResponse {

    private int casualLeaveTotal = 12;
    private int casualLeaveUsed = 0;

    private int sickLeaveTotal = 10;
    private int sickLeaveUsed = 0;

    private int paidLeaveTotal = 15;
    private int paidLeaveUsed = 0;
}
