package com.navalha.modules.onboarding;

import com.navalha.common.Ids;
import com.navalha.common.api.ApiException;
import com.navalha.modules.onboarding.domain.OnboardingState;
import com.navalha.modules.onboarding.domain.OnboardingState.Step;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class OnboardingService {

    private static final List<String> STEP_TITLES = List.of(
            "Dados da barbearia",
            "Equipe",
            "Serviços",
            "Horários",
            "Integrações",
            "Publicar");

    private final OnboardingRepository repo;

    public OnboardingService(OnboardingRepository repo) {
        this.repo = repo;
    }

    @Transactional
    public OnboardingState createDefault(String tenantId) {
        OnboardingState state = new OnboardingState();
        state.setId(Ids.newId("onb"));
        state.setTenantId(tenantId);
        state.setCurrentStep(1);
        state.setSteps(defaultSteps(0));
        state.setUpdatedAt(OffsetDateTime.now());
        return repo.save(state);
    }

    @Transactional(readOnly = true)
    public OnboardingState get(String tenantId) {
        return repo.findByTenantId(tenantId)
                .orElseGet(() -> createDefault(tenantId));
    }

    @Transactional
    public OnboardingState completeStep(String tenantId, int n) {
        OnboardingState state = get(tenantId);
        if (n < 1 || n > STEP_TITLES.size()) {
            throw ApiException.badRequest("PASSO_INVALIDO", "Passo de onboarding inválido.");
        }
        state.getSteps().stream().filter(s -> s.getN() == n).forEach(s -> s.setDone(true));
        state.setCurrentStep(Math.min(n + 1, STEP_TITLES.size()));
        state.setUpdatedAt(OffsetDateTime.now());
        return repo.save(state);
    }

    @Transactional
    public OnboardingState publish(String tenantId) {
        OnboardingState state = get(tenantId);
        state.getSteps().forEach(s -> s.setDone(true));
        state.setCurrentStep(STEP_TITLES.size());
        state.setPublished(true);
        state.setUpdatedAt(OffsetDateTime.now());
        return repo.save(state);
    }

    private List<Step> defaultSteps(int doneUpTo) {
        return java.util.stream.IntStream.rangeClosed(1, STEP_TITLES.size())
                .mapToObj(i -> new Step(i, i <= doneUpTo, STEP_TITLES.get(i - 1)))
                .toList();
    }

    public List<Step> seedSteps(int doneUpTo) {
        return defaultSteps(doneUpTo);
    }
}
