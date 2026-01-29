# === Docker / インフラ ===

up:
	docker compose up -d --build

down:
	docker compose down

clean-docker:
	docker compose down -v --rmi all --remove-orphans

# === クライアント ===

build-client:
	mkdir -p out
	javac -d out src/client/*.java

client: build-client
	java -cp out client.ClientMain

clients: build-client
	@java -cp out client.ClientMain Alice & java -cp out client.ClientMain Bob & wait

# === 統合 ===

all: up build-client
	@echo "サーバー起動完了。クライアントを起動します..."
	@sleep 2 && java -cp out client.ClientMain Alice & java -cp out client.ClientMain Bob & wait

clean:
	rm -rf out
