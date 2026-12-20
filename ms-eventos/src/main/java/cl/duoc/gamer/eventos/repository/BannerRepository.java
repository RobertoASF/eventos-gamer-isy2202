package cl.duoc.gamer.eventos.repository;

import cl.duoc.gamer.eventos.model.Banner;
import cl.duoc.gamer.eventos.model.Seccion;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface BannerRepository extends JpaRepository<Banner, Long> {

    @Query("select b from Banner b where b.activo = true and :seccion member of b.secciones order by b.orden, b.id")
    List<Banner> listarActivos(Seccion seccion);

    @EntityGraph(attributePaths = {"secciones", "contratante"})
    List<Banner> findByContratanteEmpresaIdOrderByIdDesc(Long empresaId);

    Optional<Banner> findByIdAndContratanteEmpresaId(Long id, Long empresaId);

    List<Banner> findByContratanteId(Long marcaId);

    long countByContratanteEmpresaId(Long empresaId);
}
