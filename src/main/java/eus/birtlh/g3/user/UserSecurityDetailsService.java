package eus.birtlh.g3.user;

import eus.birtlh.g3.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Carga el principal de usuario para la autenticación de Spring Security.
 */
@Service
@RequiredArgsConstructor
@NullMarked
public class UserSecurityDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Busca al usuario por su correo electrónico y construye su principal de seguridad.
     *
     * @param email dirección de correo electrónico normalizada
     * @return principal de Spring Security del usuario encontrado
     * @throws UsernameNotFoundException si no existe un usuario con el correo electrónico indicado
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return userRepository.findByEmail(email)
                .map(UserPrincipal::from)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Credenciales no válidas."
                ));
    }
}
