-- 1) Conectado ao banco padrao "postgres":
CREATE DATABASE tarefas_db;

-- 2) Conectado ao banco "tarefas_db":
CREATE TABLE IF NOT EXISTS tarefas (
                                       id SERIAL PRIMARY KEY,
                                       titulo VARCHAR(120) NOT NULL,
    descricao VARCHAR(255),
    status VARCHAR(30) NOT NULL DEFAULT 'PENDENTE',
    criada_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

INSERT INTO tarefas (titulo, descricao, status) VALUES
                                                    ('Organizar mesa de estudos', 'Separar cadernos, materiais e metas do dia', 'PENDENTE'),
                                                    ('Preparar lanche e agua', 'Separar refeicao leve e garrafa para o dia', 'PENDENTE'),
                                                    ('Revisar agenda diaria', 'Conferir compromissos e horarios da rotina', 'PENDENTE');