/**
 * ServicioNotas - Sistema de cálculo de notas para estudiantes.
 *
 * <p>Implementa la lógica de negocio para calcular promedios ponderados,
 * determinar el estado académico y evaluar la necesidad de recuperación.</p>
 *
 * @author Sistema Educativo
 * @version 1.0.0
 */
public class ServicioNotas {

    // Pesos de cada evaluación según reglamento académico
    private static final double PESO_PC1          = 0.20;
    private static final double PESO_PC2          = 0.20;
    private static final double PESO_PARCIAL       = 0.25;
    private static final double PESO_FINAL        = 0.35;

    // Umbrales de notas
    private static final double NOTA_MINIMA_APROBADO      = 13.0;
    private static final double NOTA_MINIMA_RECUPERACION  = 10.0;

    // Estados académicos
    private static final String ESTADO_APROBADO    = "Aprobado";
    private static final String ESTADO_DESAPROBADO = "Desaprobado";

    /**
     * Calcula el promedio ponderado de un estudiante.
     *
     * <p>Fórmula: PC1 * 20% + PC2 * 20% + Parcial * 25% + Final * 35%</p>
     *
     * @param pc1          Nota de la primera práctica calificada (0-20)
     * @param pc2          Nota de la segunda práctica calificada (0-20)
     * @param parcial      Nota del examen parcial (0-20)
     * @param finalExamen  Nota del examen final (0-20)
     * @return             Promedio ponderado con dos decimales de precisión
     * @throws IllegalArgumentException si alguna nota está fuera del rango [0, 20]
     */
    public double calcularPromedio(double pc1, double pc2, double parcial, double finalExamen) {
        validarNota(pc1, "PC1");
        validarNota(pc2, "PC2");
        validarNota(parcial, "Parcial");
        validarNota(finalExamen, "Final");

        double promedio = (pc1 * PESO_PC1)
                        + (pc2 * PESO_PC2)
                        + (parcial * PESO_PARCIAL)
                        + (finalExamen * PESO_FINAL);

        // Redondear a dos decimales para evitar errores de punto flotante
        return Math.round(promedio * 100.0) / 100.0;
    }

    /**
     * Determina el estado académico del estudiante según su promedio.
     *
     * @param promedio  Promedio ponderado del estudiante
     * @return          "Aprobado" si promedio >= 13, "Desaprobado" en caso contrario
     * @throws IllegalArgumentException si el promedio está fuera del rango [0, 20]
     */
    public String obtenerEstado(double promedio) {
        validarNota(promedio, "Promedio");

        if (promedio >= NOTA_MINIMA_APROBADO) {
            return ESTADO_APROBADO;
        }
        return ESTADO_DESAPROBADO;
    }

    /**
     * Determina si el estudiante tiene derecho a examen de recuperación.
     *
     * <p>El estudiante puede recuperar si su promedio está en el rango [10, 12.99].
     * Un promedio menor a 10 no da derecho a recuperación.</p>
     *
     * @param promedio  Promedio ponderado del estudiante
     * @return          {@code true} si el promedio está entre 10 y 12.99 (inclusive)
     * @throws IllegalArgumentException si el promedio está fuera del rango [0, 20]
     */
    public boolean requiereRecuperacion(double promedio) {
        validarNota(promedio, "Promedio");

        return promedio >= NOTA_MINIMA_RECUPERACION && promedio < NOTA_MINIMA_APROBADO;
    }

    /**
     * Valida que una nota esté dentro del rango académico permitido [0, 20].
     *
     * @param nota   Valor de la nota a validar
     * @param campo  Nombre del campo para el mensaje de error
     * @throws IllegalArgumentException si la nota está fuera del rango [0, 20]
     */
    private void validarNota(double nota, String campo) {
        if (nota < 0 || nota > 20) {
            throw new IllegalArgumentException(
                String.format("La nota de '%s' debe estar entre 0 y 20. Valor recibido: %.2f", campo, nota)
            );
        }
    }
}
