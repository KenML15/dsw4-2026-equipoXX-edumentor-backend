package cr.ac.ucr.if0009.edumentor_backend.dto;

import java.time.LocalDateTime;

public record RecursoEstudioResponse(
        Long id,
        Long sesionId,
        Long autorId,
        String autorNombre,
        String titulo,
        String url,
        String descripcion,
        LocalDateTime fechaCreacion
) {}
