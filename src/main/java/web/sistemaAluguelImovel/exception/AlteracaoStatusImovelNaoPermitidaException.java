package web.sistemaAluguelImovel.exception;

// Lançada ao tentar alterar manualmente o status de um imóvel ALUGADO para
// qualquer outro status. Essa transição só pode ocorrer através do
// cancelamento do contrato vinculado (ContratoService.cancelar).
public class AlteracaoStatusImovelNaoPermitidaException extends RuntimeException {

    private final Long codigoImovel;

    public AlteracaoStatusImovelNaoPermitidaException(Long codigoImovel) {
        super("Não é possível alterar manualmente o status de um imóvel Alugado. "
                + "Cancele o contrato vinculado para liberar o imóvel.");
        this.codigoImovel = codigoImovel;
    }

    public Long getCodigoImovel() {
        return codigoImovel;
    }
}
