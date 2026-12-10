package ec.edu.uce.skillcheck.core.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

/**
 * Builds the JWT decoder lazily from environment configuration.
 *
 * <p>When {@code KEYCLOAK_JWK_SET_URI} is not set the service still starts: every token is
 * rejected until the identity provider is configured. This keeps local development and the
 * existing Compose smoke tests working without Keycloak.</p>
 */
@Configuration
public class JwtDecoderConfig {

    @Bean
    public JwtDecoder jwtDecoder(
            @Value("${skillcheck.security.jwk-set-uri:}") String jwkSetUri,
            @Value("${skillcheck.security.issuer-uri:}") String issuerUri,
            @Value("${skillcheck.security.audience:skillcheck-api}") String audience) {
        if (jwkSetUri == null || jwkSetUri.isBlank()) {
            return token -> {
                throw new JwtException("JWT validation is not configured.");
            };
        }

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(jwkSetUri).build();
        OAuth2TokenValidator<Jwt> issuerValidator = (issuerUri == null || issuerUri.isBlank())
                ? JwtValidators.createDefault()
                : JwtValidators.createDefaultWithIssuer(issuerUri);
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                issuerValidator, new JwtAudienceValidator(audience)));
        return decoder;
    }
}
