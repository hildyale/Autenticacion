package co.com.pragma.usecase.user;

import co.com.pragma.model.exceptions.DomainException;
import co.com.pragma.model.user.User;
import co.com.pragma.model.user.gateways.UserRepository;
import co.com.pragma.model.exceptions.UserNotFoundException;
import co.com.pragma.usecase.user.testdatabuilder.TestDataBuilderUser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserUseCaseTest {

    private static final String USER_NOT_FOUND = "User not found with dni: %s";
    private static final String ERROR_EL_CORREO_YA_EXISTE = "Error el correo ya existe";
    private static final String FALTAN_CAMPOS_OBLIGATORIOS = "Faltan campos obligatorios";
    private static final String EL_SALARIO_NO_ES_VALIDO = "El salario base no valido";
    private static final String ERROR_EN_EL_FORMATO_DEL_EMAIL = "Error en el formato del email";

    private final String dni = "C123";
    private final User user = new TestDataBuilderUser().dni(dni).build();

    @InjectMocks
    private UserUseCase userUseCase;

    @Mock
    private UserRepository userRepository;

    @Test
    void saveUser() {
        when(userRepository.saveUser(any(User.class))).thenReturn(Mono.just(user));
        when(userRepository.findByEmail(anyString())).thenReturn(Mono.empty());

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectNextMatches(value -> value.getNombre().equals(user.getNombre()))
                .verifyComplete();
    }

    @Test
    void saveUserEmptyName() {
        User user = new TestDataBuilderUser().nombre(null).build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(FALTAN_CAMPOS_OBLIGATORIOS))
                .verify();
    }

    @Test
    void saveUserEmptyLastName() {
        User user = new TestDataBuilderUser().apellido("").build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(FALTAN_CAMPOS_OBLIGATORIOS))
                .verify();
    }

    @Test
    void saveUserEmptyEmail() {
        User user = new TestDataBuilderUser().email("").build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(FALTAN_CAMPOS_OBLIGATORIOS))
                .verify();
    }

    @Test
    void saveUserEmailAlreadyExist() {
        when(userRepository.findByEmail(anyString())).thenReturn(Mono.just(user));

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(ERROR_EL_CORREO_YA_EXISTE))
                .verify();
    }

    @Test
    void saveUserValidEmail() {
        User user = new TestDataBuilderUser().email("asdasd").build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(ERROR_EN_EL_FORMATO_DEL_EMAIL))
                .verify();
    }

    @Test
    void saveUserEmptyBaseSalary() {
        User user = new TestDataBuilderUser().salarioBase(null).build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(FALTAN_CAMPOS_OBLIGATORIOS))
                .verify();
    }

    @Test
    void saveUserValidBaseSalary() {
        User user = new TestDataBuilderUser().salarioBase(15000001L).build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(EL_SALARIO_NO_ES_VALIDO))
                .verify();
    }

    @Test
    void saveUserValidBaseSalaryNegativeNumber() {
        User user = new TestDataBuilderUser().salarioBase(-1L).build();

        Mono<User> result = userUseCase.saveUser(user);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof DomainException &&
                        throwable.getMessage().equals(EL_SALARIO_NO_ES_VALIDO))
                .verify();
    }

    @Test
    void getAllUsers() {
        when(userRepository.getAllUsers()).thenReturn(Flux.just(user));

        Flux<User> result = userUseCase.getAllUsers();

        StepVerifier.create(result)
                .expectNextMatches(value -> value.getNombre().equals(user.getNombre()))
                .verifyComplete();
    }

    @Test
    void findByDni() {
        when(userRepository.findByDni(anyString())).thenReturn(Mono.just(user));

        Mono<User> result = userUseCase.findByDni(dni);

        StepVerifier.create(result)
                .expectNextMatches(value -> value.getNombre().equals(user.getNombre()))
                .verifyComplete();
    }

    @Test
    void findByDniUserNotFound() {
        when(userRepository.findByDni(anyString())).thenReturn(Mono.error(new UserNotFoundException(String.format(USER_NOT_FOUND, dni))));

        Mono<User> result = userUseCase.findByDni(dni);

        StepVerifier.create(result)
                .expectErrorMatches(throwable -> throwable instanceof UserNotFoundException &&
                        throwable.getMessage().equals(String.format(USER_NOT_FOUND, dni)))
                .verify();
    }
}
