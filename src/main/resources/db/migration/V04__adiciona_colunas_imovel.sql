-- ============================================================================
-- Colunas ausentes na tabela imovel
--
-- A entidade model/Imovel.java mapeia as colunas "cpf_proprietario",
-- "data_cadastro", "numero" e "cep", e o fluxo de cadastro em
-- ImovelController/ImovelDTOInput preenche todas elas — porém a migration
-- V01 nunca as criou. Isso faz qualquer INSERT/SELECT de imóvel falhar com
-- erro de SQL ("column does not exist"), quebrando cadastro e pesquisa.
-- ============================================================================

ALTER TABLE public.imovel
    ADD COLUMN cpf_proprietario VARCHAR(14),
    ADD COLUMN data_cadastro TIMESTAMP,
    ADD COLUMN numero text,
    ADD COLUMN cep text;
