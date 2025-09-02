package co.com.pragma.api;

import co.com.pragma.api.dto.UserDto;
import co.com.pragma.api.mapper.UserDtoMapper;
import co.com.pragma.api.mapper.UserDtoMapperImpl;
import co.com.pragma.api.testdatabuilder.TestDataBuilderUser;
import co.com.pragma.api.testdatabuilder.TestDataBuilderUserDto;
import co.com.pragma.model.user.User;
import co.com.pragma.usecase.user.UserUseCase;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ContextConfiguration(classes = {UserDtoMapperImpl.class, RouterRest.class, Handler.class})
@WebFluxTest
class RouterRestTest {

    public static final String USERS_PATH = "/api/v1/usuarios";

    private final String dni = "C123";
    private final User user = new TestDataBuilderUser().dni(dni).build();
    private final UserDto userDto = new TestDataBuilderUserDto().dni(dni).build();

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private UserUseCase userUseCase;

    @Autowired
    private UserDtoMapper userMapper;


    @Test
    void listenGetAllUsers() {

        when(userUseCase.getAllUsers()).thenReturn(Flux.just(user));

        webTestClient.get()
                .uri(USERS_PATH)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBodyList(UserDto.class)
                .hasSize(1)
                .value(userResponse -> {
                            Assertions.assertThat(userResponse).isNotEmpty();
                            Assertions.assertThat(userResponse.getFirst().getDni()).isEqualTo(dni);
                        }
                );
    }

    @Test
    void listenGetUserByDni() {
        when(userUseCase.findByDni(dni)).thenReturn(Mono.just(user));

        webTestClient.get()
                .uri(USERS_PATH + "/" + dni)
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserDto.class)
                .value(userResponse -> Assertions.assertThat(userResponse.getDni()).isEqualTo(dni));
    }

    @Test
    void listenSaveUser() {
        when(userUseCase.saveUser(any(User.class))).thenReturn(Mono.just(user));

        webTestClient.post()
                .uri(USERS_PATH)
                .accept(MediaType.APPLICATION_JSON)
                .bodyValue(userDto)
                .exchange()
                .expectStatus().isOk()
                .expectBody(UserDto.class)
                .value(userResponse -> Assertions.assertThat(userResponse.getDni()).isEqualTo(dni));
    }
}
