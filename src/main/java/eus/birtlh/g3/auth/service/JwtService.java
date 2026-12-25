package eus.birtlh.g3.auth.service;

import eus.birtlh.g3.auth.config.JwtProperties;
import eus.birtlh.g3.user.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtEncodingException;
import org.springframework.stereotype.Service;

import java.time.Instant;

/**
 * Genera tokens de acceso JWT para usuarios autenticados.
 *
 * <p>El token conserva el rol que tenía el usuario al emitirse. Los cambios de rol
 * y la deshabilitación de la cuenta no invalidan los tokens ya emitidos.</p>
 */
@Service
@RequiredArgsConstructor
public class JwtService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    /**
     * Genera un token de acceso firmado con HS256.
     *
     * <p>Usa el correo electrónico como sujeto e incluye el rol, el emisor y los instantes
     * de emisión y caducidad.</p>
     *
     * @param principal usuario autenticado del que se obtienen el correo electrónico y el rol
     * @return representación compacta del JWT firmado
     * @throws JwtEncodingException si no es posible codificar o firmar el token
     */
    public String generateAccessToken(@NonNull UserPrincipal principal) {
        Instant issuedAt = Instant.now();
        Instant expiresAt = issuedAt.plus(jwtProperties.accessTokenTtl());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(jwtProperties.issuer())
                .subject(principal.getUsername())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .claim("role", principal.getRole().name())
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .type("JWT")
                .build();

        return jwtEncoder.encode(
                JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
