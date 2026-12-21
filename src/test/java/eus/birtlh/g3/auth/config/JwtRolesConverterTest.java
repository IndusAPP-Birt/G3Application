package eus.birtlh.g3.auth.config;

import eus.birtlh.g3.user.Role;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import static org.assertj.core.api.Assertions.assertThat;

class JwtRolesConverterTest {

    private final JwtRolesConverter conversor = new JwtRolesConverter();

    @ParameterizedTest(name = "{0}")
    @EnumSource(Role.class)
    @DisplayName("Cada rol produce una única autoridad con el mismo código")
    void convertirRol_devuelveUnaAutoridadConElRolDelToken(Role rol) {
        Jwt token = Jwt.withTokenValue("token-de-prueba").header("alg", "HS256")
                .subject("ane@example.com").claim("role", rol.name()).build();

        assertThat(conversor.convert(token)).extracting(GrantedAuthority::getAuthority).containsExactly(rol.name());
    }

    @Test
    @DisplayName("Un token sin claim de rol no aporta ninguna autoridad")
    void convertirRol_devuelveUnaColeccionVaciaSiFaltaElClaim() {
        Jwt token = Jwt.withTokenValue("token-de-prueba").header("alg", "HS256").subject("ane@example.com").build();

        assertThat(conversor.convert(token)).isEmpty();
    }
}
