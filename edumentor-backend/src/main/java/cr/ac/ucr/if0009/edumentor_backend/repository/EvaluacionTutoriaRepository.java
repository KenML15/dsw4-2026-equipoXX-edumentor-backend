package cr.ac.ucr.if0009.edumentor_backend.repository;

import cr.ac.ucr.if0009.edumentor_backend.entity.EvaluacionTutoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EvaluacionTutoriaRepository extends JpaRepository<EvaluacionTutoria, Long> {

    Optional<EvaluacionTutoria> findBySesion_Id(Long sesionId);
}
