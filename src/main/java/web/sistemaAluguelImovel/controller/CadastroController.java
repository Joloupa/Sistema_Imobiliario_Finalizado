package web.sistemaAluguelImovel.controller;

import java.beans.PropertyEditorSupport;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import web.sistemaAluguelImovel.dto.CadastroDTOInput;
import web.sistemaAluguelImovel.model.Papel;
import web.sistemaAluguelImovel.model.UsuarioPapel;
import web.sistemaAluguelImovel.notification.NotificacaoSweetAlert2;
import web.sistemaAluguelImovel.notification.TipoNotificaoSweetAlert2;
import web.sistemaAluguelImovel.repository.PapelRepository;
import web.sistemaAluguelImovel.service.CadastroUsuarioPapelService;

/**
 * Autocadastro público. Qualquer pessoa não autenticada pode criar sua
 * própria conta aqui (/cadastro, liberado em SecurityConfig). Diferente de
 * /usuariopapel/cadastrar (restrito a ADMIN), aqui não há escolha de papel:
 * toda conta criada por este fluxo recebe automaticamente o papel USUARIO
 * (usuário comum).
 */
@Controller
public class CadastroController {

    private static final Logger logger = LoggerFactory.getLogger(CadastroController.class);

    private static final String PAPEL_USUARIO_COMUM = "USUARIO";

    private final PapelRepository papelRepository;
    private final CadastroUsuarioPapelService cadastroUsuarioPapelService;
    private final PasswordEncoder passwordEncoder;

    public CadastroController(PapelRepository papelRepository,
            CadastroUsuarioPapelService cadastroUsuarioPapelService, PasswordEncoder passwordEncoder) {
        this.papelRepository = papelRepository;
        this.cadastroUsuarioPapelService = cadastroUsuarioPapelService;
        this.passwordEncoder = passwordEncoder;
    }

    // Garante que o campo "data" (data de nascimento) seja interpretado no
    // formato yyyy-MM-dd (padrão enviado pelo <input type="date"> do
    // navegador), independente do formatador global de LocalDate (dd/MM/yyyy)
    // usado nas demais telas do sistema.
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

        binder.registerCustomEditor(LocalDate.class, "data", editor);
    }

    @GetMapping("/cadastro")
    public String abrirCadastro(CadastroDTOInput cadastroDTOInput) {
        return "cadastro/cadastrar";
    }

    @PostMapping("/cadastro")
    public String cadastrar(@Valid CadastroDTOInput cadastroDTOInput, BindingResult resultado,
            RedirectAttributes redirectAttributes) {

        if (resultado.hasErrors()) {
            logger.info("O cadastro de usuário comum recebido não é válido.");
            for (FieldError erro : resultado.getFieldErrors()) {
                logger.info("{}", erro);
            }
            return "cadastro/cadastrar";
        }

        Papel papelUsuarioComum = papelRepository.findByNomeIgnoreCase(PAPEL_USUARIO_COMUM);
        if (papelUsuarioComum == null) {
            resultado.reject("papel.inexistente",
                    "Não foi possível concluir o cadastro. Contate o administrador do sistema.");
            return "cadastro/cadastrar";
        }

        UsuarioPapel usuarioPapel = cadastroDTOInput.toUsuarioPapel();
        usuarioPapel.setSenha(passwordEncoder.encode(cadastroDTOInput.getSenha()));
        usuarioPapel.setPapeis(List.of(papelUsuarioComum));

        cadastroUsuarioPapelService.salvar(usuarioPapel);

        redirectAttributes.addFlashAttribute("notificacaoSA2", new NotificacaoSweetAlert2(
                "Cadastro efetuado com sucesso! Faça login para continuar.",
                TipoNotificaoSweetAlert2.SUCCESS, 4000));

        return "redirect:/login";
    }

}
