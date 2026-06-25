package com.navalha.modules.metrics;

import com.navalha.common.api.ApiException;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.metrics.dto.BarberRankDto;
import com.navalha.modules.metrics.dto.OverviewDto;
import com.navalha.modules.metrics.dto.RevenuePointDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MetricsService {

    private static final ZoneId SP = ZoneId.of("America/Sao_Paulo");
    private static final String[] MONTH_LABELS = {
            "Jan", "Fev", "Mar", "Abr", "Mai", "Jun",
            "Jul", "Ago", "Set", "Out", "Nov", "Dez"
    };

    private final MetricsRepository metrics;

    public MetricsService(MetricsRepository metrics) {
        this.metrics = metrics;
    }

    @Transactional(readOnly = true)
    public OverviewDto overview(String unitId, String period) {
        String tenantId = TenantContext.tenantId();
        PeriodWindow window = resolveOverviewWindow(period);
        List<Object[]> rows = metrics.overviewAggregates(
                tenantId, unitId, window.from(), window.to(), window.prevFrom());

        if (rows.isEmpty()) {
            return new OverviewDto(0, 0, 0, 0, 0.0);
        }

        Object[] row = rows.get(0);
        long revenueCents = numberLong(row[0]);
        long prevRevenue = numberLong(row[1]);
        long totalCount = numberLong(row[2]);
        long noshowCount = numberLong(row[3]);
        long avgTicketCents = Math.round(numberDouble(row[4]));

        int revenueDeltaPct = prevRevenue == 0
                ? 0
                : (int) Math.round(100.0 * (revenueCents - prevRevenue) / prevRevenue);

        int occupancyPct = totalCount == 0
                ? 0
                : (int) Math.round(100.0 * (totalCount - noshowCount) / totalCount);

        double noShowPct = totalCount == 0
                ? 0.0
                : Math.round(10.0 * 100.0 * noshowCount / totalCount) / 10.0;

        return new OverviewDto(revenueCents, revenueDeltaPct, occupancyPct, avgTicketCents, noShowPct);
    }

    @Transactional(readOnly = true)
    public List<RevenuePointDto> revenueSeries(String unitId, String granularity) {
        String tenantId = TenantContext.tenantId();
        OffsetDateTime now = OffsetDateTime.now(SP);

        return switch (granularity) {
            case "day" -> mapDaySeries(metrics.revenueSeriesByDay(
                    tenantId, unitId, now.minusDays(30)));
            case "week" -> mapWeekSeries(metrics.revenueSeriesByWeek(
                    tenantId, unitId, now.minusWeeks(8)));
            case "month" -> mapMonthSeries(metrics.revenueSeriesByMonth(
                    tenantId, unitId, now.minusMonths(12)));
            default -> throw ApiException.badRequest("PERIODO_INVALIDO",
                    "granularity deve ser day, week ou month.");
        };
    }

    @Transactional(readOnly = true)
    public List<BarberRankDto> barberRanking(String unitId, String period) {
        String tenantId = TenantContext.tenantId();
        YearMonth month = parseYearMonth(period);
        PeriodWindow current = monthWindow(month);
        PeriodWindow previous = monthWindow(month.minusMonths(1));

        List<Object[]> currentRows = metrics.barberRankingForPeriod(
                tenantId, unitId, current.from(), current.to());
        Map<String, Long> prevRevenue = toRevenueMap(metrics.barberRevenueForPeriod(
                tenantId, unitId, previous.from(), previous.to()));

        return currentRows.stream()
                .map(row -> {
                    String barberId = (String) row[0];
                    String displayName = (String) row[1];
                    long revenueCents = numberLong(row[2]);
                    long cuts = numberLong(row[3]);
                    int occupancyPct = (int) Math.round(numberDouble(row[4]));
                    long prevRev = prevRevenue.getOrDefault(barberId, 0L);
                    int deltaPct = prevRev == 0
                            ? 0
                            : (int) Math.round(100.0 * (revenueCents - prevRev) / prevRev);
                    return new BarberRankDto(barberId, displayName, revenueCents, cuts, occupancyPct, deltaPct);
                })
                .toList();
    }

    private List<RevenuePointDto> mapMonthSeries(List<Object[]> rows) {
        return rows.stream()
                .map(row -> {
                    int month = (int) numberLong(row[1]);
                    long valueCents = numberLong(row[2]);
                    String label = monthLabel(month);
                    return new RevenuePointDto(label, valueCents);
                })
                .toList();
    }

    private List<RevenuePointDto> mapWeekSeries(List<Object[]> rows) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
        return rows.stream()
                .map(row -> {
                    LocalDate weekStart = toLocalDate(row[0]);
                    long valueCents = numberLong(row[1]);
                    return new RevenuePointDto(weekStart.format(fmt), valueCents);
                })
                .toList();
    }

    private List<RevenuePointDto> mapDaySeries(List<Object[]> rows) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM");
        return rows.stream()
                .map(row -> {
                    LocalDate day = toLocalDate(row[0]);
                    long valueCents = numberLong(row[1]);
                    return new RevenuePointDto(day.format(fmt), valueCents);
                })
                .toList();
    }

    private Map<String, Long> toRevenueMap(List<Object[]> rows) {
        Map<String, Long> map = new HashMap<>();
        for (Object[] row : rows) {
            map.put((String) row[0], numberLong(row[1]));
        }
        return map;
    }

    private PeriodWindow resolveOverviewWindow(String period) {
        OffsetDateTime now = OffsetDateTime.now(SP);
        LocalDate today = now.toLocalDate();

        return switch (period) {
            case "day" -> {
                LocalDate yesterday = today.minusDays(1);
                yield new PeriodWindow(
                        startOfDay(today),
                        startOfDay(today.plusDays(1)),
                        startOfDay(yesterday));
            }
            case "week" -> {
                OffsetDateTime to = now;
                OffsetDateTime from = now.minusDays(7);
                OffsetDateTime prevFrom = now.minusDays(14);
                yield new PeriodWindow(from, to, prevFrom);
            }
            case "month" -> {
                LocalDate firstOfMonth = today.withDayOfMonth(1);
                LocalDate firstOfPrevMonth = firstOfMonth.minusMonths(1);
                yield new PeriodWindow(
                        startOfDay(firstOfMonth),
                        startOfDay(today.plusDays(1)),
                        startOfDay(firstOfPrevMonth));
            }
            default -> throw ApiException.badRequest("PERIODO_INVALIDO",
                    "period deve ser day, week ou month.");
        };
    }

    private PeriodWindow monthWindow(YearMonth month) {
        LocalDate first = month.atDay(1);
        LocalDate next = month.plusMonths(1).atDay(1);
        return new PeriodWindow(startOfDay(first), startOfDay(next), null);
    }

    private YearMonth parseYearMonth(String period) {
        try {
            return YearMonth.parse(period);
        } catch (Exception ex) {
            throw ApiException.badRequest("PERIODO_INVALIDO",
                    "period deve estar no formato YYYY-MM.");
        }
    }

    private OffsetDateTime startOfDay(LocalDate date) {
        return date.atStartOfDay(SP).toOffsetDateTime();
    }

    private String monthLabel(int month) {
        if (month < 1 || month > 12) {
            return String.valueOf(month);
        }
        return MONTH_LABELS[month - 1];
    }

    private LocalDate toLocalDate(Object value) {
        if (value instanceof java.sql.Date sqlDate) {
            return sqlDate.toLocalDate();
        }
        if (value instanceof LocalDate localDate) {
            return localDate;
        }
        if (value instanceof java.util.Date utilDate) {
            return utilDate.toInstant().atZone(SP).toLocalDate();
        }
        return LocalDate.parse(value.toString());
    }

    private long numberLong(Object value) {
        if (value == null) {
            return 0L;
        }
        return ((Number) value).longValue();
    }

    private double numberDouble(Object value) {
        if (value == null) {
            return 0.0;
        }
        return ((Number) value).doubleValue();
    }

    private record PeriodWindow(OffsetDateTime from, OffsetDateTime to, OffsetDateTime prevFrom) {
    }
}
