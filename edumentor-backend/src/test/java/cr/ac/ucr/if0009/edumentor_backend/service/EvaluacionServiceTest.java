package cr.ac.ucr.if0009.edumentor_backend.service;

import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionRequest;
import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionResponse;
import cr.ac.ucr.if0009.edumentor_backend.entity.EvaluacionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.SesionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.exception.ReglaNegocioException;
import cr.ac.ucr.if0009.edumentor_backend.repository.EvaluacionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EvaluacionServiceTest {

    @Mock
    private EvaluacionTutoriaRepository evaluacionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private SesionService sesionService;

    private EvaluacionService evaluacionService;
    private Usuario tutor;
    private SesionTutoria sesion;

    @BeforeEach
    void setUp() {
        evaluacionService = new EvaluacionService(
                evaluacionRepository,
                usuarioRepository,
                sesionService,
                Clock.fixed(Instant.parse("2026-11-28T19:00:00Z"), ZoneOffset.UTC)
        );

        tutor = Usuario.builder()
                .id(2L)
                .nombre("Luis")
                .apellido("Tutor")
                .promedioCalificacion(4.0)
                .totalEvaluaciones(2)
                .build();
        sesion = SesionTutoria.builder()
                .id(10L)
                .tutor(tutor)
                .build();
    }

    @Test
    void evaluar_ActualizaPromedioPonderadoYGuardaEvaluacion() {
        when(sesionService.marcarComoEvaluada(10L, "estudiante@ucr.ac.cr")).thenReturn(sesion);
        when(evaluacionRepository.save(any(EvaluacionTutoria.class))).thenAnswer(invocation -> {
            EvaluacionTutoria evaluacion = invocation.getArgument(0);
            evaluacion.setId(20L);
            return evaluacion;
        });

        EvaluacionResponse response = evaluacionService.evaluar(
                10L,
                new EvaluacionRequest(5, "  Excelente  "),
                "estudiante@ucr.ac.cr"
        );

        assertEquals(20L, response.id());
        assertEquals(10L, response.sesionId());
        assertEquals(5, response.calificacion());
        assertEquals("Excelente", response.comentario());
        assertEquals(LocalDateTime.of(2026, 11, 28, 19, 0), response.fechaCreacion());
        assertEquals(4.333333333333333, tutor.getPromedioCalificacion(), 0.0000000001);
        assertEquals(3, tutor.getTotalEvaluaciones());
        verify(usuarioRepository).save(tutor);
    }

    @Test
    void evaluar_SiSesionServiceRechazaEstado_NoGuardaEvaluacionNiCambiaPromedio() {
        when(sesionService.marcarComoEvaluada(10L, "estudiante@ucr.ac.cr"))
                .thenThrow(new ReglaNegocioException("No se puede evaluar una sesión en estado REQUESTED"));

        assertThrows(
                ReglaNegocioException.class,
                () -> evaluacionService.evaluar(
                        10L,
                        new EvaluacionRequest(4, null),
                        "estudiante@ucr.ac.cr"
                )
        );

        verify(evaluacionRepository, never()).save(any());
        verify(usuarioRepository, never()).save(any(Usuario.class));
        assertEquals(4.0, tutor.getPromedioCalificacion());
        assertEquals(2, tutor.getTotalEvaluaciones());
    }

    @Test
    void evaluar_ConCalificacionFueraDeRango_RechazaAntesDeMarcarLaSesion() {
        assertThrows(
                ReglaNegocioException.class,
                () -> evaluacionService.evaluar(
                        10L,
                        new EvaluacionRequest(6, null),
                        "estudiante@ucr.ac.cr"
                )
        );

        verifyNoInteractions(sesionService, evaluacionRepository, usuarioRepository);
    }
}
