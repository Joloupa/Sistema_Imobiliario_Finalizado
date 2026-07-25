package web.sistemaAluguelImovel.filter;

// import java.time.LocalDate;
// import jakarta.persistence.Column;
// import web.sistemaAluguelImovel.model.Imovel;
// import web.sistemaAluguelImovel.model.Usuario;

public class ContratoFilter {

    // private Imovel proprietario;

    // private Usuario contratante;

    // @Column(nullable = false)
    // private LocalDate dataInicioContrato;

    // @Column(nullable = false)
    // private LocalDate dataFimContrato;

    // @Column(nullable = false)
    // private Boolean ativo = true;

    // public Imovel getProprietario() {
    // return proprietario;
    // }

    // public void setProprietario(Imovel proprietario) {
    // this.proprietario = proprietario;
    // }

    // public Usuario getContratante() {
    // return contratante;
    // }

    // public void setContratante(Usuario contratante) {
    // this.contratante = contratante;
    // }

    // public LocalDate getDataInicioContrato() {
    // return dataInicioContrato;
    // }

    // public void setDataInicioContrato(LocalDate dataInicioContrato) {
    // this.dataInicioContrato = dataInicioContrato;
    // }

    // public LocalDate getDataFimContrato() {
    // return dataFimContrato;
    // }

    // public void setDataFimContrato(LocalDate dataFimContrato) {
    // this.dataFimContrato = dataFimContrato;
    // }

    // public Boolean getAtivo() {
    // return ativo;
    // }

    // public void setAtivo(Boolean ativo) {
    // this.ativo = ativo;
    // }

    // @Override
    // public String toString() {
    // return "proprietario: " + proprietario + "\ncontratante: " + contratante
    // + "\ndataInicioContrato: " + dataInicioContrato + "\ndataFimContrato: "
    // + dataFimContrato + "\nativo: " + ativo;
    // }


    private String proprietario;

    private String contratante;

    private String cidade;

    public String getProprietario() {
        return proprietario;
    }

    public void setProprietario(String proprietario) {
        this.proprietario = proprietario;
    }

    public String getContratante() {
        return contratante;
    }

    public void setContratante(String contratante) {
        this.contratante = contratante;
    }

    public String getCidade() {
        return cidade;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    @Override
    public String toString() {
        return "proprietario: " + proprietario + "\ncontratante: " + contratante + "\ncidade: "
                + cidade;
    }

    

}
