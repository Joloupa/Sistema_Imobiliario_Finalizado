INSERT INTO public.usuario_papel (codigo_usuario, codigo_papel)
SELECT up.codigo, p.codigo
FROM public.usuariopapel up, public.papel p
WHERE up.nome_usuario = 'admin' AND p.nome = 'ADMIN'
AND NOT EXISTS (
    SELECT 1 FROM public.usuario_papel x
    WHERE x.codigo_usuario = up.codigo AND x.codigo_papel = p.codigo
);
