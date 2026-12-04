.DEFAULT_GOAL := run

JAVAC := javac
JAVA := java
INPUT ?= input.txt
BD ?= BD.txt
SOURCES := $(wildcard src/*.java src/model/*.java src/dao/*.java)

.PHONY: build run test

build:
	mkdir -p bin
	$(JAVAC) -encoding UTF-8 -d bin $(SOURCES)

# Uma pasta temporaria sem input.txt garante a leitura pelo teclado.
run: build
	@set -eu; classes="$$(pwd)/bin"; banco="$(abspath $(BD))"; pasta=$$(mktemp -d); \
	trap 'rmdir "$$pasta"' EXIT; \
	cd "$$pasta"; $(JAVA) "-Denade.bd=$$banco" -cp "$$classes" Main

# Mantem abrirEntrada() do professor: procura input.txt na pasta de execucao.
test: build
	@set -eu; classes="$$(pwd)/bin"; banco="$(abspath $(BD))"; \
	test -f "$(INPUT)" || { echo "Arquivo de entrada nao encontrado: $(INPUT)" >&2; exit 1; }; \
	pasta=$$(mktemp -d); \
	trap 'rm -f "$$pasta/input.txt"; rmdir "$$pasta"' EXIT; \
	cp "$(INPUT)" "$$pasta/input.txt"; \
	cd "$$pasta"; $(JAVA) "-Denade.bd=$$banco" -cp "$$classes" Main
