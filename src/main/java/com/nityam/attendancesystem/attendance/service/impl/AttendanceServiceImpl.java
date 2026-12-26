package com.nityam.attendancesystem.attendance.service.impl;

import com.nityam.attendancesystem.attendance.dto.AttendanceResponse;
import com.nityam.attendancesystem.attendance.dto.AttendanceSessionDto;
import com.nityam.attendancesystem.attendance.dto.ClockInResponse;
import com.nityam.attendancesystem.attendance.dto.ClockOutResponse;
import com.nityam.attendancesystem.attendance.dto.TodayAttendanceResponse;
import com.nityam.attendancesystem.attendance.entity.Attendance;
import com.nityam.attendancesystem.attendance.entity.AttendanceSession;
import com.nityam.attendancesystem.attendance.repository.AttendanceRepository;
import com.nityam.attendancesystem.attendance.service.AttendanceService;
import com.nityam.attendancesystem.common.AttendanceStatus;
import com.nityam.attendancesystem.common.service.CurrentUserService;
import com.nityam.attendancesystem.employee.entity.Employee;
import com.nityam.attendancesystem.exception.AlreadyClockedInException;
import com.nityam.attendancesystem.exception.AlreadyClockedOutException;
import com.nityam.attendancesystem.exception.AttendanceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final CurrentUserService currentUserService;

    private static final Logger log =
            LoggerFactory.getLogger(AttendanceServiceImpl.class);

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository, CurrentUserService currentUserService) {
        this.attendanceRepository = attendanceRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional
    @Override
    public ClockInResponse clockIn() {
        Employee employee = currentUserService.getCurrentEmployee();
        LocalDateTime now = LocalDateTime.now();
        LocalDate today = now.toLocalDate();

        Attendance attendance = attendanceRepository
                .findByEmployeeAndAttendanceDate(employee, today)
                .orElseGet(() -> {
                    Attendance newAtt = new Attendance();
                    newAtt.setAttendanceDate(today);
                    newAtt.setEmployee(employee);
                    newAtt.setStatus(AttendanceStatus.NOT_STARTED);
                    newAtt.setWorkingMinutes(0);
                    return newAtt;
                });

        // Check if there is already an active session (clockOut == null)
        Optional<AttendanceSession> activeSession = attendance.getSessions().stream()
                .filter(s -> s.getClockOut() == null)
                .findFirst();

        if (activeSession.isPresent()) {
            log.warn("Employee {} attempted to clock in while active session exists.", employee.getEmployeeId());
            throw new AlreadyClockedInException("You are already clocked in.");
        }

        AttendanceSession newSession = new AttendanceSession();
        newSession.setAttendance(attendance);
        newSession.setClockIn(now);
        newSession.setClockOut(null);

        attendance.getSessions().add(newSession);
        if (attendance.getClockIn() == null) {
            attendance.setClockIn(now);
        }
        attendance.setStatus(AttendanceStatus.ACTIVE);

        Attendance savedAttendance = attendanceRepository.save(attendance);

        ClockInResponse clockInResponse = new ClockInResponse();
        clockInResponse.setMessage("Clock In Successful");
        clockInResponse.setClockIn(now);

        log.info("Employee {} clocked in successfully.", employee.getEmployeeId());
        return clockInResponse;
    }

    @Transactional
    @Override
    public ClockOutResponse clockOut() {
        Employee employee = currentUserService.getCurrentEmployee();
        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByEmployeeAndAttendanceDate(employee, today)
                .orElseThrow(() -> {
                    log.warn("Employee {} has no Attendance logs for today {}", employee.getEmployeeId(), today);
                    return new AttendanceNotFoundException("No attendance recorded for today.");
                });

        AttendanceSession activeSession = attendance.getSessions().stream()
                .filter(s -> s.getClockOut() == null)
                .findFirst()
                .orElseThrow(() -> {
                    log.warn("Employee {} attempted clock out without an active session on {}", employee.getEmployeeId(), today);
                    return new AlreadyClockedOutException("You are not currently clocked in.");
                });

        LocalDateTime now = LocalDateTime.now();
        activeSession.setClockOut(now);
        int sessionMins = (int) Duration.between(activeSession.getClockIn(), now).toMinutes();
        activeSession.setSessionMinutes(sessionMins);

        int totalMins = attendance.getSessions().stream()
                .mapToInt(s -> s.getSessionMinutes() != null ? s.getSessionMinutes() : 0)
                .sum();

        attendance.setClockOut(now);
        attendance.setWorkingMinutes(totalMins);
        attendance.setStatus(AttendanceStatus.COMPLETED);

        Attendance updated = attendanceRepository.save(attendance);

        ClockOutResponse response = new ClockOutResponse();
        response.setClockOut(now);
        response.setMessage("You are clocked out.");
        response.setWorkingMinutes(updated.getWorkingMinutes());

        log.info("Employee {} clocked out successfully. Total working minutes: {}", employee.getEmployeeId(), totalMins);
        return response;
    }

    @Override
    public List<AttendanceResponse> attendanceHistory() {
        Employee employee = currentUserService.getCurrentEmployee();
        List<Attendance> attendanceHistory = attendanceRepository.findByEmployeeOrderByAttendanceDateDesc(employee);
        List<AttendanceResponse> responses = new ArrayList<>();

        for (Attendance attendance : attendanceHistory) {
            AttendanceResponse response = new AttendanceResponse();
            response.setAttendanceDate(attendance.getAttendanceDate());
            response.setStatus(attendance.getStatus());
            response.setClockIn(attendance.getClockIn());
            response.setClockOut(attendance.getClockOut());
            response.setWorkingMinutes(attendance.getWorkingMinutes());
            response.setSessions(mapSessions(attendance.getSessions()));
            responses.add(response);
        }
        return responses;
    }

    @Override
    public TodayAttendanceResponse getTodayAttendance() {
        Employee employee = currentUserService.getCurrentEmployee();
        LocalDate today = LocalDate.now();

        Optional<Attendance> attendanceOptional = attendanceRepository
                .findByEmployeeAndAttendanceDate(employee, today);

        TodayAttendanceResponse response = new TodayAttendanceResponse();
        response.setAttendanceDate(today);

        if (attendanceOptional.isPresent()) {
            Attendance attendance = attendanceOptional.get();
            response.setClockIn(attendance.getClockIn());
            response.setClockOut(attendance.getClockOut());
            response.setWorkingMinutes(attendance.getWorkingMinutes());
            response.setStatus(attendance.getStatus());
            response.setSessions(mapSessions(attendance.getSessions()));
        } else {
            response.setClockIn(null);
            response.setClockOut(null);
            response.setWorkingMinutes(0);
            response.setStatus(AttendanceStatus.NOT_STARTED);
            response.setSessions(new ArrayList<>());
        }

        return response;
    }

    private List<AttendanceSessionDto> mapSessions(List<AttendanceSession> sessions) {
        if (sessions == null) return new ArrayList<>();
        return sessions.stream().map(s -> new AttendanceSessionDto(
                s.getId(),
                s.getClockIn(),
                s.getClockOut(),
                s.getSessionMinutes()
        )).collect(Collectors.toList());
    }
}
