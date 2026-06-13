import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas unitarias para {@link ServicioNotas}.
 *
 * <p>Cubre todos los escenarios de negocio: cálculo de promedio,
 * estados académicos, recuperación y validaciones de entrada.</p>
 */
@DisplayName("ServicioNotas - Pruebas Unitarias")
class ServicioNotasTest {

    private ServicioNotas servicioNotas;

    @BeforeEach
    void setUp() {
        servicioNotas = new ServicioNotas();
    }

    // ─────────────────────────────────────────────────────────────
    // 1. CÁLCULO DE PROMEDIO
    // ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("calcularPromedio()")
    class CalcularPromedioTest {

        @Test
        @DisplayName("Debe calcular correctamente el promedio ponderado")
        void debeCalcularPromedioCorrectamente() {
            // pc1=15, pc2=14, parcial=16, final=18
            // 15*0.20 + 14*0.20 + 16*0.25 + 18*0.35
            // = 3.0 + 2.8 + 4.0 + 6.3 = 16.10
            double resultado = servicioNotas.calcularPromedio(15, 14, 16, 18);
            assertEquals(16.10, resultado, 0.01, "El promedio ponderado debe ser 16.10");
        }

        @Test
        @DisplayName("Debe calcular promedio con notas mínimas (0)")
        void debeCalcularPromedioConNotasCero() {
            double resultado = servicioNotas.calcularPromedio(0, 0, 0, 0);
            assertEquals(0.0, resultado, 0.01, "El promedio con notas cero debe ser 0.0");
        }

        @Test
        @DisplayName("Debe calcular promedio con notas máximas (20)")
        void debeCalcularPromedioConNotasMaximas() {
            double resultado = servicioNotas.calcularPromedio(20, 20, 20, 20);
            assertEquals(20.0, resultado, 0.01, "El promedio con notas máximas debe ser 20.0");
        }

        @Test
        @DisplayName("Debe calcular promedio justo en el límite de aprobado (13.0)")
        void debeCalcularPromedioBordeAprobado() {
            // Buscamos combinación que dé exactamente 13.0
            // pc1=13, pc2=13, parcial=13, final=13 → 13.0
            double resultado = servicioNotas.calcularPromedio(13, 13, 13, 13);
            assertEquals(13.0, resultado, 0.01, "El promedio debe ser exactamente 13.0");
        }

        @Test
        @DisplayName("Debe calcular promedio con notas decimales")
        void debeCalcularPromedioConNotasDecimales() {
            // 10.5*0.20 + 12.0*0.20 + 11.5*0.25 + 14.0*0.35
            // = 2.1 + 2.4 + 2.875 + 4.9 = 12.275 ≈ 12.28
            double resultado = servicioNotas.calcularPromedio(10.5, 12.0, 11.5, 14.0);
            assertEquals(12.28, resultado, 0.01, "El promedio debe ser aproximadamente 12.28");
        }

        @ParameterizedTest(name = "pc1={0}, pc2={1}, parcial={2}, final={3} → promedio={4}")
        @DisplayName("Debe calcular correctamente múltiples escenarios")
        @CsvSource({
            "10, 10, 10, 10, 10.0",
            "20, 18, 16, 14, 16.3",
            "8,  9, 10, 11, 9.75"
        })
        void debeCalcularMultiplesEscenarios(
                double pc1, double pc2, double parcial, double finalExamen, double esperado) {
            double resultado = servicioNotas.calcularPromedio(pc1, pc2, parcial, finalExamen);
            assertEquals(esperado, resultado, 0.1, "El promedio no coincide con el esperado");
        }

        @Test
        @DisplayName("Debe lanzar excepción si la nota es negativa")
        void debeLanzarExcepcionConNotaNegativa() {
            assertThrows(IllegalArgumentException.class,
                () -> servicioNotas.calcularPromedio(-1, 10, 10, 10),
                "Debe lanzar IllegalArgumentException con nota negativa");
        }

        @Test
        @DisplayName("Debe lanzar excepción si la nota supera 20")
        void debeLanzarExcepcionConNotaMayorA20() {
            assertThrows(IllegalArgumentException.class,
                () -> servicioNotas.calcularPromedio(10, 10, 21, 10),
                "Debe lanzar IllegalArgumentException con nota mayor a 20");
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 2. ESTADO ACADÉMICO
    // ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("obtenerEstado()")
    class ObtenerEstadoTest {

        @Test
        @DisplayName("Estudiante aprobado: promedio >= 13")
        void debeRetornarAprobadoConPromedioAlto() {
            String estado = servicioNotas.obtenerEstado(16.5);
            assertEquals("Aprobado", estado, "El estado debe ser 'Aprobado'");
        }

        @Test
        @DisplayName("Estudiante aprobado: promedio exactamente 13")
        void debeRetornarAprobadoConPromedioJustoEnLimite() {
            String estado = servicioNotas.obtenerEstado(13.0);
            assertEquals("Aprobado", estado, "Con promedio 13.0 el estado debe ser 'Aprobado'");
        }

        @Test
        @DisplayName("Estudiante desaprobado: promedio < 13")
        void debeRetornarDesaprobadoConPromedioBajo() {
            String estado = servicioNotas.obtenerEstado(12.99);
            assertEquals("Desaprobado", estado, "El estado debe ser 'Desaprobado'");
        }

        @Test
        @DisplayName("Estudiante desaprobado: promedio cero")
        void debeRetornarDesaprobadoConPromedioCero() {
            String estado = servicioNotas.obtenerEstado(0);
            assertEquals("Desaprobado", estado, "Con promedio 0 el estado debe ser 'Desaprobado'");
        }

        @Test
        @DisplayName("Debe lanzar excepción si el promedio está fuera de rango")
        void debeLanzarExcepcionConPromedioFueraDeRango() {
            assertThrows(IllegalArgumentException.class,
                () -> servicioNotas.obtenerEstado(25.0),
                "Debe lanzar excepción con promedio mayor a 20");
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 3. RECUPERACIÓN
    // ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("requiereRecuperacion()")
    class RequiereRecuperacionTest {

        @Test
        @DisplayName("Requiere recuperación: promedio entre 10 y 12.99")
        void debeRequerirRecuperacionEnRangoCorrecto() {
            assertTrue(servicioNotas.requiereRecuperacion(11.5),
                "Promedio 11.5 debe requerir recuperación");
        }

        @Test
        @DisplayName("Requiere recuperación: promedio exactamente 10")
        void debeRequerirRecuperacionConPromedio10() {
            assertTrue(servicioNotas.requiereRecuperacion(10.0),
                "Promedio exactamente 10 debe requerir recuperación");
        }

        @Test
        @DisplayName("Requiere recuperación: promedio exactamente 12.99")
        void debeRequerirRecuperacionConPromedio1299() {
            assertTrue(servicioNotas.requiereRecuperacion(12.99),
                "Promedio 12.99 debe requerir recuperación");
        }

        @Test
        @DisplayName("NO requiere recuperación: promedio aprobado (>= 13)")
        void noDebeRequerirRecuperacionSiEstaAprobado() {
            assertFalse(servicioNotas.requiereRecuperacion(15.0),
                "Promedio 15 no debe requerir recuperación");
        }

        @Test
        @DisplayName("NO requiere recuperación: promedio menor a 10")
        void noDebeRequerirRecuperacionConPromedioBajoDe10() {
            assertFalse(servicioNotas.requiereRecuperacion(9.99),
                "Promedio 9.99 no da derecho a recuperación");
        }

        @Test
        @DisplayName("NO requiere recuperación: promedio cero")
        void noDebeRequerirRecuperacionConPromedioCero() {
            assertFalse(servicioNotas.requiereRecuperacion(0.0),
                "Promedio 0 no da derecho a recuperación");
        }

        @Test
        @DisplayName("NO requiere recuperación: promedio exactamente 13 (está aprobado)")
        void noDebeRequerirRecuperacionConPromedio13() {
            assertFalse(servicioNotas.requiereRecuperacion(13.0),
                "Promedio 13.0 está aprobado, no requiere recuperación");
        }
    }

    // ─────────────────────────────────────────────────────────────
    // 4. ESCENARIOS INTEGRALES (FLUJO COMPLETO)
    // ─────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("Escenarios integrales de estudiantes")
    class EscenariosIntegralesTest {

        @Test
        @DisplayName("Estudiante con excelente desempeño → Aprobado, sin recuperación")
        void estudianteExcelente() {
            double promedio = servicioNotas.calcularPromedio(18, 17, 19, 20);
            // 18*0.20 + 17*0.20 + 19*0.25 + 20*0.35 = 3.6+3.4+4.75+7.0 = 18.75
            assertEquals("Aprobado", servicioNotas.obtenerEstado(promedio));
            assertFalse(servicioNotas.requiereRecuperacion(promedio));
        }

        @Test
        @DisplayName("Estudiante en zona de recuperación → Desaprobado, con recuperación")
        void estudianteEnRecuperacion() {
            double promedio = servicioNotas.calcularPromedio(10, 11, 12, 10);
            // 10*0.20 + 11*0.20 + 12*0.25 + 10*0.35 = 2.0+2.2+3.0+3.5 = 10.70
            assertEquals("Desaprobado", servicioNotas.obtenerEstado(promedio));
            assertTrue(servicioNotas.requiereRecuperacion(promedio));
        }

        @Test
        @DisplayName("Estudiante con bajo desempeño → Desaprobado, sin recuperación")
        void estudianteBajoRendimiento() {
            double promedio = servicioNotas.calcularPromedio(5, 4, 6, 8);
            // 5*0.20 + 4*0.20 + 6*0.25 + 8*0.35 = 1.0+0.8+1.5+2.8 = 6.10
            assertEquals("Desaprobado", servicioNotas.obtenerEstado(promedio));
            assertFalse(servicioNotas.requiereRecuperacion(promedio));
        }
    }
}
