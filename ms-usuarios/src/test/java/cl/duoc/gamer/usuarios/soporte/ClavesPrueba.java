package cl.duoc.gamer.usuarios.soporte;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;

// Genera un par de claves RSA por ejecucion, asi el repositorio no guarda ninguna clave privada.
// Se registra en META-INF/spring.factories de las pruebas
public class ClavesPrueba implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    public static final KeyPair CLAVES = generar();

    @Override
    public void initialize(ConfigurableApplicationContext contexto) {
        String clave = Base64.getEncoder().encodeToString(CLAVES.getPrivate().getEncoded());
        TestPropertyValues.of("jwt.clave-privada=" + clave).applyTo(contexto);
    }

    public static KeyPair generar() {
        try {
            KeyPairGenerator generador = KeyPairGenerator.getInstance("RSA");
            generador.initialize(2048);
            return generador.generateKeyPair();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public static String firmar(KeyPair claves, JWTClaimsSet datos) {
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.RS256), datos);
        try {
            jwt.sign(new RSASSASigner(claves.getPrivate()));
        } catch (JOSEException ex) {
            throw new IllegalStateException(ex);
        }
        return jwt.serialize();
    }
}
