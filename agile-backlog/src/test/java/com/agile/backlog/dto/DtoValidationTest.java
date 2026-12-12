package com.agile.backlog.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Verifie les contraintes de validation des DTO (Bean Validation). */
class DtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void userRequestValideEstAccepte() {
        assertThat(validator.validate(new UserRequest("Alice", "alice@example.com", "motdepasse1"))).isEmpty();
    }

    @Test
    void userRequestAvecEmailInvalideEstRefuse() {
        assertThat(validator.validate(new UserRequest("Alice", "pas-un-email", "motdepasse1"))).isNotEmpty();
    }

    @Test
    void projectRequestAvecDatesInverseesEstRefuse() {
        ProjectRequest request = new ProjectRequest(
                "Projet", null, LocalDate.of(2026, 5, 10), LocalDate.of(2026, 5, 1));

        assertThat(validator.validate(request)).hasSize(1);
    }

    @Test
    void projectRequestSansDatesEstAccepte() {
        assertThat(validator.validate(new ProjectRequest("Projet", null, null, null))).isEmpty();
    }

    @Test
    void userStoryRequestSansTitreEstRefuse() {
        UserStoryRequest request = new UserStoryRequest("", null, null, 3, 5, null, null, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }

    @Test
    void userStoryRequestAvecPointsNegatifsEstRefuse() {
        UserStoryRequest request = new UserStoryRequest("US", null, null, -1, 5, null, null, null);

        assertThat(validator.validate(request)).isNotEmpty();
    }
}
