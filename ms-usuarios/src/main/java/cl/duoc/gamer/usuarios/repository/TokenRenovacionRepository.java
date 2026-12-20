package cl.duoc.gamer.usuarios.repository;

import cl.duoc.gamer.usuarios.model.TokenRenovacion;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface TokenRenovacionRepository extends JpaRepository<TokenRenovacion, Long> {

    @EntityGraph(attributePaths = {"usuario", "usuario.rol"})
    Optional<TokenRenovacion> findByHash(String hash);

    // Devuelve 1 solo a la primera peticion, aunque lleguen dos al mismo tiempo con el mismo token
    @Modifying
    @Query("update TokenRenovacion t set t.usado = true where t.id = :id and t.usado = false")
    int marcarUsado(Long id);

    @Modifying
    @Query("delete from TokenRenovacion t where t.familia = :familia")
    int eliminarFamilia(String familia);

    @Modifying
    @Query("delete from TokenRenovacion t where t.expira < :fecha")
    int eliminarVencidos(LocalDateTime fecha);
}
