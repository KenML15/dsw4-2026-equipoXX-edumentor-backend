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

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@Transactional
class RecursoEstudioControllerIntegrationTest {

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
    private String tokenOtroEstudiante;
    private SesionTutoria sesion;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        estudiante = usuarioRepository.findByEmail("estudiante@ucr.ac.cr").orElseThrow();
        tutor = usuarioRepository.findByEmail("tutor@ucr.ac.cr").orElseThrow();
        Usuario otroEstudiante = usuarioRepository.save(Usuario.builder()
                .carne("RECURSO01")
                .email("otro.recurso@test.local")
                .passwordHash("x")
                .nombre("Otro")
                .apellido("Estudiante")
                .rol(Rol.ESTUDIANTE)
                .build());

        tokenEstudiante = jwtService.generateToken(estudiante);
        tokenTutor = jwtService.generateToken(tutor);
        tokenOtroEstudiante = jwtService.generateToken(otroEstudiante);

        sesion = sesionRepository.saveAndFlush(SesionTutoria.builder()
                .estudiante(estudiante)
                .tutor(tutor)
                .materia(materiaRepository.findById(1L).orElseThrow())
                .fechaHora(LocalDateTime.now().plusDays(1))
                .fechaHoraFin(LocalDateTime.now().plusDays(1).plusHours(1))
                .duracionMinutos(60)
                .modalidad(ModalidadSesion.PRESENCIAL)
                .enlaceOUbicacion("Aula 201")
                .estado(EstadoSesion.COMPLETED)
                .fechaCreacion(LocalDateTime.now())
                .build());
    }

    @Test
    void participantes_PuedenAgregarYListarRecursos() throws Exception {
        mockMvc.perform(post("/api/sesiones/{id}/recursos", sesion.getId())
                        .header("Authorization", "Bearer " + tokenEstudiante)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"titulo":"Guía de estudio","url":"https://example.com/guia","descripcion":"Repaso"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.sesionId").value(sesion.getId()))
                .andExpect(jsonPath("$.autorId").value(estudiante.getId()))
                .andExpect(jsonPath("$.autorNombre").value("Kenneth Miranda"))
                .andExpect(jsonPath("$.titulo").value("Guía de estudio"));

        mockMvc.perform(get("/api/sesiones/{id}/recursos", sesion.getId())
                        .header("Authorization", "Bearer " + tokenTutor))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].titulo").value("Guía de estudio"));
    }

    @Test
    void usuarioQueNoParticipa_DebeRecibir403() throws Exception {
        mockMvc.perform(get("/api/sesiones/{id}/recursos", sesion.getId())
                        .header("Authorization", "Bearer " + tokenOtroEstudiante))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void sinToken_DebeRecibir401() throws Exception {
        mockMvc.perform(get("/api/sesiones/{id}/recursos", sesion.getId()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
}
