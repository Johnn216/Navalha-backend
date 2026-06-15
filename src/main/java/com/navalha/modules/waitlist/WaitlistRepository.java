package com.navalha.modules.waitlist;

import com.navalha.modules.waitlist.domain.WaitlistEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WaitlistRepository extends JpaRepository<WaitlistEntry, String> {

    List<WaitlistEntry> findByUnitIdOrderByCreatedAtAsc(String unitId);
}
