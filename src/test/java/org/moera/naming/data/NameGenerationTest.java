package org.moera.naming.data;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;

import org.junit.jupiter.api.Test;
import org.moera.lib.Rules;

class NameGenerationTest {

    @Test
    void enforcesNameLengthLimit() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            String name = "a".repeat(Rules.NAME_MAX_LENGTH);

            assertThat(validator.validate(new NameGeneration(name, 1))).isEmpty();
            assertThat(validator.validate(new NameGeneration(name + "a", 1)))
                    .extracting(violation -> violation.getPropertyPath().toString())
                    .containsExactly("name");
        }
    }

}
