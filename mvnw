#!/usr/bin/env sh
# ----------------------------------------------------------------------------
# ShopSphere Maven Wrapper for POSIX environments
# ----------------------------------------------------------------------------

PRG="$0"
while [ -h "$PRG" ]; do
  ls=`ls -ld "$PRG"`
  link=`expr "$ls" : '.*-> \(.*\)$'`
  if expr "$link" : '/.*' > /dev/null; then
    PRG="$link"
  else
    PRG=`dirname "$PRG"`/"$link"
  fi
done
BASE_DIR=`dirname "$PRG"`

if [ -f "$BASE_DIR/.tools/apache-maven-3.9.9/bin/mvn" ]; then
    exec "$BASE_DIR/.tools/apache-maven-3.9.9/bin/mvn" "$@"
fi

if command -v mvn >/dev/null 2>&1; then
    exec mvn "$@"
fi

echo "Maven not found. Please install Maven or run within Docker."
exit 1
