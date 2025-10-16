# KomAtualizado
Servidor de Minecraft RPG - KoM
Agora OpenSource !

Não me pergunte como rodar o servidor.

Se quiser extrair alguma coisa, sinta-se a vontade, o código ta no git público pra isso.

:)'

Sabe Java e gostaria de ajudar o servidor ?

Entre em contato por skype: ziden66

https://www.facebook.com/KnightsOfMinecraft

www.knightsofminecraft.com


==============
# build

Set-Location -Path 'D:\repos\KnightsOfMinecraft'
& 'C:\Program Files\Apache\maven\apache-maven-3.9.11\bin\mvn.cmd' clean package

# rodar o server
"C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot\bin\java.exe" -jar spigot-1.12.2.jar