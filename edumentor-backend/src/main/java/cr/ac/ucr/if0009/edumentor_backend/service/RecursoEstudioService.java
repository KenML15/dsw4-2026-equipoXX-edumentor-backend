package cr.ac.ucr.if0009.edumentor_backend.service;

import cr.ac.ucr.if0009.edumentor_backend.dto.RecursoEstudioRequest;
import cr.ac.ucr.if0009.edumentor_backend.dto.RecursoEstudioResponse;
import cr.ac.ucr.if0009.edumentor_backend.entity.RecursoEstudio;
import cr.ac.ucr.if0009.edumentor_backend.entity.SesionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.exception.RecursoNoEncontradoException;
import cr.ac.ucr.if0009.edumentor_backend.repository.RecursoEstudioRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.SesionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class RecursoEstudioService {

    private final RecursoEstudioRepository recursoRepository;
    private final SesionTutoriaRepository sesionRepository;
    private final UsuarioRepository usuarioRepository;
    private final Clock clock;

    @Transactional
    public RecursoEstudioResponse agregar(
            Long sesionId,
            RecursoEstudioRequest request,
            String emailAutenticado
    ) {
        SesionTutoria sesion = obtenerSesion(sesionId);
        Usuario autor = obtenerUsuario(emailAutenticado);
        validarParticipante(sesion, autor);

        RecursoEstudio recurso = RecursoEstudio.builder()
                .sesion(sesion)
                .autor(autor)
                .titulo(request.titulo().trim())
                .url(request.url().trim())
                .descripcion(request.descripcion() == null || request.descripcion().isBlank()
                        ? null
                        : request.descripcion().trim())
                .fechaCreacion(LocalDateTime.now(clock))
                .build();

        return mapToResponse(recursoRepository.save(recurso));
    }

    @Transactional(readOnly = true)
    public List<RecursoEstudioResponse> listarPorSesion(Long sesionId, String emailAutenticado) {
        SesionTutoria sesion = obtenerSesion(sesionId);
        Usuario usuario = obtenerUsuario(emailAutenticado);
        validarParticipante(sesion, usuario);

        return recursoRepository.findBySesion_IdOrderByFechaCreacionAsc(sesionId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    private SesionTutoria obtenerSesion(Long sesionId) {
        return sesionRepository.findByIdConDetalle(sesionId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Sesión no encontrada con id: " + sesionId
                ));
    }

    private Usuario obtenerUsuario(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Usuario autenticado no encontrado"
                ));
    }

    private void validarParticipante(SesionTutoria sesion, Usuario usuario) {
        boolean esEstudiante = Objects.equals(usuario.getId(), sesion.getEstudiante().getId());
        boolean esTutor = Objects.equals(usuario.getId(), sesion.getTutor().getId());
        if (!esEstudiante && !esTutor) {
            throw new AccessDeniedException("Solo los participantes de la sesión pueden gestionar sus recursos");
        }
    }

    private RecursoEstudioResponse mapToResponse(RecursoEstudio recurso) {
        Usuario autor = recurso.getAutor();
        return new RecursoEstudioResponse(
                recurso.getId(),
                recurso.getSesion().getId(),
                autor.getId(),
                autor.getNombre() + " " + autor.getApellido(),
                recurso.getTitulo(),
                recurso.getUrl(),
                recurso.getDescripcion(),
                recurso.getFechaCreacion()
        );
    }
}
