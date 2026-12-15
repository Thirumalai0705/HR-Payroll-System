package com.hrpayroll.hrpayrollsystem.service;

import com.hrpayroll.hrpayrollsystem.entity.Attendance;
import com.hrpayroll.hrpayrollsystem.repository.AttendanceRepository;

import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public AttendanceService(AttendanceRepository attendanceRepository) {
        this.attendanceRepository = attendanceRepository;
    }

    public Attendance addAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public Attendance getAttendanceById(Integer id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance not found"));
    }

    public Attendance updateAttendance(Integer id, Attendance attendance) {
        Attendance existingAttendance = getAttendanceById(id);

        existingAttendance.setEmployeeId(attendance.getEmployeeId());
        existingAttendance.setAttendanceDate(attendance.getAttendanceDate());
        existingAttendance.setCheckIn(attendance.getCheckIn());
        existingAttendance.setCheckOut(attendance.getCheckOut());
        existingAttendance.setStatus(attendance.getStatus());

        return attendanceRepository.save(existingAttendance);
    }

    public void deleteAttendance(Integer id) {
        Attendance attendance = getAttendanceById(id);
        attendanceRepository.delete(attendance);
    }
}