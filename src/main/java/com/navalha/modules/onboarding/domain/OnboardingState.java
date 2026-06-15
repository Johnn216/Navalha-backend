package com.navalha.modules.onboarding.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "onboarding_state")
public class OnboardingState {

    @Id
    private String id;

    @Column(name = "tenant_id")
    private String tenantId;

    @Column(name = "current_step")
    private int currentStep = 1;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "steps")
    private List<Step> steps = new ArrayList<>();

    private boolean published;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at")
    private OffsetDateTime updatedAt;

    @Getter
    @Setter
    public static class Step {
        private int n;
        private boolean done;
        private String title;

        public Step() {
        }

        public Step(int n, boolean done, String title) {
            this.n = n;
            this.done = done;
            this.title = title;
        }
    }
}
