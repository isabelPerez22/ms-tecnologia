package com.onclass.tecnologia.infrastructure.entrypoints.router;

import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.ErrorResponse;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaRequest;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResponse;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResumenResponse;
import com.onclass.tecnologia.infrastructure.entrypoints.handler.TecnologiaHandler;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.Explode;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * Rutas funcionales del microservicio. Cada ruta necesita su @RouterOperation para aparecer en Swagger.
 */
@Configuration
public class TecnologiaRouter {

    public static final String TECNOLOGIAS_PATH = "/api/tecnologias";
    private static final String TAG_TECNOLOGIAS = "Tecnologías";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = TECNOLOGIAS_PATH,
                    method = RequestMethod.POST,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = TecnologiaHandler.class,
                    beanMethod = "registrarTecnologia",
                    operation = @Operation(
                            operationId = "registrarTecnologia",
                            summary = "Registrar una tecnología",
                            description = "Registra una tecnología con nombre único (sin distinguir mayúsculas) de máximo "
                                    + Tecnologia.LONGITUD_MAXIMA_NOMBRE + " caracteres y descripción obligatoria de máximo "
                                    + Tecnologia.LONGITUD_MAXIMA_DESCRIPCION + ".",
                            tags = {TAG_TECNOLOGIAS},
                            requestBody = @RequestBody(
                                    required = true,
                                    content = @Content(
                                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                                            schema = @Schema(implementation = TecnologiaRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Tecnología registrada",
                                            content = @Content(schema = @Schema(implementation = TecnologiaResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Solicitud inválida",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "409", description = "Ya existe una tecnología con ese nombre",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(
                    path = TECNOLOGIAS_PATH,
                    method = RequestMethod.GET,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = TecnologiaHandler.class,
                    beanMethod = "consultarTecnologiasPorIds",
                    operation = @Operation(
                            operationId = "consultarTecnologiasPorIds",
                            summary = "Consultar tecnologías por ids",
                            description = "Retorna id y nombre de las tecnologías encontradas. "
                                    + "Los ids que no existen se omiten; si no hay ninguna, la lista es vacía.",
                            tags = {TAG_TECNOLOGIAS},
                            parameters = @Parameter(
                                    name = TecnologiaHandler.PARAMETRO_IDS,
                                    in = ParameterIn.QUERY,
                                    required = true,
                                    description = "Ids separados por comas",
                                    example = "1,2,3",
                                    explode = Explode.FALSE,
                                    array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
                            responses = {
                                    @ApiResponse(responseCode = "200", description = "Tecnologías encontradas",
                                            content = @Content(array = @ArraySchema(
                                                    schema = @Schema(implementation = TecnologiaResumenResponse.class)))),
                                    @ApiResponse(responseCode = "400", description = "Parámetro ids ausente, vacío o no numérico",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            })),
            @RouterOperation(
                    path = TECNOLOGIAS_PATH,
                    method = RequestMethod.DELETE,
                    produces = MediaType.APPLICATION_JSON_VALUE,
                    beanClass = TecnologiaHandler.class,
                    beanMethod = "eliminarTecnologiasPorIds",
                    operation = @Operation(
                            operationId = "eliminarTecnologiasPorIds",
                            summary = "Eliminar tecnologías por ids (uso interno)",
                            description = "Uso interno: lo consume ms-capacidad, no está pensado para clientes externos. "
                                    + "Elimina todas las tecnologías indicadas en una sola transacción. "
                                    + "Es idempotente: los ids que no existen se ignoran.",
                            tags = {TAG_TECNOLOGIAS},
                            parameters = @Parameter(
                                    name = TecnologiaHandler.PARAMETRO_IDS,
                                    in = ParameterIn.QUERY,
                                    required = true,
                                    description = "Ids separados por comas",
                                    example = "1,2",
                                    explode = Explode.FALSE,
                                    array = @ArraySchema(schema = @Schema(type = "integer", format = "int64"))),
                            responses = {
                                    @ApiResponse(responseCode = "204", description = "Tecnologías eliminadas o ya inexistentes",
                                            content = @Content),
                                    @ApiResponse(responseCode = "400", description = "Parámetro ids ausente, vacío o no numérico",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }))
    })
    public RouterFunction<ServerResponse> tecnologiaRoutes(TecnologiaHandler tecnologiaHandler) {
        return RouterFunctions.route()
                .POST(TECNOLOGIAS_PATH, tecnologiaHandler::registrarTecnologia)
                .GET(TECNOLOGIAS_PATH, tecnologiaHandler::consultarTecnologiasPorIds)
                .DELETE(TECNOLOGIAS_PATH, tecnologiaHandler::eliminarTecnologiasPorIds)
                .build();
    }
}
