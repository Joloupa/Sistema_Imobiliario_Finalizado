package web.sistemaAluguelImovel.service;

import org.springframework.stereotype.Service;
import web.sistemaAluguelImovel.dto.CadastroDTOInput;
import web.sistemaAluguelImovel.model.UsuarioPapel;
import web.sistemaAluguelImovel.repository.UsuarioPapelRepository;

@Service
public class NomeUsuarioCadastroUnicoServiceImpl implements NomeUsuarioCadastroUnicoService {

	private UsuarioPapelRepository usuarioPapelRepository;

	public NomeUsuarioCadastroUnicoServiceImpl(UsuarioPapelRepository usuarioPapelRepository) {
		this.usuarioPapelRepository = usuarioPapelRepository;
	}

	@Override
	public boolean isValueUnique(Object value, String fieldName) throws UnsupportedOperationException {
		if (!fieldName.equals("nomeUsuario")) {
			throw new UnsupportedOperationException("A anotação deveria ser usada no atributo nomeUsuario");
		}

		CadastroDTOInput novo = (CadastroDTOInput) value;
		if (novo.getNomeUsuarioPapel() == null || novo.getNomeUsuarioPapel().isBlank()) {
			return true;
		}

		UsuarioPapel comEsseNomeUsuarioPapel = usuarioPapelRepository.findByNomeUsuarioPapelIgnoreCase(novo.getNomeUsuarioPapel());

		return comEsseNomeUsuarioPapel == null;
	}
}
