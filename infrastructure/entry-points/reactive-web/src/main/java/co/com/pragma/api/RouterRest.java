package co.com.pragma.api;

import co.com.pragma.api.dto.UserDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.ServerResponse;

import static org.springframework.web.reactive.function.server.RequestPredicates.GET;
import static org.springframework.web.reactive.function.server.RequestPredicates.POST;
import static org.springframework.web.reactive.function.server.RouterFunctions.route;

@Configuration
public class RouterRest {

    private static final String USER_PATH = "/api/v1/usuarios";
    private static final String USER_BY_ID_PATH = "/api/v1/usuarios/{dni}";

    @Bean
    @RouterOperations({
            @RouterOperation(
                    path = "/api/v1/usuarios",
                    method = RequestMethod.POST,
                    beanClass = Handler.class,        // <—
                    beanMethod = "listenSaveUser",        // <—
                    operation = @Operation(
                            operationId = "createUser",   // <—
                            summary = "Crear un nuevo usuario",
                            requestBody = @RequestBody(
                                    content = @Content(schema = @Schema(implementation = UserDto.class))
                            ),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Usuario creado exitosamente",
                                            content = @Content(schema = @Schema(implementation = UserDto.class))),
                                    @ApiResponse(responseCode = "400", description = "Datos inválidos",
                                            content = @Content(schema = @Schema())),
                                    @ApiResponse(responseCode = "500", description = "Error interno",
                                            content = @Content(schema = @Schema()))
                            }
                    )
            ),
            @RouterOperation(
                    path = "/api/v1/usuarios",
                    method = RequestMethod.GET,
                    beanClass = Handler.class,
                    beanMethod = "listenGetAllUsers",
                    operation = @Operation(
                            operationId = "getAllUsers",
                            summary = "Listar usuarios",
                            responses = { @ApiResponse(responseCode = "200",
                                    content = @Content(schema = @Schema(implementation = UserDto.class))) }
                    )
            )
    })
    public RouterFunction<ServerResponse> routerFunction(Handler handler) {
        return route(GET(USER_PATH), handler::listenGetAllUsers)
                .andRoute(POST(USER_PATH), handler::listenSaveUser)
                .andRoute(GET(USER_BY_ID_PATH), handler::listenGetUserByDni);
    }
}
