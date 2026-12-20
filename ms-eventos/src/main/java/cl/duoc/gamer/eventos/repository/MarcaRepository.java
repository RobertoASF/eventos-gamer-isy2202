package cl.duoc.gamer.eventos.repository;

import cl.duoc.gamer.eventos.model.Marca;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface MarcaRepository extends JpaRepository<Marca, Long> {

    @EntityGraph(attributePaths = "eventos")
    List<Marca> findByEmpresaIdOrderByNombreAsc(Long empresaId);

    // Buscar siempre junto con la empresa impide llegar a una marca ajena
    Optional<Marca> findByIdAndEmpresaId(Long id, Long empresaId);

    boolean existsByEmpresaIdAndNombreIgnoreCase(Long empresaId, String nombre);

    long countByEmpresaId(Long empresaId);

    @Query("select m.nombre from Marca m join m.eventos e where e.id = :eventoId order by m.nombre")
    List<String> nombresPresentesEn(Long eventoId);
}
