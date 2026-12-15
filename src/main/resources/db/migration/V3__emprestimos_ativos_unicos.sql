CREATE UNIQUE INDEX uq_emprestimo_ativo_usuario
ON emprestimo (usuario_id)
WHERE status = 'ATIVO';

CREATE UNIQUE INDEX uq_emprestimo_ativo_exemplar
ON emprestimo (exemplar_id)
WHERE status = 'ATIVO';
