package cr.ac.ucr.if0009.edumentor_backend.controller;

import cr.ac.ucr.if0009.edumentor_backend.dto.TutorResumenResponse;
import cr.ac.ucr.if0009.edumentor_backend.service.TutorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tutores")
@RequiredArgsConstructor
public class TutorController {

    private final TutorService tutorService;

    @GetMapping("/{id}")
    public ResponseEntity<TutorResumenResponse> obtenerPerfil(@PathVariable Long id) {
        return ResponseEntity.ok(tutorService.obtenerPerfil(id));
    }
}
