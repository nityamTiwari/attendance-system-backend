package com.nityam.attendancesystem.employee.dto;

import com.nityam.attendancesystem.common.Gender;
import com.nityam.attendancesystem.common.Role;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeResponse {
    private Long id;
    private String employeeId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String dob;
    private Gender gender;
    private Role role;
}
