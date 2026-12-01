package com.example.BarberiaLaClasica.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.BarberiaLaClasica.dto.ConfigSimulacion;
import com.example.BarberiaLaClasica.service.SimulacionService;

/** U5 - Simulador 3D de atención del local. */
@Controller
public class SimulacionController {

    private final SimulacionService simulacion;

    public SimulacionController(SimulacionService simulacion) {
        this.simulacion = simulacion;
    }

    @GetMapping("/simulacion")
    public String simulador() {
        return "simulacion/simulador";
    }

    @GetMapping("/simulacion/api/config")
    @ResponseBody
    public ConfigSimulacion config() {
        return simulacion.configuracion();
    }
}
