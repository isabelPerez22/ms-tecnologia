package com.onclass.tecnologia.infrastructure.entrypoints.router;

import com.onclass.tecnologia.domain.model.Tecnologia;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.ErrorResponse;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaRequest;
import com.onclass.tecnologia.infrastructure.entrypoints.dto.TecnologiaResponse;
import com.onclass.tecnologia.infrastructure.entrypoints.handler.TecnologiaHandler;
import io.swagger.v3.oas.annotations.Operation;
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
                            }))
    })
    public RouterFunction<ServerResponse> tecnologiaRoutes(TecnologiaHandler tecnologiaHandler) {
        return RouterFunctions.route()
                .POST(TECNOLOGIAS_PATH, tecnologiaHandler::registrarTecnologia)
                .build();
    }
}
