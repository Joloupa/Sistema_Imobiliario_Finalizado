package web.sistemaAluguelImovel.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

/**
 * Registro de cada login (nome de usuário) cadastrado no sistema.
 * Somente ADMIN tem acesso a esta tabela (ver SecurityConfig / LoginsController).
 */
@Entity
@Table(name = "login")
public class Login implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @SequenceGenerator(name = "gerador10", sequenceName = "login_codigo_seq", allocationSize = 1)
    @GeneratedValue(generator = "gerador10", strategy = GenerationType.SEQUENCE)
    private Long codigo;

    @Column(name = "nome_usuario", nullable = false)
    private String nomeUsuario;

    @Column(name = "data_cadastro", nullable = false)
    private LocalDateTime dataCadastro;

    public Login() {
    }

    public Login(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
        this.dataCadastro = LocalDateTime.now();
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNomeUsuario() {
        return nomeUsuario;
    }

    public void setNomeUsuario(String nomeUsuario) {
        this.nomeUsuario = nomeUsuario;
    }

    public LocalDateTime getDataCadastro() {
        return dataCadastro;
    }

    public void setDataCadastro(LocalDateTime dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        Login other = (Login) obj;
        return Objects.equals(codigo, other.codigo);
    }

}
