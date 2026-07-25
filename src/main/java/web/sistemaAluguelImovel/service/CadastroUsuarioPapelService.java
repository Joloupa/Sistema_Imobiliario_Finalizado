package web.sistemaAluguelImovel.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import web.sistemaAluguelImovel.model.Login;
import web.sistemaAluguelImovel.model.UsuarioPapel;
import web.sistemaAluguelImovel.repository.LoginRepository;
import web.sistemaAluguelImovel.repository.UsuarioPapelRepository;

@Service
public class CadastroUsuarioPapelService {

	
	private UsuarioPapelRepository usuarioPapelRepository;
	private LoginRepository loginRepository;

	public CadastroUsuarioPapelService(UsuarioPapelRepository usuarioPapelRepository,
			LoginRepository loginRepository) {
		this.usuarioPapelRepository = usuarioPapelRepository;
		this.loginRepository = loginRepository;
	}

	@Transactional
	public void salvar(UsuarioPapel usuarioPapel) {
		boolean isNovo = usuarioPapel.getCodigo() == null;
		usuarioPapelRepository.save(usuarioPapel);

		// Registra o login na tabela de auditoria (somente ao criar, não a cada alteração)
		if (isNovo && loginRepository.findByNomeUsuarioIgnoreCase(usuarioPapel.getNomeUsuarioPapel()) == null) {
			loginRepository.save(new Login(usuarioPapel.getNomeUsuarioPapel()));
		}
	}
}
