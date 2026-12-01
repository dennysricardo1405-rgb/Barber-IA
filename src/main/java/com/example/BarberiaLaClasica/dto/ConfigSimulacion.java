package com.example.BarberiaLaClasica.dto;

import java.util.List;

/** U5 - Datos reales del local que usa el simulador 3D. */
public record ConfigSimulacion(
        List<Puesto> puestos,
        List<ServicioSim> servicios,
        Double minutosEntreLlegadas,
        int atencionesAnalizadas,
        int diasAnalizados) {

    public record Puesto(Long barberoId, String barbero) {
    }

    public record ServicioSim(String nombre, int duracion, double peso) {
    }
}
