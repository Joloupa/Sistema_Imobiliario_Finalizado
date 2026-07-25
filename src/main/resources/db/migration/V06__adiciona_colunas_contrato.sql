-- ============================================================================
-- Colunas ausentes na tabela contrato
--
-- A entidade model/Contrato.java mapeia "totalPago" e "mesesPagos"
-- (usados por Contrato.registrarPagamento() e inicializados em zero na
-- assinatura do contrato), mas a migration V05 não criou essas colunas.
-- Sem elas, qualquer INSERT/SELECT de contrato falha com erro de SQL
-- ("column does not exist").
-- ============================================================================

ALTER TABLE public.contrato
    ADD COLUMN total_pago NUMERIC(10,2) DEFAULT 0,
    ADD COLUMN meses_pagos INTEGER DEFAULT 0;
