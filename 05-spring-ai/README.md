# Budgeting API com Spring AI

Projeto desenvolvido como etapa final da trilha de Spring Boot da DIO. A aplicação permite registrar e consultar transações financeiras e utiliza inteligência artificial para interpretar comandos de voz relacionados a gastos.

## O que o projeto faz

A API oferece dois caminhos para trabalhar com transações:

- **Operações REST:** permite cadastrar uma transação financeira e consultar transações por categoria.
- **Assistente por voz:** recebe um áudio, converte a fala em texto, utiliza o modelo de IA para identificar a intenção e acionar o caso de uso adequado. A resposta é convertida novamente em áudio MP3.

O fluxo de voz conecta transcrição, chamada de ferramentas (*tool calling*), persistência/consulta no banco de dados e síntese de fala.

## Tecnologias utilizadas

- Java 25
- Spring Boot 4
- Spring AI
- Gradle
- MySQL 9
- Spring Data JPA / Hibernate
- Docker Compose
- OpenAI API:
  - GPT-4o-mini para interação e seleção de ferramentas
  - Whisper-1 para transcrição de áudio
  - GPT-4o-mini-TTS para geração de áudio

## Como executar

### Pré-requisitos

- JDK 25
- Docker Desktop em execução
- Uma chave de API da OpenAI com faturamento configurado

### 1. Acesse a pasta do projeto

No PowerShell, a partir da raiz deste repositório:

```powershell
cd .\05-spring-ai
```

### 2. Configure a chave da OpenAI

Gere uma chave em https://platform.openai.com/api-keys e configure-a no terminal. Não coloque a chave diretamente no código ou no Git:

```powershell
$env:OPENAI_API_KEY = "SUA_CHAVE_OPENAI"
```

A variável vale para a sessão atual do PowerShell. Se abrir outro terminal, será necessário configurá-la novamente.

### 3. Inicie o banco de dados

```powershell
docker compose up -d
docker compose ps
```

O MySQL é disponibilizado na porta `3307` do computador e utiliza o banco `transaction`. As credenciais locais padrão estão no `compose.yml`; para outro ambiente, configure `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

### 4. Execute a aplicação

```powershell
.\gradlew.bat bootRun
```

A API ficará disponível em:

```
http://localhost:8080
```

## Como testar o fluxo principal

### Testes automatizados

Com o terminal na pasta `05-spring-ai`, execute:

```powershell
.\gradlew.bat test
```

O teste de contexto utiliza uma chave fictícia apenas para permitir a inicialização do contexto durante o teste. Ele não valida chamadas reais à OpenAI.

### Teste manual da API

Os principais endpoints são:

| Método | Endpoint | Objetivo |
|---|---|---|
| POST | `/transactions` | Cadastrar uma transação usando JSON |
| GET | `/transactions/{category}` | Consultar transações por categoria |
| POST | `/transactions/ai` | Enviar áudio e receber uma resposta em MP3 |

Para testar o fluxo de voz, envie um arquivo de áudio em português descrevendo um gasto para `POST /transactions/ai`. A aplicação transcreve o áudio, interpreta a solicitação, utiliza as ferramentas disponíveis para registrar ou consultar a transação e retorna a resposta em áudio.

As categorias disponíveis no domínio são `GROCERIES`, `PHARMA` e `AUTO`.

> As chamadas que utilizam os modelos de IA precisam de uma chave OpenAI válida e podem gerar custos de API.

## Melhoria implementada

Durante a preparação do projeto para execução local, foram realizados ajustes na configuração para facilitar a inicialização e os testes:

- A conexão com o MySQL passou a aceitar configurações por variáveis de ambiente (`DB_URL`, `DB_USERNAME` e `DB_PASSWORD`), mantendo valores padrão compatíveis com o Docker Compose.
- O teste de carregamento do contexto Spring recebe uma chave fictícia de API, evitando depender de uma chave real apenas para executar esse teste.

Esses ajustes separam melhor as configurações do ambiente do código-fonte e evitam expor credenciais no repositório.

## O que aprendi durante o desafio

O desafio permitiu praticar a integração de recursos de inteligência artificial em uma aplicação Java com Spring Boot. Entre os principais aprendizados estão:

- Configurar o Spring AI para consumir modelos da OpenAI.
- Trabalhar com transcrição de áudio e conversão de texto em fala.
- Entender como o *tool calling* permite que o modelo acione funcionalidades da aplicação.
- Reutilizar casos de uso da camada de aplicação em fluxos REST e de IA.
- Organizar responsabilidades entre domínio, aplicação e infraestrutura.
- Integrar persistência com Spring Data JPA e MySQL.
- Configurar dependências locais com Docker Compose e proteger chaves por variáveis de ambiente.

## Referências

- [Spring AI - Documentação oficial](https://docs.spring.io/spring-ai/reference/index.html)
- [OpenAI Platform](https://platform.openai.com/)
- [Spring Boot - Documentação oficial](https://docs.spring.io/spring-boot/index.html)
