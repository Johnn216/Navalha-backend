package com.navalha.modules.metrics;

import com.navalha.modules.metrics.dto.BarberRankDto;
import com.navalha.modules.metrics.dto.OverviewDto;
import com.navalha.modules.metrics.dto.RevenuePointDto;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/metrics")
public class MetricsController {

    private final MetricsService metricsService;

    public MetricsController(MetricsService metricsService) {
        this.metricsService = metricsService;
    }

    @GetMapping("/overview")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public OverviewDto overview(
            @RequestParam(name = "unit_id") String unitId,
            @RequestParam(name = "period") String period) {
        return metricsService.overview(unitId, period);
    }

    @GetMapping("/revenue-series")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<RevenuePointDto> revenueSeries(
            @RequestParam(name = "unit_id") String unitId,
            @RequestParam(name = "granularity") String granularity) {
        return metricsService.revenueSeries(unitId, granularity);
    }

    @GetMapping("/barber-ranking")
    @PreAuthorize("hasAnyRole('OWNER','MANAGER')")
    public List<BarberRankDto> barberRanking(
            @RequestParam(name = "unit_id") String unitId,
            @RequestParam(name = "period") String period) {
        return metricsService.barberRanking(unitId, period);
    }
}
