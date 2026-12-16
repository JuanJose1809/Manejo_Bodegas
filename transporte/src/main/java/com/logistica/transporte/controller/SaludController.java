package com.logistica.transporte.controller;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Sirve para despertar a Render. No consulta la base a propósito, para no gastar horas de Neon.
@RestController
@CrossOrigin(origins = "*")
public class SaludController {

    @GetMapping("/salud")
    public String salud() {
        return "ok";
    }
}
