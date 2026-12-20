package cl.duoc.gamer.usuarios.repository;

import cl.duoc.gamer.usuarios.model.Empresa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    boolean existsByRut(String rut);
}
