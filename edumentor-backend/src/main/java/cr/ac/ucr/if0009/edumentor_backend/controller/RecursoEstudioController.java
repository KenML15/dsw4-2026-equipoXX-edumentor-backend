package cr.ac.ucr.if0009.edumentor_backend.controller;

import cr.ac.ucr.if0009.edumentor_backend.dto.RecursoEstudioRequest;
import cr.ac.ucr.if0009.edumentor_backend.dto.RecursoEstudioResponse;
import cr.ac.ucr.if0009.edumentor_backend.service.RecursoEstudioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sesiones/{sesionId}/recursos")
@RequiredArgsConstructor
public class RecursoEstudioController {

    private final RecursoEstudioService recursoService;

    @PostMapping
    public ResponseEntity<RecursoEstudioResponse> agregar(
            @PathVariable Long sesionId,
            @Valid @RequestBody RecursoEstudioRequest request,
            Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(recursoService.agregar(sesionId, request, authentication.getName()));
    }

    @GetMapping
    public ResponseEntity<List<RecursoEstudioResponse>> listar(
            @PathVariable Long sesionId,
            Authentication authentication
    ) {
        return ResponseEntity.ok(recursoService.listarPorSesion(sesionId, authentication.getName()));
    }
}
