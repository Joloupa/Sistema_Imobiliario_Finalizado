package web.sistemaAluguelImovel.service;

import java.security.InvalidParameterException;
import org.springframework.stereotype.Service;
import web.sistemaAluguelImovel.dto.UsuarioPapelDTOInput;
import web.sistemaAluguelImovel.model.UsuarioPapel;
import web.sistemaAluguelImovel.repository.UsuarioPapelRepository;

@Service
public class NomeUsuarioUnicoServiceImpl implements NomeUsuarioUnicoService {
	
	
	private UsuarioPapelRepository usuarioPapelRepository;

	public NomeUsuarioUnicoServiceImpl(UsuarioPapelRepository usuarioPapelRepository) {
		this.usuarioPapelRepository = usuarioPapelRepository;
	}

	@Override
	public boolean isValueUnique(Object value, String fieldName) throws UnsupportedOperationException {
		if (!fieldName.equals("nomeUsuario")) {
			throw new UnsupportedOperationException("A anotação deveria ser usada no atributo nomeUsuario");
		}

		UsuarioPapelDTOInput novo = (UsuarioPapelDTOInput) value;
		//A validacao se foi preenchido um nomeUsuario nao eh obrigacao dessa verificacao
		if (novo.getNomeUsuarioPapel() == null || novo.getNomeUsuarioPapel().isBlank()) {
			return true;
		}
		
		//Busca um usuario com esse nomeUsuario
		UsuarioPapel comEsseNomeUsuarioPapel = usuarioPapelRepository.findByNomeUsuarioPapelIgnoreCase(novo.getNomeUsuarioPapel());
		
		//Nao existe um usuario com esse nomeUsuario, entao tudo bem
		if (comEsseNomeUsuarioPapel == null) {
			return true;
		} else {  //Existe um contato com esse nomeUsuario
			//Estao tentando validar um novo usuario com um nomeUsuario que ja existe 
			if (novo.getCodigo() == null) {
				return false;
			} else {  //O usuario sendo validado ja existe
				UsuarioPapel antigo = usuarioPapelRepository.findById(novo.getCodigo()).orElseThrow(() -> new InvalidParameterException("O código do usuario a validar não existe."));
				// Se o usuario sendo validado for o mesmo que ja existia no BD entao tudo bem
				if (comEsseNomeUsuarioPapel.equals(antigo)) {
					return true;
				}
				// Senao eh pq estao tentando validar um nomeUsuario que eh de outro usuario
				return false;
			}
		}
	}
}
