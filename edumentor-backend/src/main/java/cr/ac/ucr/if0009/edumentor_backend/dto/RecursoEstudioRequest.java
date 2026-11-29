package cr.ac.ucr.if0009.edumentor_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RecursoEstudioRequest(
        @NotBlank(message = "El título es obligatorio")
        @Size(max = 150, message = "El título no puede exceder 150 caracteres")
        String titulo,

        @NotBlank(message = "La URL es obligatoria")
        @Size(max = 500, message = "La URL no puede exceder 500 caracteres")
        String url,

        @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
        String descripcion
) {}
