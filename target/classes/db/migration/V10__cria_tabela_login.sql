-- ============================================================================
-- Tabela "login" — registro de todos os logins (nomes de usuário)
-- cadastrados no sistema, tanto pelo autocadastro público (/cadastro)
-- quanto pelo cadastro administrativo (/usuariopapel/cadastrar).
--
-- Um nome de usuário que não exista nesta tabela não corresponde a uma
-- conta válida (o Spring Security já bloqueia o acesso nesse caso, pois a
-- autenticação consulta a tabela usuariopapel). Esta tabela serve apenas
-- como registro/consulta administrativa desses logins; o acesso a ela é
-- restrito ao papel ADMIN (ver SecurityConfig).
-- ============================================================================

CREATE TABLE public.login
(
    codigo bigserial NOT NULL,
    nome_usuario text NOT NULL,
    data_cadastro TIMESTAMP NOT NULL DEFAULT now(),
    PRIMARY KEY (codigo)
);

CREATE UNIQUE INDEX uk_login_nome_usuario ON public.login (lower(nome_usuario));

-- Registra os logins já existentes na tabela usuariopapel
INSERT INTO public.login (nome_usuario, data_cadastro)
SELECT nome_usuario, now() FROM public.usuariopapel;
