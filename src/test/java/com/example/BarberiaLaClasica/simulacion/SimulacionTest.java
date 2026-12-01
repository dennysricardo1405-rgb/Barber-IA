package com.example.BarberiaLaClasica.simulacion;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.example.BarberiaLaClasica.dto.ConfigSimulacion;
import com.example.BarberiaLaClasica.model.Barbero;
import com.example.BarberiaLaClasica.model.Servicio;
import com.example.BarberiaLaClasica.model.SillaSession;
import com.example.BarberiaLaClasica.repository.BarberoRepository;
import com.example.BarberiaLaClasica.repository.ServicioRepository;
import com.example.BarberiaLaClasica.repository.SillaSessionRepository;
import com.example.BarberiaLaClasica.service.SimulacionService;

@SpringBootTest
@AutoConfigureMockMvc
class SimulacionTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private SimulacionService simulacion;
    @Autowired
    private BarberoRepository barberoRepository;
    @Autowired
    private ServicioRepository servicioRepository;
    @Autowired
    private SillaSessionRepository sesionRepository;

    @AfterEach
    void limpiar() {
        sesionRepository.deleteAll();
    }

    @Test
    void sinSesionNoSePuedeAbrir() throws Exception {
        mvc.perform(get("/simulacion")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(roles = "SECRETARIO")
    void secretarioVeElSimulador() throws Exception {
        mvc.perform(get("/simulacion"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Vista 3D del local")));
        mvc.perform(get("/simulacion/api/config"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.puestos").isArray())
                .andExpect(jsonPath("$.servicios").isArray());
    }

    @Test
    @WithMockUser(roles = "CLIENTE")
    void clienteNoTieneAcceso() throws Exception {
        mvc.perform(get("/simulacion/api/config")).andExpect(status().is4xxClientError());
    }

    @Test
    void usaBarberosServiciosYAtencionesReales() {
        Barbero barbero = new Barbero();
        barbero.setNombre("Luis Simulacion");
        barbero = barberoRepository.save(barbero);

        Servicio corte = servicio("Corte simulacion", 35);
        Servicio barba = servicio("Barba simulacion", 20);
        for (int i = 0; i < 3; i++) {
            atencion(barbero, corte);
        }
        atencion(barbero, barba);

        ConfigSimulacion c = simulacion.configuracion();

        // la escena tiene cinco puestos como máximo
        assertThat(c.puestos()).isNotEmpty().hasSizeLessThanOrEqualTo(SimulacionService.MAX_PUESTOS);
        ConfigSimulacion.ServicioSim simCorte = buscar(c, "Corte simulacion");
        ConfigSimulacion.ServicioSim simBarba = buscar(c, "Barba simulacion");
        assertThat(simCorte.duracion()).isEqualTo(35);
        assertThat(simCorte.peso()).isEqualTo(3 * simBarba.peso());
        assertThat(c.atencionesAnalizadas()).isGreaterThanOrEqualTo(4);
        assertThat(c.minutosEntreLlegadas()).isPositive();
    }

    private Servicio servicio(String nombre, int minutos) {
        Servicio s = new Servicio();
        s.setNombre(nombre);
        s.setPrecio(BigDecimal.TEN);
        s.setDuracionMinutos(minutos);
        return servicioRepository.save(s);
    }

    private void atencion(Barbero barbero, Servicio servicio) {
        SillaSession s = new SillaSession();
        s.setBarbero(barbero);
        s.setServicio(servicio);
        s.setEstado(0);
        sesionRepository.save(s);
    }

    private static ConfigSimulacion.ServicioSim buscar(ConfigSimulacion c, String nombre) {
        return c.servicios().stream().filter(s -> s.nombre().equals(nombre)).findFirst().orElseThrow();
    }
}
