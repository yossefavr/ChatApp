ChatApp - Java 21 / Tomcat 10.1 / Jakarta WebSocket 2.1

1. Install JDK 21 and Apache Tomcat 10.1.
2. Open ChatApp in VS Code. Edit .vscode/settings.json for your local Tomcat path.
3. Stop Tomcat. In PowerShell from ChatApp:
   $env:CATALINA_HOME = "C:\path\to\apache-tomcat-10.1"
   .\deploy.ps1
   & "$env:CATALINA_HOME\bin\catalina.bat" run
   On Linux: export CATALINA_HOME="$HOME/apache-tomcat-10.1"
   bash deploy.sh
   "$CATALINA_HOME/bin/catalina.sh" run
4. Open http://localhost:8080/ChatApp/echo.html for Echo.
5. Open http://localhost:8080/ChatApp/ in two browser tabs and connect.
6. Stop Tomcat with Ctrl+C in its console before redeploying.

The app is a local teaching demo, with no authentication, no persistent chat
history, no TLS configuration, and no Internet exposure. Use a trusted LAN.
