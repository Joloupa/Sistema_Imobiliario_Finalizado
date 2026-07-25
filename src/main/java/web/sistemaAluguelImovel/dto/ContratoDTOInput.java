package web.sistemaAluguelImovel.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;

import web.sistemaAluguelImovel.model.Contrato;
import web.sistemaAluguelImovel.model.Imovel;
import web.sistemaAluguelImovel.model.Usuario;

public class ContratoDTOInput {

    private Long codigo; //codigo de contrato

    @NotNull
    private Long proprietarioCodigo; //codigo do proprietarioImovel

    @NotNull
    private Long contratanteCodigo; //codigo do contratanteUsuario

    @NotNull
    private Long imovelCodigo; //Codigo do Imovel

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataInicioContrato;

    @NotNull
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate dataFimContrato;

    @NotNull
    private BigDecimal valorMensal;



    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public Long getProprietarioCodigo() {
        return proprietarioCodigo;
    }

    public void setProprietarioCodigo(Long proprietarioCodigo) {
        this.proprietarioCodigo = proprietarioCodigo;
    }

    public Long getContratanteCodigo() {
        return contratanteCodigo;
    }

    public void setContratanteCodigo(Long contratanteCodigo) {
        this.contratanteCodigo = contratanteCodigo;
    }

    public Long getImovelCodigo() {
        return imovelCodigo;
    }

    public void setImovelCodigo(Long imovelCodigo) {
        this.imovelCodigo = imovelCodigo;
    }

    public LocalDate getDataInicioContrato() {
        return dataInicioContrato;
    }

    public void setDataInicioContrato(LocalDate dataInicioContrato) {
        this.dataInicioContrato = dataInicioContrato;
    }

    public LocalDate getDataFimContrato() {
        return dataFimContrato;
    }

    public void setDataFimContrato(LocalDate dataFimContrato) {
        this.dataFimContrato = dataFimContrato;
    }

    public BigDecimal getValorMensal() {
        return valorMensal;
    }

    public void setValorMensal(BigDecimal valorMensal) {
        this.valorMensal = valorMensal;
    }

    public Contrato toContrato() {

        Contrato contrato = new Contrato();

        contrato.setCodigo(codigo);

        Usuario proprietario = new Usuario();
        proprietario.setCodigo(proprietarioCodigo);

        Usuario contratante = new Usuario();
        contratante.setCodigo(contratanteCodigo);

        Imovel imovel = new Imovel();
        imovel.setCodigo(imovelCodigo);

        contrato.setProprietario(proprietario);
        contrato.setContratante(contratante);
        contrato.setImovel(imovel);

        contrato.setDataInicioContrato(dataInicioContrato);
        contrato.setDataFimContrato(dataFimContrato);
        contrato.setValorMensal(valorMensal);

        return contrato;
    }

    // public static ContratoDTOInput fromContrato(Contrato contrato) {

    //     ContratoDTOInput dto = new ContratoDTOInput();

    //     dto.setCodigo(contrato.getCodigo());

    //     if (contrato.getProprietario() != null) {
    //         dto.setProprietarioCodigo(
    //             contrato.getProprietario().getCodigo()
    //         );
    //     }

    //     if (contrato.getLocatario() != null) {
    //         dto.setLocatarioCodigo(
    //             contrato.getLocatario().getCodigo()
    //         );
    //     }

    //     if (contrato.getImovel() != null) {
    //         dto.setImovelCodigo(
    //             contrato.getImovel().getCodigo()
    //         );
    //     }

    //     dto.setDataInicio(contrato.getDataInicio());
    //     dto.setDataFim(contrato.getDataFim());
    //     dto.setValorMensal(contrato.getValorMensal());

    //     return dto;
    // }

    public static ContratoDTOInput fromContrato(
        Contrato contrato) {

    ContratoDTOInput dto =
            new ContratoDTOInput();

    dto.setCodigo(
            contrato.getCodigo());

    if (contrato.getProprietario() != null) {
        dto.setProprietarioCodigo(
                contrato.getProprietario()
                        .getCodigo());
    }

    if (contrato.getContratante() != null) {
        dto.setContratanteCodigo(
                contrato.getContratante()
                        .getCodigo());
    }

    if (contrato.getImovel() != null) {
        dto.setImovelCodigo(
                contrato.getImovel()
                        .getCodigo());
    }

    dto.setDataInicioContrato(
            contrato.getDataInicioContrato());

    dto.setDataFimContrato(
            contrato.getDataFimContrato());

    dto.setValorMensal(
            contrato.getValorMensal());

    return dto;
}
}