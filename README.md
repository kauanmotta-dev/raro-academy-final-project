# Raro Hardwares

![Java](https://img.shields.io/badge/Java-21-black?style=flat-square)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=flat-square)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-336791?style=flat-square)
![JWT](https://img.shields.io/badge/Auth-JWT-orange?style=flat-square)
![Tests](https://img.shields.io/badge/Tests-138%20passing-success?style=flat-square)

API REST para gestao de inventario corporativo, desenvolvida em Java com Spring Boot, focada no ciclo completo de equipamentos: cadastro, movimentacao, envio, devolucao, previsao de demanda e acompanhamento de estoque minimo.

Este projeto foi criado em equipe ao final do curso da Raro Academy como trabalho de conclusao da formacao Java. A proposta foi construir uma aplicacao backend completa para um cenario real, com foco em arquitetura, regras de negocio, seguranca, qualidade de codigo e manutencao.

## Potencial Tecnico do Projeto

O Raro Hardwares mostra capacidade de entrega backend ponta a ponta:

- API REST estruturada e documentada
- regras de negocio para inventario e logistica de equipamentos
- autenticacao JWT e protecao de rotas
- integracao com servicos externos (ViaCEP)
- persistencia com Spring Data JPA
- testes automatizados e validacao de cenarios criticos

Em avaliacao de recrutadores, este projeto demonstra tanto base tecnica solida quanto capacidade de transformar requisitos de negocio em uma solucao funcional.

## Utilidades do Projeto

Na pratica, a aplicacao atende necessidades comuns de operacao interna de TI:

- controla estoque disponivel por tipo de equipamento
- organiza fluxo de solicitacao, envio, devolucao e recebimento
- ajuda a prever necessidade de reposicao antes de faltar item
- calcula estatisticas de consumo e taxa de defeito
- automatiza alertas para tomada de decisao sobre compras

## Visao Geral

Empresas com operacao distribuida precisam manter previsibilidade sobre compra, envio, devolucao e reposicao de hardware. Este projeto resolve esse problema com uma API que centraliza:

- gestao de usuarios com autenticacao e recuperacao de senha
- gestao de colaboradores e enderecos com consulta ao ViaCEP
- cadastro de tipos de hardware e itens fisicos por numero de serie
- controle de movimentacoes, envios e devolucoes
- previsao de demanda e alerta de estoque minimo
- estatisticas operacionais para apoio a decisao

## Principais Destaques Tecnicos

- Arquitetura MVC com separacao clara entre controller, service, repository e domain.
- Autenticacao com JWT para proteger rotas privadas.
- Integracao com ViaCEP para enriquecimento automatico de endereco.
- Envio de e-mails para confirmacao de conta, recuperacao de senha e alerta de reposicao.
- Configuracao sensivel externalizada via variaveis de ambiente.
- Validacoes de entrada e tratamento global de excecoes.
- Documentacao interativa via Swagger / OpenAPI.
- Suite de testes com JUnit 5, Mockito e contexto Spring isolado com H2 em memoria.

## Minha Contribuicao

Minha atuacao principal neste projeto esteve concentrada na camada de hardware e inventario, com foco em regras de negocio e confiabilidade da API.

- modelagem e implementacao do fluxo de equipamentos, incluindo cadastro, disponibilidade e rastreabilidade por serial
- logica de estoque, movimentacao, envio e devolucao de hardware
- suporte a previsao de reposicao e comportamento de inventario
- organizacao de fluxo Git com issues, pull requests e manutencao do README
- apoio em tratamento de excecoes e testes automatizados

Essa secao ajuda a deixar claro, para avaliadores tecnicos, onde esteve minha contribuicao individual dentro de um projeto em equipe.

## Features

### Usuarios

- cadastro de conta com confirmacao por token
- login com retorno de JWT
- recuperacao e redefinicao de senha
- atualizacao de perfil e senha

### Colaboradores

- cadastro e consulta de colaboradores
- controle de admissao, desligamento e reativacao
- integracao de endereco via CEP

### Equipamentos

- cadastro de hardware com serial unico
- cadastro de tipos de hardware e estoque minimo
- consulta por serial e listagem de disponibilidade

### Movimentacoes e Inventario

- registro de solicitacoes de hardware
- controle de envio, retorno e recebimento
- previsao de prazo de entrega por regiao
- calculo de estatisticas de consumo, reposicao e taxa de defeito
- notificacao automatica quando o estoque exige reposicao

## Stack

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- Spring Security
- OpenFeign
- PostgreSQL
- Spring Mail
- Springdoc OpenAPI
- Lombok
- JUnit 5
- Mockito
- Maven

## Arquitetura do Projeto

```text
br.com.raroacademy.rarohardwares
├── client          # Integracoes externas, como ViaCEP
├── config          # Seguranca, scheduler e configuracoes gerais
├── controller      # Endpoints REST
├── domain          # Entidades, DTOs e mapeadores
├── exception       # Excecoes de dominio e handler global
├── repository      # Acesso a dados com Spring Data JPA
└── service         # Regras de negocio e orquestracao
```

## Endpoints em Destaque

```text
POST   /user/create
POST   /user/login
POST   /user/forgot-password
POST   /employees
GET    /employees
POST   /api/hardwares
GET    /api/hardwares
POST   /hardware-movement
GET    /inventory-manager/stock
GET    /inventory-manager/statistics/{id_type}
```

## Preview da API

O projeto expõe documentacao interativa via Swagger, o que facilita validacao dos contratos REST e exploracao dos endpoints sem depender de ferramentas adicionais.

- Swagger UI: `http://localhost:8080/swagger.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Diagrama de Dados

![Diagrama MER](Trabalho-Final-Diagrama-MER.jpg)

## Como Executar Localmente

### Pre-requisitos

- Java 21
- PostgreSQL
- Maven 3.9+ ou Maven Wrapper do projeto

### 1. Clonar o repositorio

```bash
git clone https://github.com/seu-usuario/projeto-final-raro-academy.git
cd projeto-final-raro-academy
```

### 2. Configurar o banco

Crie um banco PostgreSQL e ajuste as variaveis de ambiente antes de subir a aplicacao.

### 3. Definir variaveis de ambiente

```bash
DB_URL=jdbc:postgresql://localhost:5432/postgres?currentSchema=public
DB_USERNAME=postgres
DB_PASSWORD=postgres
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=seu-email
MAIL_PASSWORD=sua-senha-de-app
JWT_SECRET=uma-chave-com-pelo-menos-32-caracteres
```

### 4. Subir a aplicacao

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

## Documentacao da API

Com a aplicacao em execucao, a documentacao interativa fica disponivel em:

- `http://localhost:8080/swagger.html`
- `http://localhost:8080/v3/api-docs`

## Testes

Para executar a suite automatizada:

```bash
./mvnw test
```

No Windows:

```powershell
.\mvnw.cmd test
```

Os testes rodam sem depender de um PostgreSQL local, o que facilita execucao em CI e avaliacao tecnica por terceiros.

## Resultados Tecnicos Validados

- build validada com Maven Wrapper, sem depender de instalacao manual de Maven no ambiente
- 138 testes executados com sucesso
- contexto Spring validado com banco H2 em memoria para testes automatizados
- configuracoes sensiveis externalizadas por variaveis de ambiente
- correcoes aplicadas em queries de repositorio e consistencia da camada de inventario

## Qualidades que Este Projeto Demonstra

- modelagem de regras de negocio orientadas a um problema real
- desenho de API REST com preocupacao de seguranca e manutencao
- integracao com servicos externos e notificacao por e-mail
- preocupacao com observabilidade, validacao e tratamento de erro
- dominio de fluxo Git colaborativo com issues e pull requests

## Contexto do Projeto

Projeto academico desenvolvido em equipe na Raro Academy como trabalho final da trilha Java, com foco em consolidar fundamentos de backend e boas praticas de desenvolvimento colaborativo.