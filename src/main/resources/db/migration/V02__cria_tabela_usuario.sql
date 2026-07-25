CREATE TABLE public.usuario
(
    codigo serial NOT NULL,
    nome_usuario text,
    cpf text,
    email VARCHAR(255),
    telefone VARCHAR(20),
    data_nascimento date,
    data_cadastro date,
    status text DEFAULT 'ATIVO',
    PRIMARY KEY (codigo)
);
