package com.navalha.modules.metrics;

import com.navalha.modules.appointments.domain.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface MetricsRepository extends JpaRepository<Appointment, String> {

    @Query(value = """
            SELECT
              COALESCE(SUM(CASE WHEN a.starts_at >= :from AND a.starts_at < :to
                                 AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
                            THEN a.total_cents END), 0),
              COALESCE(SUM(CASE WHEN a.starts_at >= :prevFrom AND a.starts_at < :from
                                 AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
                            THEN a.total_cents END), 0),
              COUNT(CASE WHEN a.starts_at >= :from AND a.starts_at < :to THEN 1 END),
              COUNT(CASE WHEN a.starts_at >= :from AND a.starts_at < :to
                          AND a.status = 'NO_SHOW' THEN 1 END),
              COALESCE(AVG(CASE WHEN a.starts_at >= :from AND a.starts_at < :to
                                AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
                           THEN a.total_cents END), 0)
            FROM appointments a
            WHERE a.unit_id = :unitId AND a.tenant_id = :tenantId
            """, nativeQuery = true)
    List<Object[]> overviewAggregates(
            @Param("tenantId") String tenantId,
            @Param("unitId") String unitId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to,
            @Param("prevFrom") OffsetDateTime prevFrom);

    @Query(value = """
            SELECT
              CAST(EXTRACT(YEAR FROM (a.starts_at AT TIME ZONE 'America/Sao_Paulo')) AS integer),
              CAST(EXTRACT(MONTH FROM (a.starts_at AT TIME ZONE 'America/Sao_Paulo')) AS integer),
              COALESCE(SUM(a.total_cents), 0)
            FROM appointments a
            WHERE a.unit_id = :unitId
              AND a.tenant_id = :tenantId
              AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
              AND a.starts_at >= :since
            GROUP BY
              EXTRACT(YEAR FROM (a.starts_at AT TIME ZONE 'America/Sao_Paulo')),
              EXTRACT(MONTH FROM (a.starts_at AT TIME ZONE 'America/Sao_Paulo'))
            ORDER BY 1, 2
            """, nativeQuery = true)
    List<Object[]> revenueSeriesByMonth(
            @Param("tenantId") String tenantId,
            @Param("unitId") String unitId,
            @Param("since") OffsetDateTime since);

    @Query(value = """
            SELECT
              CAST(DATE_TRUNC('week', a.starts_at AT TIME ZONE 'America/Sao_Paulo') AS date),
              COALESCE(SUM(a.total_cents), 0)
            FROM appointments a
            WHERE a.unit_id = :unitId
              AND a.tenant_id = :tenantId
              AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
              AND a.starts_at >= :since
            GROUP BY DATE_TRUNC('week', a.starts_at AT TIME ZONE 'America/Sao_Paulo')
            ORDER BY 1
            """, nativeQuery = true)
    List<Object[]> revenueSeriesByWeek(
            @Param("tenantId") String tenantId,
            @Param("unitId") String unitId,
            @Param("since") OffsetDateTime since);

    @Query(value = """
            SELECT
              CAST((a.starts_at AT TIME ZONE 'America/Sao_Paulo') AS date),
              COALESCE(SUM(a.total_cents), 0)
            FROM appointments a
            WHERE a.unit_id = :unitId
              AND a.tenant_id = :tenantId
              AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
              AND a.starts_at >= :since
            GROUP BY CAST((a.starts_at AT TIME ZONE 'America/Sao_Paulo') AS date)
            ORDER BY 1
            """, nativeQuery = true)
    List<Object[]> revenueSeriesByDay(
            @Param("tenantId") String tenantId,
            @Param("unitId") String unitId,
            @Param("since") OffsetDateTime since);

    @Query(value = """
            SELECT
              bp.id,
              bp.display_name,
              COALESCE(SUM(a.total_cents), 0),
              COUNT(a.id),
              ROUND(
                100.0 * COUNT(a.id) FILTER (WHERE a.status NOT IN ('CANCELED','NO_SHOW'))
                / GREATEST(COUNT(a.id), 1)
              )
            FROM barber_profiles bp
            LEFT JOIN appointments a ON a.barber_id = bp.id
              AND a.unit_id = :unitId
              AND a.tenant_id = :tenantId
              AND a.starts_at >= :from
              AND a.starts_at < :to
              AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
            WHERE bp.unit_id = :unitId AND bp.tenant_id = :tenantId
            GROUP BY bp.id, bp.display_name
            ORDER BY 3 DESC
            """, nativeQuery = true)
    List<Object[]> barberRankingForPeriod(
            @Param("tenantId") String tenantId,
            @Param("unitId") String unitId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);

    @Query(value = """
            SELECT
              bp.id,
              COALESCE(SUM(a.total_cents), 0)
            FROM barber_profiles bp
            LEFT JOIN appointments a ON a.barber_id = bp.id
              AND a.unit_id = :unitId
              AND a.tenant_id = :tenantId
              AND a.starts_at >= :from
              AND a.starts_at < :to
              AND a.status IN ('DONE','PAID','IN_SERVICE','CONFIRMED')
            WHERE bp.unit_id = :unitId AND bp.tenant_id = :tenantId
            GROUP BY bp.id
            """, nativeQuery = true)
    List<Object[]> barberRevenueForPeriod(
            @Param("tenantId") String tenantId,
            @Param("unitId") String unitId,
            @Param("from") OffsetDateTime from,
            @Param("to") OffsetDateTime to);
}
