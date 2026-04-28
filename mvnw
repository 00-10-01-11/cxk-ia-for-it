#!/bin/sh
# ----------------------------------------------------------------------------
# Maven Wrapper Script (Linux / macOS)
# Généré pour le Serious Game AssuRDirect – habitation-service
# ----------------------------------------------------------------------------
# Licensed to the Apache Software Foundation (ASF) under one or more
# contributor license agreements. See the NOTICE file distributed with
# this work for additional information regarding copyright ownership.
# The ASF licenses this file to You under the Apache License, Version 2.0
# (the "License"); you may not use this file except in compliance with
# the License. You may obtain a copy of the License at
#     https://www.apache.org/licenses/LICENSE-2.0
# ----------------------------------------------------------------------------

if [ -z "$JAVA_HOME" ] ; then
  if [ -r /etc/gentoo-release ] ; then
    JAVA_HOME=$(java-config --jre-home)
  fi
fi

if [ -z "$M2_HOME" ] ; then
  ## resolve links - $0 may be a link to maven's home
  PRG="$0"
  while [ -h "$PRG" ] ; do
    ls=$(ls -ld "$PRG")
    link=$(expr "$ls" : '.*-> \(.*\)$')
    if expr "$link" : '/.*' > /dev/null; then
      PRG="$link"
    else
      PRG="$(dirname "$PRG")/$link"
    fi
  done
  saveddir=$(pwd)
  M2_HOME=$(dirname "$PRG")/..
  M2_HOME=$(cd "$M2_HOME" && pwd)
  cd "$saveddir" || exit 1
fi

MAVEN_PROJECTBASEDIR=${MAVEN_BASEDIR:-"$(pwd)"}

WRAPPER_PROPERTIES="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.properties"
WRAPPER_JAR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper/maven-wrapper.jar"

if [ -r "$WRAPPER_PROPERTIES" ]; then
  DISTRIBUTION_URL=$(sed -n 's/.*distributionUrl=\(.*\)/\1/p' "$WRAPPER_PROPERTIES" | tr -d '\r')
fi

WRAPPER_DIR="$MAVEN_PROJECTBASEDIR/.mvn/wrapper"

# Télécharge le wrapper jar si absent
if [ ! -f "$WRAPPER_JAR" ]; then
  WRAPPER_URL=$(sed -n 's/.*wrapperUrl=\(.*\)/\1/p' "$WRAPPER_PROPERTIES" | tr -d '\r')
  echo "Téléchargement du Maven Wrapper depuis $WRAPPER_URL..."
  if command -v curl > /dev/null 2>&1; then
    curl -fsSL -o "$WRAPPER_JAR" "$WRAPPER_URL" || {
      echo "ERREUR : impossible de télécharger le Maven Wrapper. Vérifiez votre connexion internet."
      exit 1
    }
  elif command -v wget > /dev/null 2>&1; then
    wget -q -O "$WRAPPER_JAR" "$WRAPPER_URL" || {
      echo "ERREUR : impossible de télécharger le Maven Wrapper. Vérifiez votre connexion internet."
      exit 1
    }
  else
    echo "ERREUR : curl ou wget requis pour télécharger le Maven Wrapper."
    exit 1
  fi
fi

# Détecte la JVM
if [ -n "$JAVA_HOME" ]; then
  JAVACMD="$JAVA_HOME/bin/java"
else
  JAVACMD=$(command -v java)
fi

if [ -z "$JAVACMD" ] || [ ! -x "$JAVACMD" ]; then
  echo "ERREUR : Java non trouvé. Installez JDK 17 et définissez JAVA_HOME."
  echo "  → Linux  : sudo apt install openjdk-17-jdk"
  echo "  → Windows: https://adoptium.net"
  exit 1
fi

# Vérification version Java >= 17
JAVA_VERSION=$("$JAVACMD" -version 2>&1 | head -1 | sed 's/.*version "\([0-9]*\).*/\1/')
if [ "$JAVA_VERSION" -lt 17 ] 2>/dev/null; then
  echo "ERREUR : Java 17+ requis (version détectée : $JAVA_VERSION)."
  exit 1
fi

EXTRA_JVM_ARGUMENTS=""
MAVEN_CMD_LINE_ARGS="$MAVEN_CONFIG $@"

exec "$JAVACMD" \
  $JAVA_OPTS \
  $EXTRA_JVM_ARGUMENTS \
  -classpath "$WRAPPER_JAR" \
  "-Dmaven.home=${M2_HOME}" \
  "-Dmaven.multiModuleProjectDirectory=${MAVEN_PROJECTBASEDIR}" \
  org.apache.maven.wrapper.MavenWrapperMain \
  $MAVEN_CMD_LINE_ARGS
