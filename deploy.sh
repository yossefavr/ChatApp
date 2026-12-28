#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${CATALINA_HOME:?Set CATALINA_HOME to Tomcat 10.1}"
lib="$CATALINA_HOME/lib"
test -f "$lib/websocket-api.jar"
test -f "$lib/websocket-client-api.jar"
mkdir -p web/WEB-INF/classes
mapfile -d '' sources < <(find src -name '*.java' -print0)
javac --release 21 -encoding UTF-8 -cp "$lib/*" \
  -d web/WEB-INF/classes "${sources[@]}"
# Run only while Tomcat is stopped.
mkdir -p "$CATALINA_HOME/webapps/ChatApp"
cp -r web/. "$CATALINA_HOME/webapps/ChatApp/"
echo "Deployed ChatApp"
