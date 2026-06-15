package com.navalha.modules.team;

import com.navalha.modules.team.domain.WorkShift;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkShiftRepository extends JpaRepository<WorkShift, String> {

    List<WorkShift> findByBarberIdAndWeekday(String barberId, int weekday);
}
