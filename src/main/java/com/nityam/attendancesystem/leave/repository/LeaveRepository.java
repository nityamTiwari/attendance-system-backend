package com.nityam.attendancesystem.leave.repository;

import com.nityam.attendancesystem.employee.entity.Employee;
import com.nityam.attendancesystem.leave.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<LeaveRequest, Long> {

    List<LeaveRequest> findByEmployeeOrderByCreatedAtDesc(Employee employee);
}
