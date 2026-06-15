package com.navalha.modules.onboarding.dto;

import com.navalha.modules.onboarding.domain.OnboardingState;

import java.util.List;

public record OnboardingDto(int currentStep, List<StepDto> steps) {

    public record StepDto(int n, boolean done, String title) {
    }

    public static OnboardingDto from(OnboardingState state) {
        List<StepDto> steps = state.getSteps().stream()
                .map(s -> new StepDto(s.getN(), s.isDone(), s.getTitle()))
                .toList();
        return new OnboardingDto(state.getCurrentStep(), steps);
    }
}
