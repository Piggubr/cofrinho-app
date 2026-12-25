#!/usr/bin/env bash
# Sobe a versao do projeto (D-204) no VERSION, nos poms do backend e no package.json e
# package-lock.json do site, tudo de uma vez.
#
# Uso (da raiz do repositorio):
#   bash scripts/subir-versao.sh          # correcao: 1.0.0 -> 1.0.1 (o padrao)
#   bash scripts/subir-versao.sh minor    # novidade: 1.0.1 -> 1.1.0
#   bash scripts/subir-versao.sh major    # mudanca grande: 1.1.0 -> 2.0.0
#   bash scripts/subir-versao.sh 1.2.3    # uma versao exata
#
# Depois, confira com 'git diff' e faca o commit. Os apps nativos tem a versao das lojas e
# nao mudam aqui.
set -euo pipefail

cd "$(dirname "$0")/.."

python3 - "${1:-patch}" <<'PY'
import glob, re, sys

FORMATO = re.compile(r"^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$")
atual = open("VERSION", encoding="utf-8").read().strip()
if not FORMATO.match(atual):
    sys.exit(f"VERSION precisa ser X.Y.Z, e esta '{atual}'. Corrija a mao ou passe a versao exata.")
x, y, z = (int(n) for n in atual.split("."))
pedido = sys.argv[1]
if pedido == "patch":
    nova = f"{x}.{y}.{z + 1}"
elif pedido == "minor":
    nova = f"{x}.{y + 1}.0"
elif pedido == "major":
    nova = f"{x + 1}.0.0"
elif FORMATO.match(pedido):
    nova = pedido
else:
    sys.exit("Use patch, minor, major ou uma versao X.Y.Z.")

def trocar(caminho, padrao, vezes):
    # Preserva o fim de linha do arquivo (newline="").
    texto = open(caminho, encoding="utf-8", newline="").read()
    novo, n = re.subn(padrao, lambda m: m.group(1) + nova + m.group(2), texto, count=vezes)
    if n != vezes:
        sys.exit(f"{caminho}: esperava {vezes} versao(oes) para trocar e achei {n}. Nada foi salvo neste arquivo.")
    open(caminho, "w", encoding="utf-8", newline="").write(novo)

trocar("backend/pom.xml", r"(<artifactId>piggu-backend</artifactId>\s*<version>)[^<]+(</version>)", 1)
for caminho in sorted(glob.glob("backend/*/pom.xml")):
    trocar(caminho, r"(<parent>\s*<groupId>com\.piggu</groupId>\s*<artifactId>piggu-backend</artifactId>\s*<version>)[^<]+(</version>)", 1)
trocar("frontend/package.json", r'(\A\{\s*"name": "frontend",\s*"version": ")[^"]+(")', 1)
trocar("frontend/package-lock.json", r'(\A\{\s*"name": "frontend",\s*"version": ")[^"]+(")', 1)
trocar("frontend/package-lock.json", r'("packages": \{\s*"": \{\s*"name": "frontend",\s*"version": ")[^"]+(")', 1)
open("VERSION", "w", encoding="utf-8").write(nova + "\n")
print(f"Versao {atual} -> {nova}. Confira com 'git diff' e faca o commit.")
PY
