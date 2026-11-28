package cr.ac.ucr.if0009.edumentor_backend.service;

import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionRequest;
import cr.ac.ucr.if0009.edumentor_backend.entity.EstadoSesion;
import cr.ac.ucr.if0009.edumentor_backend.entity.ModalidadSesion;
import cr.ac.ucr.if0009.edumentor_backend.entity.SesionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.repository.EvaluacionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.MateriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.SesionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class EvaluacionRollbackIntegrationTest {

    @Autowired
    private EvaluacionService evaluacionService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private SesionTutoriaRepository sesionRepository;

    @MockitoBean
    private EvaluacionTutoriaRepository evaluacionRepository;

    private Long sesionId;

    @BeforeEach
    void setUp() {
        Usuario estudiante = usuarioRepository.findByEmail("estudiante@ucr.ac.cr").orElseThrow();
        Usuario tutor = usuarioRepository.findByEmail("tutor@ucr.ac.cr").orElseThrow();
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        SesionTutoria sesion = sesionRepository.saveAndFlush(SesionTutoria.builder()
                .estudiante(estudiante)
                .tutor(tutor)
                .materia(materiaRepository.findById(1L).orElseThrow())
                .fechaHora(inicio)
                .fechaHoraFin(inicio.plusHours(1))
                .duracionMinutos(60)
                .modalidad(ModalidadSesion.PRESENCIAL)
                .enlaceOUbicacion("Aula 201")
                .estado(EstadoSesion.COMPLETED)
                .fechaCreacion(LocalDateTime.now())
                .build());
        sesionId = sesion.getId();

        when(evaluacionRepository.save(any()))
                .thenThrow(new IllegalStateException("Simulated evaluation persistence failure"));
    }

    @AfterEach
    void cleanUp() {
        if (sesionId != null) {
            sesionRepository.deleteById(sesionId);
        }
    }

    @Test
    void siFallaGuardarEvaluacion_LaSesionPermaneceCompletada() {
        assertThrows(
                IllegalStateException.class,
                () -> evaluacionService.evaluar(
                        sesionId,
                        new EvaluacionRequest(5, "Comentario"),
                        "estudiante@ucr.ac.cr"
                )
        );

        assertEquals(
                EstadoSesion.COMPLETED,
                sesionRepository.findById(sesionId).orElseThrow().getEstado()
        );
    }
}
