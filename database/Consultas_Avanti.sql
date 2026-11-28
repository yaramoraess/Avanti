
-- =============================================
-- PROJETO AVANTI
-- CONSULTAS SQL - BANCO DE DADOS
-- =============================================

USE Avanti;
GO

-- 1. JOIN: Usuario e Candidato
SELECT
    u.id AS UsuarioID,
    u.nome AS NomeCandidato,
    u.email AS Email,
    u.telefone AS Telefone
FROM Usuario u
         INNER JOIN Candidato c
                    ON c.usuario_id = u.id;
GO

-- 2. JOIN: Vaga, Empresa e Usuario
SELECT
    v.id AS VagaID,
    v.titulo AS TituloVaga,
    v.area_atuacao AS AreaAtuacao,
    e.razao_social AS Empresa,
    u.email AS EmailEmpresa
FROM Vaga v
         INNER JOIN Empresa e
                    ON v.empresa_usuario_id = e.usuario_id
         INNER JOIN Usuario u
                    ON e.usuario_id = u.id;
GO



-- =============================================
-- 3. COUNT: quantidade de vagas cadastradas
-- =============================================
SELECT COUNT(*) AS TotalVagas
FROM Vaga;
GO

-- =============================================
-- 4. SUM: soma dos salarios das vagas
-- =============================================
SELECT SUM(salario) AS SomaSalarios
FROM Vaga;
GO

-- =============================================
-- 5. AVG: media salarial das vagas
-- =============================================
SELECT AVG(salario) AS MediaSalarial
FROM Vaga;
GO

-- =============================================
-- 6. MAX: maior salario cadastrado
-- =============================================
SELECT MAX(salario) AS MaiorSalario
FROM Vaga;
GO

-- =============================================
-- 7. MIN: menor salario cadastrado
-- =============================================
SELECT MIN(salario) AS MenorSalario
FROM Vaga;
GO

-USE Avanti;
GO

-- Índice para otimizar a busca de vagas por status
CREATE NONCLUSTERED INDEX IX_Vaga_Status
ON Vaga (status);
GO