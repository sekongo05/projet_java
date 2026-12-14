FROM maven:3.9.9-eclipse-temurin-21 AS base

ENV DEBIAN_FRONTEND=noninteractive
RUN apt-get update && apt-get install -y --no-install-recommends \
    xvfb \
    fluxbox \
    x11vnc \
    novnc \
    websockify \
    fonts-dejavu-core \
    fontconfig \
    libgtk-3-0 \
    libxrender1 \
    libxtst6 \
    libxi6 \
    libgl1 \
    && rm -rf /var/lib/apt/lists/*

WORKDIR /app

# Pré-téléchargement des dépendances Maven pour accélérer les builds et les tests
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY config ./config
COPY src ./src

# Compilation initiale (main + test)
RUN mvn -B test-compile

EXPOSE 6080

# Script d'entrée : Xvfb + Fluxbox + x11vnc + noVNC + JavaFX
RUN printf '%s\n' \
  '#!/usr/bin/env bash' \
  'set -e' \
  'export DISPLAY=:99' \
  'Xvfb :99 -screen 0 1366x840x24 -ac +'extension' GLX +'render' -noreset &' \
  'sleep 1' \
  'fluxbox >/tmp/fluxbox.log 2>&1 &' \
  'x11vnc -display :99 -forever -shared -nopw -rfbport 5900 -quiet >/tmp/x11vnc.log 2>&1 &' \
  'websockify --web /usr/share/novnc 6080 localhost:5900 >/tmp/novnc.log 2>&1 &' \
  'exec mvn -B javafx:run' \
  > /usr/local/bin/start-presentic.sh \
  && chmod +x /usr/local/bin/start-presentic.sh

CMD ["/usr/local/bin/start-presentic.sh"]
