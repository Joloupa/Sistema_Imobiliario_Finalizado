package web.sistemaAluguelImovel.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import web.sistemaAluguelImovel.model.UsuarioPapel;
import web.sistemaAluguelImovel.service.NomeUsuarioCadastroUnicoService;
import web.sistemaAluguelImovel.validation.UniqueValueAttribute;
import web.sistemaAluguelImovel.validation.WellFormedEmail;

/**
 * DTO usado no autocadastro público (/cadastro). Diferente de
 * UsuarioPapelDTOInput (usado em /usuariopapel/cadastrar, restrito a ADMIN),
 * este DTO não permite escolher papéis: todo usuário que se cadastra aqui
 * recebe automaticamente o papel USUARIO (usuário comum), atribuído pelo
 * CadastroController.
 */
@UniqueValueAttribute(attribute = "nomeUsuario", service = NomeUsuarioCadastroUnicoService.class,
        message = "Já existe um usuário igual a este cadastrado")
public class CadastroDTOInput {

    private Long codigo;
    @NotBlank(message = "O nome é obrigatório")
    @Size(max = 255, message = "O tamanho máximo do nome é 255 caracteres")
    private String nome;
    @NotBlank(message = "O e-mail é obrigatório")
    @WellFormedEmail(message = "O formato do e-mail está errado")
    private String email;
    @NotBlank(message = "A senha é obrigatória")
    private String senha;
    @NotBlank(message = "O nome de usuário é obrigatório")
    private String nomeUsuarioPapel;
    @NotNull(message = "A data de nascimento é obrigatória")
    @Past(message = "A data de nascimento deve estar no passado")
    private LocalDate data;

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

    public UsuarioPapel toUsuarioPapel() {
        UsuarioPapel usuarioPapel = new UsuarioPapel();
        usuarioPapel.setCodigo(codigo);
        usuarioPapel.setNome(nome);
        usuarioPapel.setEmail(email);
        usuarioPapel.setSenha(senha);
        usuarioPapel.setNomeUsuarioPapel(nomeUsuarioPapel);
        usuarioPapel.setData(data);
        usuarioPapel.setAtivo(true);
        return usuarioPapel;
    }

}
