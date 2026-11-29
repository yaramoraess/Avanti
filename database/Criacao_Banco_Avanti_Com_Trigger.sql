-- Criar o banco Avanti caso ainda não exista
IF DB_ID(N'Avanti') IS NULL
BEGIN
    CREATE DATABASE [Avanti];
END;
GO

USE [Avanti];
GO

-- 1. USUARIO
CREATE TABLE Usuario (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    telefone VARCHAR(20),
    cep CHAR(9),
    numero INT,
    logradouro VARCHAR(50),
    complemento VARCHAR(100)
);
GO

-- 2. CANDIDATO
CREATE TABLE Candidato (
    usuario_id BIGINT PRIMARY KEY,
    data_nascimento DATE,
    objetivo_profissional VARCHAR(500),

    CONSTRAINT FK_Candidato_Usuario
        FOREIGN KEY (usuario_id)
        REFERENCES Usuario(id)
);
GO

-- 3. EMPRESA
CREATE TABLE Empresa (
    usuario_id BIGINT PRIMARY KEY,
    razao_social VARCHAR(150) NOT NULL,
    cnpj CHAR(14) NOT NULL UNIQUE,
    descricao VARCHAR(1000),

    CONSTRAINT FK_Empresa_Usuario
        FOREIGN KEY (usuario_id)
        REFERENCES Usuario(id)
);
GO

-- 4. VAGA
CREATE TABLE Vaga (
    id BIGINT IDENTITY(1000,10) PRIMARY KEY,
    titulo VARCHAR(220) NOT NULL,
    descricao VARCHAR(2000) NOT NULL,
    area_atuacao VARCHAR(50) NOT NULL,
    localizacao VARCHAR(150) NOT NULL,
    tipo_contrato VARCHAR(50) NOT NULL,
    salario DECIMAL(10,2),
    status VARCHAR(20) NOT NULL DEFAULT 'ATIVA',
    empresa_usuario_id BIGINT NOT NULL,

    CONSTRAINT FK_Vaga_Empresa
        FOREIGN KEY (empresa_usuario_id)
        REFERENCES Empresa(usuario_id)
);
GO

-- 5. CURRICULO
CREATE TABLE Curriculo (
    id INT IDENTITY(1,1) PRIMARY KEY,
    candidato_id BIGINT NOT NULL,
    caminho_pdf VARCHAR(500) NOT NULL,
    resumo_profissional VARCHAR(1000),
    ativo BIT NOT NULL DEFAULT 1,
    data_cadastro DATETIME2 NOT NULL DEFAULT SYSDATETIME(),

    CONSTRAINT FK_Curriculo_Candidato
        FOREIGN KEY (candidato_id)
        REFERENCES Candidato(usuario_id)
);
GO

-- Índice: apenas um currículo ativo por candidato
SET QUOTED_IDENTIFIER ON;
GO
CREATE UNIQUE INDEX UX_Curriculo_Candidato_Ativo
ON Curriculo(candidato_id)
WHERE ativo = 1;
GO

-- 6. CANDIDATURA
CREATE TABLE Candidatura (
    id INT IDENTITY(1,1) PRIMARY KEY,
    candidato_id BIGINT NOT NULL,
    vaga_id BIGINT NOT NULL,
    data_candidatura DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    status VARCHAR(30) NOT NULL DEFAULT 'ENVIADA',

    CONSTRAINT FK_Candidatura_Candidato
        FOREIGN KEY (candidato_id)
        REFERENCES Candidato(usuario_id),

    CONSTRAINT FK_Candidatura_Vaga
        FOREIGN KEY (vaga_id)
        REFERENCES Vaga(id),

    CONSTRAINT UQ_Candidatura_Candidato_Vaga
        UNIQUE (candidato_id, vaga_id),

    CONSTRAINT CK_Candidatura_Status
        CHECK (status IN (
            'ENVIADA',
            'EM_ANALISE',
            'APROVADA',
            'REPROVADA'
        ))
);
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

-- Conferir as tabelas criadas
SELECT TABLE_NAME
FROM INFORMATION_SCHEMA.TABLES
WHERE TABLE_TYPE = 'BASE TABLE'
ORDER BY TABLE_NAME;
GO
