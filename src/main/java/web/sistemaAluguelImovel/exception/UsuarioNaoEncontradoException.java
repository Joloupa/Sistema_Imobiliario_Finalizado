package web.sistemaAluguelImovel.exception;

// Lançada ao tentar operar sobre um usuário cujo código não existe.
public class UsuarioNaoEncontradoException extends RuntimeException {

    private final Long codigoUsuario;

    public UsuarioNaoEncontradoException(Long codigoUsuario) {
        super("Não foi encontrado um usuário com esse código.");
        this.codigoUsuario = codigoUsuario;
    }

    public Long getCodigoUsuario() {
        return codigoUsuario;
    }
}
