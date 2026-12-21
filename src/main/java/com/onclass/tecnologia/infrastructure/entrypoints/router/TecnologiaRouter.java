package com.onclass.tecnologia.infrastructure.entrypoints.router;

import org.springframework.context.annotation.Configuration;

/**
 * Rutas funcionales del microservicio.
 *
 * Aún no hay endpoints. Al agregar el primero, descomenta y adapta el ejemplo:
 * cada ruta del RouterFunction necesita su @RouterOperation para aparecer en Swagger.
 * (RouterFunctions.route().build() sin rutas falla al arrancar, por eso no se declara el bean vacío).
 *
 * <pre>{@code
 * @Bean
 * @RouterOperations({
 *     @RouterOperation(
 *         path = "/api/v1/ejemplo",
 *         method = RequestMethod.POST,
 *         beanClass = TecnologiaHandler.class,
 *         beanMethod = "nombreExactoDelMetodo",
 *         operation = @Operation(
 *             operationId = "nombreExactoDelMetodo",
 *             summary = "Descripción corta",
 *             tags = {"Tecnologías"},
 *             requestBody = @RequestBody(
 *                 required = true,
 *                 content = @Content(schema = @Schema(implementation = MiRequestDto.class))),
 *             responses = {
 *                 @ApiResponse(responseCode = "201", description = "Creado"),
 *                 @ApiResponse(responseCode = "400", description = "Solicitud inválida",
 *                     content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
 *                 @ApiResponse(responseCode = "500", description = "Error interno",
 *                     content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
 *             }))
 * })
 * public RouterFunction<ServerResponse> tecnologiaRoutes(TecnologiaHandler handler) {
 *     return RouterFunctions.route()
 *             .POST("/api/v1/ejemplo", handler::nombreExactoDelMetodo)
 *             .build();
 * }
 * }</pre>
 */
@Configuration
public class TecnologiaRouter {
}
