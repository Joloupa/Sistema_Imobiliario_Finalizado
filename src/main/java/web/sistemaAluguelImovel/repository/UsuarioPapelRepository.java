package web.sistemaAluguelImovel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sistemaAluguelImovel.model.UsuarioPapel;

public interface UsuarioPapelRepository extends JpaRepository<UsuarioPapel, Long> {
	
	UsuarioPapel findByNomeUsuarioPapelIgnoreCase(String nomeUsuarioPapel);
	
}
