
package com.hrpayroll.hrpayrollsystem.repository;

import com.hrpayroll.hrpayrollsystem.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDate;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {

    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(
            Integer employeeId,
            LocalDate startDate,
            LocalDate endDate
    );

}
