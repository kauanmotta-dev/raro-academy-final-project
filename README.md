# 📦 Equipamentos Raros - Controle de Inventário da Raro

Projeto final desenvolvido por alunos da Raro Academy (Turma Java) com o objetivo de gerenciar o inventário de equipamentos enviados e recebidos por colaboradores da empresa Raro, com base em previsões de contratação, devolução e estoque mínimo necessário.

---
## ✅ Funcionalidades Implementadas

### 🔐 Gestão de Usuários
- [x] Cadastro de usuários com confirmação por e-mail
- [x] Recuperação de senha com link válido por 2 horas
- [x] Cryptografia de Tokens para senhas

### 👥 Gestão de Colaboradores
- [x] Cadastro completo de colaboradores com integração à API ViaCEP
- [x] Registro de início e rescisão de contrato
- [x] Associação de equipamentos específicos por colaborador

### 💻 Gestão de Equipamentos
- [x] Cadastro de equipamentos com número de série, especificações e tempo de uso
- [x] Controle de envios e devoluções (com datas, status, observações)

### 📦 Estoque e Previsões
- [x] Parâmetros para previsão de chegada de novos equipamentos e devoluções
- [x] Cadastro do estoque mínimo por tipo de equipamento
- [x] Cálculo de previsão de consumo e tempo médio de envio
- [x] Gatilho automático de alerta por e-mail ao atingir o estoque mínimo

### 🛠️ Extras Técnicos
- [x] Integração com API ViaCEP
- [x] Integração com SLF4J para logs detalhados e profissionais
- [x] Integração com Swagger para documentação interativa da API
- [x] Testes unitários com JUnit e Mockito

---

## ✨ Funcionalidades Extras Desenvolvidas

> Recursos adicionais além dos requisitos do projeto:

- ✅ **Histórico completo de movimentações de equipamentos**  
  Registra cada movimentação (envio, devolução, transferência) com data e observações.

- ✅ **Template de e-mails personalizados em HTML**  
  Melhor comunicação com o usuário final.

- ✅ **Controle de autenticação JWT com tokens renováveis**  
  Aumenta a segurança e escalabilidade da aplicação.

- ✅ **Validações robustas em todos os DTOs com `@Valid` e validações personalizadas**

- ✅ **Cobertura de testes para serviços e repositórios**

- ✅ **Organização completa com Gitflow, Pull Requests e Issues por funcionalidade**

---

## 🛠️ Tecnologias utilizadas

- Java 21
- Spring Boot 3.x
- Spring Data JPA (Hibernate)
- Spring Security (JWT)
- PostgreSQL
- API ViaCEP
- Maven
- Java Mail Sender
- Swagger / OpenAPI
- SLF4J
- JUnit / Mockito

---

## 🗃️ Estrutura do Projeto (MVC)
```
com.raro.equipamentos
├── client            # Conexão com ViaCep
├── config            # Configurações (Swagger, e-mail, security, etc)
├── controller        # Controladores REST (API pública)
├── domain            # Entidades JPA (Mapeamento do banco)
├── exception         # Tratamento global de erros
├── repository        # Interfaces JPA para acesso aos dados 
├── service           # Regras de negócio e orquestração         
└── EquipamentosRarosApplication.java
```

---

## 📂 Diagrama ER (MER/DER)

![Diagrama ER](Trabalho-Final-Diagrama-MER.jpg)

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

### Passos para execução

1. **Clone o repositório:**
```bash
git clone https://git.raroacademy.com.br/seu-usuario/equipamentos-raros.git

```

2. **Crie o banco de dados no PostgreSQL:**
```sql
CREATE DATABASE equipamentos_raros;

```

3. **Configure o `application.properties`:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/equipamentos_raros
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha

spring.mail.username=seu_email@gmail.com
spring.mail.password=sua_senha_app

```

4. **Execute o projeto com Maven:**
```bash
./mvnw spring-boot:run
```

---

## 🔗 Documentação da API (Swagger)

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

- Gustavo Felipe - Entidades Emplyee,   Integração com a API ViaCEP, documentação via Swegger, controle geral da API, Tratamento de excessões e Testes.
- Kauan Motta    - Entidades hardware,  Lógica de estoque e movimentações, controle de envio e devolução de equipamentos, organização do Gitflow, issues e README, tratamento de excessões e Testes.
- Lipe Schkrab   - Entidades Inventory, Lógica de controle de inventário e automação de Alertas, Modelagem do banco de dados (MER/DER), Tratamento de excessões e Testes.
- Stefany Dias   - Entidades User,      Autenticação (JWT) com utilização de Tokens e cryptografica com envio de e-mails, Tratamento de excessões e Testes.

---

## 📘 Licença

Projeto acadêmico desenvolvido para a Raro Academy - Turma Java.  
Distribuição e uso restrito ao ambiente educacional.