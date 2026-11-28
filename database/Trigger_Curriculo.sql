
USE Avanti;
GO

-- Tabela responsável por armazenar o histórico de operações dos currículos
CREATE TABLE Historico_Curriculo (
                                     id BIGINT IDENTITY(1,1) PRIMARY KEY,
                                     curriculo_id INT NOT NULL,
                                     candidato_id BIGINT NOT NULL,
                                     operacao VARCHAR(20) NOT NULL,
                                     data_operacao DATETIME2 NOT NULL DEFAULT SYSDATETIME()
);
GO

-- TRIGGER: registra automaticamente as operações realizadas nos currículos
-- É executada após INSERT ou UPDATE na tabela Curriculo.

CREATE TRIGGER TR_Curriculo_Historico
    ON Curriculo
    AFTER INSERT, UPDATE
                      AS
BEGIN
    SET NOCOUNT ON;

    -- Registra novos currículos
INSERT INTO Historico_Curriculo (
    curriculo_id, candidato_id, operacao
)
SELECT
    i.id, i.candidato_id, 'CADASTRO'
FROM inserted i
         LEFT JOIN deleted d ON d.id = i.id
WHERE d.id IS NULL;

-- Registra atualizações e desativações
INSERT INTO Historico_Curriculo (
    curriculo_id, candidato_id, operacao
)
SELECT
    i.id,
    i.candidato_id,
    CASE
        WHEN d.ativo = 1 AND i.ativo = 0
            THEN 'DESATIVACAO'
        ELSE 'ATUALIZACAO'
        END
FROM inserted i
         INNER JOIN deleted d ON d.id = i.id;
END;
GO
