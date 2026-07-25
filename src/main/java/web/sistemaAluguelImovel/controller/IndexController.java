package web.sistemaAluguelImovel.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import web.sistemaAluguelImovel.model.StatusImovel;
import web.sistemaAluguelImovel.service.ContratoService;
import web.sistemaAluguelImovel.service.ImovelService;

@Controller
public class IndexController {

	private final ImovelService imovelService;
	private final ContratoService contratoService;

	public IndexController(ImovelService imovelService, ContratoService contratoService) {
		this.imovelService = imovelService;
		this.contratoService = contratoService;
	}

	@GetMapping(value = {"/", "/index.html"} )
	public String index(Model model) {

		model.addAttribute("totalImoveis", imovelService.contarTotal());
		model.addAttribute("totalDisponiveis", imovelService.contarPorStatus(StatusImovel.DISPONIVEL));
		model.addAttribute("totalAlugados", imovelService.contarPorStatus(StatusImovel.ALUGADO));
		model.addAttribute("totalLocatarios", contratoService.contarLocatariosAtivos());

		return "index";
	}

	@GetMapping("/mensagem")
    public String mostrarMensagem() {
        return "mensagem :: texto";
    }
	
}
