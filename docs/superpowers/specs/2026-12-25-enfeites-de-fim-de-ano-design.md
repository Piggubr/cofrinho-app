# Enfeites de fim de ano (Natal e Ano Novo)

Data: 25/12/2026. Pedido pelo Dudu.

## Por quê

Um toque de festa no fim do ano, simples e leve, nos três apps (site, iOS e Android), que a
pessoa pode desligar. Não é funcionalidade nova de finanças: é carinho com quem usa. O único
pedaço com função é o cartão "Meta para 2027", que aproveita o clima de começo de ano para
levar a pessoa a criar um objetivo (cofrinho).

## Objetivos

- Natal: neve caindo por cima da tela e um gorro de Papai Noel no porquinho do topo.
- Ano Novo: chapéu de festa no porquinho, confete uma vez no começo do ano e o cartão
  "Meta para 2027" no Painel.
- Tudo liga sozinho pela data do aparelho, todo ano, sem versão nova.
- Um botão "Enfeites de fim de ano" em Perfil > Aparência, ligado de começo, desliga tudo.

## Fora do escopo

- Retrospectiva do ano (fica para o fim de 2027).
- Controle pelo servidor, preferência guardada na conta, outras datas comemorativas.
- Música, som, vibração.

## O que não pode acontecer

- Atrapalhar o uso: a neve e o confete nunca recebem toque nem cobrem botões de verdade
  (passam o toque adiante) e não são lidos pelo leitor de tela.
- Pesar: poucos flocos, animação barata; nada de travar a rolagem nem gastar bateria à toa.
- Animar para quem pediu menos movimento no aparelho.
- Mudar a API ou o banco.

## Abordagens consideradas

- **A (escolhida pelo Dudu): pela data, dentro de cada app.** Sem servidor, funciona sem
  internet, liga sozinho todo ano. Custo: mudar uma data pede versão nova.
- B: o servidor diz qual enfeite vale. Liga e desliga sem versão, mas pede rota nova e
  publicação do servidor; caro demais para um enfeite.
- C: como A, com a escolha de desligar guardada na conta. Também mexe no servidor, ganho
  pequeno.

## Regras (iguais nos três apps)

Datas no fuso do aparelho, dia e mês, qualquer ano:

| Enfeite | Quando | Detalhe |
|---|---|---|
| Neve | 1/12 a 26/12 | por cima de tudo, só se o movimento não estiver reduzido |
| Gorro de Papai Noel no porquinho do topo | 1/12 a 26/12 | aparece mesmo com movimento reduzido |
| Chapéu de festa no porquinho do topo | 27/12 a 6/1 | idem |
| Confete | primeira abertura entre 1/1 e 6/1 | uma vez por ano por aparelho; só se o movimento não estiver reduzido; ~3 s e some |
| Cartão "Meta para 2027" no Painel | 27/12 a 31/1 | o ano no texto é o ano que começa (em dezembro, ano + 1; em janeiro, o ano atual); X fecha para sempre naquele ano, naquele aparelho |

- Desligado o botão, nada disso aparece (cartão incluso).
- O botão fica em Perfil > Aparência, ao lado de "Fundo preto no modo escuro", guardado no
  aparelho como as outras preferências de aparência (`piggu_enfeites`, ligado quando
  ausente). O confete e o X do cartão guardam o ano já visto (`piggu_confete_ano`,
  `piggu_meta_ano_fechado`).
- A lógica de "o que vale hoje" é uma função pura `enfeitesDe(data)` em cada app, com teste
  das bordas (30/11, 1/12, 26/12, 27/12, 31/12, 1/1, 6/1, 7/1, 31/1, 1/2).

## Onde entra em cada app

- **Site (Angular):** neve e confete num componente dentro do shell logado (`shell.html`), com
  `pointer-events: none` e `aria-hidden`. O gorro e o chapéu, um SVG pequeno sobre o canto
  do `.marca-simbolo` do `shell.html` (topo e menu lateral). Preferência no serviço `Temas`
  (`core/ui/tema.ts`) e chave no `profile.html`. Cartão no `dashboard.html`, logo depois de
  `app-primeiros-passos`; o botão "Criar objetivo" faz o que o "Criar o primeiro objetivo"
  já faz (abre e foca o formulário de objetivo do Painel). Movimento reduzido por
  `prefers-reduced-motion`.
- **iOS (SwiftUI):** neve e confete como `overlay` no `PrincipalView` com
  `allowsHitTesting(false)` e `accessibilityHidden(true)`. Gorro e chapéu sobre a `marca` do
  `TopoDoPiggu`. `@AppStorage` e `Toggle` em `PerfilView.aparencia`. Cartão no `PainelView`
  depois de `PrimeirosPassos`; "Criar objetivo" abre o `ObjetivoView` em folha, como o
  `CartaoDosObjetivos`. Movimento reduzido por `accessibilityReduceMotion`.
- **Android (Compose):** neve e confete sobre o conteúdo do `AppLogado`, abaixo da `TelaDeTrava`, sem
  receber toque e sem semântica. Gorro e chapéu sobre o `MarcaDoApp` da `Moldura`.
  Preferência em `PreferenciasDoAparelho` e `Chave` em `TelaDoPerfil.Aparencia`. Cartão como
  `item` do `LazyColumn` do Painel depois do guia; "Criar objetivo" chama o
  `novoObjetivo()` do `PainelViewModel` e rola até o cartão dos objetivos. Movimento
  reduzido por `menosMovimento()` (`core:ui`).

## Decidido pelo Dudu

- Natal e Ano Novo nos três apps (B), com botão para desligar.
- Ano Novo: confete, chapéu de festa no porquinho e o cartão "Meta para 2027".
- Abordagem A, com as datas da tabela.

## Decidido pelo assistente

- Movimento reduzido: sem neve e sem confete, com gorro e chapéu.
- Um PR para a `develop` com os três apps; o site pode ir ao ar assim que chegar à `main`,
  e os apps saem nas próximas versões (a neve dos nativos, na prática, só em 2027).
- O gorro e o chapéu ficam só no porquinho do topo (não no login nem na tela de abertura).
- Se o bloco de objetivos estiver escondido pela personalização do Painel, o cartão some
  (não há para onde levar), nos três apps, para ficarem iguais. Quem é MEMBRO (não pode
  criar objetivo) também não vê o cartão.
- Neve e confete só com a sessão aberta: não aparecem no login, na abertura nem na trava.
- Com movimento reduzido o confete não aparece e o ano não é marcado (não muda nada para a pessoa).
- O cartão aparece mesmo para quem já tem objetivos: um a mais para o ano novo cabe.
- Registro como D-208 (conferir o número antes do PR).

## Fica com quem constrói

- Desenho exato dos flocos, do gorro, do chapéu e do confete (simples, nas cores do tema).
- Número de flocos e velocidade, desde que leve.
- Textos do cartão, em pt-BR, curtos ("Meta para 2027" / "Ano novo, cofrinho novo. Que tal
  um objetivo para guardar dinheiro este ano?" / "Criar objetivo").
- Capturas Roborazzi do cartão e do Perfil no Android, como pede o `android-nativo/AGENTS.md`.
