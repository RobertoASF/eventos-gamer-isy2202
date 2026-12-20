package cl.duoc.gamer.usuarios.config;

import cl.duoc.gamer.usuarios.security.RespuestasSeguridad;
import cl.duoc.gamer.usuarios.service.TokenService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.interfaces.RSAPrivateCrtKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.util.Base64;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;

@Configuration
@RequiredArgsConstructor
public class SeguridadConfig {

    private final RespuestasSeguridad respuestasSeguridad;

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http
                // La proteccion CSRF queda activa en todas las rutas, sin excepciones. Como la API no guarda sesion,
                // el token CSRF se valida con doble envio: viaja en una cookie y tambien en un encabezado, y deben
                // coincidir. El login lo pide antes en GET /api/auth/csrf. Las peticiones que ya traen el JWT en el
                // encabezado Authorization no lo necesitan: Spring Security las reconoce porque un sitio externo no
                // puede hacer que el navegador envie ese encabezado
                .csrf(csrf -> csrf
                        .csrfTokenRepository(repositorioCsrf())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(rutas -> rutas
                        .requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/renovar", "/api/auth/salir",
                                "/api/registro/usuarios", "/api/registro/empresas")
                        .permitAll()
                        .requestMatchers("/actuator/health/**", "/error").permitAll()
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

    // Cookie del token CSRF: solo la lee el servidor (HttpOnly) y nunca se envia desde otros sitios
    private CookieCsrfTokenRepository repositorioCsrf() {
        CookieCsrfTokenRepository repositorio = new CookieCsrfTokenRepository();
        repositorio.setCookieCustomizer(cookie -> cookie.sameSite("Strict"));
        return repositorio;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Solo este servicio tiene la clave privada. La publica se calcula a partir de ella
    @Bean
    public RSAKey claveJwt(@Value("${jwt.clave-privada}") String clavePrivada) throws GeneralSecurityException {
        KeyFactory fabrica = KeyFactory.getInstance("RSA");
        RSAPrivateCrtKey privada = (RSAPrivateCrtKey) fabrica.generatePrivate(
                new PKCS8EncodedKeySpec(Base64.getDecoder().decode(clavePrivada)));
        RSAPublicKey publica = (RSAPublicKey) fabrica.generatePublic(
                new RSAPublicKeySpec(privada.getModulus(), privada.getPublicExponent()));
        return new RSAKey.Builder(publica).privateKey(privada).build();
    }

    @Bean
    public JwtEncoder jwtEncoder(RSAKey claveJwt) {
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(claveJwt)));
    }

    // Ademas de la firma y la fecha de expiracion, exige que el token lo haya emitido este servicio
    @Bean
    public JwtDecoder jwtDecoder(RSAKey claveJwt) throws JOSEException {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withPublicKey(claveJwt.toRSAPublicKey())
                .signatureAlgorithm(SignatureAlgorithm.RS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(TokenService.EMISOR));
        return decoder;
    }

    // El claim "rol" del token pasa a ser la autoridad ROLE_X
    private JwtAuthenticationConverter conversorJwt() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");

        JwtAuthenticationConverter conversor = new JwtAuthenticationConverter();
        conversor.setJwtGrantedAuthoritiesConverter(roles);
        return conversor;
    }
}
