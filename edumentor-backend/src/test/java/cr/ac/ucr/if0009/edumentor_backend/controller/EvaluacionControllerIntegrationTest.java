package cr.ac.ucr.if0009.edumentor_backend.controller;

import cr.ac.ucr.if0009.edumentor_backend.entity.EstadoSesion;
import cr.ac.ucr.if0009.edumentor_backend.entity.ModalidadSesion;
import cr.ac.ucr.if0009.edumentor_backend.entity.Rol;
import cr.ac.ucr.if0009.edumentor_backend.entity.SesionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.repository.MateriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.SesionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import cr.ac.ucr.if0009.edumentor_backend.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class EvaluacionControllerIntegrationTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MateriaRepository materiaRepository;

    @Autowired
    private SesionTutoriaRepository sesionRepository;

    private MockMvc mockMvc;
    private Usuario estudiante;
    private Usuario tutor;
    private String tokenEstudiante;
    private String tokenTutor;
    private SesionTutoria sesionCompletada;
    private SesionTutoria sesionSolicitada;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        estudiante = usuarioRepository.findByEmail("estudiante@ucr.ac.cr").orElseThrow();
        tutor = usuarioRepository.findByEmail("tutor@ucr.ac.cr").orElseThrow();
        tokenEstudiante = jwtService.generateToken(estudiante);
        tokenTutor = jwtService.generateToken(tutor);

        sesionCompletada = guardarSesion(EstadoSesion.COMPLETED);
        sesionSolicitada = guardarSesion(EstadoSesion.REQUESTED);
    }

    private SesionTutoria guardarSesion(EstadoSesion estado) {
        LocalDateTime inicio = LocalDateTime.now().plusDays(1);
        return sesionRepository.saveAndFlush(SesionTutoria.builder()
                .estudiante(estudiante)
                .tutor(tutor)
                .materia(materiaRepository.findById(1L).orElseThrow())
                .fechaHora(inicio)
                .fechaHoraFin(inicio.plusHours(1))
                .duracionMinutos(60)
                .modalidad(ModalidadSesion.PRESENCIAL)
                .enlaceOUbicacion("Aula 201")
                .estado(estado)
                .fechaCreacion(LocalDateTime.now())
                .build());
    }

    @Test
    void estudianteDeSesionCompletada_PuedeEvaluarYActualizarPerfilTutor() throws Exception {
        mockMvc.perform(post("/api/sesiones/{id}/evaluacion", sesionCompletada.getId())
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"calificacion":5,"comentario":"Excelente tutor"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sesionId").value(sesionCompletada.getId()))
                .andExpect(jsonPath("$.calificacion").value(5))
                .andExpect(jsonPath("$.comentario").value("Excelente tutor"));

        mockMvc.perform(get("/api/tutores/{id}", tutor.getId())
                        .header("Authorization", "Bearer " + tokenEstudiante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.promedioCalificacion").value(5.0))
                .andExpect(jsonPath("$.totalEvaluaciones").value(1));
    }

    @Test
    void sesionNoCompletada_NoPuedeEvaluarse() throws Exception {
        mockMvc.perform(post("/api/sesiones/{id}/evaluacion", sesionSolicitada.getId())
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"calificacion":4}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("REQUESTED")));
    }

    @Test
    void tutorNoPuedeEnviarEvaluacion() throws Exception {
        mockMvc.perform(post("/api/sesiones/{id}/evaluacion", sesionCompletada.getId())
                        .header("Authorization", "Bearer " + tokenTutor)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"calificacion":4}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void perfilDeUsuarioQueNoEsTutor_DebeResponder400() throws Exception {
        mockMvc.perform(get("/api/tutores/{id}", estudiante.getId())
                        .header("Authorization", "Bearer " + tokenEstudiante))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("rol de TUTOR")));
    }
}
