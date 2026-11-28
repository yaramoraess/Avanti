
USE Avanti;
GO

-- FUNCTION: conta a quantidade de candidaturas recebidas por uma vaga.
-- Recebe o ID da vaga e retorna o total de candidaturas.

CREATE OR ALTER FUNCTION FN_Contar_Candidaturas_Vaga
    (
    @VagaID BIGINT
    )
    RETURNS INT
    AS
BEGIN
    -- Armazena a quantidade de candidaturas da vaga informada
    DECLARE @Total INT;

SELECT @Total = COUNT(*)
FROM Candidatura
WHERE vaga_id = @VagaID;

-- Retorna a quantidade encontrada
RETURN @Total;
END;
GO

-- Exemplo de execução:
-- SELECT dbo.FN_Contar_Candidaturas_Vaga(1000) AS TotalCandidaturas;



-- USE Avanti;
-- GO
--
-- -- Testa a função para a vaga de ID 1000
-- SELECT dbo.FN_Contar_Candidaturas_Vaga(1000) AS TotalCandidaturas;
-- GO