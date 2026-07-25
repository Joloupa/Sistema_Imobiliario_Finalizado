package web.sistemaAluguelImovel.exception;

// Lançada ao tentar remover um usuário que possui contrato ativo (como
// proprietário ou como contratante).
public class UsuarioComContratoAtivoException extends RuntimeException {

    private final Long codigoUsuario;

    public UsuarioComContratoAtivoException(Long codigoUsuario) {
        super("Impossível de deletar esse usuário, pois possui contrato ativo.");
        this.codigoUsuario = codigoUsuario;
    }

    public Long getCodigoUsuario() {
        return codigoUsuario;
    }
}
