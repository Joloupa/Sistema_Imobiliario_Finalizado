package web.sistemaAluguelImovel.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import web.sistemaAluguelImovel.model.Login;
import web.sistemaAluguelImovel.repository.LoginRepository;

/**
 * Consulta da tabela "login" — acesso restrito ao papel ADMIN
 * (ver SecurityConfig: /logins/** -> hasAuthority("ADMIN")).
 */
@Controller
@RequestMapping("/logins")
public class LoginsController {

	private final LoginRepository loginRepository;

	public LoginsController(LoginRepository loginRepository) {
		this.loginRepository = loginRepository;
	}

	@GetMapping
	public String listar(Model model) {
		List<Login> logins = loginRepository.findAllByOrderByDataCadastroDesc();
		model.addAttribute("logins", logins);
		return "logins/listar";
	}
}
