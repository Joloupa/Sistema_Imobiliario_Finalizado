package web.sistemaAluguelImovel.controller;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import web.sistemaAluguelImovel.dto.ContratoDTOInput;
import web.sistemaAluguelImovel.filter.UsuarioFilter;
import web.sistemaAluguelImovel.model.Contrato;
import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.model.StatusImovel;
import web.sistemaAluguelImovel.model.Usuario;
import web.sistemaAluguelImovel.notification.NotificacaoSweetAlert2;
import web.sistemaAluguelImovel.notification.TipoNotificaoSweetAlert2;
import web.sistemaAluguelImovel.pagination.PageWrapper;
import web.sistemaAluguelImovel.service.ContratoService;
import web.sistemaAluguelImovel.service.ImovelService;
import web.sistemaAluguelImovel.service.UsuarioService;

@Controller
public class ContratoController {

    private static final Logger logger = LoggerFactory.getLogger(ContratoController.class);

    private final ContratoService contratoService;
    private final ImovelService imovelService;
    private final UsuarioService usuarioService;

    public ContratoController(ContratoService contratoService, ImovelService imovelService,
            UsuarioService usuarioService) {
        this.contratoService = contratoService;
        this.imovelService = imovelService;
        this.usuarioService = usuarioService;
    }

    // Garante que dataInicioContrato/dataFimContrato sejam sempre interpretados
    // no formato yyyy-MM-dd (padrão enviado pelo <input type="date"> do navegador),
    // independente do formatador global de LocalDate usado nas demais telas.
    @InitBinder
    public void initBinder(WebDataBinder binder) {

        DateTimeFormatter formatoIso = DateTimeFormatter.ISO_LOCAL_DATE;

        PropertyEditorSupport editor = new PropertyEditorSupport() {
            @Override
            public void setAsText(String texto) {
                setValue(texto == null || texto.isBlank() ? null
                        : LocalDate.parse(texto, formatoIso));
            }

            @Override
            public String getAsText() {
                LocalDate valor = (LocalDate) getValue();
                return valor == null ? "" : formatoIso.format(valor);
            }
        };

        binder.registerCustomEditor(LocalDate.class, "dataInicioContrato", editor);
        binder.registerCustomEditor(LocalDate.class, "dataFimContrato", new PropertyEditorSupport() {
            @Override
            public void setAsText(String texto) {
                setValue(texto == null || texto.isBlank() ? null
                        : LocalDate.parse(texto, formatoIso));
            }

            @Override
            public String getAsText() {
                LocalDate valor = (LocalDate) getValue();
                return valor == null ? "" : formatoIso.format(valor);
            }
        });
    }

    @GetMapping("/contrato/cadastrar")
    public String abrirCadastro(ContratoDTOInput dto, Model model, RedirectAttributes atributos) {

        if (dto.getImovelCodigo() == null) {
            atributos.addFlashAttribute("notificacao",
                    new NotificacaoSweetAlert2("Selecione um imóvel disponível para iniciar um contrato.",
                            TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/imovel/abrirpesquisar";
        }

        Imovel imovel = imovelService.buscarPorCodigo(dto.getImovelCodigo());

        if (imovel == null) {
            atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                    "Imóvel não encontrado.", TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/imovel/abrirpesquisar";
        }

        if (imovel.getStatus() != StatusImovel.DISPONIVEL) {
            atributos.addFlashAttribute("notificacao",
                    new NotificacaoSweetAlert2("Somente imóveis com status DISPONÍVEL podem ser contratados.",
                            TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/imovel/abrirpesquisar";
        }

        Usuario proprietario = usuarioService.buscarPeloNome(imovel.getProprietario());

        if (proprietario == null) {
            atributos.addFlashAttribute("notificacao",
                    new NotificacaoSweetAlert2(
                            "Não foi encontrado um usuário cadastrado para o proprietário deste imóvel.",
                            TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/imovel/abrirpesquisar";
        }

        dto.setProprietarioCodigo(proprietario.getCodigo());
        if (dto.getValorMensal() == null) {
            dto.setValorMensal(imovel.getValorAluguel());
        }

        model.addAttribute("contratoDTOInput", dto);
        model.addAttribute("imovel", imovel);
        model.addAttribute("proprietario", proprietario);

        return "contratos/cadastrar :: formulario";
    }

    // Pesquisa AJAX do contratante (mesmo padrão de pesquisa já usado nos
    // módulos de Usuário/Imóvel: filtro + paginação + HTMX), reaproveitando
    // o UsuarioService/UsuarioFilter já existentes.
    @GetMapping("/contrato/pesquisarcontratante")
    public String pesquisarContratante(UsuarioFilter filtro, Model model,
            @RequestParam(required = false) Long proprietarioCodigo,
            @PageableDefault(size = 5) @SortDefault(sort = "codigo",
                    direction = Sort.Direction.ASC) Pageable pageable,
            HttpServletRequest request) {

        Page<Usuario> pagina = usuarioService.pesquisar(filtro, pageable);
        PageWrapper<Usuario> paginaWrapper = new PageWrapper<>(pagina, request);
        model.addAttribute("pagina", paginaWrapper);
        model.addAttribute("proprietarioCodigo", proprietarioCodigo);

        return "contratos/cadastrar :: resultadoContratante";
    }

    @PostMapping("/contrato/cadastrar")
    public String cadastrar(@Valid ContratoDTOInput dto, BindingResult resultado, Model model,
            RedirectAttributes atributos) {

        Contrato contratoSalvo = null;

        if (!resultado.hasErrors()) {
            try {
                contratoSalvo = contratoService.salvar(dto);
            } catch (RuntimeException excecao) {
                resultado.reject("erroContrato", excecao.getMessage());
            }
        }

        if (resultado.hasErrors()) {

            logger.info("O contrato recebido para cadastro não é válido.");
            for (FieldError erro : resultado.getFieldErrors()) {
                logger.info("{}", erro);
            }

            // Recarrega os dados do imóvel/proprietário para reexibir a tela
            Imovel imovel = dto.getImovelCodigo() != null
                    ? imovelService.buscarPorCodigo(dto.getImovelCodigo())
                    : null;
            model.addAttribute("imovel", imovel);

            if (imovel != null) {
                Usuario proprietario = usuarioService.buscarPeloNome(imovel.getProprietario());
                model.addAttribute("proprietario", proprietario);
                // Garante que o campo (mesmo somente leitura) volte a exibir o valor
                // definido pelo proprietário, e não um valor eventualmente adulterado
                // no envio do formulário.
                dto.setValorMensal(imovel.getValorAluguel());
            }

            model.addAttribute("contratoDTOInput", dto);

            return "contratos/cadastrar :: formulario";
        }

        atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                "Contrato cadastrado com sucesso!", TipoNotificaoSweetAlert2.SUCCESS, 4000));

        return "redirect:/contrato/cadastro-sucesso?codigo=" + contratoSalvo.getCodigo();
    }

    @GetMapping("/contrato/cadastro-sucesso")
    public String abrirCadastroSucesso(@RequestParam(required = false) Long codigo, Model model) {
        model.addAttribute("codigo", codigo);
        return "contratos/cadastro-sucesso :: conteudo";
    }

    @GetMapping("/contrato/visualizar/{codigo}")
    public String visualizar(@PathVariable Long codigo, Model model) {
        model.addAttribute("contrato", contratoService.buscarPorCodigo(codigo));
        return "contratos/visualizar :: conteudo";
    }

    // Botão "Visualizar Contrato" da tela de imóveis: recebe o código do
    // IMÓVEL (não do contrato), localiza o contrato ativo vinculado a ele e
    // encaminha para a tela de visualização já existente.
    @GetMapping("/contrato/porimovel/{imovelCodigo}")
    public String visualizarPorImovel(@PathVariable Long imovelCodigo, RedirectAttributes atributos) {

        try {
            Contrato contrato = contratoService.buscarContratoAtivoPorImovel(imovelCodigo);
            return "redirect:/contrato/visualizar/" + contrato.getCodigo();
        } catch (RuntimeException excecao) {
            atributos.addFlashAttribute("notificacao",
                    new NotificacaoSweetAlert2(excecao.getMessage(), TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/imovel/abrirpesquisar";
        }
    }

    // Botão "Visualizar Contratos" da pesquisa de locatários: recebe o código
    // do USUÁRIO e lista TODOS os contratos relacionados a ele (ativos e
    // cancelados) — tanto os imóveis que ele alugou (contratante) quanto os
    // imóveis dele alugados por outras pessoas (proprietário) —, permitindo
    // abrir cada um individualmente ou emitir o relatório consolidado de
    // todos.
    @GetMapping("/contrato/porcontratante/{usuarioCodigo}")
    public String visualizarPorContratante(@PathVariable Long usuarioCodigo, Model model,
            RedirectAttributes atributos) {

        Usuario contratante = usuarioService.buscarPorCodigo(usuarioCodigo);

        if (contratante == null) {
            atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                    "Locatário não encontrado.", TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/usuario/abrirpesquisar";
        }

        List<Contrato> contratos = contratoService.buscarTodosPorContratante(usuarioCodigo);

        if (contratos.isEmpty()) {
            atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                    "Este locatário não possui contratos.", TipoNotificaoSweetAlert2.ERROR, 4000));
            return "redirect:/usuario/abrirpesquisar";
        }

        model.addAttribute("contratante", contratante);
        model.addAttribute("contratos", contratos);

        return "contratos/porcontratante :: conteudo";
    }

    // Tela "Meus Contratos": separa os contratos em que o usuário logado é o
    // contratante (imóveis que ele alugou) dos contratos em que ele é o
    // proprietário (imóveis dele alugados por outras pessoas), cada um com
    // valor mensal, total pago, meses pagos, campo de pagamento e link para
    // o relatório de pagamento.
    @GetMapping("/contrato/meuscontratos")
    public String meusContratos(Model model, Authentication authentication) {

        // Busca o usuário logado de forma resiliente: se houver mais de um
        // cadastro com o mesmo nome (o que faz o findByNome lançar exceção
        // por não conseguir retornar um resultado único), a tela não deve
        // quebrar — apenas trata como usuário não identificado.
        Usuario usuarioLogado = null;
        try {
            usuarioLogado = usuarioService.buscarPeloNome(authentication.getName());
        } catch (RuntimeException excecao) {
            logger.warn("Não foi possível identificar de forma única o usuário logado '{}' "
                    + "para a tela de Meus Contratos: {}", authentication.getName(),
                    excecao.getMessage());
        }

        List<Contrato> contratosComoContratante = usuarioLogado != null
                ? contratoService.buscarComoContratante(usuarioLogado)
                : List.of();

        List<Contrato> contratosComoProprietario = usuarioLogado != null
                ? contratoService.buscarComoProprietario(usuarioLogado)
                : List.of();

        model.addAttribute("contratosComoContratante", contratosComoContratante);
        model.addAttribute("contratosComoProprietario", contratosComoProprietario);

        return "contratos/meuscontratos :: conteudo";
    }

    @PostMapping("/contrato/{codigo}/registrarpagamento")
    public String registrarPagamento(@PathVariable Long codigo,
            @RequestParam(required = false) String origem, RedirectAttributes atributos) {

        try {
            contratoService.registrarPagamento(codigo);
            atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                    "Pagamento registrado com sucesso!", TipoNotificaoSweetAlert2.SUCCESS, 4000));
        } catch (RuntimeException excecao) {
            atributos.addFlashAttribute("notificacao",
                    new NotificacaoSweetAlert2(excecao.getMessage(), TipoNotificaoSweetAlert2.ERROR, 4000));
        }

        if ("meuscontratos".equals(origem)) {
            return "redirect:/contrato/meuscontratos";
        }

        return "redirect:/contrato/visualizar/" + codigo;
    }

    // Cancelamento de contrato: liberado para ADMIN ou para o proprietário do
    // imóvel do próprio contrato (mesmo critério de autorização já usado em
    // ImovelController.podeAlterar para a edição de imóvel).
    private boolean podeCancelar(Contrato contrato, Authentication authentication) {
        if (contrato == null || authentication == null) {
            return false;
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(autoridade -> autoridade.equals("ADMIN"));
        if (isAdmin) {
            return true;
        }
        return contrato.getProprietario() != null
                && authentication.getName() != null
                && authentication.getName().equalsIgnoreCase(contrato.getProprietario().getNome());
    }

    @PostMapping("/contrato/{codigo}/cancelar")
    public String cancelar(@PathVariable Long codigo,
            @RequestParam(required = false) String origem,
            Authentication authentication, RedirectAttributes atributos) {

        Contrato contrato = contratoService.buscarPorCodigo(codigo);

        if (!podeCancelar(contrato, authentication)) {
            atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                    "Você não tem permissão para cancelar este contrato.",
                    TipoNotificaoSweetAlert2.ERROR, 4000));
            return "meuscontratos".equals(origem) ? "redirect:/contrato/meuscontratos"
                    : "redirect:/contrato/visualizar/" + codigo;
        }

        try {
            contratoService.cancelar(codigo);
            atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                    "Contrato cancelado com sucesso! O imóvel voltou a ficar disponível.",
                    TipoNotificaoSweetAlert2.SUCCESS, 4000));
        } catch (RuntimeException excecao) {
            atributos.addFlashAttribute("notificacao",
                    new NotificacaoSweetAlert2(excecao.getMessage(), TipoNotificaoSweetAlert2.ERROR, 4000));
        }

        if ("meuscontratos".equals(origem)) {
            return "redirect:/contrato/meuscontratos";
        }

        return "redirect:/contrato/visualizar/" + codigo;
    }

}
