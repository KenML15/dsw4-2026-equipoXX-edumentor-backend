package cr.ac.ucr.if0009.edumentor_backend.repository;

import cr.ac.ucr.if0009.edumentor_backend.entity.RecursoEstudio;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RecursoEstudioRepository extends JpaRepository<RecursoEstudio, Long> {

    @EntityGraph(attributePaths = "autor")
    List<RecursoEstudio> findBySesion_IdOrderByFechaCreacionAsc(Long sesionId);
}
