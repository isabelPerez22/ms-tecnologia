package com.onclass.tecnologia.infrastructure.adapters.persistence.adapter;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.adapters.persistence.entity.TecnologiaEntity;
import com.onclass.tecnologia.infrastructure.adapters.persistence.mapper.TecnologiaEntityMapper;
import com.onclass.tecnologia.infrastructure.adapters.persistence.repository.TecnologiaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TecnologiaPersistenceAdapterTest {

    private static final String NOMBRE = "Java";
    private static final String DESCRIPCION = "Lenguaje de programación";

    @Mock
    private TecnologiaRepository tecnologiaRepository;

    private TecnologiaPersistenceAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new TecnologiaPersistenceAdapter(tecnologiaRepository, new TecnologiaEntityMapper());
    }

    @Test
    void save_conTecnologiaNueva_guardaLaEntidadYRetornaElModeloConId() {
        // Given
        Tecnologia tecnologia = Tecnologia.builder().nombre(NOMBRE).descripcion(DESCRIPCION).build();
        when(tecnologiaRepository.save(new TecnologiaEntity(null, NOMBRE, DESCRIPCION)))
                .thenReturn(Mono.just(new TecnologiaEntity(1L, NOMBRE, DESCRIPCION)));

        // When / Then
        StepVerifier.create(adapter.save(tecnologia))
                .expectNext(new Tecnologia(1L, NOMBRE, DESCRIPCION))
                .verifyComplete();
    }

    @Test
    void save_cuandoLaBaseDeDatosDetectaLlaveDuplicada_fallaConTecnologiaYaExiste() {
        // Given
        when(tecnologiaRepository.save(any())).thenReturn(Mono.error(new DuplicateKeyException("uk_tecnologias_nombre")));

        // When / Then
        StepVerifier.create(adapter.save(Tecnologia.builder().nombre(NOMBRE).descripcion(DESCRIPCION).build()))
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(BusinessException.class);
                    assertThat(((BusinessException) error).getTechnicalMessage())
                            .isEqualTo(TechnicalMessage.TECNOLOGIA_ALREADY_EXISTS);
                })
                .verify();
    }

    @Test
    void save_cuandoOcurreOtroErrorDeIntegridad_loPropagaSinTraducir() {
        // Given
        DataIntegrityViolationException errorIntegridad = new DataIntegrityViolationException("not null");
        when(tecnologiaRepository.save(any())).thenReturn(Mono.error(errorIntegridad));

        // When / Then
        StepVerifier.create(adapter.save(Tecnologia.builder().nombre(NOMBRE).descripcion(DESCRIPCION).build()))
                .expectErrorMatches(errorIntegridad::equals)
                .verify();
    }

    @Test
    void existsByNombre_delegaEnLaConsultaQueIgnoraMayusculas() {
        // Given
        when(tecnologiaRepository.existsByNombreIgnoreCase(NOMBRE)).thenReturn(Mono.just(true));

        // When / Then
        StepVerifier.create(adapter.existsByNombre(NOMBRE))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void findAllByIds_conIdsExistentes_retornaLosModelos() {
        // Given
        List<Long> ids = List.of(1L, 2L);
        when(tecnologiaRepository.findAllById(ids)).thenReturn(Flux.just(
                new TecnologiaEntity(1L, NOMBRE, DESCRIPCION),
                new TecnologiaEntity(2L, "Python", DESCRIPCION)));

        // When / Then
        StepVerifier.create(adapter.findAllByIds(ids))
                .expectNext(new Tecnologia(1L, NOMBRE, DESCRIPCION), new Tecnologia(2L, "Python", DESCRIPCION))
                .verifyComplete();
    }

    @Test
    void findAllByIds_sinCoincidencias_completaVacio() {
        // Given
        List<Long> ids = List.of(99L);
        when(tecnologiaRepository.findAllById(ids)).thenReturn(Flux.empty());

        // When / Then
        StepVerifier.create(adapter.findAllByIds(ids))
                .verifyComplete();
    }

    @Test
    void findAllByIds_cuandoLaBaseDeDatosFalla_propagaElError() {
        // Given
        List<Long> ids = List.of(1L);
        IllegalStateException errorBaseDeDatos = new IllegalStateException("conexión perdida");
        when(tecnologiaRepository.findAllById(ids)).thenReturn(Flux.error(errorBaseDeDatos));

        // When / Then
        StepVerifier.create(adapter.findAllByIds(ids))
                .expectErrorMatches(errorBaseDeDatos::equals)
                .verify();
    }

    @Test
    void deleteAllByIds_conIds_eliminaTodosEnUnaSolaLlamada() {
        // Given
        List<Long> ids = List.of(1L, 2L);
        when(tecnologiaRepository.deleteAllById(ids)).thenReturn(Mono.empty());

        // When / Then
        StepVerifier.create(adapter.deleteAllByIds(ids))
                .verifyComplete();
        verify(tecnologiaRepository).deleteAllById(ids);
        verifyNoMoreInteractions(tecnologiaRepository);
    }

    @Test
    void deleteAllByIds_cuandoLaBaseDeDatosFalla_propagaElError() {
        // Given
        List<Long> ids = List.of(1L);
        IllegalStateException errorBaseDeDatos = new IllegalStateException("conexión perdida");
        when(tecnologiaRepository.deleteAllById(ids)).thenReturn(Mono.error(errorBaseDeDatos));

        // When / Then
        StepVerifier.create(adapter.deleteAllByIds(ids))
                .expectErrorMatches(errorBaseDeDatos::equals)
                .verify();
    }
}
