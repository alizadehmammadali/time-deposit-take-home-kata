package org.ikigaidigital.adapter.in.web;

import org.ikigaidigital.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import static org.assertj.core.api.Assertions.assertThat;

/** The brief asks for exactly two endpoints; Swagger and health endpoints do not count. */
@SpringBootTest
@ActiveProfiles("test")
@Import(TestcontainersConfiguration.class)
class ApiSurfaceTest {

    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    @Test
    void exposesExactlyTwoEndpoints() {
        assertThat(handlerMapping.getHandlerMethods().entrySet())
                .filteredOn(entry -> entry.getValue().getBeanType().getPackageName().startsWith("org.ikigaidigital"))
                .extracting(entry -> entry.getKey().getMethodsCondition().getMethods()
                        + " " + entry.getKey().getPatternValues())
                .containsExactlyInAnyOrder(
                        "[GET] [/time-deposits]",
                        "[POST] [/time-deposits/balance-updates]");
    }
}
