package web.sistemaAluguelImovel.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import web.sistemaAluguelImovel.dto.ImovelDTOInput;
import web.sistemaAluguelImovel.exception.AlteracaoStatusImovelNaoPermitidaException;
import web.sistemaAluguelImovel.exception.ImovelAlugadoException;
import web.sistemaAluguelImovel.exception.ImovelNaoEncontradoException;
import web.sistemaAluguelImovel.filter.ImovelFilter;
import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.model.StatusImovel;
import web.sistemaAluguelImovel.model.TipoImovel;
import web.sistemaAluguelImovel.notification.NotificacaoSweetAlert2;
import web.sistemaAluguelImovel.notification.TipoNotificaoSweetAlert2;
import web.sistemaAluguelImovel.pagination.PageWrapper;
import web.sistemaAluguelImovel.service.ImovelService;
import web.sistemaAluguelImovel.service.UsuarioService; // Adicionado se der problema delete-o
import web.sistemaAluguelImovel.model.Usuario; // Adicionado se der problema delete-o

@Controller
public class ImovelController {

    private static final Logger logger = LoggerFactory.getLogger(ImovelController.class);

    private ImovelService imovelService;
    private UsuarioService usuarioService; // Adicionado se der problema delete-o

    public ImovelController(ImovelService imovelService, UsuarioService usuarioService) {
        this.imovelService = imovelService;
        this.usuarioService = usuarioService; // Adicionado se der problema delete-o
    }

    // Um usuário comum só pode alterar o imóvel que ele mesmo cadastrou
    // (comparado pelo nome de usuário autenticado x nome do proprietário do
    // imóvel); ADMIN pode alterar qualquer imóvel.
    private boolean podeAlterar(Imovel imovel, Authentication authentication) {
        if (imovel == null || authentication == null) {
            return false;
        }
        boolean isAdmin = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(autoridade -> autoridade.equals("ADMIN"));
        if (isAdmin) {
            return true;
        }
        return authentication.getName() != null
                && authentication.getName().equalsIgnoreCase(imovel.getProprietario());
    }

    @GetMapping("/imovel/abrirpesquisar")
    public String abrirPesquisa() {
        return "imoveis/pesquisar :: formulario";
    }

    @GetMapping("/imovel/pesquisar")
    public String pesquisar(ImovelFilter filtro, Model model,

            @PageableDefault(size = 9) @SortDefault(sort = "codigo",
                    direction = Sort.Direction.ASC) Pageable pageable,

            HttpServletRequest request) {

        Page<Imovel> pagina = imovelService.pesquisar(filtro, pageable);

        logger.info("Imoveis pesquisados: {}", pagina.getContent());

        PageWrapper<Imovel> paginaWrapper = new PageWrapper<>(pagina, request);

        model.addAttribute("pagina", paginaWrapper);

        return "imoveis/mostrar :: tabela";
    }

    @GetMapping("/imovel/cadastro-sucesso")
    public String abrirCadastroSucesso() {
        return "imoveis/cadastro-sucesso :: conteudo";
    }

    @GetMapping("/imovel/cadastrar")
    public String abrirCadastro(ImovelDTOInput dto, Model model) {

        // Adicionado: garante o objeto esperado pelo th:object
        model.addAttribute("imovelDTOInput", dto);

        // Envia os valores do enum para o Thymeleaf
        model.addAttribute("tipos", TipoImovel.values());

        return "imoveis/cadastrar :: formulario";
    }

    @PostMapping("/imovel/cadastrar")
    public String cadastrar(@Valid ImovelDTOInput dto, BindingResult resultado,
            RedirectAttributes atributos, Model model) {

        if (resultado.hasErrors()) {

            logger.info("O imóvel recebido para cadastro não é válido.");
            logger.info("Erros encontrados:");

            for (FieldError erro : resultado.getFieldErrors()) {
                logger.info("{}", erro);
            }

            for (ObjectError erro : resultado.getGlobalErrors()) {
                logger.info("{}", erro);
            }

            // Reenvia os enums para o formulário em caso de erro
            model.addAttribute("tipos", TipoImovel.values());

            return "imoveis/cadastrar :: formulario";
        }

        // imovelService.salvar(dto.toImovel()); //Subistituido pelo fragmento de baixo

        // Tenta localizar o usuário para preencher automaticamente o CPF do
        // proprietário, mas a ausência de um usuário com nome correspondente
        // não deve impedir o cadastro do imóvel.
        Usuario usuario;
        try {
            usuario = usuarioService.buscarPeloNome(dto.getProprietario()); //INICIO DO FRAGMENTO
        } catch (RuntimeException excecao) {
            usuario = null;
        }

        if (usuario != null) {
            dto.setCpfProprietario(usuario.getCpf());
        } else if (dto.getCpfProprietario() == null) {
            dto.setCpfProprietario("");
        }

        imovelService.salvar(dto.toImovel()); // FINAL DO FRAGMENTO

        atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                "Imóvel cadastrado com sucesso!", TipoNotificaoSweetAlert2.SUCCESS, 4000));

        return "redirect:/imovel/cadastro-sucesso";
    }

    @GetMapping("/imovel/alterar/{codigo}")
    public String abrirAlterar(@PathVariable Long codigo, Model model, Authentication authentication) {

        Imovel imovel = imovelService.buscarPorCodigo(codigo);

        if (!podeAlterar(imovel, authentication)) {
            return "redirect:/imovel/abrirpesquisar";
        }

        ImovelDTOInput dto = ImovelDTOInput.fromImovel(imovel);

        model.addAttribute("imovelDTOInput", dto);

        // Envia os enums para o select
        model.addAttribute("tipos", TipoImovel.values());

        return "imoveis/alterar :: formulario";
    }

    @PostMapping("/imovel/alterar")
    public String alterar(@Valid ImovelDTOInput dto, BindingResult resultado,
            RedirectAttributes atributos, Model model, Authentication authentication) {

        Imovel imovelAtual = imovelService.buscarPorCodigo(dto.getCodigo());

        if (!podeAlterar(imovelAtual, authentication)) {
            atributos.addFlashAttribute("mensagem", "Você não tem permissão para alterar este imóvel.");
            return "redirect:/mensagem";
        }

        if (resultado.hasErrors()) {

            logger.info("O imóvel recebido para alteração não é válido.");
            logger.info("Erros encontrados:");

            for (FieldError erro : resultado.getFieldErrors()) {
                logger.info("{}", erro);
            }

            for (ObjectError erro : resultado.getGlobalErrors()) {
                logger.info("{}", erro);
            }

            // Reenvia os enums em caso de erro
            model.addAttribute("tipos", TipoImovel.values());

            return "imoveis/alterar :: formulario";
        }

        Imovel imovelAlterado = dto.toImovel();
        imovelAlterado.setDataCadastro(imovelAtual.getDataCadastro());

        try {
            imovelService.atualizar(imovelAlterado);
        } catch (AlteracaoStatusImovelNaoPermitidaException excecao) {

            resultado.reject("statusNaoPermitido", excecao.getMessage());

            model.addAttribute("tipos", TipoImovel.values());

            return "imoveis/alterar :: formulario";
        }

        atributos.addFlashAttribute("notificacao", new NotificacaoSweetAlert2(
                "Imóvel alterado com sucesso!", TipoNotificaoSweetAlert2.SUCCESS, 4000));

        return "redirect:/imovel/abrirpesquisar";
    }

    // Chamado via fetch (AJAX) pela tela Pesquisar Imóveis, para permitir
    // mostrar o resultado com o mesmo componente de notificação (SweetAlert2)
    // já usado no restante do sistema, sem navegar para fora da página nem
    // perder os filtros/paginação da listagem.
    @PostMapping("/imovel/remover/{codigo}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> remover(@PathVariable Long codigo) {
        try {
            imovelService.remover(codigo);
            return ResponseEntity.ok(Map.of(
                    "sucesso", true,
                    "mensagem", "Imóvel removido com sucesso."));

        } catch (ImovelAlugadoException | ImovelNaoEncontradoException excecao) {
            return ResponseEntity.ok(Map.of(
                    "sucesso", false,
                    "mensagem", excecao.getMessage()));
        }
    }
}
