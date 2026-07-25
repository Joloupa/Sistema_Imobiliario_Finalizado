package web.sistemaAluguelImovel.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import web.sistemaAluguelImovel.model.Login;

public interface LoginRepository extends JpaRepository<Login, Long> {

	Login findByNomeUsuarioIgnoreCase(String nomeUsuario);

	List<Login> findAllByOrderByDataCadastroDesc();

}
