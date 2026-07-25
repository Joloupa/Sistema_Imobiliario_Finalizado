package web.sistemaAluguelImovel.service; 

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.sistemaAluguelImovel.exception.AlteracaoStatusImovelNaoPermitidaException;
import web.sistemaAluguelImovel.exception.ImovelAlugadoException;
import web.sistemaAluguelImovel.exception.ImovelNaoEncontradoException;
import web.sistemaAluguelImovel.filter.ImovelFilter;
import web.sistemaAluguelImovel.model.StatusImovel;
import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.repository.ImovelRepository; 

@Service 
public class ImovelService {

    private static final Logger logger = LoggerFactory.getLogger(ImovelService.class); 

    private ImovelRepository imovelRepository;

    public ImovelService(ImovelRepository imovelRepository) {
        this.imovelRepository = imovelRepository;
    }

    @Transactional(readOnly = true)
    public List<Imovel> pesquisar(ImovelFilter filtro) {
        logger.info("Pesquisando imoveis com o filtro {}", filtro);
        return imovelRepository.pesquisar(filtro);
    }

    @Transactional(readOnly = true)
    public Page<Imovel> pesquisar(ImovelFilter filtro, Pageable pageable) {
        logger.info("Pesquisando imoveis com o filtro {}", filtro);
        return imovelRepository.pesquisar(filtro, pageable);
    }

    @Transactional(readOnly = true)
    public long contarTotal() {
        return imovelRepository.count();
    }

    @Transactional(readOnly = true)
    public long contarPorStatus(StatusImovel status) {
        return imovelRepository.countByStatus(status);
    }

    @Transactional
    public void salvar(Imovel imovel) { 
        logger.info("Salvando imovel: {}", imovel); 
        imovelRepository.save(imovel); 
    } 

    // Um imóvel ALUGADO só pode voltar a ficar DISPONIVEL através do
    // cancelamento do contrato vinculado (ContratoService.cancelar), nunca
    // por uma edição manual do status neste formulário — isso evita que o
    // imóvel fique "livre" para novo contrato enquanto o contrato antigo
    // ainda está ativo e vinculado a ele.
    @Transactional 
    public void atualizar(Imovel imovel) { 
        logger.info("Atualizando imovel: {}", imovel); 

        Imovel imovelAtual = imovelRepository.findById(imovel.getCodigo())
                .orElseThrow(() -> new ImovelNaoEncontradoException(imovel.getCodigo()));

        if (imovelAtual.getStatus() == StatusImovel.ALUGADO
                && imovel.getStatus() != StatusImovel.ALUGADO) {
            throw new AlteracaoStatusImovelNaoPermitidaException(imovel.getCodigo());
        }

        imovelRepository.save(imovel);
    } 

    // Imóvel ALUGADO não pode ser removido (há contrato ativo associado a
    // ele); DISPONIVEL e INDISPONIVEL podem ser removidos normalmente.
    @Transactional 
    public void remover(Long codigo) { 
        logger.info("Removendo imovel com código: {}", codigo); 
        Imovel imovel = imovelRepository.findById(codigo).orElse(null);
        if (imovel == null) {
            throw new ImovelNaoEncontradoException(codigo);
        }
        if (imovel.getStatus() == StatusImovel.ALUGADO) {
            throw new ImovelAlugadoException(codigo);
        }
        imovelRepository.deleteById(codigo); 
    } 

    @Transactional(readOnly = true)
    public Imovel buscar(Long codigo) {
        logger.info("Buscando o imovel com código: {}", codigo);
        return imovelRepository.findByCodigoAndStatus(codigo, StatusImovel.DISPONIVEL).orElse(null);
    }

    // Adicionado para o fluxo de assinatura de contrato: busca o imóvel
    // independente do status (buscar() acima só retorna imóveis DISPONIVEL,
    // o que impede diferenciar "imóvel inexistente" de "imóvel indisponível").
    @Transactional(readOnly = true)
    public Imovel buscarPorCodigo(Long codigo) {
        logger.info("Buscando o imovel (qualquer status) com código: {}", codigo);
        return imovelRepository.findById(codigo).orElse(null);
    }

    @Transactional(readOnly = true)
    public List<Imovel> pesquisarGeral(String busca) {
        return imovelRepository.pesquisarGeral(busca);
    }

    //Neste campo é relacionado a localização do imovel
    @Transactional(readOnly = true)
public List<Imovel> buscarPeloImovel(String termo) {
    return imovelRepository.findByEnderecoContainingIgnoreCaseAndStatus(
        termo,
        StatusImovel.DISPONIVEL
    );
}
} 