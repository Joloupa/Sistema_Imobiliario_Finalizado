package web.sistemaAluguelImovel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
// import org.springframework.data.repository.query.Param;

import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.model.StatusImovel;
import web.sistemaAluguelImovel.repository.queries.imovel.ImovelQueries;

public interface ImovelRepository extends JpaRepository<Imovel, Long>, ImovelQueries {

    Optional<Imovel> findByCodigoAndStatus(long codigo, StatusImovel status);

    long countByStatus(StatusImovel status);


   @Query("""
    SELECT i
    FROM Imovel i
    WHERE (
        LOWER(i.cidade) LIKE LOWER(CONCAT('%', :termo, '%'))
        OR LOWER(i.bairro) LIKE LOWER(CONCAT('%', :termo, '%'))
        OR LOWER(i.cep) LIKE LOWER(CONCAT('%', :termo, '%'))
        OR LOWER(i.numero) LIKE LOWER(CONCAT('%', :termo, '%'))
    )
    AND i.status = :status
""")
List<Imovel> findByEnderecoContainingIgnoreCaseAndStatus(
    String termo,
    StatusImovel status
);
}
