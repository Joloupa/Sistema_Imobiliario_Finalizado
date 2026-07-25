-- ============================================================================
-- Corrige falha de cadastro/atualização de imóvel
--
-- A coluna cpf_proprietario era VARCHAR(14), mas usuario.cpf é TEXT (sem
-- limite). Ao copiar o CPF do proprietário para o imóvel, o INSERT/UPDATE
-- era abortado com "valor é muito longo para tipo character varying(14)",
-- impedindo o salvamento e, consequentemente, a exibição da mensagem de
-- sucesso (o fluxo nunca chegava ao redirect de sucesso).
-- ============================================================================

ALTER TABLE public.imovel
    ALTER COLUMN cpf_proprietario TYPE VARCHAR(20);
