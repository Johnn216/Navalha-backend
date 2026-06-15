package com.navalha.modules.team;

import com.navalha.modules.team.domain.TimeBlock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;

public interface TimeBlockRepository extends JpaRepository<TimeBlock, String> {

    List<TimeBlock> findByBarberIdAndStartsAtBetween(String barberId, OffsetDateTime from, OffsetDateTime to);

    List<TimeBlock> findByBarberId(String barberId);
}
