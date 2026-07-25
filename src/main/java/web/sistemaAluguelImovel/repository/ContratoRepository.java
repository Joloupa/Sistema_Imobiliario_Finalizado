package web.sistemaAluguelImovel.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import web.sistemaAluguelImovel.model.Contrato;
import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.model.Usuario;
import web.sistemaAluguelImovel.repository.queries.contrato.ContratoQueries;

public interface ContratoRepository extends JpaRepository<Contrato, Long>, ContratoQueries {

    boolean existsByImovelAndAtivoTrue(
        Imovel imovel);

    // Usados para impedir a remoção de um usuário que ainda possui contrato
    // ativo (como proprietário ou como contratante) — além de ser uma regra
    // de negócio, evita quebrar a FK contrato -> usuario com um erro de SQL.
    boolean existsByProprietarioAndAtivoTrue(Usuario proprietario);

    boolean existsByContratanteAndAtivoTrue(Usuario contratante);

    // Contratos em que o usuário logado é o CONTRATANTE (imóveis que ele alugou)
    @Query("select c from Contrato c "
            + "join fetch c.proprietario "
            + "join fetch c.contratante "
            + "join fetch c.imovel "
            + "where c.contratante = :usuario "
            + "order by c.codigo desc")
    List<Contrato> buscarPorContratante(@Param("usuario") Usuario usuario);

    // Contratos em que o usuário logado é o PROPRIETÁRIO (imóveis dele que
    // foram alugados por outras pessoas)
    @Query("select c from Contrato c "
            + "join fetch c.proprietario "
            + "join fetch c.contratante "
            + "join fetch c.imovel "
            + "where c.proprietario = :usuario "
            + "order by c.codigo desc")
    List<Contrato> buscarPorProprietario(@Param("usuario") Usuario usuario);

    @Query("select count(distinct c.contratante.codigo) from Contrato c where c.ativo = true")
    long contarLocatariosAtivos();


    @Query("select c from Contrato c "
            + "join fetch c.proprietario "
            + "join fetch c.contratante "
            + "join fetch c.imovel "
            + "where c.imovel.codigo = :imovelCodigo and c.ativo = true")
    Optional<Contrato> buscarContratoAtivoPorImovel(@Param("imovelCodigo") Long imovelCodigo);

    // Usado pelo botão "Visualizar Contrato" na pesquisa de locatários; um
    // contratante, em tese, pode ter mais de um contrato ativo (imóveis
    // diferentes), por isso retorna uma lista ordenada do mais recente para
    // o mais antigo — o mais recente é o exibido.
    @Query("select c from Contrato c "
            + "join fetch c.proprietario "
            + "join fetch c.contratante "
            + "join fetch c.imovel "
            + "where c.contratante.codigo = :usuarioCodigo and c.ativo = true "
            + "order by c.codigo desc")
    List<Contrato> buscarContratosAtivosPorContratante(@Param("usuarioCodigo") Long usuarioCodigo);

    // Usado pela tela "Contratos do Locatário" (botão "Visualizar Contratos"
    // da pesquisa de locatários): retorna TODOS os contratos relacionados ao
    // usuário (ativos e cancelados), tanto os imóveis que ele alugou
    // (contratante) quanto os imóveis dele alugados por outras pessoas
    // (proprietário), para que o usuário consiga ver o histórico completo e
    // emitir o relatório de todos eles.
    @Query("select c from Contrato c "
            + "join fetch c.proprietario "
            + "join fetch c.contratante "
            + "join fetch c.imovel "
            + "where c.contratante.codigo = :usuarioCodigo "
            + "or c.proprietario.codigo = :usuarioCodigo "
            + "order by c.codigo desc")
    List<Contrato> buscarTodosPorContratante(@Param("usuarioCodigo") Long usuarioCodigo);

    @Query("select c from Contrato c "
            + "join fetch c.proprietario "
            + "join fetch c.contratante "
            + "join fetch c.imovel "
            + "where c.codigo = :codigo")
    Optional<Contrato> buscarComDetalhesPorCodigo(@Param("codigo") Long codigo);
}
