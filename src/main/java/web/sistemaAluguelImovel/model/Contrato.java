package web.sistemaAluguelImovel.model;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;



@Entity
@Table(name = "contrato")
public class Contrato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietario_codigo", nullable = false)
    private Usuario proprietario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contratante_codigo", nullable = false)
    private Usuario contratante;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "imovel_codigo", nullable = false)
    private Imovel imovel;

    @Column(nullable = false)
    private LocalDate dataInicioContrato;

    @Column(nullable = false)
    private LocalDate dataFimContrato;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorMensal;

    @Column(precision = 10, scale = 2)
    private BigDecimal totalPago = BigDecimal.ZERO;

    @Column
    private Integer mesesPagos = 0;

    @Column(nullable = false)
    private Boolean ativo = true;



    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public Usuario getProprietario() {
        return proprietario;
    }

    public void setProprietario(Usuario proprietario) {
        this.proprietario = proprietario;
    }

    public Usuario getContratante() {
        return contratante;
    }

    public void setContratante(Usuario contratante) {
        this.contratante = contratante;
    }

    public Imovel getImovel() {
        return imovel;
    }

    public void setImovel(Imovel imovel) {
        this.imovel = imovel;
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

    public BigDecimal getTotalPago() {
        return totalPago;
    }

    public void setTotalPago(BigDecimal totalPago) {
        this.totalPago = totalPago;
    }

    public Integer getMesesPagos() {
        return mesesPagos;
    }

    public void setMesesPagos(Integer mesesPagos) {
        this.mesesPagos = mesesPagos;
    }

    public Boolean getAtivo() {
        return ativo;
    }

    public void setAtivo(Boolean ativo) {
        this.ativo = ativo;
    }

    public void registrarPagamento() {

        if (mesesPagos == null) {
            mesesPagos = 0;
        }

        mesesPagos++;

        totalPago = valorMensal.multiply(BigDecimal.valueOf(mesesPagos));
    }

    @Override
    public String toString() {
        return "codigo: " + codigo + "\nproprietario: " + proprietario + "\ncontratante: "
                + contratante + "\nimovel: " + imovel + "\ndataInicioContrato: "
                + dataInicioContrato + "\ndataFimContrato: " + dataFimContrato + "\nvalorMensal: "
                + valorMensal + "\nativo: " + ativo;
    }

    @Override
    public int hashCode() {
        return codigo == null ? 0 : codigo.hashCode();
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj)
            return true;

        if (obj == null)
            return false;

        if (getClass() != obj.getClass())
            return false;

        Contrato other = (Contrato) obj;

        if (codigo == null || other.codigo == null)
            return false;

        return codigo.equals(other.codigo);
    }


}
