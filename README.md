# DIO Spring Boot Learning Track

Repositório de estudos e projetos práticos da trilha de Spring Boot da DIO. A trilha está organizada em módulos progressivos, desde fundamentos de domínio até APIs REST, persistência, segurança, integração entre serviços e inteligência artificial.

## Projeto em destaque: Budgeting API com Spring AI

O projeto final da trilha é uma API inteligente de controle financeiro desenvolvida com **Java, Spring Boot e Spring AI**. Ela permite registrar e consultar transações financeiras por endpoints REST e também por comandos de voz.

O fluxo de voz recebe um arquivo de áudio, converte a fala em texto, interpreta a solicitação com um modelo de IA, utiliza *tool calling* para executar operações reais da aplicação e transforma a resposta em áudio MP3.

Além das funcionalidades originais, implementei uma evolução na API para permitir a atualização de transações e manter informações de auditoria.

### O que a aplicação faz

- Cadastra despesas com descrição, categoria e valor.
- Consulta transações por categoria.
- Apresenta um resumo financeiro com quantidade de registros, total gasto e valores por categoria.
- Recebe comandos em áudio e utiliza IA para interpretar solicitações financeiras.
- Executa operações da aplicação por meio de ferramentas (*tool calling*), sem deixar o modelo inventar os dados financeiros.
- Converte a resposta do assistente em áudio MP3.
- Atualiza transações existentes e registra as datas de criação e atualização.

### Tecnologias utilizadas

- Java 25
- Spring Boot 4
- Spring AI 2.0.0-M4
- Gradle
- Spring Web
- Spring Data JPA e Hibernate
- MySQL 9
- Docker Compose
- OpenAI API: GPT-4o-mini, Whisper-1 e GPT-4o-mini-TTS
- JUnit 5 e Mockito

### Arquitetura

O código segue uma separação em camadas inspirada em DDD e Clean Architecture:

```text
domain/          -> entidades, regras de negócio e contratos
application/     -> casos de uso, validações e orquestração
infrastructure/  -> API REST, integração com IA e persistência
```

Os casos de uso concentram as operações financeiras e são reutilizados tanto pelos endpoints REST quanto pelas ferramentas disponibilizadas ao assistente de IA.

### Melhoria implementada no desafio

Além do fluxo de cadastro, consulta e interação por voz, implementei uma evolução para o gerenciamento e a auditoria das transações:

- Inclusão dos campos `createdAt` e `updatedAt` para registrar quando uma transação foi criada e modificada.
- Novo endpoint `PUT /transactions/{id}` para atualizar uma transação existente.
- Busca de transações por identificador no contrato e na implementação do repositório.
- Retorno HTTP 404 quando a transação solicitada não é encontrada.
- Validação dos dados enviados na atualização.
- Inclusão das datas de auditoria nas respostas da API.
- Testes automatizados para o caso de uso de atualização.

A data de criação é preservada durante a atualização, enquanto a data de modificação é atualizada.

## Como executar

### Pré-requisitos

- JDK 25 instalado.
- Docker Desktop instalado e em execução.
- Chave da API da OpenAI com acesso aos modelos utilizados.

### 1. Clone o repositório

```powershell
git clone https://github.com/EricIkeda1/itau-java-ai-bootcamp.git
cd itau-java-ai-bootcamp
```

### 2. Acesse o projeto Spring AI

```powershell
cd .\05-spring-ai
```

### 3. Configure a chave da OpenAI

No PowerShell, configure a variável de ambiente para a sessão atual:

```powershell
$env:OPENAI_API_KEY = "SUA_CHAVE_OPENAI"
```

Não compartilhe sua chave e não a salve em arquivos versionados.

### 4. Inicie o banco de dados

```powershell
docker compose up -d
docker compose ps
```

O Docker Compose disponibiliza o MySQL na porta `3307` do computador. A aplicação utiliza o banco `transaction`. Para outro ambiente, é possível configurar `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

### 5. Execute os testes

```powershell
.\gradlew.bat clean test
```

### 6. Inicie a aplicação

```powershell
.\gradlew.bat bootRun
```

Após a inicialização, a API estará disponível em:

`http://localhost:8080`

## Como testar o fluxo principal

Os exemplos abaixo consideram a API em execução local.

### Cadastrar uma transação

Requisição: `POST /transactions`

Exemplo de corpo JSON:

```json
{
  "description": "Compras no mercado",
  "category": "GROCERIES",
  "amount": 2590
}
```

O valor é informado em centavos: `2590` representa R$ 25,90. As categorias disponíveis são `GROCERIES`, `PHARMA` e `AUTO`.

### Consultar transações por categoria

`GET /transactions/GROCERIES`

### Consultar o resumo financeiro

`GET /transactions/summary`

A resposta apresenta a quantidade de transações, o valor total e os valores agrupados por categoria.

### Atualizar uma transação

Utilize o identificador retornado no cadastro:

`PUT /transactions/{id}`

Exemplo de corpo JSON:

```json
{
  "description": "Compras do mês no mercado",
  "category": "GROCERIES",
  "amount": 2890
}
```

A resposta inclui `createdAt` e `updatedAt`. Se o identificador não existir, a API retorna HTTP 404.

### Enviar um comando por áudio

O endpoint `POST /transactions/ai` recebe um arquivo de áudio no campo multipart `file` e retorna um arquivo MP3 com a resposta do assistente.

Exemplo no PowerShell, usando um arquivo de áudio local:

```powershell
curl.exe -X POST "http://localhost:8080/transactions/ai" `
  -F "file=@C:\temp\teste-transacao.mp3" `
  --output "C:\temp\resposta.mp3"
```

O áudio deve conter uma solicitação em português, como registrar uma despesa ou consultar gastos. O assistente transcreve e interpreta a fala, aciona as ferramentas disponíveis quando necessário e gera uma resposta em áudio.

## Testes

Os testes automatizados são executados com Gradle:

```powershell
.\gradlew.bat clean test
```

A suíte inclui testes unitários para regras de cadastro, cálculo do resumo financeiro e atualização de transações. O teste de contexto utiliza uma chave fictícia para inicializar o Spring sem depender de uma chamada real à OpenAI.

## O que aprendi durante o desafio

- Como integrar modelos de linguagem a uma aplicação Spring Boot com Spring AI.
- Como trabalhar com transcrição de áudio e geração de fala.
- Como utilizar *tool calling* para conectar a IA aos casos de uso reais da aplicação.
- Como organizar responsabilidades entre domínio, aplicação e infraestrutura.
- Como persistir dados com Spring Data JPA, Hibernate e MySQL.
- Como implementar validações, tratamento de erros HTTP e testes automatizados.
- Como utilizar Docker Compose e variáveis de ambiente para configurar dependências.
- Como evoluir uma API existente com atualização de recursos e campos de auditoria.

## Módulos da trilha

- [00 - Domain Driven Design](00-domain-driven-design/README.md) - fundamentos de DDD e modelagem de domínio.
- [01 - Spring Web](01-spring-web/README.md) - APIs REST com Spring Web e documentação.
- [02 - Spring Data](02-spring-data/README.md) - persistência e integração com bancos de dados.
- [03 - Spring Security](03-spring-security/README.md) - autenticação e autorização.
- [04 - Spring Cloud OpenFeign](04-spring-cloud-openfeign/README.md) - integração com serviços externos.
- [05 - Spring AI](05-spring-ai/README.md) - projeto de controle financeiro com IA, áudio e *tool calling*.

## Referências

- [Spring Boot - documentação oficial](https://docs.spring.io/spring-boot/index.html)
- [Spring AI - documentação oficial](https://docs.spring.io/spring-ai/reference/index.html)
- [OpenAI Platform](https://platform.openai.com/)
- [Projeto base da trilha DIO](https://github.com/digitalinnovationone/dio-spring-boot-learning-track)


## Evidências de execução

A implementação foi executada localmente com a API Spring Boot e o MySQL inicializado pelo Docker Desktop. Os testes manuais demonstram o fluxo de cadastro e a consulta consolidada das transações.

### Banco de dados com Docker

O serviço `database` utiliza a imagem `mysql:9.6` e fica disponível na porta `3307` do host. Nos logs do container, o MySQL informa que está pronto para aceitar conexões.

Para iniciar e acompanhar o serviço:

```powershell
docker compose up -d
docker compose ps
docker compose logs -f database
```

### Cadastro de transação

Foi validado o cadastro pelo endpoint `POST /transactions`, enviando um JSON com descrição, categoria e valor:

```powershell
$body = @{
    description = "Compras no mercado"
    category = "GROCERIES"
    amount = 2590
} | ConvertTo-Json

$resposta = Invoke-RestMethod `
    -Uri "http://localhost:8080/transactions" `
    -Method Post `
    -ContentType "application/json" `
    -Body $body
```

A API retornou o identificador da transação, a categoria, a descrição, o valor persistido e as datas `createdAt` e `updatedAt`. No retorno observado, o valor foi apresentado como `25.9` (R$ 25,90).

### Resumo financeiro

A consulta `GET /transactions/summary` foi executada com sucesso e retornou os seguintes dados no teste:

| Campo | Resultado |
| --- | ---: |
| Quantidade de transações | 3 |
| Valor total | 77,7 |
| GROCERIES | 77,7 |

Exemplo de chamada:

```powershell
Invoke-RestMethod `
    -Uri "http://localhost:8080/transactions/summary" `
    -Method Get |
    ConvertTo-Json -Depth 5
```

Essas verificações demonstram a comunicação entre a API Spring Boot e o MySQL em container, além do funcionamento dos endpoints de cadastro e consolidação financeira.

<img width="1919" height="1026" alt="Imagem docker" src="https://github.com/user-attachments/assets/cd02f614-e72f-43a2-a729-909dda04924c" />
<img width="1570" height="617" alt="cadastro-transacao" src="https://github.com/user-attachments/assets/b1507ce0-2089-4090-9d57-b9c77f00bd5a" />
<img width="835" height="225" alt="resumo financeiro" src="https://github.com/user-attachments/assets/10fb5560-42db-489d-a149-8b5c8e1d64ac" />

