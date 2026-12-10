package org.openapitools.codegen.smals;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.openapitools.codegen.java.assertions.JavaFileAssert;
import org.openapitools.codegen.java.assertions.MethodAssert;
import org.openapitools.codegen.smals.utils.SmalsCodegenTestUtils.Generator;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.openapitools.codegen.smals.utils.SmalsCodegenTestUtils.generateFromContract;

public class GenerateSpringRequestParameterAnnotationsTest {

    @ParameterizedTest
    @EnumSource(value = Generator.class, names = {"SPRING_BOOT", "SPRING_HTTP_INTERFACE"})
    public void multipartPropertiesUseRequestPart(Generator generator) throws IOException {
        MethodAssert method = generateApi(generator).assertMethod("uploadMyObject");

        List<String> properties = List.of(
                "myObject", "myFile", "myString", "myByte", "myPassword", "myDate", "myDateTime",
                "myUuid", "myBoolean", "myInteger", "myInt32", "myInt64", "myNumber", "myFloat",
                "myDouble", "myArray", "myStringMap", "myObjectMap", "myFreeFormMap");

        for (String name : properties) {
            method.assertParameter(name).assertParameterAnnotations()
                    .containsWithNameAndAttributes("RequestPart", Map.of(
                            "value", "\"" + name + "\"",
                            "required", Boolean.toString(name.equals("myString"))))
                    .doesNotContainWithName("RequestParam");
        }

    }

    @ParameterizedTest
    @EnumSource(value = Generator.class, names = {"SPRING_BOOT", "SPRING_HTTP_INTERFACE"})
    public void queryParameterOnMultipartOperationUsesRequestParam(Generator generator) throws IOException {
        generateApi(generator).assertMethod("uploadMyObject").assertParameter("queryValue").assertParameterAnnotations()
                .containsWithName("RequestParam")
                .doesNotContainWithName("RequestPart");
    }

    @ParameterizedTest
    @EnumSource(value = Generator.class, names = {"SPRING_BOOT", "SPRING_HTTP_INTERFACE"})
    public void urlEncodedFormParameterUsesRequestParam(Generator generator) throws IOException {
        generateApi(generator).assertMethod("submitForm").assertParameter("formValue").assertParameterAnnotations()
                .containsWithName("RequestParam")
                .doesNotContainWithName("RequestPart");
    }

    private JavaFileAssert generateApi(Generator generator) throws IOException {
        Map<String, File> files = generateFromContract(
                "src/test/resources/3_0/smals/generateSpringRequestParameterAnnotations.yaml",
                generator, Map.of("interfaceOnly", true, "useTags", true));
        return JavaFileAssert.assertThat(files.get("MyObjectsApi.java"));
    }
}
