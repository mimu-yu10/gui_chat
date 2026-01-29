FROM eclipse-temurin:17-jdk

WORKDIR /app

# ソースコードをコピー
COPY src/ ./src/

# コンパイル
RUN mkdir -p out && \
    javac -d out src/server/model/*.java src/server/controller/*.java src/server/*.java

# MySQLドライバをダウンロード
RUN apt-get update && apt-get install -y wget && \
    wget https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar -O /app/mysql-connector.jar && \
    apt-get clean

# ポート公開
EXPOSE 12345

# サーバー起動
CMD ["java", "-cp", "out:/app/mysql-connector.jar", "server.ServerMain"]
