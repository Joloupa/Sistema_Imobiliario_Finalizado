package web.sistemaAluguelImovel.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import web.sistemaAluguelImovel.model.Papel;
import web.sistemaAluguelImovel.model.UsuarioPapel;
import web.sistemaAluguelImovel.service.NomeUsuarioUnicoService;
import web.sistemaAluguelImovel.validation.UniqueValueAttribute;
import web.sistemaAluguelImovel.validation.WellFormedEmail;

@UniqueValueAttribute(attribute = "nomeUsuario", service = NomeUsuarioUnicoService.class,
        message = "Já existe um usuário igual a este cadastrado")
public class UsuarioPapelDTOInput {

    private Long codigo;
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 255, message = "O tamanho máximo do nome é 255 caracteres")
    private String nome;
    @NotBlank(message = "O e-mail é obrigatório")
    @WellFormedEmail(message = "O formato do e-mail está errado")
    private String email;
    @NotBlank(message = "A senha é obrigatória")
    private String senha;
    // @ValidUsername(message = "O nome de usuário é inválido")
    @NotBlank(message = "O nome de usuário é obrigatório")
    private String nomeUsuarioPapel;//nomeUsuarioPapel
    @NotNull(message = "A data de nascimento é obrigatória")
    @Past(message = "A data de nascimento deve estar no passado")
    private LocalDate data;
    private boolean ativo;
    @Size(min = 1, message = "Ao menos um papel é obrigatório")
    private List<Papel> papeis = new ArrayList<>();

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public String getNomeUsuarioPapel() {
        return nomeUsuarioPapel;
    }

    public void setNomeUsuarioPapel(String nomeUsuarioPapel) {
        this.nomeUsuarioPapel = nomeUsuarioPapel;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public List<Papel> getPapeis() {
        return papeis;
    }

    public void setPapeis(List<Papel> papeis) {
        this.papeis = papeis;
    }

    public UsuarioPapel toUsuarioPapel() {
        UsuarioPapel usuarioPapel = new UsuarioPapel();
        usuarioPapel.setCodigo(codigo);
        usuarioPapel.setNome(nome);
        usuarioPapel.setEmail(email);
        usuarioPapel.setSenha(senha);
        usuarioPapel.setNomeUsuarioPapel(nomeUsuarioPapel);
        usuarioPapel.setData(data);
        usuarioPapel.setAtivo(ativo);
        usuarioPapel.setPapeis(papeis);
        return usuarioPapel;
    }

    // public static VacinaDTOInput fromVacina(Vacina vacina) {
    //     VacinaDTOInput dto = new VacinaDTOInput();
    //     dto.setCodigo(vacina.getCodigo());
    //     dto.setNome(vacina.getNome());
    //     dto.setDescricao(vacina.getDescricao());
    //     dto.setStatus(vacina.getStatus());
    //     return dto;
    // }

    @Override
    public String toString() {
        return "UsuarioDTOInput [codigo=" + codigo + ", nome=" + nome + ", email=" + email
                + ", senha=" + senha + ", nomeUsuario=" + nomeUsuarioPapel + ", dataNascimento="
                + data + ", ativo=" + ativo + ", papeis=" + papeis + "]";
    }

}
