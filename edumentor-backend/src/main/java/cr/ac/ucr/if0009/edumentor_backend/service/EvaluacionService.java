package cr.ac.ucr.if0009.edumentor_backend.service;

import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionRequest;
import cr.ac.ucr.if0009.edumentor_backend.dto.EvaluacionResponse;
import cr.ac.ucr.if0009.edumentor_backend.entity.EvaluacionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.SesionTutoria;
import cr.ac.ucr.if0009.edumentor_backend.entity.Usuario;
import cr.ac.ucr.if0009.edumentor_backend.exception.ReglaNegocioException;
import cr.ac.ucr.if0009.edumentor_backend.repository.EvaluacionTutoriaRepository;
import cr.ac.ucr.if0009.edumentor_backend.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class EvaluacionService {

    private final EvaluacionTutoriaRepository evaluacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final SesionService sesionService;
    private final Clock clock;

    @Transactional
    public EvaluacionResponse evaluar(Long sesionId, EvaluacionRequest request, String emailEstudiante) {
        validarCalificacion(request.calificacion());

        SesionTutoria sesion = sesionService.marcarComoEvaluada(sesionId, emailEstudiante);
        EvaluacionTutoria evaluacion = EvaluacionTutoria.builder()
                .sesion(sesion)
                .calificacion(request.calificacion())
                .comentario(request.comentario() == null || request.comentario().isBlank()
                        ? null
                        : request.comentario().trim())
                .fechaCreacion(LocalDateTime.now(clock))
                .build();
        evaluacion = evaluacionRepository.save(evaluacion);

        actualizarPromedioTutor(sesion.getTutor(), request.calificacion());

        return new EvaluacionResponse(
                evaluacion.getId(),
                sesion.getId(),
                evaluacion.getCalificacion(),
                evaluacion.getComentario(),
                evaluacion.getFechaCreacion()
        );
    }

    private void validarCalificacion(Integer calificacion) {
        if (calificacion == null || calificacion < 1 || calificacion > 5) {
            throw new ReglaNegocioException("La calificación debe estar entre 1 y 5");
        }
    }

    private void actualizarPromedioTutor(Usuario tutor, int calificacion) {
        int totalActual = tutor.getTotalEvaluaciones() == null ? 0 : tutor.getTotalEvaluaciones();
        double promedioActual = tutor.getPromedioCalificacion() == null ? 0.0 : tutor.getPromedioCalificacion();
        int totalActualizado = totalActual + 1;
        double promedioActualizado = (promedioActual * totalActual + calificacion) / totalActualizado;

        tutor.setPromedioCalificacion(promedioActualizado);
        tutor.setTotalEvaluaciones(totalActualizado);
        usuarioRepository.save(tutor);
    }
}
