# Avanti

Plataforma de conexão entre candidatos e empresas, desenvolvida como Projeto Integrador.

O sistema permite o gerenciamento de usuários, candidatos, empresas, vagas, currículos e candidaturas.

## Tecnologias utilizadas

- Java
- Spring Boot
- Maven
- SQL Server
- Docker e Docker Compose
- SQL

## Pré-requisitos

Para executar o projeto, é necessário ter:

- [Git](https://git-scm.com/downloads)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)

**Não é necessário instalar o SQL Server diretamente no computador.** O banco de dados será executado em um container Docker.

## 1. Clonar o repositório

Abra o terminal e execute:

```bash
git clone https://github.com/yaramoraess/Avanti.git
```

Entre na pasta do projeto:

```bash
cd Avanti
```

## 2. Configurar as variáveis de ambiente

Na raiz do projeto, crie um arquivo chamado `.env`.

Esse arquivo armazena as senhas utilizadas pelo SQL Server e pela aplicação.

Adicione o seguinte conteúdo:

```env
SA_PASSWORD=COLOQUE_SUA_SENHA_FORTE_AQUI
AVANTI_DB_PASSWORD=COLOQUE_OUTRA_SENHA_FORTE_AQUI
```

Substitua os valores de exemplo por senhas fortes.

**Importante:** cada integrante deve criar seu próprio `.env`. Esse arquivo não deve ser enviado ao GitHub.

## 3. Iniciar o Docker

Abra o Docker Desktop e aguarde até que esteja funcionando.

No terminal, dentro da pasta do projeto, execute:

```bash
docker compose up --build
```

Esse comando constrói e inicia os serviços necessários para o funcionamento do Avanti:

- **sqlserver:** container responsável pelo banco de dados SQL Server.
- **banco-init:** responsável pela inicialização e configuração inicial do banco.
- **app:** container responsável pela aplicação Spring Boot.

A primeira inicialização pode demorar um pouco, pois as imagens precisam ser baixadas e construídas.

## 4. Verificar os containers

Para verificar os serviços, abra outro terminal na pasta do projeto e execute:

```bash
docker compose ps
```

Para visualizar os logs:

```bash
docker compose logs
```

## 5. Acessar a aplicação

Com os serviços funcionando, a API estará disponível em:

```text
http://localhost:8080
```

Exemplo de endpoint para consultar usuários:

```text
http://localhost:8080/api/usuarios
```

As requisições podem ser realizadas utilizando ferramentas como Postman, Insomnia ou arquivos `.http` do projeto.

## 6. Banco de dados

O SQL Server é executado dentro do Docker, utilizando a porta `1433`.

O banco de dados utilizado pelo projeto é chamado:

```text
Avanti
```

Os scripts SQL estão organizados na pasta:

```text
database/
```

Essa pasta contém scripts de criação do banco, dados iniciais, procedures, funções, triggers e consultas.

O script principal de criação é executado durante a inicialização do ambiente quando o banco ainda não existe. Os demais scripts devem ser executados conforme a necessidade e suas dependências.

## 7. Encerrar a execução

Para parar os containers, execute:

```bash
docker compose down
```

Esse comando encerra os serviços, mas mantém os dados armazenados no volume do banco de dados.

**Atenção:** não utilize `docker compose down -v` se quiser preservar os dados do banco.

## 8. Estrutura do projeto

```text
Avanti/
│
├── database/              # Scripts SQL do banco de dados
│
├── docker/
│   └── init/              # Inicialização do banco
│
├── src/
│   └── main/
│       ├── java/          # Código-fonte Java
│       └── resources/     # Configurações da aplicação
│
├── .dockerignore
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 9. Problemas comuns

**Docker não inicia:**
- Verifique se o Docker Desktop está aberto e funcionando.

**Erro ao iniciar o banco:**
- Confira se as senhas do arquivo `.env` atendem aos requisitos do SQL Server.
- Verifique se a porta `1433` não está sendo utilizada por outro serviço.

**Erro ao acessar a API:**
- Verifique se os containers estão em execução com `docker compose ps`.
- Consulte os logs com `docker compose logs app`.

---

## Observação

O projeto utiliza Docker para padronizar o ambiente de desenvolvimento, facilitando a execução da aplicação e do banco de dados por todos os integrantes da equipe.

Assim, cada integrante pode clonar o repositório, configurar suas próprias variáveis de ambiente e executar o sistema sem precisar instalar o SQL Server diretamente na máquina.
