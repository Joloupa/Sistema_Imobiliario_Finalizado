package web.sistemaAluguelImovel.exception;

// Lançada ao tentar remover um imóvel cujo status é ALUGADO.
public class ImovelAlugadoException extends RuntimeException {

    private final Long codigoImovel;

    public ImovelAlugadoException(Long codigoImovel) {
        super("Impossível de deletar esse imóvel, pois está alugado.");
        this.codigoImovel = codigoImovel;
    }

    public Long getCodigoImovel() {
        return codigoImovel;
    }
}
