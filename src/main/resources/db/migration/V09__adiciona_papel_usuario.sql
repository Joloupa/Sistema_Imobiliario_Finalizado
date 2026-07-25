-- ============================================================================
-- Papel "USUARIO" — usado pelo autocadastro público (/cadastro).
-- Todo usuário que se cadastra sozinho recebe automaticamente este papel,
-- diferente do papel ADMIN (que só é atribuído via /usuariopapel/cadastrar,
-- restrito a administradores).
-- ============================================================================

INSERT INTO public.papel (nome)
SELECT 'USUARIO'
WHERE NOT EXISTS (SELECT 1 FROM public.papel WHERE nome = 'USUARIO');
