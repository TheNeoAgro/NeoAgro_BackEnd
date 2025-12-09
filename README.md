🚀 Guia Rápido – Executando Projeto Java Spring (Maven) no Windows
📦 Pré-requisitos

Git

Java JDK 21+

Apache Maven

🛠️ 1. Instalar Java (JDK)

Baixe o JDK:
https://www.oracle.com/java/technologies/downloads/

Variáveis de ambiente:

JAVA_HOME = C:\Program Files\Java\jdk-21
Path += %JAVA_HOME%\bin


Verificar:

java -version
javac -version

🏗️ 2. Instalar Maven

Baixe o ZIP:
https://maven.apache.org/download.cgi

Extraia em:

C:\maven\apache-maven-3.9.x


Variáveis de ambiente:

MAVEN_HOME = C:\maven\apache-maven-3.9.x
Path += %MAVEN_HOME%\bin


Verificar:

mvn -version

📥 3. Clonar o Projeto
git clone https://github.com/SEU-USUARIO/REPOSITORIO.git
cd REPOSITORIO

🌿 4. Criar uma Branch
git checkout -b minha-feature

⚙️ 5. Configurar Ambiente do Projeto

Criar/editar:

src/main/resources/application.properties

Exemplo:

spring.datasource.url=jdbc:postgresql://localhost:5432/banco
spring.datasource.username=usuario
spring.datasource.password=senha
server.port=8080

📦 6. Instalar Dependências
mvn clean install

🚀 7. Rodar o Projeto

Via Maven:

mvn spring-boot:run


Ou via JAR:

java -jar target/arquivo.jar


Acesse:
http://localhost:8080

💾 8. Primeiro Commit
git add .
git commit -m "feat: primeira configuração"
git push -u origin minha-feature
