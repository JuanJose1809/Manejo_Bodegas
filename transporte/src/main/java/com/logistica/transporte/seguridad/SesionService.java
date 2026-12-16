package com.logistica.transporte.seguridad;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

/**
 * Crea y valida los tokens de sesión.
 * Un token es "vencimiento.firma". La firma se calcula con un secreto que solo conoce el servidor,
 * así que nadie puede inventarse un token ni alargar el suyo. No se guarda nada en memoria,
 * por eso la sesión sobrevive cuando Render reinicia el servicio.
 */
@Service
public class SesionService {

    private static final Duration DURACION = Duration.ofDays(7);

    private final String usuario;
    private final String clave;
    private final String secreto;

    public SesionService(@Value("${app.usuario}") String usuario,
                         @Value("${app.clave}") String clave,
                         @Value("${app.secreto}") String secreto) {
        if (usuario.isBlank()) {
            throw new IllegalStateException("APP_USUARIO no puede estar vacío");
        }
        if (clave.length() < 10) {
            throw new IllegalStateException("APP_CLAVE debe tener al menos 10 caracteres");
        }
        if (secreto.length() < 32) {
            throw new IllegalStateException("APP_SECRETO debe tener al menos 32 caracteres");
        }
        this.usuario = usuario;
        this.clave = clave;
        this.secreto = secreto;
    }

    public boolean credencialesValidas(String usuarioRecibido, String claveRecibida) {
        // Se comparan siempre los dos para no revelar cuál falló
        return iguales(usuario, usuarioRecibido) & iguales(clave, claveRecibida);
    }

    public String crearToken() {
        String vencimiento = String.valueOf(Instant.now().plus(DURACION).getEpochSecond());
        return vencimiento + "." + firmar(vencimiento);
    }

    public boolean tokenValido(String token) {
        if (token == null) return false;
        int punto = token.indexOf('.');
        if (punto < 1) return false;

        String vencimiento = token.substring(0, punto);
        if (!iguales(firmar(vencimiento), token.substring(punto + 1))) return false;

        // Si la firma es correcta, el vencimiento lo escribió este servidor y es un número
        return Instant.now().getEpochSecond() < Long.parseLong(vencimiento);
    }

    private String firmar(String texto) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secreto.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] firma = mac.doFinal(texto.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(firma);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    // Comparación que tarda lo mismo acierte o falle
    private static boolean iguales(String a, String b) {
        if (b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
