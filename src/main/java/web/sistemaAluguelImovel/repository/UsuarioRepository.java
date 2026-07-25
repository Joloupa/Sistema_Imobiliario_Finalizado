package web.sistemaAluguelImovel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import web.sistemaAluguelImovel.model.StatusUsuario;
import web.sistemaAluguelImovel.model.Usuario;
import web.sistemaAluguelImovel.repository.queries.usuario.UsuarioQueries;

public interface UsuarioRepository extends JpaRepository<Usuario, Long>, UsuarioQueries {

    Optional<Usuario> findByCodigoAndStatus(long codigo, StatusUsuario status);

      @Query("SELECT u FROM Usuario u WHERE " +
       "REPLACE(REPLACE(u.cpf, '.', ''), '-', '') LIKE %:cpf% " +
       "AND u.status = :status")
    List<Usuario> findByCpfContainingAndStatus(String cpf, StatusUsuario status);

    Usuario findByCpf(String cpf);

    Usuario findFirstByNomeOrderByCodigo(String nome); //Se der problema delete-o

}
