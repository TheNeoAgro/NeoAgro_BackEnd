🚀 Guia Completo – Rodando Projeto Java Spring (Maven) no Windows

Este guia ensina passo a passo como:

Clonar um projeto Java Spring do GitHub

Instalar Java e Maven

Configurar variáveis de ambiente no Windows

Rodar o projeto

Criar uma nova branch

Realizar o primeiro commit

📦 Pré-requisitos

Antes de iniciar, você precisa instalar:

Git

Java JDK 21 ou superior

Apache Maven

🛠️ 1. Instalando Dependências no Windows
✅ 1.1. Instalar Java (JDK)

Acesse:
https://www.oracle.com/java/technologies/downloads/

Baixe o instalador do JDK17+ para Windows.

Instale normalmente.

🔧 Configurar variáveis de ambiente do Java

Pesquise no Windows: Editar as variáveis de ambiente do sistema

Clique em Variáveis de Ambiente

Em Variáveis do Sistema, clique em Novo:

Nome da variável	Valor
JAVA_HOME	C:\Program Files\Java\jdk-21

Edite a variável Path e adicione:

%JAVA_HOME%\bin

Verificar instalação:
java -version
javac -version

🏗️ 1.2. Instalando o Maven
✔ Passo a passo

Baixe o Maven:
https://maven.apache.org/download.cgi

Baixe o arquivo ZIP (Binary Zip Archive)

Extraia em:
C:\maven\apache-maven-3.9.x

🔧 Configurar variáveis de ambiente do Maven

Ainda em Variáveis de Ambiente, crie:

Nome da variável	Valor
MAVEN_HOME	C:\maven\apache-maven-3.9.x

Agora adicione no Path:

%MAVEN_HOME%\bin

Verificar instalação:
mvn -version

🧬 2. Clonando o Projeto do GitHub
git clone https://github.com/SEU-USUARIO/NOME-DO-REPOSITORIO.git


Entre na pasta do projeto:

cd NOME-DO-REPOSITORIO

🌱 3. Criar uma nova branch

Sempre crie uma branch antes de fazer mudanças:

git checkout -b minha-feature


✔ Por que criar uma branch?
Para manter o código organizado, evitar conflitos e facilitar revisões (code review).

⚙️ 4. Configurar Variáveis de Ambiente do Projeto

Se o projeto usa variáveis (ex.: banco de dados), crie o arquivo:

src/main/resources/application.properties


Ou:

src/main/resources/application.yml


Exemplo (caso use MySQL):

spring.datasource.url=jdbc:mysql://localhost:3306/minha_base
spring.datasource.username=root
spring.datasource.password=senha
server.port=8080

▶️ 5. Instalando Dependências do Maven

Navegue até a raiz do projeto e execute:

mvn clean install


Isso irá:

Baixar dependências

Compilar o projeto

Gerar artefatos

🚀 6. Rodando o Projeto Spring Boot

Use o comando:

mvn spring-boot:run


Ou execute o arquivo principal:

java -jar target/nomedoarquivo.jar


Projeto disponível em:

👉 http://localhost:8080

💾 7. Fazendo o Primeiro Commit
Ver status
git status

Adicionar arquivos modificados
git add .

Fazer o commit
git commit -m "feat: primeira configuração do projeto"

Enviar branch para o GitHub
git push -u origin minha-feature
