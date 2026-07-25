CREATE TABLE public.imovel 
( 
    codigo bigserial NOT NULL, 
    nomeProprietario VARCHAR(100) NOT NULL, 
    tipoImovel text,
    valorAluguel DECIMAL(10,2) NOT NULL,
    bairro text,
    cidade text,
    estado text, 
    descricao text, 
    status text DEFAULT 'DISPONIVEL',
    PRIMARY KEY (codigo) 
);