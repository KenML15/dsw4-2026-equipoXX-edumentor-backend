package cr.ac.ucr.if0009.edumentor_backend.controller;

import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionRequest;
import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionResponse;
import cr.ac.ucr.if0009.edumentor_backend.service.EvaluacionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sesiones/{sesionId}/evaluacion")
@RequiredArgsConstructor
public class EvaluacionController {

    private final EvaluacionService evaluacionService;

    @PostMapping
    public ResponseEntity<EvaluacionResponse> evaluar(
            @PathVariable Long sesionId,
            @Valid @RequestBody EvaluacionRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(evaluacionService.evaluar(sesionId, request, authentication.getName()));
    }
}
