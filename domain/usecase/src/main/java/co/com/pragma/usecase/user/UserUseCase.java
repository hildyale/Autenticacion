package co.com.pragma.usecase.user;

import co.com.pragma.model.exceptions.DomainException;
import co.com.pragma.model.user.User;
import co.com.pragma.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RequiredArgsConstructor
public class UserUseCase {

    private static final String ERROR_EL_CORREO_YA_EXISTE = "Error el correo ya existe";
    private final UserRepository userRepository;

    public Mono<User> saveUser(User user){
        return user.validarCamposCrearUsuario()
                .flatMap(ignore -> userRepository.findByEmail(user.getEmail()))
                .hasElement()
                .flatMap(emailExist -> {
                    if(emailExist){
                        return Mono.error(new DomainException(ERROR_EL_CORREO_YA_EXISTE));
                    }
                    return userRepository.saveUser(user);
                });

    }

    public Flux<User> getAllUsers(){
        return userRepository.getAllUsers();
    }

    public Mono<User> findByDni(String dni){
        return userRepository.findByDni(dni);
    }
}
