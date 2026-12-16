package com.logistica.transporte.seguridad;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

// Se ejecuta antes de cada controlador de /api y rechaza lo que no traiga una sesión válida
@Component
public class SesionInterceptor implements HandlerInterceptor {

    private final SesionService sesionService;

    public SesionInterceptor(SesionService sesionService) {
        this.sesionService = sesionService;
    }

    @Override
    public boolean preHandle(HttpServletRequest peticion, HttpServletResponse respuesta, Object handler) {
        // El navegador pregunta permiso (OPTIONS) antes de enviar, y esa pregunta nunca lleva token
        if (peticion.getMethod().equals("OPTIONS")) return true;

        // Lo único público de los datos: que un proveedor registre su envío
        if (peticion.getMethod().equals("POST") && peticion.getServletPath().equals("/api/recepciones")) return true;

        String cabecera = peticion.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith("Bearer ")
                && sesionService.tokenValido(cabecera.substring(7))) {
            return true;
        }

        respuesta.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        return false;
    }
}
