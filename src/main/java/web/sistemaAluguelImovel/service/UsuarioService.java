package web.sistemaAluguelImovel.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sistemaAluguelImovel.exception.UsuarioComContratoAtivoException;
import web.sistemaAluguelImovel.exception.UsuarioNaoEncontradoException;
import web.sistemaAluguelImovel.filter.UsuarioFilter;
import web.sistemaAluguelImovel.model.StatusUsuario;
import web.sistemaAluguelImovel.model.Usuario;
import web.sistemaAluguelImovel.repository.ContratoRepository;
import web.sistemaAluguelImovel.repository.UsuarioRepository;

@Service
public class UsuarioService {

    private static final Logger logger = LoggerFactory.getLogger(UsuarioService.class);

    private UsuarioRepository usuarioRepository;
    private ContratoRepository contratoRepository;

    public UsuarioService(UsuarioRepository usuarioRepository, ContratoRepository contratoRepository) {
        this.usuarioRepository = usuarioRepository;
        this.contratoRepository = contratoRepository;
    }

    @Transactional(readOnly = true)
    public Page<Usuario> pesquisar(UsuarioFilter filtro, Pageable pageable) {
        logger.info("Pesquisando usuarios com o filtro {}", filtro);
        return usuarioRepository.pesquisar(filtro, pageable);
    }

    @Transactional(readOnly = true)
    public Usuario buscarPeloCPF(String cpf) {
        return usuarioRepository.findByCpf(cpf);
    }

    @Transactional(readOnly = true) //Metodo adicionado se der problema delete-o
    public Usuario buscarPeloNome(String nome) {
        return usuarioRepository.findFirstByNomeOrderByCodigo(nome);
    }

    @Transactional(readOnly = true)
    public List<Usuario> buscarContendoCPF(String cpf) {
        return usuarioRepository.findByCpfContainingAndStatus(cpf, StatusUsuario.ATIVO);
    }

    @Transactional
    public void salvar(Usuario usuario) {
        logger.info("Salvando usuario: {}", usuario);
        usuarioRepository.save(usuario);
    }

    @Transactional
    public void atualizar(Usuario usuario) {
        logger.info("Atualizando usuario: {}", usuario);
        usuarioRepository.save(usuario);
    }

    // Usuário com contrato ativo (como proprietário ou como contratante)
    // não pode ser removido.
    @Transactional
    public void remover(Long codigo) {
        logger.info("Removendo usuario com código: {}", codigo);
        Usuario usuario = usuarioRepository.findById(codigo).orElse(null);
        if (usuario == null) {
            throw new UsuarioNaoEncontradoException(codigo);
        }
        boolean possuiContratoAtivo = contratoRepository.existsByProprietarioAndAtivoTrue(usuario)
                || contratoRepository.existsByContratanteAndAtivoTrue(usuario);
        if (possuiContratoAtivo) {
            throw new UsuarioComContratoAtivoException(codigo);
        }
        usuarioRepository.deleteById(codigo);
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long codigo) {
        logger.info("Buscando a usuario com código: {}", codigo);
        return usuarioRepository.findByCodigoAndStatus(codigo, StatusUsuario.ATIVO).orElse(null);
    }

    // Usado pelo ADMIN para editar/remover um locatário independentemente do
    // status atual (ATIVO ou INATIVO). O método buscar() acima só encontra
    // locatários ATIVOS, o que impedia editar/remover quem já estivesse
    // INATIVO (ou reativar/editar um locatário previamente removido).
    public Usuario buscarPorCodigo(Long codigo) {
        return usuarioRepository.findById(codigo).orElse(null);
    }
}
