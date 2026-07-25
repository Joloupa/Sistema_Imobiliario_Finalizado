package web.sistemaAluguelImovel.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import web.sistemaAluguelImovel.dto.ContratoDTOInput;
import web.sistemaAluguelImovel.model.Contrato;
import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.model.StatusImovel;
import web.sistemaAluguelImovel.model.Usuario;
import web.sistemaAluguelImovel.repository.ContratoRepository;
import web.sistemaAluguelImovel.repository.ImovelRepository;
import web.sistemaAluguelImovel.repository.UsuarioRepository;
import web.sistemaAluguelImovel.ProcessadorPagamento;



@Service
public class ContratoService {

        private final ContratoRepository contratoRepository;
        private final UsuarioRepository usuarioRepository;
        private final ImovelRepository imovelRepository;
        private final ProcessadorPagamento processadorPagamento;

        public ContratoService(ContratoRepository contratoRepository,
                        UsuarioRepository usuarioRepository, ImovelRepository imovelRepository,
                        ProcessadorPagamento processadorPagamento) {

                this.contratoRepository = contratoRepository;
                this.usuarioRepository = usuarioRepository;
                this.imovelRepository = imovelRepository;
                this.processadorPagamento = processadorPagamento;
        }

        @Transactional
        public Contrato salvar(ContratoDTOInput dto) {

                Usuario proprietario = usuarioRepository.findById(dto.getProprietarioCodigo())
                                .orElseThrow();

                Usuario contratante = usuarioRepository.findById(dto.getContratanteCodigo())
                                .orElseThrow();

                Imovel imovel = imovelRepository.findById(dto.getImovelCodigo()).orElseThrow();

                if (imovel.getStatus() != StatusImovel.DISPONIVEL) {

                        throw new RuntimeException(
                                        "Somente imóveis com status DISPONÍVEL podem ser contratados.");
                }

                boolean contratoAtivo = contratoRepository.existsByImovelAndAtivoTrue(imovel);

                if (contratoAtivo) {

                        throw new RuntimeException("Este imóvel já possui contrato ativo.");
                }

                // validarProprietario(proprietario, imovel);
                validarContrato(proprietario, contratante, imovel);

                if (dto.getDataFimContrato() != null && dto.getDataInicioContrato() != null
                                && !dto.getDataFimContrato().isAfter(dto.getDataInicioContrato())) {

                        throw new RuntimeException(
                                        "A data de término do contrato deve ser posterior à data de início.");
                }

                Contrato contrato = new Contrato();

                contrato.setProprietario(proprietario);
                contrato.setContratante(contratante);
                contrato.setImovel(imovel);
                contrato.setDataInicioContrato(dto.getDataInicioContrato());
                contrato.setDataFimContrato(dto.getDataFimContrato());
                // O valor mensal é sempre o valor de aluguel definido pelo proprietário
                // no cadastro do imóvel — nunca o valor enviado pelo formulário, para
                // impedir que o contratante altere o valor combinado.
                contrato.setValorMensal(imovel.getValorAluguel());
                contrato.setAtivo(true);

                imovel.setStatus(StatusImovel.ALUGADO);

                imovelRepository.save(imovel);

                Contrato contratoSalvo = contratoRepository.save(contrato);

                // Integração com ProcessadorPagamento
                processadorPagamento.processarPagamento(contratoSalvo.getValorMensal());

                return contratoSalvo;
        }

        public Contrato buscarPorCodigo(Long codigo) {
                return contratoRepository.buscarComDetalhesPorCodigo(codigo).orElseThrow();
        }

        // Usado pelo botão "Visualizar Contrato" na tela de imóveis: localiza o
        // contrato ativo vinculado a um imóvel (só existe um, garantido pela
        // regra existsByImovelAndAtivoTrue já aplicada em salvar()).
        @Transactional(readOnly = true)
        public Contrato buscarContratoAtivoPorImovel(Long imovelCodigo) {
                return contratoRepository.buscarContratoAtivoPorImovel(imovelCodigo)
                                .orElseThrow(() -> new RuntimeException(
                                                "Este imóvel não possui contrato ativo."));
        }

        // Retorna o contrato ativo mais recente de um contratante. Não é mais
        // usado pelo botão "Visualizar Contratos" da pesquisa de locatários
        // (que agora lista TODOS os contratos via buscarTodosPorContratante),
        // mas fica disponível para outros pontos que precisem apenas do
        // contrato ativo atual.
        @Transactional(readOnly = true)
        public Contrato buscarContratoAtivoPorContratante(Long usuarioCodigo) {
                List<Contrato> contratos = contratoRepository
                                .buscarContratosAtivosPorContratante(usuarioCodigo);
                if (contratos.isEmpty()) {
                        throw new RuntimeException("Este locatário não possui contrato ativo.");
                }
                return contratos.get(0);
        }

        // Contratos do usuário logado como contratante (imóveis que ele alugou),
        // usados na tela "Meus Contratos"
        @Transactional(readOnly = true)
        public List<Contrato> buscarComoContratante(Usuario usuario) {
                return contratoRepository.buscarPorContratante(usuario);
        }

        // Usado pela tela "Contratos do Locatário", aberta a partir do botão
        // "Visualizar Contratos" na pesquisa de locatários: retorna TODOS os
        // contratos (ativos e cancelados) relacionados ao usuário, tanto os
        // imóveis que ele alugou (contratante) quanto os imóveis dele
        // alugados por outras pessoas (proprietário), para que o ADMIN
        // consiga ver o histórico completo e emitir o relatório de todos eles
        // (e não apenas o contrato ativo mais recente nem só os contratos em
        // que o usuário é contratante).
        @Transactional(readOnly = true)
        public List<Contrato> buscarTodosPorContratante(Long usuarioCodigo) {
                return contratoRepository.buscarTodosPorContratante(usuarioCodigo);
        }

        // Contratos do usuário logado como proprietário (imóveis dele que foram
        // alugados por outras pessoas), usados na tela "Meus Contratos"
        @Transactional(readOnly = true)
        public List<Contrato> buscarComoProprietario(Usuario usuario) {
                return contratoRepository.buscarPorProprietario(usuario);
        }

        @Transactional(readOnly = true)
        public long contarLocatariosAtivos() {
                return contratoRepository.contarLocatariosAtivos();
        }

        @Transactional
        public Contrato registrarPagamento(Long codigo) {

                Contrato contrato = buscarPorCodigo(codigo);

                if (!Boolean.TRUE.equals(contrato.getAtivo())) {
                        throw new RuntimeException("Não é possível registrar pagamento para um contrato inativo.");
                }

                contrato.registrarPagamento();

                processadorPagamento.processarPagamento(contrato.getValorMensal());

                return contratoRepository.save(contrato);
        }

        // Cancela um contrato ativo: o contrato passa a ter status Cancelado
        // (ativo = false, mesma flag já usada em todo o sistema — em
        // registrarPagamento(), em existsByImovelAndAtivoTrue() e nas telas de
        // "Meus Contratos"/"Visualizar Contrato" — para indicar que o contrato
        // não está mais em vigor) e o imóvel volta a ficar DISPONIVEL, liberado
        // para um novo contrato. A alteração do imóvel é feita diretamente pelo
        // repositório (mesmo padrão já usado em salvar(), acima), pois o guard
        // de ImovelService.atualizar() bloqueia justamente a alteração manual
        // do status de um imóvel Alugado — este é o único caminho autorizado
        // para liberar o imóvel.
        @Transactional
        public Contrato cancelar(Long codigo) {

                Contrato contrato = buscarPorCodigo(codigo);

                if (!Boolean.TRUE.equals(contrato.getAtivo())) {
                        throw new RuntimeException("Este contrato já está cancelado.");
                }

                contrato.setAtivo(false);

                Imovel imovel = contrato.getImovel();
                imovel.setStatus(StatusImovel.DISPONIVEL);
                imovelRepository.save(imovel);

                return contratoRepository.save(contrato);
        }

        // private void validarContrato(Usuario proprietario, Usuario contratante, Imovel imovel) {

        // boolean nomeValidoProprietario =
        // proprietario.getNome().equalsIgnoreCase(imovel.getProprietario());

        // boolean cpfValidoProprietario =
        // proprietario.getCpf().equals(imovel.getCpfProprietario());


        // boolean nomeValidoContratante =
        // proprietario.getNome().equalsIgnoreCase(imovel.getProprietario());

        // boolean cpfValidoContratante = proprietario.getCpf().equals(imovel.get());

        // if (!nomeValidoProprietario || !cpfValidoProprietario) {
        // throw new RuntimeException(
        // "O proprietário informado não corresponde ao proprietário do imóvel.");
        // }
        // }

        private void validarContrato(Usuario proprietario, Usuario contratante, Imovel imovel) {

                boolean nomeValido =
                                proprietario.getNome().equalsIgnoreCase(imovel.getProprietario());

                boolean cpfValido = proprietario.getCpf().equals(imovel.getCpfProprietario());

                if (!nomeValido || !cpfValido) {

                        throw new RuntimeException(
                                        "O proprietário informado não corresponde ao proprietário do imóvel.");
                }

                if (proprietario.getCodigo().equals(contratante.getCodigo())) {

                        throw new RuntimeException(
                                        "Proprietário e contratante não podem ser a mesma pessoa.");
                }
        }
}
