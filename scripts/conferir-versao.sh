#!/usr/bin/env bash
# Confere a versao do projeto (D-204).
#
# A versao de producao (backend + site) fica no arquivo VERSION, na raiz, no formato X.Y.Z.
# Este script falha se:
#   1. o VERSION nao for X.Y.Z;
#   2. o backend/pom.xml, os poms dos servicos (versao do pai) ou o frontend/package.json e o
#      package-lock.json estiverem com outra versao (use scripts/subir-versao.sh, que muda tudo);
#   3. recebendo a versao que esta na main, o VERSION nao for maior que ela. E o que o CI faz em
#      todo PR para a main: cada subida para producao leva uma versao nova (1.0.0, 1.0.1...).
#
# Os apps nativos tem a versao das lojas (MARKETING_VERSION e versionName) e ficam de fora.
#
# Uso: bash scripts/conferir-versao.sh [versao-da-main]   (da raiz do repositorio)
set -euo pipefail

cd "$(dirname "$0")/.."

python3 - "${1:-}" <<'PY'
import glob, json, re, sys

erros = []
FORMATO = re.compile(r"^(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$")

try:
    versao = open("VERSION", encoding="utf-8").read().strip()
except FileNotFoundError:
    sys.exit("::error::Falta o arquivo VERSION na raiz do repositorio.")
if not FORMATO.match(versao):
    sys.exit(f"::error::VERSION precisa ser X.Y.Z (por exemplo 1.0.1), e esta '{versao}'.")

def versao_do_pom(caminho, raiz):
    texto = open(caminho, encoding="utf-8").read()
    if raiz:
        m = re.search(r"<artifactId>piggu-backend</artifactId>\s*<version>([^<]+)</version>", texto)
    else:
        m = re.search(r"<parent>\s*<groupId>com\.piggu</groupId>\s*<artifactId>piggu-backend</artifactId>\s*<version>([^<]+)</version>", texto)
    return m.group(1) if m else None

for caminho in ["backend/pom.xml"] + sorted(glob.glob("backend/*/pom.xml")):
    achada = versao_do_pom(caminho, caminho == "backend/pom.xml")
    if achada is None:
        erros.append(f"{caminho}: nao achei a versao do piggu-backend.")
    elif achada != versao:
        erros.append(f"{caminho}: {achada} (o VERSION diz {versao}).")

pacote = json.load(open("frontend/package.json", encoding="utf-8"))
if pacote.get("version") != versao:
    erros.append(f"frontend/package.json: {pacote.get('version')} (o VERSION diz {versao}).")
trava = json.load(open("frontend/package-lock.json", encoding="utf-8"))
for onde, achada in (("raiz", trava.get("version")), ('packages[""]', trava.get("packages", {}).get("", {}).get("version"))):
    if achada != versao:
        erros.append(f"frontend/package-lock.json ({onde}): {achada} (o VERSION diz {versao}).")

if erros:
    for erro in erros:
        print(f"::error::{erro}")
    sys.exit("Versoes diferentes do VERSION. Rode: bash scripts/subir-versao.sh " + versao)

da_main = sys.argv[1].strip()
if da_main:
    if not FORMATO.match(da_main):
        sys.exit(f"::error::A versao da main ('{da_main}') nao e X.Y.Z.")
    numeros = lambda v: tuple(int(n) for n in v.split("."))
    if numeros(versao) <= numeros(da_main):
        sys.exit(
            f"::error::A main ja esta na {da_main} e este PR leva a {versao}. Toda subida para "
            f"producao precisa de uma versao maior: rode 'bash scripts/subir-versao.sh' na "
            f"develop (ou no hotfix), faca o commit e o PR atualiza sozinho."
        )
    print(f"Versao {versao}, maior que a {da_main} da main: ok.")
else:
    print(f"Versao {versao}, igual em VERSION, poms e package.json: ok.")
PY
