package web.sistemaAluguelImovel.exception;

// Lançada ao tentar operar sobre um imóvel cujo código não existe.
public class ImovelNaoEncontradoException extends RuntimeException {

    private final Long codigoImovel;

    public ImovelNaoEncontradoException(Long codigoImovel) {
        super("Não foi encontrado um imóvel com esse código.");
        this.codigoImovel = codigoImovel;
    }

    public Long getCodigoImovel() {
        return codigoImovel;
    }
}
