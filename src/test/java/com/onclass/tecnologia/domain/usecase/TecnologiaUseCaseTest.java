package com.onclass.tecnologia.domain.usecase;

import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.exception.BusinessException;
import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.domain.spi.TecnologiaPersistencePort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TecnologiaUseCaseTest {

    private static final String NOMBRE_VALIDO = "Java";
    private static final String DESCRIPCION_VALIDA = "Lenguaje de programación orientado a objetos";
    private static final long ID_GENERADO = 1L;

    @Mock
    private TecnologiaPersistencePort tecnologiaPersistencePort;

    private TecnologiaUseCase tecnologiaUseCase;

    @BeforeEach
    void setUp() {
        tecnologiaUseCase = new TecnologiaUseCase(tecnologiaPersistencePort);
    }

    @Test
    void registrarTecnologia_conDatosValidos_guardaYRetornaLaTecnologiaConId() {
        // Given
        Tecnologia tecnologia = tecnologia(NOMBRE_VALIDO, DESCRIPCION_VALIDA);
        simularNombreDisponibleYGuardadoExitoso();

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia))
                .assertNext(registrada -> {
                    assertThat(registrada.id()).isEqualTo(ID_GENERADO);
                    assertThat(registrada.nombre()).isEqualTo(NOMBRE_VALIDO);
                    assertThat(registrada.descripcion()).isEqualTo(DESCRIPCION_VALIDA);
                })
                .verifyComplete();
    }

    @Test
    void registrarTecnologia_conEspaciosAlrededor_guardaYVerificaDuplicadoConValoresRecortados() {
        // Given
        Tecnologia tecnologia = tecnologia("  " + NOMBRE_VALIDO + "  ", "  " + DESCRIPCION_VALIDA + "  ");
        simularNombreDisponibleYGuardadoExitoso();

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia))
                .expectNextCount(1)
                .verifyComplete();
        verify(tecnologiaPersistencePort).existsByNombre(NOMBRE_VALIDO);
        verify(tecnologiaPersistencePort).save(tecnologia(NOMBRE_VALIDO, DESCRIPCION_VALIDA));
    }

    @Test
    void registrarTecnologia_conNombreExistente_fallaConTecnologiaYaExisteYNoGuarda() {
        // Given
        when(tecnologiaPersistencePort.existsByNombre(NOMBRE_VALIDO)).thenReturn(Mono.just(true));

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia(NOMBRE_VALIDO, DESCRIPCION_VALIDA)))
                .expectErrorSatisfies(error -> assertError(error, TechnicalMessage.TECNOLOGIA_ALREADY_EXISTS))
                .verify();
        verify(tecnologiaPersistencePort, never()).save(any());
    }

    @Test
    void registrarTecnologia_cuandoLaPersistenciaFalla_propagaElError() {
        // Given
        IllegalStateException errorPersistencia = new IllegalStateException("conexión perdida");
        when(tecnologiaPersistencePort.existsByNombre(anyString())).thenReturn(Mono.just(false));
        when(tecnologiaPersistencePort.save(any())).thenReturn(Mono.error(errorPersistencia));

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia(NOMBRE_VALIDO, DESCRIPCION_VALIDA)))
                .expectErrorMatches(errorPersistencia::equals)
                .verify();
    }

    @Test
    void registrarTecnologia_conTecnologiaNula_fallaConSolicitudInvalida() {
        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(null))
                .expectErrorSatisfies(error -> assertError(error, TechnicalMessage.INVALID_REQUEST))
                .verify();
        verifyNoInteractions(tecnologiaPersistencePort);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrarTecnologia_conNombreNuloVacioOEnBlanco_fallaConNombreInvalido(String nombre) {
        verificarFallaSinTocarPersistencia(tecnologia(nombre, DESCRIPCION_VALIDA), TechnicalMessage.INVALID_NOMBRE);
    }

    @Test
    void registrarTecnologia_conNombreEnLongitudMaxima_registraLaTecnologia() {
        // Given
        String nombreLimite = texto(Tecnologia.LONGITUD_MAXIMA_NOMBRE);
        simularNombreDisponibleYGuardadoExitoso();

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia(nombreLimite, DESCRIPCION_VALIDA)))
                .assertNext(registrada -> assertThat(registrada.nombre()).isEqualTo(nombreLimite))
                .verifyComplete();
    }

    @Test
    void registrarTecnologia_conNombreQueSuperaLaLongitudMaxima_fallaConNombreInvalido() {
        String nombreLargo = texto(Tecnologia.LONGITUD_MAXIMA_NOMBRE + 1);
        verificarFallaSinTocarPersistencia(tecnologia(nombreLargo, DESCRIPCION_VALIDA), TechnicalMessage.INVALID_NOMBRE);
    }

    @Test
    void registrarTecnologia_conNombreEnLongitudMaximaMasEspacios_registraPorqueMideElValorRecortado() {
        // Given
        String nombreLimite = texto(Tecnologia.LONGITUD_MAXIMA_NOMBRE);
        simularNombreDisponibleYGuardadoExitoso();

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia(" " + nombreLimite + " ", DESCRIPCION_VALIDA)))
                .assertNext(registrada -> assertThat(registrada.nombre()).isEqualTo(nombreLimite))
                .verifyComplete();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void registrarTecnologia_conDescripcionNulaVaciaOEnBlanco_fallaConDescripcionInvalida(String descripcion) {
        verificarFallaSinTocarPersistencia(tecnologia(NOMBRE_VALIDO, descripcion), TechnicalMessage.INVALID_DESCRIPCION);
    }

    @Test
    void registrarTecnologia_conDescripcionEnLongitudMaxima_registraLaTecnologia() {
        // Given
        String descripcionLimite = texto(Tecnologia.LONGITUD_MAXIMA_DESCRIPCION);
        simularNombreDisponibleYGuardadoExitoso();

        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia(NOMBRE_VALIDO, descripcionLimite)))
                .assertNext(registrada -> assertThat(registrada.descripcion()).isEqualTo(descripcionLimite))
                .verifyComplete();
    }

    @Test
    void registrarTecnologia_conDescripcionQueSuperaLaLongitudMaxima_fallaConDescripcionInvalida() {
        String descripcionLarga = texto(Tecnologia.LONGITUD_MAXIMA_DESCRIPCION + 1);
        verificarFallaSinTocarPersistencia(tecnologia(NOMBRE_VALIDO, descripcionLarga), TechnicalMessage.INVALID_DESCRIPCION);
    }

    @Test
    void registrarTecnologia_conNombreYDescripcionInvalidos_reportaPrimeroElNombre() {
        verificarFallaSinTocarPersistencia(tecnologia(null, null), TechnicalMessage.INVALID_NOMBRE);
    }

    @Test
    void consultarTecnologiasPorIds_conIdsExistentes_retornaLasTecnologias() {
        // Given
        List<Long> ids = List.of(1L, 2L);
        Tecnologia java = new Tecnologia(1L, NOMBRE_VALIDO, DESCRIPCION_VALIDA);
        Tecnologia python = new Tecnologia(2L, "Python", DESCRIPCION_VALIDA);
        when(tecnologiaPersistencePort.findAllByIds(ids)).thenReturn(Flux.just(java, python));

        // When / Then
        StepVerifier.create(tecnologiaUseCase.consultarTecnologiasPorIds(ids))
                .expectNext(java, python)
                .verifyComplete();
    }

    @Test
    void consultarTecnologiasPorIds_sinCoincidencias_completaVacio() {
        // Given
        List<Long> ids = List.of(99L);
        when(tecnologiaPersistencePort.findAllByIds(ids)).thenReturn(Flux.empty());

        // When / Then
        StepVerifier.create(tecnologiaUseCase.consultarTecnologiasPorIds(ids))
                .verifyComplete();
    }

    @ParameterizedTest
    @NullAndEmptySource
    void consultarTecnologiasPorIds_conIdsNulosOVacios_fallaConIdsInvalidos(List<Long> ids) {
        // When / Then
        StepVerifier.create(tecnologiaUseCase.consultarTecnologiasPorIds(ids))
                .expectErrorSatisfies(error -> assertError(error, TechnicalMessage.INVALID_IDS))
                .verify();
        verifyNoInteractions(tecnologiaPersistencePort);
    }

    @Test
    void consultarTecnologiasPorIds_cuandoLaPersistenciaFalla_propagaElError() {
        // Given
        List<Long> ids = List.of(1L);
        IllegalStateException errorPersistencia = new IllegalStateException("conexión perdida");
        when(tecnologiaPersistencePort.findAllByIds(ids)).thenReturn(Flux.error(errorPersistencia));

        // When / Then
        StepVerifier.create(tecnologiaUseCase.consultarTecnologiasPorIds(ids))
                .expectErrorMatches(errorPersistencia::equals)
                .verify();
    }

    @Test
    void eliminarTecnologiasPorIds_conIds_delegaEnLaPersistenciaYCompleta() {
        // Given
        List<Long> ids = List.of(1L, 2L);
        when(tecnologiaPersistencePort.deleteAllByIds(ids)).thenReturn(Mono.empty());

        // When / Then
        StepVerifier.create(tecnologiaUseCase.eliminarTecnologiasPorIds(ids))
                .verifyComplete();
        verify(tecnologiaPersistencePort).deleteAllByIds(ids);
    }

    @ParameterizedTest
    @NullAndEmptySource
    void eliminarTecnologiasPorIds_conIdsNulosOVacios_fallaConIdsInvalidos(List<Long> ids) {
        // When / Then
        StepVerifier.create(tecnologiaUseCase.eliminarTecnologiasPorIds(ids))
                .expectErrorSatisfies(error -> assertError(error, TechnicalMessage.INVALID_IDS))
                .verify();
        verifyNoInteractions(tecnologiaPersistencePort);
    }

    @Test
    void eliminarTecnologiasPorIds_cuandoLaPersistenciaFalla_propagaElError() {
        // Given
        List<Long> ids = List.of(1L);
        IllegalStateException errorPersistencia = new IllegalStateException("conexión perdida");
        when(tecnologiaPersistencePort.deleteAllByIds(ids)).thenReturn(Mono.error(errorPersistencia));

        // When / Then
        StepVerifier.create(tecnologiaUseCase.eliminarTecnologiasPorIds(ids))
                .expectErrorMatches(errorPersistencia::equals)
                .verify();
    }

    private void verificarFallaSinTocarPersistencia(Tecnologia tecnologia, TechnicalMessage esperado) {
        // When / Then
        StepVerifier.create(tecnologiaUseCase.registrarTecnologia(tecnologia))
                .expectErrorSatisfies(error -> assertError(error, esperado))
                .verify();
        verifyNoInteractions(tecnologiaPersistencePort);
    }

    private void simularNombreDisponibleYGuardadoExitoso() {
        when(tecnologiaPersistencePort.existsByNombre(anyString())).thenReturn(Mono.just(false));
        when(tecnologiaPersistencePort.save(any()))
                .thenAnswer(invocacion -> Mono.just(invocacion.<Tecnologia>getArgument(0)
                        .toBuilder()
                        .id(ID_GENERADO)
                        .build()));
    }

    private static void assertError(Throwable error, TechnicalMessage esperado) {
        assertThat(error).isInstanceOf(BusinessException.class);
        assertThat(((BusinessException) error).getTechnicalMessage()).isEqualTo(esperado);
    }

    private static Tecnologia tecnologia(String nombre, String descripcion) {
        return Tecnologia.builder().nombre(nombre).descripcion(descripcion).build();
    }

    private static String texto(int longitud) {
        return "a".repeat(longitud);
    }
}
