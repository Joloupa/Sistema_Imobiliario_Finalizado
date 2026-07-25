-- ============================================================================
-- Corrige a sequência de código do imóvel, que ficou dessincronizada dos
-- dados já existentes na tabela (o próximo valor gerado pela sequence era
-- menor ou igual a um código já usado), causando o erro:
-- "duplicar valor da chave viola a restrição de unicidade imovel_pkey".
--
-- Ajusta a sequence para começar do maior código já existente + 1, evitando
-- colisão com os registros atuais.
-- ============================================================================

SELECT setval('public.imovel_codigo_seq',
              COALESCE((SELECT MAX(codigo) FROM public.imovel), 0) + 1,
              false);
