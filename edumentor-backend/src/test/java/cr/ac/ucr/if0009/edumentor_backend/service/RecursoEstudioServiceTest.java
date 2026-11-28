package cr.ac.ucr.if0009.edumentor_backend.service;

import cr.ac.ucr.if0009.edumentor_backend.dto.RecursoEstudioRequest;
import cr.ac.ucr.if0009.edumentor_backend.dto.RecursoEstudioResponse;
import cr.ac.ucr.if0009.edumentor_backend.entity.EstadoSesion;
import cr.ac.ucr.if0009.edumentor_backend.entity.RecursoEstudio;
import cr.ac.ucr.if0009.edumentor_backend.entity.Rol;
import cr.ac.ucr.if0009.edumentor_backend.entity.SesionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.repository.RecursoEstudioRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.SesionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecursoEstudioServiceTest {

    @Mock
    private RecursoEstudioRepository recursoRepository;

    @Mock
    private SesionTutoriaRepository sesionRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    private RecursoEstudioService recursoService;
    private Usuario estudiante;
    private Usuario tutor;
    private SesionTutoria sesion;

    @BeforeEach
    void setUp() {
        recursoService = new RecursoEstudioService(
                recursoRepository,
                sesionRepository,
                usuarioRepository,
                Clock.fixed(Instant.parse("2026-11-28T19:00:00Z"), ZoneOffset.UTC)
        );

        estudiante = Usuario.builder()
                .id(1L)
                .email("estudiante@ucr.ac.cr")
                .nombre("Ana")
                .apellido("Estudiante")
                .rol(Rol.ESTUDIANTE)
                .build();
        tutor = Usuario.builder()
                .id(2L)
                .email("tutor@ucr.ac.cr")
                .nombre("Luis")
                .apellido("Tutor")
                .rol(Rol.TUTOR)
                .build();
        sesion = SesionTutoria.builder()
                .id(10L)
                .estudiante(estudiante)
                .tutor(tutor)
                .estado(EstadoSesion.COMPLETED)
                .build();
    }

    @Test
    void agregar_ComoParticipante_GuardaRecursoYRetornaDto() {
        when(sesionRepository.findByIdConDetalle(10L)).thenReturn(Optional.of(sesion));
        when(usuarioRepository.findByEmail(estudiante.getEmail())).thenReturn(Optional.of(estudiante));
        when(recursoRepository.save(any(RecursoEstudio.class))).thenAnswer(invocation -> {
            RecursoEstudio recurso = invocation.getArgument(0);
            recurso.setId(20L);
            return recurso;
        });

        RecursoEstudioResponse response = recursoService.agregar(
                10L,
                new RecursoEstudioRequest("  Guía  ", " https://example.com/guia ", "  Repaso  "),
                estudiante.getEmail()
        );

        assertEquals(20L, response.id());
        assertEquals(10L, response.sesionId());
        assertEquals(1L, response.autorId());
        assertEquals("Ana Estudiante", response.autorNombre());
        assertEquals("Guía", response.titulo());
        assertEquals("https://example.com/guia", response.url());
        assertEquals("Repaso", response.descripcion());
        verify(recursoRepository).save(any(RecursoEstudio.class));
    }

    @Test
    void listarPorSesion_UsuarioAjeno_DeniegaAccesoSinConsultarRecursos() {
        Usuario ajeno = Usuario.builder()
                .id(3L)
                .email("ajeno@ucr.ac.cr")
                .rol(Rol.ESTUDIANTE)
                .build();
        when(sesionRepository.findByIdConDetalle(10L)).thenReturn(Optional.of(sesion));
        when(usuarioRepository.findByEmail(ajeno.getEmail())).thenReturn(Optional.of(ajeno));

        assertThrows(
                AccessDeniedException.class,
                () -> recursoService.listarPorSesion(10L, ajeno.getEmail())
        );

        verify(recursoRepository, never()).findBySesion_IdOrderByFechaCreacionAsc(any());
    }

    @Test
    void listarPorSesion_ComoParticipante_RetornaRecursos() {
        RecursoEstudio recurso = RecursoEstudio.builder()
                .id(20L)
                .sesion(sesion)
                .autor(tutor)
                .titulo("Guía")
                .url("https://example.com/guia")
                .build();
        when(sesionRepository.findByIdConDetalle(10L)).thenReturn(Optional.of(sesion));
        when(usuarioRepository.findByEmail(tutor.getEmail())).thenReturn(Optional.of(tutor));
        when(recursoRepository.findBySesion_IdOrderByFechaCreacionAsc(10L)).thenReturn(List.of(recurso));

        List<RecursoEstudioResponse> response = recursoService.listarPorSesion(10L, tutor.getEmail());

        assertEquals(1, response.size());
        assertEquals("Luis Tutor", response.get(0).autorNombre());
        assertEquals("Guía", response.get(0).titulo());
    }
}
