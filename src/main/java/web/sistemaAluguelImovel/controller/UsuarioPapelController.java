package web.sistemaAluguelImovel.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
// import web.sistemaAluguelImovel.dto.UsuarioDTOInput;
import web.sistemaAluguelImovel.dto.UsuarioPapelDTOInput;
import web.sistemaAluguelImovel.model.Papel;
import web.sistemaAluguelImovel.notification.NotificacaoSweetAlert2;
import web.sistemaAluguelImovel.notification.TipoNotificaoSweetAlert2;
import web.sistemaAluguelImovel.repository.PapelRepository;
import web.sistemaAluguelImovel.service.CadastroUsuarioPapelService;

@Controller
@RequestMapping("/usuariopapel")
public class UsuarioPapelController {

	private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);
	
	private PapelRepository papelRepository;
	private CadastroUsuarioPapelService cadastroUsuarioPapelService;
	private PasswordEncoder passwordEncoder;
	
	public UsuarioPapelController(PapelRepository papelRepository, CadastroUsuarioPapelService cadastroUsuarioPapelService,
			PasswordEncoder passwordEncoder) {
		this.papelRepository = papelRepository;
		this.cadastroUsuarioPapelService = cadastroUsuarioPapelService;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/cadastrar")
	public String abrirCadastroUsuarioPapel(UsuarioPapelDTOInput usuarioPapel, Model model) {
		List<Papel> papeis = papelRepository.findAll();
		model.addAttribute("todosPapeis", papeis);
		return "usuariopapel/cadastrar :: formulario";
	}
	
	@PostMapping("/cadastrar")
	public String cadastrarNovoUsuarioPapel(@Valid UsuarioPapelDTOInput usuarioPapel, BindingResult resultado, Model model, RedirectAttributes redirectAttributes) {
		if (resultado.hasErrors()) {
			logger.info("O usuarioPapel recebido para cadastrar não é válido.");
			logger.info("Erros encontrados:");
			for (FieldError erro : resultado.getFieldErrors()) {
				logger.info("{}", erro);
			}
			List<Papel> papeis = papelRepository.findAll();
			model.addAttribute("todosPapeis", papeis);
			return "usuariopapel/cadastrar :: formulario";
		} else {
			usuarioPapel.setAtivo(true);
			usuarioPapel.setSenha(passwordEncoder.encode(usuarioPapel.getSenha()));
			cadastroUsuarioPapelService.salvar(usuarioPapel.toUsuarioPapel());
			redirectAttributes.addFlashAttribute("notificacaoSA2", new NotificacaoSweetAlert2("Cadastro de usuárioPapel efetuado com sucesso.",
                    TipoNotificaoSweetAlert2.SUCCESS, 4000));
			return "redirect:/usuariopapel/cadastrar";
		}
	}
	
	// @GetMapping("/cadastrosucesso")
	// public String mostrarCadastroSucesso(String mensagem, Usuario usuario, Model model) {
	// 	List<Papel> papeis = papelRepository.findAll();
	// 	model.addAttribute("todosPapeis", papeis);
	// 	if (mensagem != null && !mensagem.isEmpty()) {
    //         model.addAttribute("notificacaoSA2", new NotificacaoSweetAlert2(mensagem,
    //                 TipoNotificaoSweetAlert2.SUCCESS, 4000));
    //     }
	// 	return "usuario/cadastrar :: formulario";
	// }
}
