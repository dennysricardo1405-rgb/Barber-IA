package com.example.BarberiaLaClasica.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.BarberiaLaClasica.dto.ConfigSimulacion;
import com.example.BarberiaLaClasica.repository.BarberoRepository;
import com.example.BarberiaLaClasica.repository.ServicioRepository;
import com.example.BarberiaLaClasica.repository.SillaSessionRepository;

/**
 * U5 - Arma la configuración del simulador 3D con los barberos activos, los servicios
 * vigentes y la demanda que se ve en las atenciones en silla de los últimos días.
 */
@Service
public class SimulacionService {

    /** La escena 3D tiene espacio para cinco puestos. */
    public static final int MAX_PUESTOS = 5;

    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final SillaSessionRepository sesionRepository;
    private final int diasHistorial;
    private final int horasAtencion;

    public SimulacionService(BarberoRepository barberoRepository, ServicioRepository servicioRepository,
            SillaSessionRepository sesionRepository,
            @Value("${simulacion.dias-historial:90}") int diasHistorial,
            @Value("${simulacion.horas-atencion:11}") int horasAtencion) {
        this.barberoRepository = barberoRepository;
        this.servicioRepository = servicioRepository;
        this.sesionRepository = sesionRepository;
        this.diasHistorial = diasHistorial;
        this.horasAtencion = horasAtencion;
    }

    @Transactional(readOnly = true)
    public ConfigSimulacion configuracion() {
        List<ConfigSimulacion.Puesto> puestos = barberoRepository.findAll().stream()
                .filter(b -> b.getEstado() != 0)
                .limit(MAX_PUESTOS)
                .map(b -> new ConfigSimulacion.Puesto(b.getId(), b.getNombre()))
                .toList();

        LocalDateTime desde = LocalDate.now().minusDays(diasHistorial).atStartOfDay();
        Map<Long, Long> atencionesPorServicio = new HashMap<>();
        for (Object[] fila : sesionRepository.contarPorServicioDesde(desde)) {
            if (fila[0] != null) {
                atencionesPorServicio.put((Long) fila[0], (Long) fila[1]);
            }
        }
        long totalAtenciones = atencionesPorServicio.values().stream().mapToLong(Long::longValue).sum();

        List<ConfigSimulacion.ServicioSim> servicios = servicioRepository.findByEstado(1).stream()
                .map(s -> new ConfigSimulacion.ServicioSim(s.getNombre(),
                        Math.max(5, s.getDuracionMinutos()),
                        // sin historial todos pesan igual
                        totalAtenciones == 0 ? 1 : atencionesPorServicio.getOrDefault(s.getId(), 0L)))
                .filter(s -> s.peso() > 0)
                .toList();

        List<LocalDateTime> inicios = sesionRepository.iniciosDesde(desde);
        int dias = (int) inicios.stream().map(LocalDateTime::toLocalDate).distinct().count();
        Double intervalo = null;
        if (dias > 0) {
            double atencionesPorDia = inicios.size() / (double) dias;
            intervalo = Math.round(horasAtencion * 60 / atencionesPorDia * 10) / 10.0;
        }
        return new ConfigSimulacion(puestos, servicios, intervalo, inicios.size(), dias);
    }
}
