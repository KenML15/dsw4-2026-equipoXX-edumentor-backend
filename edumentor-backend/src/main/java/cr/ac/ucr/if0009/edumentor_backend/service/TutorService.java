package cr.ac.ucr.if0009.edumentor_backend.service;

import cr.ac.ucr.if0009.edumentor_backend.dto.TutorResumenResponse;
import cr.ac.ucr.if0009.edumentor_backend.entity.Rol;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.exception.RecursoNoEncontradoException;
import cr.ac.ucr.if0009.edumentor_backend.exception.ReglaNegocioException;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TutorService {

    private final UsuarioRepository usuarioRepository;

    @Transactional(readOnly = true)
    public TutorResumenResponse obtenerPerfil(Long id) {
        Usuario tutor = usuarioRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Tutor no encontrado con id: " + id));
        if (tutor.getRol() != Rol.TUTOR) {
            throw new ReglaNegocioException("El usuario indicado no tiene el rol de TUTOR");
        }

        return new TutorResumenResponse(
                tutor.getId(),
                tutor.getNombre() + " " + tutor.getApellido(),
                tutor.getPromedioCalificacion(),
                tutor.getTotalEvaluaciones()
        );
    }
}
