package com.onclass.tecnologia.domain.exception;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class BusinessExceptionTest {

    @ParameterizedTest
    @EnumSource(TechnicalMessage.class)
    void exponeElTechnicalMessageYUsaSuMensaje(TechnicalMessage technicalMessage) {
        StepVerifier.create(Mono.error(new BusinessException(technicalMessage)))
                .expectErrorSatisfies(error -> {
                    assertThat(error)
                            .isInstanceOf(BusinessException.class)
                            .hasMessage(technicalMessage.getMessage());
                    assertThat(((BusinessException) error).getTechnicalMessage()).isSameAs(technicalMessage);
                })
                .verify();
    }
}
