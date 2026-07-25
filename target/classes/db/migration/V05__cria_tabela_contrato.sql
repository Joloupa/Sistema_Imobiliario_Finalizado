CREATE TABLE contrato (
    codigo BIGSERIAL PRIMARY KEY,

    proprietario_codigo BIGINT NOT NULL,

    contratante_codigo BIGINT NOT NULL,

    imovel_codigo BIGINT NOT NULL,

    data_inicio_contrato DATE NOT NULL,

    data_fim_contrato DATE NOT NULL,

    valor_mensal NUMERIC(10,2) NOT NULL,

    ativo BOOLEAN DEFAULT TRUE,

    CONSTRAINT fk_contrato_proprietario
        FOREIGN KEY (proprietario_codigo)
        REFERENCES usuario(codigo),

    CONSTRAINT fk_contrato_contratante
        FOREIGN KEY (contratante_codigo)
        REFERENCES usuario(codigo),

    CONSTRAINT fk_contrato_imovel
        FOREIGN KEY (imovel_codigo)
        REFERENCES imovel(codigo)
);