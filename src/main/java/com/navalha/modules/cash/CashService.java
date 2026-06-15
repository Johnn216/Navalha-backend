package com.navalha.modules.cash;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.common.security.TenantContext;
import com.navalha.modules.cash.domain.CashSession;
import com.navalha.modules.cash.domain.Payment;
import com.navalha.modules.cash.dto.CashSessionDto;
import com.navalha.modules.cash.dto.PaymentDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

@Service
public class CashService {

    private final CashSessionRepository sessions;
    private final PaymentRepository payments;

    public CashService(CashSessionRepository sessions, PaymentRepository payments) {
        this.sessions = sessions;
        this.payments = payments;
    }

    @Transactional
    public CashSessionDto open(Map<String, Object> body) {
        String unitId = (String) body.get("unit_id");
        if (unitId == null) {
            throw ApiException.badRequest("UNIDADE_OBRIGATORIA", "unit_id é obrigatório.");
        }
        sessions.findFirstByUnitIdAndStatusOrderByOpenedAtDesc(unitId, "OPEN").ifPresent(s -> {
            throw ApiException.conflict("CAIXA_JA_ABERTO", "Já existe um caixa aberto nesta unidade.");
        });
        CashSession session = new CashSession();
        session.setId(Ids.newId("cash"));
        session.setTenantId(TenantContext.tenantId());
        session.setUnitId(unitId);
        session.setOpenedBy(TenantContext.userId());
        session.setOpeningFloatCents(asInt(body.get("opening_float_cents")));
        session.setStatus("OPEN");
        return CashSessionDto.from(sessions.save(session));
    }

    @Transactional(readOnly = true)
    public CashSessionDto current(String unitId) {
        return sessions.findFirstByUnitIdAndStatusOrderByOpenedAtDesc(unitId, "OPEN")
                .map(CashSessionDto::from)
                .orElseThrow(() -> ApiException.notFound("CAIXA_NAO_ENCONTRADO", "Nenhum caixa aberto nesta unidade."));
    }

    @Transactional
    public CashSessionDto close(String id, Map<String, Object> body) {
        CashSession session = sessions.findByIdAndTenantId(id, TenantContext.tenantId())
                .orElseThrow(() -> ApiException.notFound("CAIXA_NAO_ENCONTRADO", "Caixa não encontrado."));
        if (body != null && body.containsKey("counted_cents")) {
            session.setCountedCents(asInt(body.get("counted_cents")));
        }
        int collected = payments.findByCashSessionId(session.getId()).stream()
                .mapToInt(Payment::getAmountCents).sum();
        session.setExpectedCents(session.getOpeningFloatCents() + collected);
        session.setStatus("CLOSED");
        session.setClosedAt(OffsetDateTime.now());
        return CashSessionDto.from(sessions.save(session));
    }

    @Transactional
    public PaymentDto createPayment(Map<String, Object> body) {
        String unitId = (String) body.get("unit_id");
        String sessionId = (String) body.get("cash_session_id");
        if (sessionId == null && unitId != null) {
            sessionId = sessions.findFirstByUnitIdAndStatusOrderByOpenedAtDesc(unitId, "OPEN")
                    .map(CashSession::getId).orElse(null);
        }
        Payment p = new Payment();
        p.setId(Ids.newId("pay"));
        p.setTenantId(TenantContext.tenantId());
        p.setUnitId(unitId);
        p.setAppointmentId((String) body.get("appointment_id"));
        p.setCashSessionId(sessionId);
        p.setMethod((String) body.getOrDefault("method", "CASH"));
        p.setAmountCents(asInt(body.get("amount_cents")));
        if (body.get("change_cents") instanceof Number n) {
            p.setChangeCents(n.intValue());
        }
        p.setStatus("PAID");
        return PaymentDto.from(payments.save(p));
    }

    public Map<String, Object> pixIntent(Map<String, Object> body) {
        int amount = asInt(body.get("amount_cents"));
        String intentId = Ids.newId("pix");
        String qr = "00020126" + intentId + "5204000053039865802BR5909NAVALHA6009SAO PAULO62070503***6304"
                + String.format("%04d", amount % 10000);
        return Map.of("qr_code", qr, "intent_id", intentId);
    }

    private int asInt(Object value) {
        return value instanceof Number n ? n.intValue() : 0;
    }
}
