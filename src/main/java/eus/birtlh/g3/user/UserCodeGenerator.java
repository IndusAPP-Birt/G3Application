package eus.birtlh.g3.user;

import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;

/**
 * Genera códigos funcionales únicos para los usuarios.
 *
 * <p>Los códigos constan del prefijo {@code USR} y siete dígitos. Antes de devolver cada código,
 * comprueba que no esté ya asignado a un usuario persistido.</p>
 */
@Component
@RequiredArgsConstructor
public class UserCodeGenerator {

    private static final String PREFIX = "USR";
    private static final int NUMBER_BOUND = 10_000_000;

    private final UserRepository userRepository;

    /**
     * Genera un código de usuario que no está asignado en el momento de su comprobación.
     *
     * @return código funcional de usuario con el formato {@code USR0000001}
     */
    public String generateUserCode() {
        String userCode;

        do {
            int number = ThreadLocalRandom.current().nextInt(NUMBER_BOUND);
            userCode = PREFIX + "%07d".formatted(number);
        } while (userRepository.existsByUserCode(userCode));

        return userCode;
    }
}
