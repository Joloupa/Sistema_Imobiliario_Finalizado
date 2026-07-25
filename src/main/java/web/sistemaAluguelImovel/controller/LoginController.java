package web.sistemaAluguelImovel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller responsável por exibir a página de login do sistema.
 *
 * A autenticação em si (validação de usuário/senha) é tratada pelo
 * Spring Security, já configurado em {@code SecurityConfig}
 * (formLogin com loginPage("/login")). Este controller apenas resolve
 * a view exibida em "/login" e repassa os parâmetros que o próprio
 * Spring Security adiciona à URL de redirecionamento
 * (?error e ?logout) para que a tela exiba as mensagens adequadas.
 */
@Controller
public class LoginController {

    @GetMapping("/login")
    public String abrirLogin(
            @RequestParam(value = "error", required = false) String erro,
            @RequestParam(value = "logout", required = false) String logout,
            Model model) {

        model.addAttribute("erro", erro != null);
        model.addAttribute("logout", logout != null);

        return "login";
    }

}
