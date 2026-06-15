package com.navalha.modules.team;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.team.domain.BarberProfile;
import com.navalha.modules.team.domain.TimeBlock;
import com.navalha.modules.team.domain.WorkShift;
import com.navalha.modules.team.dto.BarberDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class TeamService {

    private final BarberProfileRepository barbers;
    private final WorkShiftRepository shifts;
    private final TimeBlockRepository blocks;

    public TeamService(BarberProfileRepository barbers, WorkShiftRepository shifts, TimeBlockRepository blocks) {
        this.barbers = barbers;
        this.shifts = shifts;
        this.blocks = blocks;
    }

    @Transactional(readOnly = true)
    public List<BarberDto> list(String unitId) {
        String tenantId = TenantContext.tenantId();
        List<BarberProfile> result = unitId != null && !unitId.isBlank()
                ? barbers.findByUnitId(unitId)
                : barbers.findByTenantId(tenantId);
        return result.stream()
                .filter(b -> tenantId.equals(b.getTenantId()))
                .map(BarberDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BarberDto get(String id) {
        return BarberDto.from(load(id));
    }

    @Transactional
    public Map<String, Object> addShift(String barberId, Map<String, Object> body) {
        BarberProfile barber = load(barberId);
        WorkShift s = new WorkShift();
        s.setId(Ids.newId("shift"));
        s.setTenantId(barber.getTenantId());
        s.setBarberId(barberId);
        s.setUnitId(body.get("unit_id") != null ? (String) body.get("unit_id") : barber.getUnitId());
        s.setWeekday(asInt(body.get("weekday")));
        s.setStartTime(LocalTime.parse((String) body.getOrDefault("start", "09:00")));
        s.setEndTime(LocalTime.parse((String) body.getOrDefault("end", "18:00")));
        shifts.save(s);
        return Map.of("ok", true, "id", s.getId());
    }

    @Transactional
    public Map<String, Object> addBlock(String barberId, Map<String, Object> body) {
        BarberProfile barber = load(barberId);
        TimeBlock b = new TimeBlock();
        b.setId(Ids.newId("block"));
        b.setTenantId(barber.getTenantId());
        b.setBarberId(barberId);
        b.setStartsAt(OffsetDateTime.parse((String) body.get("starts_at")));
        b.setEndsAt(OffsetDateTime.parse((String) body.get("ends_at")));
        b.setReason((String) body.getOrDefault("reason", "OUTRO"));
        blocks.save(b);
        return Map.of("ok", true, "id", b.getId());
    }

    @Transactional
    public void deleteBlock(String barberId, String blockId) {
        load(barberId);
        blocks.deleteById(blockId);
    }

    private BarberProfile load(String id) {
        return barbers.findByIdAndTenantId(id, TenantContext.tenantId())
                .orElseThrow(() -> ApiException.notFound("BARBEIRO_NAO_ENCONTRADO", "Barbeiro não encontrado."));
    }

    private int asInt(Object value) {
        return value instanceof Number n ? n.intValue() : 0;
    }
}
