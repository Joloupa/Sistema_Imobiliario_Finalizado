package web.sistemaAluguelImovel.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import web.sistemaAluguelImovel.model.Contrato;
import web.sistemaAluguelImovel.model.Usuario;
import web.sistemaAluguelImovel.service.ContratoService;
import web.sistemaAluguelImovel.service.RelatoriosService;
import web.sistemaAluguelImovel.service.UsuarioService;

@Controller
public class RelatoriosController {

    private static final Logger logger = LoggerFactory.getLogger(RelatoriosController.class);

    private final RelatoriosService relatorioService;
    private final ContratoService contratoService;
    private final UsuarioService usuarioService;

    // @GetMapping("/relatorios/todasvacinas")
    // public ResponseEntity<Void> triggerDownload(HttpServletResponse response) {
    //     response.setHeader("HX-Redirect", "/relatorios/todasvacinasreal");
    //     return new ResponseEntity<>(HttpStatus.OK);
    // }


    public RelatoriosController(RelatoriosService relatorioService, ContratoService contratoService,
            UsuarioService usuarioService) {
        this.relatorioService = relatorioService;
        this.contratoService = contratoService;
        this.usuarioService = usuarioService;
    }

    //ESTA TEMPORARIAMENTE DOCUMENTADO ATÉ CONSERTAR O MEU RELATORIO
    @GetMapping("/relatorios/todasvacinas")
    public ResponseEntity<byte[]> gerarRelatorioComplexoTodasVacinasLotes() {
        logger.debug("Gerando relatório complexo de todos os imoveis");

        byte[] relatorio = relatorioService.gerarRelatorioTodasVacinasLotes();

        logger.debug("Relatório complexo de todos os imoveis");
        logger.debug("Retornando o relatório complexo de todos os imoveis");
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=VacinasComLotes.pdf")
                .body(relatorio);
    }

    // Relatório único com todos os imóveis do usuário logado como
    // proprietário e os respectivos contratos, tudo em um só PDF.
    @GetMapping("/relatorios/meuscontratos/proprietario")
    public ResponseEntity<byte[]> gerarRelatorioConsolidadoProprietario(Authentication authentication) {
        logger.debug("Gerando relatório consolidado de imóveis e contratos como proprietário para '{}'",
                authentication.getName());

        List<Long> codigosContrato = codigosContratoComoProprietario(authentication);
        byte[] relatorio = relatorioService.gerarRelatorioConsolidadoContratos(codigosContrato);

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=MeusImoveisEContratos.pdf")
                .body(relatorio);
    }

    // Relatório único com todos os contratos em que o usuário logado é o
    // contratante (imóveis que ele alugou), tudo em um só PDF.
    @GetMapping("/relatorios/meuscontratos/contratante")
    public ResponseEntity<byte[]> gerarRelatorioConsolidadoContratante(Authentication authentication) {
        logger.debug("Gerando relatório consolidado de imóveis alugados como contratante para '{}'",
                authentication.getName());

        List<Long> codigosContrato = codigosContratoComoContratante(authentication);
        byte[] relatorio = relatorioService.gerarRelatorioConsolidadoContratos(codigosContrato);

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=ImoveisQueAluguei.pdf")
                .body(relatorio);
    }

    private List<Long> codigosContratoComoProprietario(Authentication authentication) {
        Usuario usuarioLogado = buscarUsuarioLogado(authentication);
        return usuarioLogado != null
                ? contratoService.buscarComoProprietario(usuarioLogado).stream().map(Contrato::getCodigo).toList()
                : List.of();
    }

    private List<Long> codigosContratoComoContratante(Authentication authentication) {
        Usuario usuarioLogado = buscarUsuarioLogado(authentication);
        return usuarioLogado != null
                ? contratoService.buscarComoContratante(usuarioLogado).stream().map(Contrato::getCodigo).toList()
                : List.of();
    }

    // Busca resiliente do usuário logado: se houver mais de um cadastro com o
    // mesmo nome (o que faz buscarPeloNome lançar exceção por não conseguir
    // retornar um resultado único), o relatório não deve quebrar — apenas
    // sai vazio, em vez de lançar erro 500.
    private Usuario buscarUsuarioLogado(Authentication authentication) {
        try {
            return usuarioService.buscarPeloNome(authentication.getName());
        } catch (RuntimeException excecao) {
            logger.warn("Não foi possível identificar de forma única o usuário logado '{}' "
                    + "para o relatório consolidado: {}", authentication.getName(), excecao.getMessage());
            return null;
        }
    }

    // Relatório único com TODOS os contratos (ativos e cancelados) de um
    // locatário específico, tudo em um só PDF — usado na tela "Contratos do
    // Locatário", aberta a partir do botão "Visualizar Contratos" na
    // pesquisa de locatários (tela do ADMIN).
    @GetMapping("/relatorios/contrato/porcontratante/{usuarioCodigo}")
    public ResponseEntity<byte[]> gerarRelatorioConsolidadoPorContratante(@PathVariable Long usuarioCodigo) {
        logger.debug("Gerando relatório consolidado de contratos do locatário {}", usuarioCodigo);

        List<Long> codigosContrato = contratoService.buscarTodosPorContratante(usuarioCodigo).stream()
                .map(Contrato::getCodigo).toList();

        byte[] relatorio = relatorioService.gerarRelatorioConsolidadoContratos(codigosContrato);

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=ContratosDoLocatario" + usuarioCodigo + ".pdf")
                .body(relatorio);
    }

    @GetMapping("/relatorios/contrato/{codigo}")
    public ResponseEntity<byte[]> gerarRelatorioContrato(@PathVariable Long codigo) {
        logger.debug("Gerando relatório do contrato {}", codigo);

        byte[] relatorio = relatorioService.gerarRelatorioContrato(codigo);

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Contrato" + codigo + ".pdf")
                .body(relatorio);
    }

    @GetMapping("/relatorios/contrato/{codigo}/pagamento")
    public ResponseEntity<byte[]> gerarRelatorioPagamento(@PathVariable Long codigo) {
        logger.debug("Gerando relatório de pagamento do contrato {}", codigo);

        byte[] relatorio = relatorioService.gerarRelatorioPagamento(codigo);

        return ResponseEntity.ok().header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_PDF_VALUE)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=Pagamento" + codigo + ".pdf")
                .body(relatorio);
    }

}
