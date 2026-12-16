package com.logistica.transporte.controller;

import com.logistica.transporte.seguridad.SesionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/login")
@CrossOrigin(origins = "*")
public class LoginController {

    public record Credenciales(String usuario, String clave) {
    }

    private final SesionService sesionService;

    public LoginController(SesionService sesionService) {
        this.sesionService = sesionService;
    }

    @PostMapping
    public Map<String, String> entrar(@RequestBody Credenciales credenciales) {
        if (!sesionService.credencialesValidas(credenciales.usuario(), credenciales.clave())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
        return Map.of("token", sesionService.crearToken());
    }
}
