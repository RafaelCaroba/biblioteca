CREATE UNIQUE INDEX uq_reserva_ativa_usuario_livro
ON reserva (usuario_id, livro_id)
WHERE status IN ('PENDENTE', 'DISPONIBILIZADA');
