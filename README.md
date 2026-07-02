🌱 NeoAgro Back-end 

Integrantes - Kaike Mioranza, - Ricardo Benjamin, - João Pedro Wilges, - Jackson Lopes

Back-end do projeto NeoAgro, desenvolvido em java.

Uma aplicação multiplataforma que foca em gestão de lavouras com uma solução de ponta a ponta. Gerencia o cultivo,agrotoxico,fertilizantes,colheita combate a pragas e doenças, tudo em um só lugar e de qualquer lugar.



🧩 1. O que você precisa instalar

Antes de tudo, instale 3 programas:

✔ 1. Git

Serve para baixar o projeto.
Baixe aqui: https://git-scm.com/downloads

✔ 2. Java (JDK 21 ou mais)

Java é a linguagem usada no projeto.
Baixe aqui: https://www.oracle.com/java/technologies/downloads/

✔ 3. Maven

Maven instala as dependências do projeto.
Baixe aqui: https://maven.apache.org/download.cgi


Baixe o arquivo ZIP (Binary Zip).

🛠️ 2. Instalar o Java corretamente

Depois de instalar o Java:

Abra o menu iniciar

Procure por: Editar variáveis de ambiente do sistema

Clique em Variáveis de Ambiente

Clique em Novo

Preencha assim:

Nome: JAVA_HOME

Valor: C:\Program Files\Java\jdk-21

Agora vá no Path, clique em Editar → Novo:

%JAVA_HOME%\bin


💡 Para testar

Abra o Prompt de Comando e digite:

java -version


Se aparecer a versão, está funcionando.

🏗️ 3. Instalar o Maven

Depois de baixar o ZIP do Maven:

Extraia a pasta para

C:\maven\apache-maven-3.9.x


Vá novamente em Variáveis de Ambiente

Clique em Novo

Nome: MAVEN_HOME

Valor: C:\maven\apache-maven-3.9.x

Vá no Path, clique em Editar → Novo e adicione:

%MAVEN_HOME%\bin


💡 Para testar

No Prompt de Comando:

mvn -version


Se aparecer a versão, deu certo.

📥 4. Baixar o projeto do GitHub

Escolha uma pasta no seu computador.
Clique com o botão direito → Git Bash Here

Digite:

git clone https://github.com/TheNeoAgro/NeoAgro_BackEnd.git


Depois entre na pasta:

cd REPOSITORIO

🌱 5. Criar sua própria branch

Antes de mexer no código, crie sua cópia de trabalho:

git checkout -b minha-branch


📌 Por quê?
Porque isso evita bagunça e protege o código original.

⚙️ 6. Configurar o arquivo do projeto

O projeto precisa saber onde está o banco de dados.

Crie ou edite:

src/main/resources/application.properties


Exemplo simples:

server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5432/banco
spring.datasource.username=usuario
spring.datasource.password=senha

📦 7. Instalar as dependências

No terminal, dentro da pasta do projeto:

mvn clean install


Ele vai baixar tudo o que o projeto precisa para funcionar.

🚀 8. Rodar o projeto

Use o comando:

mvn spring-boot:run


Quando terminar de iniciar, abra:

👉 http://localhost:8080

Pronto! O projeto está rodando.

💾 9. Seu primeiro commit

Quando você mexer no código:

1. Ver o que mudou
git status

2. Salvar as mudanças
git add .

3. Criar o commit
git commit -m "minha primeira mudança"

4. Enviar para o GitHub
git push -u origin minha-branch
