# 📦 Equipamentos Raros - Controle de Inventário da Raro

Projeto final desenvolvido por alunos da Raro Academy (Turma Java) com o objetivo de gerenciar o inventário de equipamentos enviados e recebidos por colaboradores da empresa Raro, com base em previsões de contratação, devolução e estoque mínimo necessário.

---

## ✅ Funcionalidades (**VERIFICAR AO LONGO DO PROJETO**)

- [x] Cadastro e autenticação de usuários com confirmação por e-mail
- [x] Recuperação de senha com link válido por 2 horas
- [x] Cadastro de colaboradores com endereço integrado à API ViaCEP
- [x] Cadastro e gestão de equipamentos (com controle de especificações)
- [x] Registro de envios e devoluções de equipamentos
- [x] Alerta por e-mail quando estoque atingir o nível mínimo
- [x] Cálculo de previsão de chegada e reposição de equipamentos
- [x] Integração com Swagger para documentação interativa da API

---

## 🛠️ Tecnologias utilizadas (**ADICIONAR DEMAIS TECNOLOGIAS**)

- Java 21  
- Spring Boot 3.x  
- Spring Data JPA (Hibernate)  
- Spring Security (JWT)  
- PostgreSQL  
- API ViaCEP  
- Java Mail Sender  
- Swagger / OpenAPI  
- JUnit / Mockito  

---

## 🗃️ Estrutura do Projeto (MVC) (**IDEIA INICIAL, ALTERAR CONFORME ANDAMENTO**

```
com.raro.equipamentos
├── controller        # Controladores REST (API pública)
├── service           # Regras de negócio e orquestração
├── model             # Entidades JPA (Mapeamento do banco)
├── repository        # Interfaces JPA para acesso aos dados
├── dto               # Objetos de entrada/saída da API
├── security          # Autenticação e autorização (JWT)
├── config            # Configurações (Swagger, e-mail, etc)
├── exception         # Tratamento global de erros
└── EquipamentosRarosApplication.java
```

---

## 📂 Diagrama ER (MER/DER)

![MER](Images/MER.jpg)

---

## 🔌 APIs Externas Utilizadas

- [ViaCEP](https://viacep.com.br/ws/) – Para preenchimento automático de endereço via CEP  
- Java Mail Sender – Para envio de e-mails de confirmação e alertas  

---

## 🚀 Como executar o projeto localmente

### Pré-requisitos

- Java 21  
- Maven  
- PostgreSQL

### Passos para execução (VERIFICAR SE VAMOS UTILIZAR FLYWAY OU LIQUIBASE**)

1. **Clone o repositório:**
```bash

```

2. **Crie o banco de dados no PostgreSQL:**
```sql

```

3. **Configure o `application.properties`:**
```properties

```

4. **Execute o projeto com Maven:**
```bash
./mvnw spring-boot:run
```

---

## 🔗 Documentação da API (Swagger) (**VERIFICAR FUNCIONALIDADES**)

Após iniciar o projeto, acesse a documentação interativa em:

📍 `http://localhost:8080/swagger-ui/index.html`

---

## 🧪 Executando Testes

Execute os testes com:

```bash
./mvnw test
```

> Os testes de unidade cobrem as principais regras de negócio dos serviços e repositórios.

---

## 🔃 Gitflow e Padronização de Branches (**UTILIZAR DURANTE PROJETO**)

- `main`: versão final e estável da aplicação
- `develop`: branch de desenvolvimento contínuo
- `feature/nome-da-feature`: nova funcionalidade
- `bugfix/nome-do-bug`: correções
- `hotfix/correção-crítica`: correções urgentes em produção

**Regras:**

- Todo desenvolvimento deve partir de `develop`
- Cada *merge request* deve estar vinculado a uma issue
- Realizar *code review* entre os membros do grupo

---

## 📦 Time de Desenvolvimento (**VERIFICAR FUNÇÕES**)

- Kauan Motta – Autenticação (JWT), envio de e-mails, testes automatizados, organização do Gitflow, issues, README e documentação geral do projeto.
- Gustavo Felipe – Modelagem do banco de dados (MER/DER), entidades JPA, integração com a API ViaCEP .
- Luis Felipe – Tratamento de erros, configurações iniciais do projeto, validações e suporte à documentação técnica.
- Stefany Dias - Lógica de estoque e movimentações, controle de envio e devolução de equipamentos, testes de serviço.

---

## 📘 Licença

Projeto acadêmico desenvolvido para a Raro Academy - Turma Java.  
Distribuição e uso restrito ao ambiente educacional.