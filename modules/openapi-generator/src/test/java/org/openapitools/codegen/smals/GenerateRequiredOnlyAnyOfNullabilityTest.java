package org.openapitools.codegen.smals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.openapitools.codegen.java.assertions.JavaFileAssert;
import org.openapitools.codegen.smals.utils.SmalsCodegenTestUtils.Generator;

import java.io.File;
import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.openapitools.codegen.smals.utils.SmalsCodegenTestUtils.generateFromContract;

public class GenerateRequiredOnlyAnyOfNullabilityTest {

    private static final String CONTRACT = "src/test/resources/3_0/smals/requiredOnlyAnyOf.yaml";

    @DisplayName("Required-only anyOf branches do not make referenced objects nullable")
    @ParameterizedTest
    @EnumSource(value = Generator.class, names = {"SPRING_BOOT", "SPRING_HTTP_INTERFACE"})
    public void shouldNotWrapNonNullableReferences(Generator generator) throws IOException {
        Map<String, File> files = generateFromContract(CONTRACT, generator,
                Map.of("openApiNullable", true, "useBeanValidation", false));
        JavaFileAssert model = JavaFileAssert.assertThat(files.get("OptionalReferences.java"));

        assertAll(
                () -> model.assertProperty("stringChoices").withType("RequiredOnlyStringChoices"),
                () -> model.assertProperty("nestedChoices").withType("RequiredOnlyNestedChoices"),
                () -> model.assertProperty("nullableString").withType("JsonNullable<String>"));
    }

    @DisplayName("Disabling openApiNullable avoids JsonNullable wrappers")
    @ParameterizedTest
    @EnumSource(value = Generator.class, names = {"SPRING_BOOT", "SPRING_HTTP_INTERFACE"})
    public void shouldDisableNullableWrappers(Generator generator) throws IOException {
        Map<String, File> files = generateFromContract(CONTRACT, generator,
                Map.of("openApiNullable", false, "useBeanValidation", false));
        JavaFileAssert model = JavaFileAssert.assertThat(files.get("OptionalReferences.java"));

        assertAll(
                () -> model.assertProperty("stringChoices").withType("RequiredOnlyStringChoices"),
                () -> model.assertProperty("nestedChoices").withType("RequiredOnlyNestedChoices"),
                () -> model.assertProperty("nullableString").withType("String"));
    }
}
