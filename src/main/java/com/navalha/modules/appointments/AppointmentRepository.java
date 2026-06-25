package com.navalha.modules.appointments;

import com.navalha.modules.appointments.domain.Appointment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, String> {

    Optional<Appointment> findByIdAndTenantId(String id, String tenantId);

    List<Appointment> findByBarberIdAndStartsAtBetween(String barberId, OffsetDateTime from, OffsetDateTime to);

    List<Appointment> findByUnitId(String unitId);

    List<Appointment> findByClientIdOrderByStartsAtDesc(String clientId);

    long countByUnitId(String unitId);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.tenantId = :tenantId
              AND a.unitId = :unitId
              AND (:barberId IS NULL OR a.barberId = :barberId)
              AND (:status IS NULL OR a.status = :status)
              AND (:from IS NULL OR a.startsAt >= :from)
              AND (:to IS NULL OR a.startsAt < :to)
            ORDER BY a.startsAt ASC
            """)
    Page<Appointment> search(@Param("tenantId") String tenantId,
                            @Param("unitId") String unitId,
                            @Param("barberId") String barberId,
                            @Param("status") String status,
                            @Param("from") OffsetDateTime from,
                            @Param("to") OffsetDateTime to,
                            Pageable pageable);

    @Query("""
            SELECT a FROM Appointment a
            WHERE a.tenantId = :tenantId
              AND a.unitId = :unitId
              AND (:barberId IS NULL OR a.barberId = :barberId)
              AND (:status IS NULL OR a.status = :status)
              AND a.startsAt >= :from
              AND a.startsAt < :to
            ORDER BY a.startsAt ASC
            """)
    Page<Appointment> searchWithDate(@Param("tenantId") String tenantId,
                                     @Param("unitId") String unitId,
                                     @Param("barberId") String barberId,
                                     @Param("status") String status,
                                     @Param("from") OffsetDateTime from,
                                     @Param("to") OffsetDateTime to,
                                     Pageable pageable);
}
