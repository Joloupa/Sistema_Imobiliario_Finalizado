package web.sistemaAluguelImovel.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.stereotype.Service;
import web.sistemaAluguelImovel.report.JaspersoftUtil;

@Service
public class RelatoriosService {

    private DataSource dataSource;
    private JaspersoftUtil jaspersoftUtil;

    public RelatoriosService(DataSource dataSource, JaspersoftUtil jaspersoftUtil) {
        this.dataSource = dataSource;
        this.jaspersoftUtil = jaspersoftUtil;
    }

    public byte[] gerarRelatorioTodasVacinasLotes() {
        return jaspersoftUtil.gerarRelatorio("/relatorios/RelatoriodoImovel.jasper", null, dataSource);
    }

    public byte[] gerarRelatorioContrato(Long codigoContrato) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("P_LISTA_CODIGOS_CONTRATO", List.of(codigoContrato));
        return jaspersoftUtil.gerarRelatorioAPartirDoJrxml("/relatorios/RelatoriodoContrato.jrxml", parametros, dataSource);
    }

    // Relatório único consolidando vários contratos (com os dados do imóvel,
    // do proprietário e do contratante de cada um) em um só PDF — reaproveita
    // o mesmo RelatoriodoContrato.jrxml, cujo bloco "detail" já se repete uma
    // vez por contrato retornado pela consulta. Usado tanto para o relatório
    // "meus imóveis e contratos" (como proprietário) quanto para o relatório
    // "imóveis que eu aluguei" (como contratante) na tela Meus Contratos.
    public byte[] gerarRelatorioConsolidadoContratos(List<Long> codigosContrato) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("P_LISTA_CODIGOS_CONTRATO", codigosContrato);
        return jaspersoftUtil.gerarRelatorioAPartirDoJrxml("/relatorios/RelatoriodoContrato.jrxml", parametros, dataSource);
    }

    // Relatório de pagamento (valor mensal, total pago, meses pagos), com os
    // dados do proprietário (tabela imovel) e do contratante (tabela usuario) —
    // usado no botão "Baixar novo relatório de pagamento" da tela Meus Contratos.
    public byte[] gerarRelatorioPagamento(Long codigoContrato) {
        Map<String, Object> parametros = new HashMap<>();
        parametros.put("P_CODIGO_CONTRATO", codigoContrato);
        return jaspersoftUtil.gerarRelatorioAPartirDoJrxml("/relatorios/RelatoriodoPagamento.jrxml", parametros, dataSource);
    }
}