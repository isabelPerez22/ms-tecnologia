package com.onclass.tecnologia.infrastructure.entrypoints.router;

import com.onclass.tecnologia.TestcontainersConfiguration;
import com.onclass.tecnologia.domain.enums.TechnicalMessage;
import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.adapters.persistence.entity.TecnologiaEntity;
import com.onclass.tecnologia.infrastructure.adapters.persistence.repository.TecnologiaRepository;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaRequest;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResumenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.test.StepVerifier;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static com.onclass.tecnologia.infrastructure.entrypoints.handler.TecnologiaHandler.PARAMETRO_IDS;
import static com.onclass.tecnologia.infrastructure.entrypoints.router.TecnologiaRouter.TECNOLOGIAS_PATH;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TecnologiaRouterIntegrationTest {

    private static final String NOMBRE = "Java";
    private static final String DESCRIPCION = "Lenguaje de programación orientado a objetos";
    private static final long ID_INEXISTENTE = Long.MAX_VALUE;

    @Autowired
    private ApplicationContext applicationContext;

    @Autowired
    private TecnologiaRepository tecnologiaRepository;

    @Autowired
    private DatabaseClient databaseClient;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        webTestClient = WebTestClient.bindToApplicationContext(applicationContext).build();
        StepVerifier.create(tecnologiaRepository.deleteAll()).verifyComplete();
    }

    @Test
    void registrarTecnologia_conDatosValidos_responde201ConElRecursoYLoPersiste() {
        // When
        registrar(new TecnologiaRequest("  " + NOMBRE + "  ", DESCRIPCION))
                // Then
                .expectStatus().isCreated()
                .expectHeader().valueMatches(HttpHeaders.LOCATION, ".*" + TECNOLOGIAS_PATH + "/\\d+$")
                .expectBody()
                .jsonPath("$.id").isNumber()
                .jsonPath("$.nombre").isEqualTo(NOMBRE)
                .jsonPath("$.descripcion").isEqualTo(DESCRIPCION);

        StepVerifier.create(tecnologiaRepository.existsByNombreIgnoreCase(NOMBRE))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void registrarTecnologia_conNombreRepetidoEnOtrasMayusculas_responde409() {
        // Given
        registrar(new TecnologiaRequest(NOMBRE, DESCRIPCION)).expectStatus().isCreated();

        // When / Then
        verificarError(registrar(new TecnologiaRequest("JAVA", DESCRIPCION)),
                TechnicalMessage.TECNOLOGIA_ALREADY_EXISTS);
    }

    @ParameterizedTest
    @ValueSource(strings = {NOMBRE, "JAVA"})
    void guardarPorRepositorio_conNombreYaExistente_lanzaDuplicateKeyException(String nombreDuplicado) {
        // Given
        StepVerifier.create(tecnologiaRepository.save(new TecnologiaEntity(null, NOMBRE, DESCRIPCION)))
                .expectNextCount(1)
                .verifyComplete();

        // When / Then
        StepVerifier.create(tecnologiaRepository.save(new TecnologiaEntity(null, nombreDuplicado, DESCRIPCION)))
                .expectError(DuplicateKeyException.class)
                .verify();
    }

    @Test
    void registrarTecnologia_conNombreVacio_responde400() {
        verificarError(registrar(new TecnologiaRequest("", DESCRIPCION)), TechnicalMessage.INVALID_NOMBRE);
    }

    @Test
    void registrarTecnologia_conNombreQueSuperaElMaximo_responde400() {
        String nombreLargo = "a".repeat(Tecnologia.LONGITUD_MAXIMA_NOMBRE + 1);
        verificarError(registrar(new TecnologiaRequest(nombreLargo, DESCRIPCION)), TechnicalMessage.INVALID_NOMBRE);
    }

    @Test
    void registrarTecnologia_sinDescripcion_responde400() {
        verificarError(registrar(new TecnologiaRequest(NOMBRE, null)), TechnicalMessage.INVALID_DESCRIPCION);
    }

    @Test
    void registrarTecnologia_conDescripcionQueSuperaElMaximo_responde400() {
        String descripcionLarga = "a".repeat(Tecnologia.LONGITUD_MAXIMA_DESCRIPCION + 1);
        verificarError(registrar(new TecnologiaRequest(NOMBRE, descripcionLarga)), TechnicalMessage.INVALID_DESCRIPCION);
    }

    @Test
    void registrarTecnologia_sinCuerpo_responde400() {
        verificarError(webTestClient.post().uri(TECNOLOGIAS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .exchange(), TechnicalMessage.INVALID_REQUEST);
    }

    @Test
    void registrarTecnologia_conJsonMalformado_responde400() {
        verificarError(webTestClient.post().uri(TECNOLOGIAS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"nombre\": ")
                .exchange(), TechnicalMessage.INVALID_REQUEST);
    }

    @Test
    void consultarTecnologiasPorIds_conIdsExistentes_responde200SoloConLasSolicitadas() {
        // Given
        long idJava = guardar(NOMBRE);
        long idPython = guardar("Python");
        guardar("Go");

        // When / Then
        consultar(idJava + "," + idPython)
                .expectStatus().isOk()
                .expectBodyList(TecnologiaResumenResponse.class)
                .value(tecnologias -> assertThat(tecnologias).containsExactlyInAnyOrder(
                        new TecnologiaResumenResponse(idJava, NOMBRE),
                        new TecnologiaResumenResponse(idPython, "Python")));
    }

    @Test
    void consultarTecnologiasPorIds_conIdExistente_respondeSoloIdYNombre() {
        // Given
        long id = guardar(NOMBRE);

        // When / Then
        consultar(String.valueOf(id))
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.length()").isEqualTo(1)
                .jsonPath("$[0].id").isEqualTo(id)
                .jsonPath("$[0].nombre").isEqualTo(NOMBRE)
                .jsonPath("$[0].descripcion").doesNotExist();
    }

    @Test
    void consultarTecnologiasPorIds_conAlgunIdInexistente_loOmiteDeLaRespuesta() {
        // Given
        long id = guardar(NOMBRE);

        // When / Then
        consultar(id + "," + ID_INEXISTENTE)
                .expectStatus().isOk()
                .expectBodyList(TecnologiaResumenResponse.class)
                .isEqualTo(List.of(new TecnologiaResumenResponse(id, NOMBRE)));
    }

    @Test
    void consultarTecnologiasPorIds_conIdRepetido_retornaLaTecnologiaUnaSolaVez() {
        // Given
        long id = guardar(NOMBRE);

        // When / Then
        consultar(id + "," + id)
                .expectStatus().isOk()
                .expectBodyList(TecnologiaResumenResponse.class)
                .isEqualTo(List.of(new TecnologiaResumenResponse(id, NOMBRE)));
    }

    @Test
    void consultarTecnologiasPorIds_sinCoincidencias_responde200ConListaVacia() {
        consultar(String.valueOf(ID_INEXISTENTE))
                .expectStatus().isOk()
                .expectBody()
                .json("[]");
    }

    @Test
    void consultarTecnologiasPorIds_sinParametroIds_responde400() {
        verificarError(webTestClient.get().uri(TECNOLOGIAS_PATH).exchange(), TechnicalMessage.INVALID_IDS);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "1,abc", "1,,2", "1,", "1.5", "9223372036854775808"})
    void consultarTecnologiasPorIds_conIdsVaciosONoNumericos_responde400(String ids) {
        verificarError(consultar(ids), TechnicalMessage.INVALID_IDS);
    }

    @Test
    void eliminarTecnologiasPorIds_conIdsExistentes_responde204YBorraSoloLasIndicadas() {
        // Given
        long idJava = guardar(NOMBRE);
        long idPython = guardar("Python");
        long idGo = guardar("Go");

        // When
        eliminar(idJava + "," + idPython)
                // Then
                .expectStatus().isNoContent()
                .expectBody().isEmpty();
        verificarIdsPersistidos(idGo);
    }

    @Test
    void eliminarTecnologiasPorIds_repetida_responde204AmbasVeces() {
        // Given
        String id = String.valueOf(guardar(NOMBRE));

        // When / Then
        eliminar(id).expectStatus().isNoContent();
        eliminar(id).expectStatus().isNoContent();
        verificarIdsPersistidos();
    }

    @Test
    void eliminarTecnologiasPorIds_conAlgunIdInexistente_responde204YBorraLasExistentes() {
        // Given
        long id = guardar(NOMBRE);

        // When / Then
        eliminar(id + "," + ID_INEXISTENTE).expectStatus().isNoContent();
        verificarIdsPersistidos();
    }

    @Test
    void eliminarTecnologiasPorIds_cuandoUnaNoSePuedeBorrar_responde500YNoBorraNinguna() {
        // Given
        long idLibre = guardar(NOMBRE);
        long idReferenciada = guardar("Python");
        ejecutarSql("INSERT INTO capacidad_tecnologias (id_capacidad, id_tecnologia) VALUES (1, " + idReferenciada + ")");

        try {
            // When / Then
            verificarError(eliminar(idLibre + "," + idReferenciada), TechnicalMessage.INTERNAL_ERROR);
            verificarIdsPersistidos(idLibre, idReferenciada);
        } finally {
            ejecutarSql("DELETE FROM capacidad_tecnologias");
        }
    }

    @Test
    void eliminarTecnologiasPorIds_sinParametroIds_responde400YNoBorra() {
        // Given
        long id = guardar(NOMBRE);

        // When / Then
        verificarError(webTestClient.delete().uri(TECNOLOGIAS_PATH).exchange(), TechnicalMessage.INVALID_IDS);
        verificarIdsPersistidos(id);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "1,abc", "1,,2", "1,", "1.5", "9223372036854775808"})
    void eliminarTecnologiasPorIds_conIdsVaciosONoNumericos_responde400(String ids) {
        verificarError(eliminar(ids), TechnicalMessage.INVALID_IDS);
    }

    @Test
    void documentacionOpenApi_exponeLaOperacionEliminarTecnologiasPorIdsComoUsoInterno() {
        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].delete.operationId").isEqualTo("eliminarTecnologiasPorIds")
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].delete.description")
                .value(String.class, descripcion -> assertThat(descripcion).contains("Uso interno"))
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].delete.parameters[0].name").isEqualTo(PARAMETRO_IDS)
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].delete.responses['204']").exists()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].delete.responses['400']").exists();
    }

    @Test
    void documentacionOpenApi_exponeLaOperacionConsultarTecnologiasPorIds() {
        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].get.operationId").isEqualTo("consultarTecnologiasPorIds")
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].get.parameters[0].name").isEqualTo(PARAMETRO_IDS)
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].get.responses['200']").exists()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].get.responses['400']").exists();
    }

    @Test
    void documentacionOpenApi_exponeLaOperacionRegistrarTecnologia() {
        webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].post.operationId").isEqualTo("registrarTecnologia")
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].post.responses['201']").exists()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].post.responses['400']").exists()
                .jsonPath("$.paths['" + TECNOLOGIAS_PATH + "'].post.responses['409']").exists();
    }

    private WebTestClient.ResponseSpec registrar(TecnologiaRequest request) {
        return webTestClient.post().uri(TECNOLOGIAS_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange();
    }

    private WebTestClient.ResponseSpec consultar(String ids) {
        return webTestClient.get()
                .uri(uri -> uri.path(TECNOLOGIAS_PATH).queryParam(PARAMETRO_IDS, ids).build())
                .exchange();
    }

    private WebTestClient.ResponseSpec eliminar(String ids) {
        return webTestClient.delete()
                .uri(uri -> uri.path(TECNOLOGIAS_PATH).queryParam(PARAMETRO_IDS, ids).build())
                .exchange();
    }

    private void verificarIdsPersistidos(Long... esperados) {
        StepVerifier.create(tecnologiaRepository.findAll().map(TecnologiaEntity::id).collectList())
                .assertNext(ids -> assertThat(ids).containsExactlyInAnyOrder(esperados))
                .verifyComplete();
    }

    private void ejecutarSql(String sql) {
        StepVerifier.create(databaseClient.sql(sql).then()).verifyComplete();
    }

    private long guardar(String nombre) {
        AtomicLong id = new AtomicLong();
        StepVerifier.create(tecnologiaRepository.save(new TecnologiaEntity(null, nombre, DESCRIPCION)))
                .assertNext(guardada -> id.set(guardada.id()))
                .verifyComplete();
        return id.get();
    }

    private static void verificarError(WebTestClient.ResponseSpec respuesta, TechnicalMessage esperado) {
        respuesta.expectStatus().isEqualTo(esperado.getHttpStatus())
                .expectBody()
                .jsonPath("$.code").isEqualTo(esperado.getCode())
                .jsonPath("$.message").isEqualTo(esperado.getMessage())
                .jsonPath("$.timestamp").exists();
    }
}
