package cr.ac.ucr.if0009.edumentor_backend.dto;

import java.time.LocalDateTime;

public record EvaluacionResponse(
        Long id,
        Long sesionId,
        Integer calificacion,
        String comentario,
        LocalDateTime fechaCreacion
) {}
