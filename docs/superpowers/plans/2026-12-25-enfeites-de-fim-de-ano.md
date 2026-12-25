# Enfeites de fim de ano Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Neve e gorro no Natal; chapéu, confete e cartão "Meta para AAAA" no Ano Novo, nos três apps, pela data do aparelho, com uma chave para desligar.

**Architecture:** Em cada app, uma função pura `enfeitesDe(data)` diz o que vale no dia; a preferência fica no aparelho junto das outras de Aparência; camadas visuais sem toque e sem leitor de tela por cima do conteúdo logado; o cartão entra no Painel e reaproveita o formulário de objetivo que já existe.

**Tech Stack:** Angular (signals, `$localize`, vitest), SwiftUI (Swift Testing), Kotlin/Compose (JUnit4, DataStore, Roborazzi).

**Spec:** `docs/superpowers/specs/2026-12-25-enfeites-de-fim-de-ano-design.md`

## Global Constraints

- Textos em pt-BR; Android no `strings.xml` do módulo; iOS no `Localizable.xcstrings` pelo Xcode (pt-BR é a fonte).
- Nenhuma mudança de API nem de banco.
- Chaves no aparelho: `piggu_enfeites` (ausente = ligado), `piggu_confete_ano` (Int/número do ano já festejado), `piggu_meta_ano_fechado` (ano do cartão fechado).
- Janelas (dia/mês, fuso do aparelho): neve e gorro 1/12–26/12; chapéu 27/12–6/1; confete 1/1–6/1 uma vez por ano; cartão 27/12–31/1 com o ano que começa (dez → ano+1; jan → ano).
- Movimento reduzido: sem neve e sem confete (e não marca o ano do confete); gorro e chapéu ficam.
- Só com a sessão aberta. Cartão escondido para MEMBRO e quando o bloco de objetivos está escondido.
- Camadas: não recebem toque, `aria-hidden` / `accessibilityHidden` / sem semântica.

## Tipo comum (mesmos nomes nos três apps)

`Enfeites { neve: Bool, gorro: Bool, chapeu: Bool, confete: Bool, anoDaMeta: Int? }` e
`enfeitesDe(data) -> Enfeites` (ignora preferência e movimento; quem chama aplica).

Casos de teste das bordas (os mesmos três apps):

| data | neve/gorro | chapeu | confete | anoDaMeta |
|---|---|---|---|---|
| 30/11/2026 | não | não | não | nil |
| 01/12/2026 | sim | não | não | nil |
| 26/12/2026 | sim | não | não | nil |
| 27/12/2026 | não | sim | não | 2027 |
| 31/12/2026 | não | sim | não | 2027 |
| 01/01/2027 | não | sim | sim | 2027 |
| 06/01/2027 | não | sim | sim | 2027 |
| 07/01/2027 | não | não | não | 2027 |
| 31/01/2027 | não | não | não | 2027 |
| 01/02/2027 | não | não | não | nil |

## Review Focus

- Desligar a chave com o cartão na tela: o cartão some na hora (sem recarregar).
- Fonte grande / tela estreita: o gorro e o chapéu não cobrem o rosto do porquinho nem saem do botão; o cartão quebra linha.
- Modo escuro e cores do tema: flocos visíveis no claro e no escuro (branco com contorno/opacidade suave no claro).
- Abrir o app duas vezes em 1/1: o confete só na primeira; em 1/1 do ano seguinte, de novo.
- Fechar o cartão em dezembro: continua fechado em janeiro (mesmo ano da meta); volta no fim do ano seguinte.

---

### Task 1: Site

**Files:**
- Create: `frontend/src/app/core/ui/enfeites.ts`, `frontend/src/app/core/ui/enfeites.spec.ts`
- Create: `frontend/src/app/layout/shell/enfeites-na-tela.ts` (componente `app-enfeites-na-tela`: neve ou confete)
- Create: `frontend/src/app/features/dashboard/meta-do-ano.ts` (componente `app-meta-do-ano`)
- Modify: `frontend/src/app/core/ui/tema.ts` (`Temas.enfeites` signal + `escolherEnfeites(ligado)`), `frontend/src/app/features/profile/profile.html|ts` (chave), `frontend/src/app/layout/shell/shell.html|scss` (camada + gorro/chapéu nas duas `.marca-simbolo`), `frontend/src/app/features/dashboard/dashboard.html` (cartão depois de `app-primeiros-passos`) e o `objetivos.ts` só se precisar expor o foco.

**Interfaces:**
- Produces: `enfeitesDe(hoje: Date): Enfeites`; `Temas.enfeites: Signal<boolean>`; `Temas.escolherEnfeites(ligado: boolean): void`.

- [ ] Teste `enfeites.spec.ts` com a tabela acima (`new Date(2026, 11, 1)` etc.); teste do `Temas`: sem chave → `enfeites()` true; `escolherEnfeites(false)` grava `'0'` em `piggu_enfeites`.
- [ ] Rodar `npx ng test --watch=false --include src/app/core/ui` → falha.
- [ ] Implementar `enfeitesDe` e a preferência; rodar → passa.
- [ ] Camada: neve com ~30 flocos em CSS (`@keyframes`), confete ~3 s e some, `pointer-events:none`, `aria-hidden="true"`, `position:fixed`; não renderiza com `prefers-reduced-motion: reduce`; confete grava `piggu_confete_ano`.
- [ ] Gorro/chapéu: SVG pequeno inline, `aria-hidden`, no canto superior da `.marca-simbolo`.
- [ ] Cartão: título "Meta para {ano}", texto "Ano novo, cofrinho novo. Que tal um objetivo para guardar dinheiro este ano?", botão "Criar objetivo" (mesmo `appFocar="nome-do-objetivo"`), botão X "Fechar" grava `piggu_meta_ano_fechado`. Teste: aparece em 27/12 com ano 2027, some ao fechar, não aparece com a chave desligada.
- [ ] `npx ng test` dos arquivos tocados e `npx ng lint`; extrair `messages.xlf` se o projeto exigir (`npm run` conferir script `extract-i18n`).
- [ ] Commit "Enfeites de fim de ano no site".

### Task 2: iOS

**Files:**
- Create: `ios-nativo/Piggu/Core/Design/Enfeites.swift` (tipo + `enfeitesDe(_ data: Date, calendario: Calendar = .current) -> Enfeites` + chaves)
- Create: `ios-nativo/Piggu/Telas/Componentes/EnfeitesNaTela.swift` (neve com `TimelineView`/`Canvas`, confete), `ios-nativo/Piggu/Telas/Painel/CartaoDaMetaDoAno.swift`
- Create: `ios-nativo/PigguTests/EnfeitesTests.swift`
- Modify: `ios-nativo/Piggu/Telas/PrincipalView.swift` (overlay), `ios-nativo/Piggu/Telas/Topo/TopoDoPiggu.swift` (gorro/chapéu na `marca`), `ios-nativo/Piggu/Telas/Conta/PerfilView.swift` (`Toggle("Enfeites de fim de ano")` em `aparencia`), `ios-nativo/Piggu/Telas/PainelView.swift` (cartão depois de `PrimeirosPassos`, abre `ObjetivoView` em folha), `Localizable.xcstrings` (o build do Xcode acrescenta as chaves).

- [ ] `EnfeitesTests` com a tabela; rodar no simulador (`DEVELOPER_DIR=/Applications/Dev/Xcode.app/Contents/Developer`, comando do CI) → falha; implementar; passa.
- [ ] Camadas com `allowsHitTesting(false)` e `accessibilityHidden(true)`, desligadas com `accessibilityReduceMotion`.
- [ ] `xcodebuild build test` verde; captura no simulador do Painel em 27/12 (mudar a data do código por argumento de teste não é preciso: conferir pelo teste e um print com a data do simulador).
- [ ] Commit "Enfeites de fim de ano no iOS".

### Task 3: Android

**Files:**
- Create: `android-nativo/core/ui/src/main/kotlin/br/com/piggu/core/ui/Enfeites.kt` (tipo + `enfeitesDe(data: LocalDate): Enfeites` + composables `NeveNaTela` e `ConfeteNaTela`) e `core/ui/src/test/.../EnfeitesTest.kt`
- Modify: `core/datastore/.../PreferenciasDoAparelho.kt` (`enfeites: Flow<Boolean>`, `mudarEnfeites`, `confeteAno`, `metaAnoFechado` e setters) + teste em `PreferenciasDoAparelhoTest.kt`
- Modify: `app/.../PigguApp.kt` (camada no `AppLogado`, abaixo da `TelaDeTrava`), `app/.../moldura/Moldura.kt` (gorro/chapéu no `MarcaDoApp` do topo), `AppViewModel` (expor `enfeites`), `feature/perfil` (estado, evento `mudarEnfeites`, `Chave` em `Aparencia`, string), `feature/painel` (estado `anoDaMeta`, eventos `criarMetaDoAno` = `novoObjetivo()` + rolar até `objetivos`, `fecharMetaDoAno`; `item("meta-do-ano")` depois de `item("guia")`; strings).

- [ ] `EnfeitesTest` com a tabela e teste das preferências → falha; implementar; passa.
- [ ] Teste do `PainelViewModel`: em 27/12 com a chave ligada `anoDaMeta == 2027`; depois de `fecharMetaDoAno()` vira null; MEMBRO → null.
- [ ] `./gradlew build` verde; Roborazzi do cartão e do Perfil (claro/escuro, celular/tablet) em `docs/prints/enfeites/`; conferir no emulador `Pixel_9_Pro`.
- [ ] Commit "Enfeites de fim de ano no Android".

### Task 4: Registro e PR

- [ ] Conferir o maior D-xxx (`git fetch && git grep -h "^## D-" $(git branch -r) -- docs/DECISIONS.md | sort -t- -k2 -n | tail`) e escrever a D-208 (ou a seguinte livre) com índice, "Decidido por: o Dudu (o quê e as datas); o como, o assistente" e "Registrado por: Claude".
- [ ] PR para a `develop` com o que mudou, as capturas e o resultado dos testes; nota no cofre.
