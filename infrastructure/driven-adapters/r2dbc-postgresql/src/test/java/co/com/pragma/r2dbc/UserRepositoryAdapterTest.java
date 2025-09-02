package co.com.pragma.r2dbc;

import co.com.pragma.model.user.User;
import co.com.pragma.r2dbc.entity.UserEntity;
import co.com.pragma.r2dbc.testdatabuilder.TestDataBuilderUser;
import co.com.pragma.r2dbc.testdatabuilder.TestDataBuilderUserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reactivecommons.utils.ObjectMapper;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserRepositoryAdapterTest {
    // TODO: change four you own tests

    @InjectMocks
    UserRepositoryAdapter repositoryAdapter;

    @Mock
    UserRepository repository;

    @Mock
    ObjectMapper mapper;

    @Test
    void mustFindValueByDni() {
        UserEntity userEntity = new TestDataBuilderUserEntity().build();
        User user = new TestDataBuilderUser().build();
        when(repository.findByDni(anyString())).thenReturn(Mono.just(userEntity));
        when(mapper.map(userEntity, User.class)).thenReturn(user);

        Mono<User> result = repositoryAdapter.findByDni("c123");

        StepVerifier.create(result)
                .expectNextMatches(value -> value.getNombre().equals(userEntity.getNombre()))
                .verifyComplete();
    }

    @Test
    void mustfindAll() {
        UserEntity userEntity = new TestDataBuilderUserEntity().build();
        User user = new TestDataBuilderUser().build();
        when(repository.findAll()).thenReturn(Flux.just(userEntity));
        when(mapper.map(userEntity, User.class)).thenReturn(user);

        Flux<User> result = repositoryAdapter.findAll();

        StepVerifier.create(result)
                .expectNextMatches(value -> value.getNombre().equals(userEntity.getNombre()))
                .verifyComplete();
    }

    @Test
    void mustSaveValue() {
        UserEntity userEntity = new TestDataBuilderUserEntity().build();
        User user = new TestDataBuilderUser().build();
        when(repository.save(any(UserEntity.class))).thenReturn(Mono.just(userEntity));
        when(mapper.map(user, UserEntity.class)).thenReturn(userEntity);
        when(mapper.map(userEntity, User.class)).thenReturn(user);

        Mono<User> result = repositoryAdapter.save(user);

        StepVerifier.create(result)
                .expectNextMatches(value -> value.getNombre().equals(userEntity.getNombre()))
                .verifyComplete();
    }
}
