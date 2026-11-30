# Avanti — Sistema de Vagas de Emprego

## 1. Sobre o projeto

O Avanti é um sistema de gerenciamento de vagas de emprego, desenvolvido em Java com Spring Boot e SQL Server.

O projeto permite o gerenciamento de:
- Usuários;
- Candidatos;
- Empresas;
- Vagas;
- Currículos;
- Candidaturas.

O banco de dados é executado em um container Docker, facilitando a instalação e a utilização do projeto por todas as integrantes da equipe.

## 2. Tecnologias utilizadas

- Java 21;
- Spring Boot;
- Maven;
- Spring Data JPA;
- SQL Server 2022 Developer;
- Docker;
- Docker Compose;
- Postman (opcional, para testar a API);
- IntelliJ IDEA (opcional, para editar o código).

## 3. O que precisa ser instalado?

Antes de iniciar, instale:

| Programa | Obrigatório? | Finalidade |
|---|---|---|
| Git | Sim | Clonar o repositório |
| Docker Desktop | Sim | Executar a aplicação e o banco |
| IntelliJ IDEA | Opcional | Editar e visualizar o código |
| Postman | Opcional | Testar os endpoints da API |
| SQL Server | Não | Já será executado pelo Docker |
| SSMS | Não | Não é necessário para iniciar o projeto |
| Java 21 | Não | O Docker utiliza Java 21 na construção da aplicação |

**Importante:** o Docker Desktop já inclui o Docker Compose. No Windows, mantenha o WSL 2 habilitado e utilize o Docker Desktop com o mecanismo baseado em WSL 2.

## 4. Como baixar o projeto

Abra o PowerShell e execute:

```powershell
git clone https://github.com/yaramoraess/Avanti.git
```

Entre na pasta:

```powershell
cd Avanti
```

## 5. Configuração do arquivo .env

Na pasta principal do projeto, crie um arquivo chamado `.env`.

Esse arquivo guarda as senhas utilizadas pelo Docker e pelo banco de dados.

Adicione:

```env
SA_PASSWORD=COLOQUE_UMA_SENHA_FORTE
AVANTI_DB_PASSWORD=COLOQUE_OUTRA_SENHA_FORTE
```

Substitua os valores por senhas próprias.

A senha do SQL Server (`SA_PASSWORD`) deve atender à política de complexidade do SQL Server.

**Atenção:**
- Não compartilhe suas senhas.
- Não envie o arquivo `.env` para o GitHub.
- O projeto utiliza variáveis de ambiente para evitar deixar senhas diretamente no código.

## 6. Como iniciar o Avanti

Primeiro, abra o Docker Desktop e aguarde ele iniciar completamente.

No terminal, dentro da pasta do projeto, execute:

```powershell
docker compose up -d --build
```

Esse comando realiza automaticamente:

1. Cria a imagem da aplicação;
2. Inicia o container do SQL Server;
3. Aguarda o banco ficar disponível;
4. Executa o script de criação do banco Avanti;
5. Cria as tabelas, relacionamentos, restrições e trigger;
6. Insere os dados iniciais;
7. Cria ou confere o usuário `avanti_app`;
8. Inicia a aplicação Spring Boot.

**Não é necessário instalar ou criar manualmente o banco de dados.**

Na primeira execução, o Docker precisará baixar as imagens necessárias. Isso pode demorar um pouco, dependendo da internet.

## 7. Como verificar se está funcionando

Para conferir os containers:

```powershell
docker compose ps
```

Para verificar os registros da inicialização do banco:

```powershell
docker compose logs banco-init
```

Para acompanhar os registros da aplicação:

```powershell
docker compose logs -f app
```

O container `banco-init` pode aparecer como `Exited` após terminar. Isso é normal, pois ele executa a inicialização uma única vez e encerra.

## 8. Como acessar a aplicação

Com os containers funcionando, a aplicação estará disponível em:

**API:**

http://localhost:8080

Alguns endpoints disponíveis:

| Recurso | Endereço |
|---|---|
| Usuários | http://localhost:8080/api/usuarios |
| Candidatos | http://localhost:8080/api/candidatos |
| Empresas | http://localhost:8080/api/empresas |
| Vagas | http://localhost:8080/api/vagas |
| Currículos | http://localhost:8080/api/curriculos |
| Candidaturas | http://localhost:8080/api/candidaturas |

As rotas são endpoints de uma API REST. Elas retornam dados em formato JSON, não páginas com formulários visuais.

## 9. Como inserir e testar dados pelo Postman

O Postman pode ser utilizado para cadastrar, consultar, atualizar e excluir informações.

Exemplo de cadastro de usuário:

1. Abra o Postman.
2. Crie uma nova requisição.
3. Selecione o método `POST`.
4. Utilize o endereço:

```text
http://localhost:8080/api/usuarios
```

5. Acesse a aba `Body`.
6. Selecione `raw` e depois `JSON`.
7. Insira:

```json
{
  "nome": "João Silva",
  "email": "joao@email.com",
  "senha": "123456",
  "telefone": "81999999999",
  "cep": "50000-000",
  "numero": 100,
  "logradouro": "Rua das Flores",
  "complemento": "Apto 2"
}
```

8. Clique em `Send`.

A API deverá retornar o resultado do cadastro.

**Observação:** outros recursos possuem campos obrigatórios e dependências. Por exemplo, um candidato precisa estar vinculado a um usuário existente.

### Métodos HTTP

| Método | Operação |
|---|---|
| GET | Consultar registros |
| POST | Inserir registros |
| PUT | Atualizar registros |
| PATCH | Atualizar parcialmente |
| DELETE | Excluir registros |

## 10. Dados iniciais do banco

O projeto possui um arquivo chamado:

```text
database/dados_iniciais.sql
```

Ele é executado automaticamente pelo serviço de inicialização do Docker.

Atualmente, o conjunto de dados de demonstração inclui:

| Tabela | Registros iniciais |
|---|---:|
| Usuario | 6 |
| Candidato | 3 |
| Empresa | 3 |
| Vaga | 3 |
| Curriculo | 3 |
| Candidatura | 3 |
| Historico_Curriculo | 3 |

O script utiliza verificações para evitar inserir novamente os mesmos registros quando o banco já existe.

## 11. Como encerrar o projeto

Para parar os containers, execute:

```powershell
docker compose down
```

Esse comando encerra os containers, mas preserva o volume do banco de dados.

Para iniciar novamente:

```powershell
docker compose up -d
```

Não utilize `docker compose down -v` sem necessidade: esse comando remove também o volume do banco e pode apagar todos os dados armazenados.

## 12. Estrutura dos arquivos importantes

```text
Avanti/
│
├── database/
│   ├── Criacao_Banco_Avanti_Com_Trigger.sql
│   ├── dados_iniciais.sql
│   ├── Procedure_Curriculo.sql
│   └── outros scripts SQL
│
├── docker/
│   └── init/
│       └── init.sh
│
├── src/
│   └── main/
│       ├── java/
│       └── resources/
│
├── .dockerignore
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## 13. Problemas comuns

**Docker não inicia**

Verifique se o Docker Desktop está aberto e funcionando.

**A aplicação não abre no navegador**

Confira se os containers estão ativos:

```powershell
docker compose ps
```

**Erro de conexão com o banco**

Confira se o SQL Server está saudável:

```powershell
docker compose logs sqlserver
```

**Erro na inicialização do banco**

Confira:

```powershell
docker compose logs banco-init
```

**A porta 8080 ou 1433 já está sendo utilizada**

Verifique se outro programa ou serviço está utilizando essas portas.

## 14. Observações importantes

- Todas as integrantes devem clonar o mesmo repositório.
- Cada integrante deve criar seu próprio arquivo `.env`.
- Não é necessário instalar o SQL Server diretamente no computador.
- O banco é compartilhado entre os serviços dentro da estrutura Docker de cada computador, mas os dados de cada integrante são locais à sua instalação.
- Os dados inseridos por uma integrante não aparecem automaticamente no computador das outras.
- O volume do Docker preserva os dados mesmo depois de encerrar os containers.

---

**Avanti — Projeto Integrador**

Desenvolvido em equipe para o gerenciamento de oportunidades de emprego.
