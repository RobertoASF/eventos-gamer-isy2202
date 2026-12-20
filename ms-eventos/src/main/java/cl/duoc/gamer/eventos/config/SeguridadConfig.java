package cl.duoc.gamer.eventos.config;

import cl.duoc.gamer.eventos.security.RespuestasSeguridad;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SeguridadConfig {

    private static final String EMISOR_TOKENS = "ms-usuarios";

    private final RespuestasSeguridad respuestasSeguridad;

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        // La proteccion CSRF queda activa (no se desactiva). Las rutas que modifican datos son privadas y
        // llegan con el token en el encabezado Authorization; Spring Security no pide token CSRF en ese caso
        // porque un sitio externo no puede hacer que el navegador envie ese encabezado
        http
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        // Inicio y busqueda son publicos, el detalle de un evento pide token
                        .requestMatchers(HttpMethod.GET, "/api/eventos/recientes", "/api/eventos/destacados", "/api/eventos/populares",
                                "/api/eventos/buscar", "/api/eventos/filtros", "/api/banners").permitAll()
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/eventos").hasAuthority("EVENTO_PUBLICAR")
                        .requestMatchers(HttpMethod.GET, "/api/eventos/mios", "/api/eventos/{id}/edicion")
                        .hasAuthority("EVENTO_PUBLICAR")
                        .requestMatchers(HttpMethod.PUT, "/api/eventos/{id}").hasAuthority("EVENTO_PUBLICAR")
                        .requestMatchers(HttpMethod.DELETE, "/api/eventos/{id}").hasAuthority("EVENTO_PUBLICAR")
                        .requestMatchers("/api/empresa/**").hasAuthority("PUBLICIDAD_GESTIONAR")
                        .anyRequest().authenticated())
                .oauth2ResourceServer(servidor -> servidor
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(conversorJwt()))
                        .authenticationEntryPoint(respuestasSeguridad)
                        .accessDeniedHandler(respuestasSeguridad))
                .exceptionHandling(errores -> errores
                        .authenticationEntryPoint(respuestasSeguridad)
                        .accessDeniedHandler(respuestasSeguridad));
        return http.build();
    }

    // Cada elemento del claim "permisos" pasa a ser una autoridad
    private static JwtAuthenticationConverter conversorJwt() {
        JwtGrantedAuthoritiesConverter permisos = new JwtGrantedAuthoritiesConverter();
        permisos.setAuthoritiesClaimName("permisos");
        permisos.setAuthorityPrefix("");
        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(permisos);
        return conversor;
    }

    // Valida los tokens con la clave publica de ms-usuarios: este servicio puede comprobarlos, pero no emitirlos.
    // Ademas de la firma y la expiracion, exige que el emisor sea ms-usuarios
    @Bean
    public JwtDecoder jwtDecoder(@Value("${jwt.clave-publica}") String clavePublica) throws GeneralSecurityException {
        RSAPublicKey clave = (RSAPublicKey) KeyFactory.getInstance("RSA")
                .generatePublic(new X509EncodedKeySpec(Base64.getDecoder().decode(clavePublica)));
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(clave)
                .signatureAlgorithm(SignatureAlgorithm.RS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(EMISOR_TOKENS));
        return decoder;
    }
}
