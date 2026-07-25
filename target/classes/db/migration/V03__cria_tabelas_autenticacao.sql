-- ============================================================================
-- Tabelas de autenticação/autorização (papel, usuariopapel, usuario_papel)
--
-- Estas tabelas são referenciadas por:
--   - SecurityConfig (JdbcUserDetailsManager: usersByUsernameQuery /
--     authoritiesByUsernameQuery consultam "usuariopapel", "usuario_papel"
--     e "papel")
--   - model/UsuarioPapel.java, model/Papel.java
--   - controller/UsuarioPapelController.java (cadastro de contas de acesso)
--
-- Sem esta migration as tabelas não existem no banco, e qualquer tentativa
-- de login (ou de cadastro de usuárioPapel) falha com erro de SQL
-- ("relation does not exist"), impedindo toda a autenticação do sistema.
-- ============================================================================

CREATE TABLE public.papel
(
    codigo bigserial NOT NULL,
    nome text NOT NULL,
    PRIMARY KEY (codigo)
);

CREATE TABLE public.usuariopapel
(
    codigo bigserial NOT NULL,
    nome text,
    email VARCHAR(255),
    senha text NOT NULL,
    nome_usuario text NOT NULL,
    data_nascimento date,
    ativo boolean DEFAULT true,
    PRIMARY KEY (codigo)
);

CREATE UNIQUE INDEX uk_usuariopapel_nome_usuario ON public.usuariopapel (lower(nome_usuario));

CREATE TABLE public.usuario_papel
(
    codigo_usuario bigint NOT NULL,
    codigo_papel bigint NOT NULL,
    PRIMARY KEY (codigo_usuario, codigo_papel),
    CONSTRAINT fk_usuario_papel_usuario FOREIGN KEY (codigo_usuario)
        REFERENCES public.usuariopapel (codigo),
    CONSTRAINT fk_usuario_papel_papel FOREIGN KEY (codigo_papel)
        REFERENCES public.papel (codigo)
);

-- Papel padrão utilizado pelas regras de autorização do SecurityConfig
-- (hasAuthority("ADMIN")) — o nome é gravado sem o prefixo "ROLE_" pois é
-- assim que o SecurityConfig consulta as authorities (setAuthoritiesByUsernameQuery).
INSERT INTO public.papel (nome) VALUES ('ADMIN');

-- Conta de acesso inicial para permitir o primeiro login no sistema.
-- Usuário: admin / Senha: admin123
-- A senha é gravada com o prefixo "{noop}", um dos esquemas aceitos pelo
-- DelegatingPasswordEncoder já configurado em SecurityConfig (PasswordEncoder),
-- o que garante que o login funcione imediatamente após esta migration, sem
-- depender de um hash gerado externamente. Por segurança, troque essa senha
-- (ou cadastre outro usuárioPapel e desative/remova este) assim que possível;
-- novas contas cadastradas via /usuariopapel/cadastrar já são salvas com hash
-- Argon2, pois o encoder padrão configurado é o "argon2".
INSERT INTO public.usuariopapel (nome, email, senha, nome_usuario, ativo)
VALUES (
    'Administrador',
    'admin@primehouse.local',
    '{noop}admin123',
    'admin',
    true
);

INSERT INTO public.usuario_papel (codigo_usuario, codigo_papel)
SELECT up.codigo, p.codigo
FROM public.usuariopapel up, public.papel p
WHERE up.nome_usuario = 'admin' AND p.nome = 'ADMIN';
