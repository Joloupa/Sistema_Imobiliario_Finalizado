package web.sistemaAluguelImovel.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sistemaAluguelImovel.model.Papel;

public interface PapelRepository extends JpaRepository<Papel, Long> {

	Papel findByNomeIgnoreCase(String nome);

}
