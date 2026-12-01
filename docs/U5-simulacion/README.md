# U5: Simulación 3D del local

## Problema que resuelve

El dueño quiere saber si con los barberos que tiene alcanza para la hora punta, cuánto esperan los clientes
cuando sube la demanda y qué pasa si se demora un servicio. Probar eso con clientes reales no es posible.
La simulación 3D recrea el local (recepción, cinco puestos como máximo y zona de espera) y permite ver
cómo se forma la cola, la ocupación de cada puesto y la espera promedio en distintos escenarios.

Además, en el modo en vivo la misma escena funciona como un gemelo digital: las sillas se pintan según
los sensores de ocupación de la U3.

![Simulación](../img/simulacion-3d.png)

## Dónde está

| Parte | Archivo |
|---|---|
| Página del simulador | `src/main/resources/templates/simulacion/simulador.html` (ruta `/simulacion`) |
| Datos reales para la simulación | `SimulacionService`, `SimulacionController` (`/simulacion/api/config`) |
| Versión sin servidor (prototipo original) | `simulacion3d/` con `INICIAR.bat` |
| Pruebas | `src/test/java/.../simulacion/SimulacionTest.java` |

Entran el administrador y el secretario, desde el menú lateral "Simulación 3D".

## Cómo funciona

La escena se dibuja en un `canvas` con proyección isométrica: cada mueble y persona es un volumen 3D
(cajas, discos y cilindros) con sombreado por cara. Se puede girar arrastrando, cambiar el ángulo
arrastrando en vertical y acercar con la rueda del mouse. No usa librerías externas.

### Modo simulación

Al abrir la página se piden a la aplicación los datos del local:

| Dato | De dónde sale |
|---|---|
| Puestos | Barberos activos (hasta 5), con su nombre |
| Servicios y duración | Servicios activos con su `duracionMinutos` |
| Demanda de cada servicio | Atenciones en silla de los últimos 90 días agrupadas por servicio |
| Ritmo de llegadas del escenario "Según historial" | 11 horas de atención divididas entre el promedio de atenciones por día |

Los escenarios de demanda baja, normal y hora punta siguen disponibles para comparar. Con el selector
de puestos se puede probar qué pasaría con un barbero más o uno menos de los que hay hoy. Las llegadas son
aleatorias alrededor del ritmo elegido, cada cliente pide un servicio según su peso y pasa al primer
puesto libre. Se muestran clientes atendidos, en espera, espera promedio y ocupación, y al final un resumen.

Si la aplicación no responde, la página usa los valores de prueba del prototipo.

### Modo en vivo IoT

Lee `/monitoreo/api/estado` cada 5 segundos y pinta cada silla como libre, ocupada (con los minutos que
lleva) o sin sensor. Los indicadores pasan a ser los del monitoreo: servicios detectados hoy, sillas
ocupadas sin registro en caja, duración promedio por servicio y ocupación promedio del día.

![En vivo](../img/simulacion-3d-en-vivo.png)

## Cómo probarlo

1. `docker compose --profile iot up -d --build` con `DEMO_DATA=true` en `.env`.
2. Entrar como administrador o secretario y abrir http://localhost:8080/simulacion.
3. Escenario "Hora punta", duración 4 horas, Iniciar y subir la velocidad: con 4 barberos la cola crece.
4. Reiniciar con 5 puestos para ver cuánto baja la espera con un barbero más.
5. Pasar a "En vivo IoT" con el simulador de sensores corriendo para ver las sillas del monitoreo.

La versión sin servidor se abre con doble clic en `simulacion3d/INICIAR.bat` (necesita Python) y usa
datos de prueba fijos.

## Configuración

| Propiedad | Por defecto | Uso |
|---|---|---|
| `simulacion.dias-historial` | 90 | Días de atenciones que se analizan |
| `simulacion.horas-atencion` | 11 | Horas que abre el local al día (09:00 a 20:00) |
