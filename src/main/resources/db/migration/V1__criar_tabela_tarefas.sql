CREATE TABLE tarefas (
    id            BIGSERIAL PRIMARY KEY,
    titulo        VARCHAR(120)             NOT NULL,
    descricao     VARCHAR(1000),
    status        VARCHAR(20)              NOT NULL,
    prioridade    VARCHAR(10)              NOT NULL,
    prazo         DATE,
    criada_em     TIMESTAMP WITH TIME ZONE NOT NULL,
    atualizada_em TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_tarefas_status ON tarefas (status);
