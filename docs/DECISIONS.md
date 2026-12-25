# Decisões do Piggu

Registro das decisões de arquitetura e de produto: o que foi escolhido, por quê e o que
isso obriga. Leia antes de mudar algo que pareça estranho, porque muitas vezes há um motivo.

**Como acrescentar uma decisão:** use o próximo número livre (D-083, D-084...) e nunca
apague uma decisão. Se uma decisão mudar, escreva a nova e troque a situação da antiga para
"Substituída por D-0xx". A decisão entra no mesmo PR da mudança que ela explica.

Situações possíveis: **Valendo**, **Substituída por D-0xx** ou **Em aberto**. Quando a fonte
não registra o porquê, a decisão fica nas [Perguntas para o Dudu](#perguntas-para-o-dudu),
no fim, em vez de ganhar um motivo inventado.

## Índice

| Nº | Decisão | Situação |
|---|---|---|
| **Backend** | | |
| [D-001](#d-001-sair-do-apps-script-para-java-spring-boot-e-postgresql) | Sair do Apps Script para Java, Spring Boot e PostgreSQL | Valendo |
| [D-002](#d-002-um-banco-por-serviço) | Um banco por serviço | Valendo |
| [D-003](#d-003-fronteiras-pela-transação-quase-sem-chamadas-entre-serviços) | Fronteiras pela transação, quase sem chamadas entre serviços | Valendo |
| [D-004](#d-004-erros-num-formato-só) | Erros num formato só | Valendo |
| [D-005](#d-005-concorrência-tratada-caso-a-caso) | Concorrência tratada caso a caso | Valendo |
| [D-006](#d-006-imagens-com-registro-próprio-entregues-por-url) | Imagens com registro próprio, entregues por URL | Valendo |
| [D-007](#d-007-integração-fora-do-ar-avisa-em-vez-de-quebrar) | Integração fora do ar avisa em vez de quebrar | Valendo |
| [D-008](#d-008-open-finance-pela-pluggy-sem-a-senha-passar-pelo-piggu) | Open Finance pela Pluggy, sem a senha passar pelo Piggu | Valendo |
| [D-009](#d-009-recibo-lido-pela-ia-só-vira-gasto-depois-de-conferido) | Recibo lido pela IA só vira gasto depois de conferido | Valendo |
| [D-010](#d-010-datas-como-dia-sem-fuso) | Datas como dia, sem fuso | Valendo |
| [D-011](#d-011-nomes-em-português-do-backend-ao-front) | Nomes em português do backend ao front | Valendo |
| [D-073](#d-073-gasto-lançado-leva-um-id-do-envio) | Gasto lançado leva um id do envio | Valendo |
| [D-074](#d-074-nenhuma-transação-do-banco-em-volta-de-chamada-a-serviço-de-fora) | Nenhuma transação do banco em volta de chamada a serviço de fora | Valendo |
| [D-082](#d-082-corrida-perdida-no-banco-responde-409) | Corrida perdida no banco responde 409 | Valendo |
| [D-085](#d-085-fatura-paga-só-sai-do-a-pagar) | Fatura paga só sai do "a pagar" | Valendo |
| [D-087](#d-087-salário-em-duas-parcelas-numa-receita-só) | Salário em duas parcelas numa receita só | Valendo |
| [D-148](#d-148-o-dia-1-lança-o-que-a-última-rodada-do-mês-passado-perdeu) | O dia 1 lança o que a última rodada do mês passado perdeu | Valendo |
| **Segurança e privacidade** | | |
| [D-012](#d-012-dois-tokens-access-curto-e-refresh-longo) | Dois tokens: access curto e refresh longo | Valendo |
| [D-013](#d-013-serviço-recusa-subir-com-segredo-fraco) | Serviço recusa subir com segredo fraco | Valendo |
| [D-014](#d-014-refresh-em-cookie-httponly-no-site) | Refresh em cookie HttpOnly no site | Valendo |
| [D-015](#d-015-famílias-papéis-e-isolamento-no-banco) | Famílias, papéis e isolamento no banco | Valendo |
| [D-016](#d-016-cada-um-vê-o-seu-ver-tudo-do-parceiro-só-com-consentimento) | Cada um vê o seu; ver tudo do parceiro só com consentimento | Valendo |
| [D-017](#d-017-entrar-com-e-mail-e-senha-google-como-opção) | Entrar com e-mail e senha, Google como opção | Valendo |
| [D-018](#d-018-cpf-obrigatório-único-e-cifrado) | CPF obrigatório, único e cifrado | Valendo |
| [D-019](#d-019-documento-de-identidade-de-cada-país) | Documento de identidade de cada país | Substituída por D-020 |
| [D-020](#d-020-só-brasil-cpf-para-todos) | Só Brasil: CPF para todos | Valendo |
| [D-021](#d-021-logs-sem-dado-pessoal) | Logs sem dado pessoal | Valendo |
| [D-022](#d-022-exportar-e-apagar-a-conta-em-todos-os-serviços) | Exportar e apagar a conta em todos os serviços | Valendo |
| [D-023](#d-023-consentimento-na-hora-de-usar-ia-e-bancos) | Consentimento na hora de usar IA e bancos | Valendo |
| [D-024](#d-024-dados-apagados-sozinhos-depois-de-um-prazo) | Dados apagados sozinhos depois de um prazo | Valendo |
| [D-025](#d-025-limite-de-chamadas-em-três-camadas) | Limite de chamadas em três camadas | Valendo |
| [D-026](#d-026-caddy-como-única-porta-pública) | Caddy como única porta pública | Valendo |
| [D-027](#d-027-login-do-google-no-app-pelo-navegador-do-celular) | Login do Google no app pelo navegador do celular | Valendo |
| [D-080](#d-080-e-mail-da-conta-sai-depois-do-commit-fora-da-requisição) | E-mail da conta sai depois do commit, fora da requisição | Valendo |
| [D-086](#d-086-no-plano-casal-o-convidado-entra-como-parceiro) | No plano casal, o convidado entra como parceiro | Valendo |
| [D-088](#d-088-entrar-pelo-google-pede-o-mesmo-cadastro-do-e-mail) | Entrar pelo Google pede o mesmo cadastro do e-mail | Valendo |
| [D-142](#d-142-revogar-o-entrar-com-apple-ao-excluir-a-conta) | Revogar o Entrar com Apple ao excluir a conta | Valendo |
| [D-144](#d-144-a-retenção-não-apaga-quem-paga-um-premium-que-vale) | A retenção não apaga quem paga um Premium que vale | Valendo |
| **Dados** | | |
| [D-028](#d-028-fora-do-identity-só-o-id-da-conta) | Fora do identity, só o id da conta | Valendo |
| [D-029](#d-029-migration-aplicada-nunca-muda) | Migration aplicada nunca muda | Valendo |
| [D-030](#d-030-apagar-ou-renomear-coluna-em-dois-deploys) | Apagar ou renomear coluna em dois deploys | Valendo |
| [D-031](#d-031-painel-analítico-só-lê-contagens) | Painel analítico só lê contagens | Valendo |
| [D-032](#d-032-backup-diário-cifrado-fora-do-servidor-e-testado) | Backup diário cifrado, fora do servidor e testado | Valendo |
| [D-077](#d-077-a-família-nova-de-quem-sai-tem-id-previsível) | A família nova de quem sai tem id previsível | Valendo |
| **Infraestrutura e deploy** | | |
| [D-033](#d-033-um-servidor-oracle-cloud-always-free-com-docker-compose) | Um servidor Oracle Cloud Always Free, com Docker Compose | Valendo |
| [D-034](#d-034-só-a-main-publica-com-chave-ssh-presa-ao-script) | Só a `main` publica, com chave SSH presa ao script | Valendo |
| [D-035](#d-035-imagens-montadas-no-ci-para-arm-com-rollback-automático) | Imagens montadas no CI, para ARM, com rollback automático | Valendo |
| [D-036](#d-036-monitoramento-no-próprio-servidor) | Monitoramento no próprio servidor | Valendo |
| [D-037](#d-037-versão-de-produção-pela-data) | Versão de produção pela data | Substituída por D-204 |
| [D-069](#d-069-repositório-privado) | Repositório privado | Valendo |
| [D-070](#d-070-e-mails-pela-resend) | E-mails pela Resend | Valendo |
| [D-149](#d-149-cada-família-guarda-até-1-gb-de-fotos) | Cada família guarda até 1 GB de fotos | Valendo |
| **Pagamentos e Premium** | | |
| [D-038](#d-038-o-backend-aplica-os-limites-do-premium) | O backend aplica os limites do Premium | Valendo |
| [D-039](#d-039-premium-da-família-inteira) | Premium da família inteira | Substituída por D-040 |
| [D-040](#d-040-três-planos-individual-casal-e-família) | Três planos: individual, casal e família | Valendo |
| [D-041](#d-041-stripe-no-site-revenuecat-nas-lojas) | Stripe no site, RevenueCat nas lojas | Valendo |
| [D-042](#d-042-premium-só-muda-pelo-webhook-assinado) | Premium só muda pelo webhook assinado | Valendo |
| [D-043](#d-043-cobrar-pelo-open-finance-sim-pela-desconexão-nunca) | Cobrar pelo Open Finance sim, pela desconexão nunca | Valendo |
| [D-044](#d-044-sete-dias-de-teste-e-sete-de-arrependimento) | Sete dias de teste e sete de arrependimento | Substituída por D-146 (o teste) |
| [D-045](#d-045-open-finance-desligado-por-enquanto) | Open Finance desligado por enquanto | Valendo |
| [D-046](#d-046-leitor-próprio-de-nota-primeiro-gemini-de-reserva) | Leitor próprio de nota primeiro, Gemini de reserva | Substituída por D-047 |
| [D-047](#d-047-nota-fiscal-direto-no-gemini) | Nota fiscal direto no Gemini | Valendo |
| [D-048](#d-048-preço-do-premium-no-iphone) | Preço do Premium no iPhone | Em aberto |
| [D-078](#d-078-quem-paga-o-premium-não-muda-de-família-com-ele-valendo) | Quem paga o Premium não muda de família com ele valendo | Valendo |
| [D-079](#d-079-cartão-recusado-dá-7-dias-de-premium) | Cartão recusado dá 7 dias de Premium | Valendo |
| [D-081](#d-081-stripe-e-revenuecat-sem-interface) | Stripe e RevenueCat sem interface | Valendo |
| [D-143](#d-143-premium-que-vale-só-muda-pela-mesma-origem-e-pelo-mesmo-assinante) | Premium que vale só muda pela mesma origem e pelo mesmo assinante | Valendo |
| [D-145](#d-145-revenuecat-sai-do-backend) | RevenueCat sai do backend | Valendo |
| [D-146](#d-146-catorze-dias-de-teste-grátis) | Catorze dias de teste grátis | Valendo |
| **Apps (site, iOS e Android)** | | |
| [D-049](#d-049-site-em-angular-com-telas-sob-demanda) | Site em Angular, com telas sob demanda | Valendo |
| [D-050](#d-050-só-o-login-conhece-os-tokens-uma-renovação-por-vez) | Só o login conhece os tokens; uma renovação por vez | Valendo |
| [D-051](#d-051-textos-em-português-do-brasil-prontos-para-tradução) | Textos em português do Brasil, prontos para tradução | Valendo |
| [D-052](#d-052-lista-de-compras-risca-antes-da-resposta) | Lista de compras risca antes da resposta | Valendo |
| [D-053](#d-053-apps-em-capacitor-abrindo-o-site-no-ar) | Apps em Capacitor abrindo o site no ar | Substituída por D-181 |
| [D-054](#d-054-barra-de-abas-nativa-com-liquid-glass-no-capacitor) | Barra de abas nativa com Liquid Glass no Capacitor | Substituída por D-181 |
| [D-055](#d-055-ios-reescrito-em-swiftui) | iOS reescrito em SwiftUI | Valendo |
| [D-056](#d-056-android-reescrito-em-kotlin-com-material-3) | Android reescrito em Kotlin, com Material 3 | Valendo |
| [D-057](#d-057-nativo-entra-como-versão-200-no-mesmo-app-das-lojas) | Nativo entra como versão 2.0.0 no mesmo app das lojas | Substituída em parte por D-181 |
| [D-058](#d-058-tokens-no-app-nativo) | Tokens no app nativo | Valendo |
| [D-059](#d-059-a-api-só-acrescenta-campos) | A API só acrescenta campos | Valendo |
| [D-060](#d-060-features-novas-no-site-durante-a-migração) | Features novas no site durante a migração | Em aberto |
| [D-075](#d-075-só-sessão-recusada-encerra-a-sessão-só-dado-inválido-tira-gasto-da-fila) | Só sessão recusada encerra a sessão; só dado inválido tira gasto da fila | Valendo |
| [D-076](#d-076-o-campo-de-valor-do-site-lê-igual-ao-app-nativo) | O campo de valor do site lê igual ao app nativo | Valendo |
| [D-071](#d-071-chiclete-como-cor-padrão-e-porquinho-neon-como-ícone) | Chiclete como cor padrão e Porquinho Neon como ícone | Valendo |
| [D-072](#d-072-refresh-no-corpo-só-para-quem-pede-e-apple-pelo-e-mail) | Refresh no corpo só para quem pede, e Apple pelo e-mail | Valendo |
| [D-083](#d-083-termos-e-aviso-do-app-nativo-copiados-do-site-pelo-ci) | Termos e Aviso do app nativo copiados do site pelo CI | Valendo |
| [D-084](#d-084-google-no-app-nativo-com-o-id-do-site-no-aud) | Google no app nativo com o ID do site no `aud` | Valendo |
| [D-089](#d-089-app-ios-nativo-junta-na-featureios-nativo-antes-da-develop) | App iOS nativo junta na `feature/ios-nativo` antes da `develop` | Valendo |
| [D-090](#d-090-etapa-4-do-ios-o-que-ainda-não-é-nativo-abre-no-site) | Etapa 4 do iOS: o que ainda não é nativo abre no site | Valendo |
| [D-091](#d-091-conectar-banco-no-app-nativo-pela-página-do-site-num-aswebauthenticationsession) | Conectar banco no app nativo pela página do site, num ASWebAuthenticationSession | Valendo |
| [D-092](#d-092-etapa-6-do-ios-mais-nos-grupos-do-site-módulos-no-perfil-e-ícone-escolhido-à-parte-da-cor) | Etapa 6 do iOS: Mais nos grupos do site, módulos no Perfil e ícone escolhido à parte da cor | Valendo |
| [D-093](#d-093-etapa-7-do-ios-widgets-pelo-app-group-siri-com-a-sessão-do-app-e-push-que-abre-o-painel) | Etapa 7 do iOS: widgets pelo App Group, Siri com a sessão do app e push que abre o Painel | Valendo |
| [D-094](#d-094-premium-no-iphone-pela-compra-da-apple-conferida-no-backend-com-a-biblioteca-da-apple) | Premium no iPhone pela compra da Apple, conferida no backend com a biblioteca da Apple | Valendo |
| [D-095](#d-095-etapa-9-do-ios-abrir-com-o-perfil-guardado-e-empilhar-no-texto-grande) | Etapa 9 do iOS: abrir com o perfil guardado e empilhar no texto grande | Valendo |
| [D-096](#d-096-ci-do-ios-nativo-no-xcode-27) | CI do iOS nativo no Xcode 27 | Valendo |
| [D-097](#d-097-topo-das-abas-com-a-marca-a-busca-e-o-assistente-trava-em-janela-própria) | Topo das abas com a marca, a busca e o assistente; trava em janela própria | Valendo |
| [D-098](#d-098-o--do-ios-nativo-abre-as-opções-como-no-site) | O + do iOS nativo abre as opções, como no site | Valendo |
| [D-099](#d-099-mês-que-acompanha-o-puxar-barras-por-categoria-num-desenho-só-e-vazios-dos-cartões-no-centro) | Mês que acompanha o puxar, barras por categoria num desenho só e vazios dos cartões no centro | Valendo |
| [D-140](#d-140-importar-extrato-no-app-ios-sem-passar-pelo-site) | Importar extrato no app iOS, sem passar pelo site | Valendo |
| [D-141](#d-141-iphone-deitado-aba-e-pilhas-por-janela-iphone-duo) | iPhone deitado, aba e pilhas por janela (iPhone Duo) | Valendo |
| [D-136](#d-136-android-nativo-compila-com-o-sdk-37-e-mira-o-36) | Android nativo compila com o SDK 37 e mira o 36 | Valendo |
| [D-138](#d-138-etapa-a2-do-android-o-que-ainda-não-é-nativo-abre-no-site-num-custom-tab) | Etapa A2 do Android: o que ainda não é nativo abre no site num Custom Tab | Valendo |
| [D-100](#d-100-sessão-do-android-refresh-cifrado-pelo-keystore-e-uma-renovação-por-vez) | Sessão do Android: refresh cifrado pelo Keystore e uma renovação por vez | Valendo |
| [D-101](#d-101-contrato-da-api-no-android-datas-em-texto-números-em-bigdecimal-e-enum-desconhecido) | Contrato da API no Android: datas em texto, números em BigDecimal e enum desconhecido | Valendo |
| [D-102](#d-102-visual-do-android-13-cores-cor-no-aparelho-e-material-symbols) | Visual do Android: 13 cores, cor no aparelho e Material Symbols | Valendo |
| [D-103](#d-103-cache-do-android-respostas-da-api-em-json-no-room) | Cache do Android: respostas da API em JSON no Room | Valendo |
| [D-104](#d-104-google-no-android-pelo-credential-manager-com-o-botão-escondido-até-o-id-do-android-existir) | Google no Android pelo Credential Manager, com o botão escondido até o ID do Android existir | Valendo |
| [D-105](#d-105-etapa-a3-do-android-a-entrada-nativa-fora-da-moldura) | Etapa A3 do Android: a entrada nativa, fora da moldura | Valendo |
| [D-106](#d-106-termos-e-aviso-do-android-copiados-do-site-pelo-ci) | Termos e Aviso do Android copiados do site pelo CI | Valendo |
| [D-107](#d-107-formulários-da-entrada-no-android-com-o-erro-no-campo) | Formulários da entrada no Android com o erro no campo | Valendo |
| [D-108](#d-108-fila-de-gastos-do-android-no-room-com-o-workmanager-e-sair-apaga) | Fila de gastos do Android no Room, com o WorkManager, e "Sair" apaga | Substituída em parte por D-123 |
| [D-109](#d-109-painel-do-android-com-gráficos-em-canvas-e-organizar-no-próprio-painel) | Painel do Android com gráficos em Canvas e organizar no próprio Painel | Valendo |
| [D-110](#d-110-gastos-do-android-apagar-com-desfazer-busca-e-filtros-no-aparelho) | Gastos do Android: apagar com Desfazer, busca e filtros no aparelho | Valendo |
| [D-111](#d-111-lançar-no-android-vários-itens-numa-folha-só-e-a-receita-pelo-) | Lançar no Android: vários itens numa folha só, e a receita pelo + | Valendo |
| [D-112](#d-112-busca-e-assistente-do-android-e-as-capturas-com-o-hilt-de-verdade) | Busca e assistente do Android, e as capturas com o Hilt de verdade | Valendo |
| [D-113](#d-113-contas-do-mês-do-android-em-três-grupos-com-a-nova-conta-numa-folha) | Contas do mês do Android em três grupos, com a nova conta numa folha | Valendo |
| [D-114](#d-114-orçamento-do-android-com-um-guardado-só-e-o-alerta-escrito) | Orçamento do Android com um guardado só e o alerta escrito | Valendo |
| [D-115](#d-115-calendário-do-android-lado-a-lado-pela-largura-e-a-grade-com-limite-de-fonte) | Calendário do Android lado a lado pela largura e a grade com limite de fonte | Valendo |
| [D-116](#d-116-relatórios-do-android-com-o-csv-do-mês-e-tabela-também-no-mês) | Relatórios do Android com o CSV do mês e tabela também no mês | Valendo |
| [D-117](#d-117-cartões-e-bancos-do-android-fatura-numa-folha-e-conectar-banco-pelo-site) | Cartões e bancos do Android: fatura numa folha e conectar banco pelo site | Valendo |
| [D-118](#d-118-tour-do-android-em-diálogos-no-primeiro-acesso-e-pelo-perfil) | Tour do Android em diálogos, no primeiro acesso e pelo Perfil | Substituída por D-130 |
| [D-119](#d-119-o-ícone-do-app-troca-quando-a-pessoa-sai-do-app) | O ícone do app troca quando a pessoa sai do app | Valendo |
| [D-120](#d-120-metas-prêmios-e-girls-math-do-android-criar-e-editar-numa-folha) | Metas, Prêmios e Girls Math do Android: criar e editar numa folha | Valendo |
| [D-121](#d-121-premium-do-android-sem-a-stripe-em-breve-até-a-a8) | Premium do Android sem a Stripe: "Em breve" até a A8 | Substituída por D-133 |
| [D-122](#d-122-perfil-do-android-com-o-que-estava-no-mais) | Perfil do Android com o que estava no Mais | Valendo |
| [D-123](#d-123-sair-do-android-guarda-a-fila-como-no-ios) | "Sair" do Android guarda a fila, como no iOS | Valendo |
| [D-124](#d-124-compras-do-android-com-leitor-de-código-de-barras) | Compras do Android com leitor de código de barras | Valendo |
| [D-125](#d-125-lugares-e-filmes-do-android-mapa-pelo-app-de-mapas-formulário-numa-folha) | Lugares e Filmes do Android: mapa pelo app de mapas, formulário numa folha | Valendo |
| [D-126](#d-126-fotos-do-android-foto-reduzida-e-legenda-que-se-salva-sozinha) | Fotos do Android: foto reduzida e legenda que se salva sozinha | Valendo |
| [D-127](#d-127-imagens-do-android-pelo-coil-com-o-token-só-para-a-api-do-piggu) | Imagens do Android pelo Coil, com o token só para a API do Piggu | Valendo |
| [D-128](#d-128-foto-do-recibo-no-android-os-itens-lidos-preenchem-o-formulário) | Foto do recibo no Android: os itens lidos preenchem o formulário | Valendo |
| [D-129](#d-129-widgets-atalhos-e-bloco-das-configurações-rápidas-do-android) | Widgets, atalhos e bloco das Configurações rápidas do Android | Valendo |
| [D-130](#d-130-tour-do-android-em-balões-que-saem-da-moldura) | Tour do Android em balões que saem da moldura | Valendo |
| [D-131](#d-131-trava-do-android-com-1-minuto-fora-e-esconder-nos-recentes) | Trava do Android com 1 minuto fora e esconder nos recentes | Valendo |
| [D-132](#d-132-premium-no-android-pela-compra-do-google-play-conferida-no-backend-com-a-play-developer-api) | Premium no Android pela compra do Google Play, conferida no backend com a Play Developer API | Valendo |
| [D-133](#d-133-premium-do-android-pelo-google-play-billing-e-o-stripe-fora-do-app) | Premium do Android pelo Google Play Billing, e o Stripe fora do app | Valendo |
| [D-134](#d-134-a-cor-do-texto-do-tema-no-android-passa-no-wcag-aa) | A cor do texto do tema no Android passa no WCAG AA | Valendo |
| [D-135](#d-135-release-do-android-chave-de-upload-por-variável-aab-no-ci-e-abertura-medida-no-painel) | Release do Android: chave de upload por variável, AAB no CI e abertura medida no Painel | Valendo |
| [D-139](#d-139-push-no-android-pela-api-http-v1-do-fcm-sem-o-sdk-do-firebase) | Push no Android pela API HTTP v1 do FCM, sem o SDK do Firebase | Valendo |
| [D-147](#d-147-o-404-do-piggu-também-tira-o-gasto-da-fila) | O 404 do Piggu também tira o gasto da fila | Valendo |
| [D-150](#d-150-conectar-banco-no-android-pela-página-do-site-num-custom-tab-em-tarefa-própria) | Conectar banco no Android pela página do site num Custom Tab em tarefa própria | Valendo |
| **Processo** | | |
| [D-061](#d-061-develop-junta-main-é-produção) | `develop` junta, `main` é produção | Valendo |
| [D-062](#d-062-dependabot-abre-pr-na-develop) | Dependabot abre PR na `develop` | Valendo |
| [D-063](#d-063-ci-completo-em-todo-pr) | CI completo em todo PR | Valendo |
| [D-064](#d-064-sonarqube-cloud-grátis-analisando-a-develop) | SonarQube Cloud grátis, analisando a `develop` | Valendo |
| [D-065](#d-065-cobertura-com-piso-que-só-sobe) | Cobertura com piso que só sobe | Valendo |
| [D-066](#d-066-testes-com-postgres-de-verdade) | Testes com Postgres de verdade | Valendo |
| [D-067](#d-067-bug-corrigido-vira-teste-de-regressão-com-data) | Bug corrigido vira teste de regressão com data | Valendo |
| [D-068](#d-068-toda-decisão-nova-vira-um-d-0xx-no-mesmo-pr) | Toda decisão nova vira um D-0xx no mesmo PR | Valendo |
| [D-137](#d-137-etapas-do-android-juntam-em-featureandroid-nativo) | Etapas do Android juntam em `feature/android-nativo` | Valendo |
| [D-167](#d-167-regras-para-ia-no-agentsmd-lido-pelo-claude-e-pelo-codex) | Regras para IA no `AGENTS.md`, lido pelo Claude e pelo Codex | Valendo |
| [D-168](#d-168-o-repositório-é-a-fonte-o-segundo-cérebro-é-a-memória-entre-projetos) | O repositório é a fonte; o segundo cérebro é a memória entre projetos | Valendo |
| [D-169](#d-169-sem-réplica-do-banco-por-enquanto-aviso-de-falha-no-backup-e-backup-antes-de-migrar) | Sem réplica do banco por enquanto; aviso de falha no backup e backup antes de migrar |
| [D-170](#d-170-painéis-de-funil-receita-retenção-e-plataformas-só-com-contagens) | Painéis de funil, receita, retenção e plataformas, só com contagens |
| [D-172](#d-172-conferir-a-fatura-do-cartão-em-pdf) | Conferir a fatura do cartão em PDF | Valendo |
| [D-173](#d-173-a-família-guarda-a-assinatura-da-stripe-que-deu-o-premium) | A família guarda a assinatura da Stripe que deu o Premium | Valendo |
| [D-174](#d-174-o-cadastro-confere-o-cpf-antes-de-olhar-o-e-mail) | O cadastro confere o CPF antes de olhar o e-mail | Valendo |
| [D-175](#d-175-lançar-de-novo-sem-mudar-nada-repete-o-id-do-envio) | Lançar de novo sem mudar nada repete o id do envio | Valendo |
| [D-176](#d-176-o-widget-do-android-também-respeita-a-trava) | O widget do Android também respeita a trava | Valendo |
| [D-177](#d-177-a-mesma-linha-de-extrato-vale-uma-vez-por-cartão) | A mesma linha de extrato vale uma vez por cartão | Valendo |
| [D-178](#d-178-data-do-ofx-com-fuso-vira-o-dia-de-brasília-sem-fuso-fica-o-dia-escrito) | Data do OFX com fuso vira o dia de Brasília; sem fuso fica o dia escrito | Valendo |
| [D-179](#d-179-todos-os-serviços-com-healthcheck-e-o-deploy-atualiza-o-banking-com-o-open-finance-ligado) | Todos os serviços com healthcheck, e o deploy atualiza o banking com o Open Finance ligado | Valendo |
| [D-180](#d-180-anúncios-não-personalizados-no-plano-gratuito-dos-apps-com-transição-de-60-dias-na-versão-do-aviso) | Anúncios não personalizados no plano gratuito dos apps, com transição de 60 dias na versão do aviso | Valendo |
| [D-181](#d-181-o-app-capacitor-sai-do-repositório-o-site-mantém-a-ponte-para-quem-ainda-tem-ele-instalado) | O app Capacitor sai do repositório; o site mantém a ponte para quem ainda tem ele instalado | Valendo |
| [D-182](#d-182-rotas-de-admin-pedem-o-código-do-app-autenticador) | Rotas de ADMIN pedem o código do app autenticador | Valendo |
| [D-183](#d-183-a-tertiary-do-chiclete-no-android-sai-da-paleta-rosa) | A tertiary do Chiclete no Android sai da paleta rosa | Valendo |
| [D-189](#d-189-valor-a-partir-de-r-001-e-data-entre-2000-e-hoje--2-anos) | Valor a partir de R$ 0,01 e data entre 2000 e hoje + 2 anos | Valendo |
| [D-190](#d-190-projeção-do-mês-com-os-fixos-uma-vez-e-comparação-até-o-mesmo-dia) | Projeção do mês com os fixos uma vez e comparação até o mesmo dia | Valendo |
| [D-191](#d-191-gateway-responde-503-ou-504-com-servico_indisponivel-com-prazo-por-rota-e-o-status-do-banking-desligado-sai-dele) | Gateway responde 503 ou 504 com SERVICO_INDISPONIVEL, com prazo por rota, e o status do banking desligado sai dele | Valendo |
| [D-192](#d-192-receita-com-iddoenvio-mês-validado-dividir-só-com-a-família-fotos-com-dono-certo-e-mensagens-com-acento) | Receita com idDoEnvio, mês validado, dividir só com a família, fotos com dono certo e mensagens com acento | Valendo |
| [D-200](#d-200-leitor-de-nota-do-ios-remonta-as-linhas-e-separa-os-itens) | Leitor de nota do iOS remonta as linhas e separa os itens | Valendo |
| [D-201](#d-201-gateway-recusa-com-426-o-app-abaixo-da-versão-mínima-e-o-ios-mostra-a-tela-de-atualizar) | Gateway recusa com 426 o app abaixo da versão mínima, e o iOS mostra a tela de atualizar | Valendo |
| [D-202](#d-202-banner-do-plano-gratuito-no-android-release-sem-ids-da-admob-sai-sem-banner) | Banner do plano gratuito no Android; release sem ids da AdMob sai sem banner | Valendo |
| [D-203](#d-203-banner-do-plano-gratuito-no-ios-release-sem-id-do-banner-sai-sem-banner) | Banner do plano gratuito no iOS; Release sem id do banner sai sem banner | Valendo |
| [D-204](#d-204-toda-subida-para-produção-leva-uma-versão-nova-xyz-no-arquivo-version) | Toda subida para produção leva uma versão nova X.Y.Z, no arquivo VERSION | Valendo |
| [D-205](#d-205-foto-do-recibo-no--do-ios-abre-o-gasto-já-lendo-a-nota) | Foto do recibo no + do iOS abre o gasto já lendo a nota | Valendo |
| [D-206](#d-206-whatsapp-pela-cloud-api-da-meta-lançar-por-mensagem-e-receber-os-avisos-do-dia) | WhatsApp pela Cloud API da Meta: lançar por mensagem e receber os avisos do dia | Valendo |
| [D-207](#d-207-editar-receita-no-site-no-ios-e-no-android-a-folha-de-editar-gasto-do-android-rola) | Editar receita no site, no iOS e no Android; a folha de editar gasto do Android rola | Valendo |
| [D-208](#d-208-enfeites-de-fim-de-ano-pela-data-do-aparelho-com-chave-para-desligar) | Enfeites de fim de ano pela data do aparelho, com chave para desligar | Valendo |

---

# Backend

## D-001: Sair do Apps Script para Java, Spring Boot e PostgreSQL
- Data: 14/09/2026 (primeiro commit do `backend/`)
- Situação: Valendo
- Contexto: o sistema era um `Code.gs` de 1542 linhas com 32 ações num `else if` e uma planilha Google de 14 abas como banco. Sem transação, com uma trava (`LockService`) que parava o script inteiro e um front de 21 arquivos JS com variáveis globais.
- Decisão: sete microserviços em Java 21 com Spring Boot (hoje 4.0) e PostgreSQL, mais a biblioteca `piggu-common`. As regras de negócio do Apps Script foram mantidas, inclusive as menos óbvias.
- Alternativas: um monolito ou outras linguagens. Segundo o Dudu (26/10/2026), os microserviços facilitam a manutenção do código, e Java e Spring são as tecnologias que ele conhece.
- Consequências: cada ação antiga tem um endereço novo no mapa de migração. O histórico da planilha ainda precisa de um importador.
- Onde ver: [backend/README.md](../backend/README.md), [Mapa de migração](../backend/README.md#mapa-de-migração), [README.md, "De onde veio"](../README.md#de-onde-veio)

## D-002: Um banco por serviço
- Data: 14/09/2026
- Situação: Valendo
- Contexto: um serviço que lê a tabela de outro por atalho transforma os microserviços num monolito distribuído sem ninguém perceber.
- Decisão: cada serviço tem o próprio banco (não só o próprio schema) e, desde 11/10/2026, o próprio usuário no Postgres, que só alcança aquele banco.
- Alternativas: um banco com schemas separados ou um usuário só. Ficaram de fora porque não impedem o atalho, e uma injeção de SQL num serviço chegaria às tabelas dos outros.
- Consequências: nada de JOIN entre serviços. Banco novo exige rodar de novo o `db/init/01-criar-bancos.sh`.
- Onde ver: [Por que um banco por serviço](../backend/README.md#por-que-um-banco-por-serviço), [implantação, seção 3](implantacao-producao.md#3-senha-do-postgres)

## D-003: Fronteiras pela transação, quase sem chamadas entre serviços
- Data: 14/09/2026
- Situação: Valendo
- Contexto: no Apps Script, a nota com valor gravava a nota e o gasto em abas diferentes, sem transação, e uma falha no meio deixava um gasto órfão.
- Decisão: o que precisa de transação fica no mesmo serviço (notas e gastos no `finance`). Requisição comum não passa de um serviço para outro, com uma exceção: o `lifestyle` chama o `media` para guardar fotos. As outras chamadas saem do `identity` (exportar e apagar a conta, avisos do dia).
- Alternativas: separar notas e gastos, o que exigiria uma saga.
- Consequências: antes de criar uma chamada entre serviços, reveja as fronteiras. Os endereços ficam em `piggu.dados.servicos`.
- Onde ver: [Por que quase não há chamadas entre serviços](../backend/README.md#por-que-quase-não-há-chamadas-entre-serviços)

## D-004: Erros num formato só
- Data: 14/09/2026
- Situação: Valendo
- Contexto: o front precisa mostrar uma mensagem útil sem nunca exibir detalhe interno do servidor.
- Decisão: `BusinessException` leva um texto escrito para o usuário, que vai inteiro na resposta. Qualquer outra exceção vira 500 com mensagem genérica, e o detalhe fica só no log. O corpo é sempre `{ erro, codigo, campos, momento }`.
- Alternativas: não registradas.
- Consequências: erro de protocolo do Spring (método errado e afins) não pode virar 500, e o `ApiExceptionHandlerTest` cobre isso.
- Onde ver: [Erros](../backend/README.md#erros), [Três testes que merecem atenção](../backend/README.md#três-testes-que-merecem-atenção)

## D-005: Concorrência tratada caso a caso
- Data: 14/09/2026
- Situação: Valendo
- Contexto: o `LockService` do Apps Script serializava o script inteiro.
- Decisão: só Fofocoins e o resgate de prêmios rodam em `SERIALIZABLE`. O saldo de Fofocoins nunca é guardado: é sempre a soma do livro-razão, e um erro se corrige lançando o oposto. A memória de preços virou uma linha por produto.
- Alternativas: travar tudo, como antes.
- Consequências: não baixe o isolamento do `RewardsService`. O `ResgateConcorrenteTest` falha com "expected: 1 but was: 2" se alguém baixar.
- Onde ver: [Concorrência](../backend/README.md#concorrência)

## D-006: Imagens com registro próprio, entregues por URL
- Data: 14/09/2026
- Situação: Valendo
- Contexto: o id do Drive ficava solto numa célula, e a foto ia em base64 dentro do JSON, um terço maior e sem cache no navegador.
- Decisão: cada arquivo tem um registro em `assets` (tipo, tamanho e dono). O acesso ao armazenamento fica atrás da interface `StoragePort`, e a imagem sai de `/api/assets/{id}/content` com `Content-Type` e 30 dias de cache.
- Alternativas: S3 ou MinIO cabem num adaptador novo, sem mudar regra de negócio.
- Consequências: o `src` da imagem aponta direto para a API. Sem credenciais do Google, o adaptador local é usado. Em produção as fotos ficam nesse adaptador, no volume `piggu-fotos` do servidor, que entra no backup (D-032); o Google Drive não é usado lá (Dudu, 26/10/2026).
- Onde ver: [Imagens (backend)](../backend/README.md#imagens), [Imagens por URL (frontend)](../frontend/README.md#imagens-por-url-não-em-base64)

## D-007: Integração fora do ar avisa em vez de quebrar
- Data: 14/09/2026
- Situação: Valendo
- Contexto: Gemini, TMDB, OpenFoodFacts, Frankfurter e Pluggy podem estar sem chave ou fora do ar.
- Decisão: cada integração degrada com um aviso claro. O câmbio tem uma escada de três degraus (cache de uma hora, último valor marcado como desatualizado, valor fixo de emergência), para a tela nunca ficar sem número.
- Alternativas: não registradas.
- Consequências: integração nova precisa dizer o que acontece sem a chave dela.
- Onde ver: [Integrações externas](../backend/README.md#integrações-externas)

## D-008: Open Finance pela Pluggy, sem a senha passar pelo Piggu
- Data: 01/10/2026
- Situação: Valendo (desligado por padrão, veja D-045)
- Contexto: mostrar saldo e trazer débitos dos bancos sem guardar a senha de ninguém.
- Decisão: a pessoa conecta o banco no widget Pluggy Connect, e a senha vai direto para a Pluggy. O backend confere que o `clientUserId` do item é de quem está logado antes de gravar. O script do widget tem versão fixa e hash de integridade.
- Alternativas: forçar a ida ao banco na hora (webhook) ficou de fora. A Pluggy foi sugestão do Claude, sem comparação registrada com outros agregadores; o Dudu pediu (26/10/2026) para avaliar opções mais baratas.
- Consequências: o serviço `piggu-banking` só sobe no perfil `open-finance`. Cada pessoa vê os bancos que ela mesma conectou.
- Onde ver: [Open Finance (Pluggy)](../backend/README.md#open-finance-pluggy), [Bancos conectados (frontend)](../frontend/README.md#bancos-conectados-open-finance)

## D-009: Recibo lido pela IA só vira gasto depois de conferido
- Data: 14/09/2026
- Situação: Valendo
- Contexto: a IA erra, e um gasto errado contamina a média de preços da memória de produtos.
- Decisão: `POST /api/receipts/parse` não grava nada. Os itens encontrados ficam editáveis na tela e só viram gasto quando a pessoa confirma.
- Alternativas: gravar direto o que a IA leu.
- Consequências: qualquer leitor novo de nota (OCR próprio ou outra IA) segue o mesmo caminho.
- Onde ver: [Recibo passa por conferência](../frontend/README.md#recibo-passa-por-conferência)

## D-010: Datas como dia, sem fuso
- Data: 14/09/2026
- Situação: Valendo
- Contexto: converter por `Date` com o fuso do navegador movia um gasto do dia 1 para o dia 31 do mês anterior.
- Decisão: a API trabalha com o dia (`2026-09-10`), não com um instante. O front monta e lê esse texto direto, nas funções de `datas.ts`.
- Alternativas: instante com fuso.
- Consequências: não use `new Date('2026-09-10')` para data de lançamento. O `datas.spec.ts` protege isso.
- Onde ver: [Datas sem fuso](../frontend/README.md#datas-sem-fuso)

## D-011: Nomes em português do backend ao front
- Data: 14/09/2026
- Situação: Valendo
- Contexto: os DTOs do backend têm nomes em português.
- Decisão: os tipos em `core/api/models.ts` espelham os DTOs com os mesmos nomes em português.
- Alternativas: traduzir no front, o que criaria um dicionário a mais para manter a cada campo novo.
- Consequências: campo novo na API entra com o mesmo nome no front.
- Onde ver: [Estrutura (frontend)](../frontend/README.md#estrutura)

## D-073: Gasto lançado leva um id do envio
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: com sinal fraco, o servidor gravava o gasto, a resposta se perdia (status 0) e a fila sem sinal mandava de novo: gasto em dobro.
- Decisão: o app gera um `idDoEnvio` (UUID) por toque em "Lançar" e a fila reenvia o mesmo. O finance grava o id em `expense_submissions` na mesma transação do gasto; o mesmo id na mesma família não lança de novo e devolve os gastos da primeira vez, com o mesmo 201. Sem o campo, nada muda.
- Alternativas: reaproveitar o `reciboId`, que já agrupa os itens de uma nota e mudaria de sentido.
- Consequências: a tabela cresce uma linha por envio e ainda não tem retenção; limpar depois de 30 dias quando pesar.
- Onde ver: [API_SPEC.md, "Reenvio sem duplicar"](API_SPEC.md)

## D-074: Nenhuma transação do banco em volta de chamada a serviço de fora
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: o assistente, a leitura de nota e o câmbio esperavam o Gemini ou a cotação com uma das 10 conexões do banco presa; dez pessoas ao mesmo tempo travavam o finance inteiro.
- Decisão: essas chamadas rodam fora de transação; consentimento, cota e uso são instruções únicas que confirmam sozinhas. A pergunta ao assistente é reservada na cota antes de chamar a IA, numa instrução só, e conta mesmo se a resposta falhar (as rodadas já custaram). A leitura de nota, ao contrário, devolve a reserva se falhar (como já era).
- Alternativas: aumentar o pool de conexões, que só adia o mesmo travamento.
- Consequências: as ferramentas do assistente leem cada uma na própria transação, sem foto única do banco; para quem só lê, sem efeito.
- Onde ver: `AssistenteService`, `CotaDeLeituras`

## D-082: Corrida perdida no banco responde 409
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: no rewards (SERIALIZABLE), quem perdia a corrida recebia 500 e contava como falha do servidor; pagar a conta fixa ou receber o "a receber" com dois toques lançava duas vezes.
- Decisão: `ConcurrencyFailureException` responde como restrição violada: 409 `CONFLITO`, "Outra alteração chegou antes. Tente de novo." Pagar a conta fixa e receber o "a receber" passam por um UPDATE condicional, e o segundo toque recebe o 409 que já existia.
- Alternativas: não registradas.
- Consequências: o aviso "Restrição do banco violada" no log passa a contar também essas corridas.
- Onde ver: `ApiExceptionHandler`, `ContasFixasService.pagar`

## D-085: Fatura paga só sai do "a pagar"
- Data: 27/10/2026 ([PR #95](https://github.com/Piggubr/cofrinho-app/pull/95))
- Situação: Valendo
- Contexto: a tela de cartões mostrava o "a pagar" e o painel avisava a fatura vencendo mesmo depois de paga. Cada compra no cartão já conta nos Gastos e na Sobra no dia em que foi feita.
- Decisão: "Marcar como paga" (`PUT /api/accounts/{id}/statement/paid?mes=AAAA-MM`) grava em `payment_accounts.last_paid_month` a última fatura paga, e as anteriores contam como pagas também, como em `recurring_bills`. Não lança gasto. A fatura ganha `paga`, e a paga sai do aviso do painel e do lembrete por e-mail e push. Desfazer (`DELETE`, mesma rota) volta a marca para o mês anterior, então as faturas seguintes também voltam a ficar em aberto. Marcar de novo dá 204, e uma fatura que ainda não começou dá 422.
- Alternativas: lançar o pagamento como gasto, que conta as compras duas vezes; uma tabela com cada mês pago, que precisaria entrar na exportação, na exclusão e na mudança de família (LGPD), para um caso raro (pagar março sem ter pago fevereiro).
- Consequências: não registra pagamento parcial nem a conta de onde saiu o dinheiro. O iOS e o Android nativos mostram o mesmo botão na tela de cartões (etapa 5 e A5).
- Onde ver: `ContasECartoes.pagarFatura`, [DATA_MODEL.md, "Fatura de cartão"](DATA_MODEL.md#fatura-de-cartão)

## D-087: Salário em duas parcelas numa receita só
- Data: 27/10/2026 ([PR #95](https://github.com/Piggubr/cofrinho-app/pull/95))
- Situação: Valendo
- Contexto: no Brasil, muita gente recebe o salário em duas vezes (adiantamento no dia 20 e o resto no dia 5), com valores diferentes.
- Decisão: a receita recorrente pode ter uma segunda parcela com dia e valor próprios (`recurring_bills.second_due_day`, `second_amount`), digitados pela pessoa. O valor e o dia de sempre são a 1ª parcela. A segunda tem o próprio `second_paid_month`, e o job diário lança cada parcela no dia dela, uma vez por mês, a segunda como "<descrição> (2ª parcela)". Ela começa na próxima vez que o dia dela chegar: se já passou no mês do cadastro, só no mês seguinte.
- Alternativas: duas receitas recorrentes separadas, que funcionam hoje sem mudar o backend, mas aparecem como dois salários na lista.
- Consequências: só a receita lançada pelo formulário de receita tem segunda parcela; a conta fixa de gasto não usa. Editar a receita recorrente ainda não muda a segunda parcela: para trocar, pare de repetir e lance de novo.
- Onde ver: `ContasFixasService.receberSegundaParcela`, [DATA_MODEL.md, `recurring_bills`](DATA_MODEL.md)

## D-148: O dia 1 lança o que a última rodada do mês passado perdeu
- Data: 30/10/2026
- Situação: Valendo
- Contexto: o lançamento automático das contas fixas roda às 6h e só olha o mês corrente; o `@Scheduled` não repete a rodada perdida. Um deploy ou o banco fora às 6h do dia 31 deixava o aluguel de outubro sem lançar para sempre, sem erro.
- Decisão: no dia 1, antes do mês novo, a rodada lança o que venceu no mês passado e não foi lançado, só das contas criadas antes do mês novo.
- Alternativas: ShedLock ou uma tabela de rodadas, para um serviço que roda num contêiner só; repetir a busca do mês passado todo dia, o que lançaria meses de quem ligou o automático depois.
- Consequências: se a rodada do dia 1 também falhar, o mês passado fica de fora, como antes.
- Onde ver: `ContasFixasService.lancarAutomaticas`, `ContasFixasTest`

# Segurança e privacidade

## D-012: Dois tokens: access curto e refresh longo
- Data: 14/09/2026
- Situação: Valendo
- Contexto: o Apps Script emitia um token de 30 dias no corpo de toda requisição e varria as propriedades do script a cada login para expirar sessões.
- Decisão: access token JWT RS256 de 30 minutos no cabeçalho `Authorization`, e refresh opaco de 30 dias, guardado só como hash SHA-256 e trocado a cada uso. Os serviços conferem o access sozinhos, pela chave pública em `/.well-known/jwks.json`. O ID token do Google também é conferido localmente.
- Alternativas: um token só, como antes.
- Consequências: nenhuma chamada ao identity no caminho de uma requisição comum. Renovar duas vezes em paralelo derruba a sessão (veja D-050).
- Onde ver: [Autenticação: dois tokens no lugar de um](../backend/README.md#autenticação-dois-tokens-no-lugar-de-um)

## D-013: Serviço recusa subir com segredo fraco
- Data: 01/10/2026 (chave JWT); 08/10/2026 (produção)
- Situação: Valendo
- Contexto: um valor padrão esquecido num deploy assinaria tokens com uma chave conhecida, e a chave de desenvolvimento antiga ficou no histórico do Git.
- Decisão: o identity não sobe sem `JWT_PRIVATE_KEY` e `JWT_PUBLIC_KEY`. Com `PIGGU_AMBIENTE=producao`, os serviços recusam senha de banco fraca, chave JWT de desenvolvimento, `PIGGU_CPF_CHAVE` ausente e endereços em `http://`. A chave que vazou é recusada em qualquer ambiente.
- Alternativas: valor padrão no `application.yml`.
- Consequências: o `TokenConfigTest` quebra se alguém reintroduzir um padrão. Trocar a chave JWT derruba todas as sessões.
- Onde ver: [Chaves de assinatura](../backend/README.md#chaves-de-assinatura), [implantação, seções 1 a 3](implantacao-producao.md)

## D-014: Refresh em cookie HttpOnly no site
- Data: 08/10/2026 (B7)
- Situação: Valendo
- Contexto: com "lembrar acesso", o refresh de 30 dias ficava no `localStorage`, e qualquer XSS levaria uma sessão de um mês.
- Decisão: no site, o refresh vai num cookie `HttpOnly; Secure; SameSite=Strict; Path=/api/auth`, e o access fica só na memória.
- Alternativas: `localStorage`, como antes.
- Consequências: o JavaScript nunca lê o refresh. O app nativo segue outra regra (D-058).
- Onde ver: [relatório de LGPD, item 10](relatorio-lgpd-seguranca.md#10-refresh-token-em-localstorage--média)

## D-015: Famílias, papéis e isolamento no banco
- Data: 09/10/2026
- Situação: Valendo
- Contexto: cada pessoa tem conta própria, mas a casa divide dados e o plano.
- Decisão: cada conta pertence a uma família, com os papéis `ADMIN`, `TITULAR`, `PARCEIRO` e `MEMBRO`. O id da família vai no token, e toda entidade tem `household_id` com `@TenantId`, então o Hibernate filtra toda consulta pela família.
- Alternativas: não registradas.
- Consequências: SQL nativo não passa pelo filtro. Job que grava usa `FamiliaAtual.como(...)`. Os testes `IsolamentoEntreFamiliasTest` provam o isolamento.
- Onde ver: [Famílias e papéis](../backend/README.md#famílias-e-papéis)

## D-016: Cada um vê o seu; ver tudo do parceiro só com consentimento
- Data: 22/10/2026 ([PR #57](https://github.com/Piggubr/cofrinho-app/pull/57))
- Situação: Valendo
- Contexto: casal e família moram juntos, mas nem tudo o que um lança é da casa.
- Decisão: gasto, receita, conta fixa, conta, cartão e objetivo têm a marca "compartilhado". Sem ela, só quem lançou vê. Ver tudo do parceiro depende de um consentimento dado a uma pessoa (`users.shows_all_to`), que cai se ela deixa de ser parceira. O titular só vê tudo de quem é menor de idade.
- Alternativas: não registradas.
- Consequências: compartilhar é grátis em qualquer plano. Num item compartilhado, todos editam, mas só quem criou apaga.
- Onde ver: [planos Premium, "Compartilhamento"](planos-premium.md#compartilhamento-entre-o-casal-e-a-família)

## D-086: No plano casal, o convidado entra como parceiro
- Data: 27/10/2026 ([PR #95](https://github.com/Piggubr/cofrinho-app/pull/95))
- Situação: Valendo
- Contexto: quem assina o plano casal convida o marido ou a esposa. A pessoa entrava como membro, e o titular ainda precisava convidar de novo para a parceria.
- Decisão: com o plano casal vigente, quem aceita o convite da família entra direto como parceiro, se a casa ainda não tem um (nem convite de parceria esperando) e a pessoa não é menor de idade. Aceitar o convite vale como o aceite da parceria. Quem entra depois entra como membro. A conta nova ainda não tem data de nascimento; se depois ela informar uma de menor, volta a membro.
- Alternativas: o titular escolher "convidar como parceiro" no convite, que precisaria de uma coluna nova em `household_invites`.
- Consequências: ver tudo do outro continua dependendo do consentimento de cada um no perfil (D-016). No plano família e no individual, nada muda.
- Onde ver: `FamiliaService.entraComoParceiro`, `UserAccount.informarNascimento`

## D-088: Entrar pelo Google pede o mesmo cadastro do e-mail
- Data: 27/10/2026 ([PR #95](https://github.com/Piggubr/cofrinho-app/pull/95))
- Situação: Valendo
- Contexto: o cadastro por e-mail pede apelido, nascimento, CPF e celular. Quem entrava pelo Google (ou pela Apple) só via "Sobre você" com apelido e nascimento, e nunca informava CPF nem celular. Desde 13/10 o token já não levava a claim `cpf`, então nada barrava a conta sem CPF, ao contrário do que diz D-018.
- Decisão: `UserAccount.cadastroIncompleto()` falta apelido, nascimento, CPF (ou documento de conta antiga) ou celular. Com o cadastro incompleto, o access token leva `cadastro=false` e os serviços de dados respondem 403 `CADASTRO_PENDENTE` (o identity não barra: é nele que se completa, exporta ou apaga a conta). O perfil ganha `cadastroCompleto` e `celularInformado`, e "Sobre você" (`PUT /api/me/sobre-voce`) passa a pedir também CPF e celular quando faltam. Depois de salvar, o app renova o token. Vale para as contas que já existem: no próximo acesso, quem não tem caem na tela.
- Alternativas: pedir os dados só para contas novas; voltar a claim `cpf`, que só cobria o CPF.
- Consequências: os tokens internos (exclusão da conta, mudança de família, lembrete diário) não levam a claim, para funcionarem com o cadastro pela metade. O iOS nativo pede CPF e celular na `SobreVoceView` desde a etapa 9. O celular ainda não é confirmado por SMS.
- Onde ver: `UserAccount.cadastroIncompleto`, `TokenService.gerarAccessToken`, `CpfObrigatorio`, `frontend/src/app/features/sobre-voce`

## D-017: Entrar com e-mail e senha, Google como opção
- Data: 14/10/2026 ([PR #22](https://github.com/Piggubr/cofrinho-app/pull/22))
- Situação: Valendo
- Contexto: só existia o botão do Google, e quem não tinha conta Google não entrava.
- Decisão: a mesma conta entra por e-mail e senha ou pelo Google. Senha em BCrypt custo 12, com 8 caracteres ou mais, letra e número. Cinco erros travam a senha por 15 minutos. Senha errada e e-mail sem conta dão a mesma mensagem.
- Alternativas: confirmar o e-mail no cadastro ficou para depois. Enquanto não confirma, a conta não vira ADMIN nem usa convite, e o primeiro login Google no e-mail apaga a senha de quem cadastrou antes.
- Consequências: o limite por IP do login vale também para senha e cadastro.
- Onde ver: [Entrar com e-mail e senha](../backend/README.md#entrar-com-e-mail-e-senha)

## D-018: CPF obrigatório, único e cifrado
- Data: 12/10/2026 ([PR #11](https://github.com/Piggubr/cofrinho-app/pull/11))
- Situação: Valendo
- Contexto: qualquer pessoa podia abrir várias contas.
- Decisão: toda conta informa o CPF, e o mesmo CPF não abre outra conta. O número fica cifrado (AES-256-GCM), com um índice HMAC único. Depois de informado, não muda pelo app. Sem CPF, os serviços respondem 403 `CPF_PENDENTE`.
- Alternativas: não registradas.
- Consequências: `PIGGU_CPF_CHAVE` é obrigatória em produção e deve ser guardada junto com a senha do backup. Trocar a chave quebra o índice.
- Onde ver: [implantação, seção 2b](implantacao-producao.md#2b-chave-do-cpf)

## D-019: Documento de identidade de cada país
- Data: 14/10/2026 ([PR #22](https://github.com/Piggubr/cofrinho-app/pull/22))
- Situação: Substituída por D-020
- Contexto: quem mora fora do Brasil não tinha como se cadastrar.
- Decisão: o cadastro pedia o país e o documento dele (NIF, DNI, CURP e mais 10), conferido pelo dígito, guardado como o CPF.
- Alternativas: um identificador mundial não existe. EUA, Reino Unido e outros ficaram sem documento (o SSN é sensível demais).
- Consequências: as colunas `id_doc_*` continuam no banco para as contas antigas.
- Onde ver: [PR #22](https://github.com/Piggubr/cofrinho-app/pull/22)

## D-020: Só Brasil: CPF para todos
- Data: 22/10/2026 ([PR #56](https://github.com/Piggubr/cofrinho-app/pull/56))
- Situação: Valendo
- Contexto: o lançamento é só no Brasil, mas brasileiro que mora fora continua podendo usar o app.
- Decisão: o cadastro pede o CPF em qualquer país, e o catálogo de documentos estrangeiros saiu. Moeda, fuso, país e DDI ficam como estão. A leitura de recibo lê a moeda impressa na nota, e não mais euro.
- Alternativas: manter o catálogo de D-019.
- Consequências: conta antiga com documento estrangeiro continua "em dia". Apagar as colunas `country`, `id_doc_*`, `timezone` e `locale` ficou para depois de conferir produção.
- Onde ver: [PR #56](https://github.com/Piggubr/cofrinho-app/pull/56), [Entrar com e-mail e senha](../backend/README.md#entrar-com-e-mail-e-senha)

## D-021: Logs sem dado pessoal
- Data: 01/10/2026
- Situação: Valendo
- Contexto: log é uma cópia do dado fora do banco, sem controle de acesso e sem exclusão quando a pessoa pede (LGPD art. 6º).
- Decisão: toda linha traz `req=` (o `X-Request-Id` do gateway) e `user=` (o UUID da conta, nunca o e-mail). A linha de acesso usa o padrão da rota, não o caminho. Conteúdo de recibo, nome de item e e-mail não vão para o log. O Alloy ainda troca e-mail, CPF e token que escaparem.
- Alternativas: não registradas.
- Consequências: log novo só com ids e quantidades.
- Onde ver: [Logs](../backend/README.md#logs), [relatório de LGPD, "Logs e correlação"](relatorio-lgpd-seguranca.md#logs-e-correlação)

## D-022: Exportar e apagar a conta em todos os serviços
- Data: 08/10/2026 (B1)
- Situação: Valendo
- Contexto: a pessoa não conseguia pegar uma cópia dos dados nem pedir a exclusão (LGPD art. 18).
- Decisão: `GET /api/me/export` junta tudo num JSON, e `DELETE /api/me` apaga em cascata pelos serviços, chamados pelo identity com um token da própria pessoa. Qualquer falha aborta antes de a conta sair. O que é compartilhado com a família fica sem dono ("Ex-membro") em vez de sumir.
- Alternativas: só desativar a conta, como antes.
- Consequências: serviço novo com dado pessoal precisa responder `/api/meus-dados`. Exportar e apagar são sempre grátis.
- Onde ver: [relatório de LGPD, item 7](relatorio-lgpd-seguranca.md), [Por que quase não há chamadas entre serviços](../backend/README.md#por-que-quase-não-há-chamadas-entre-serviços)

## D-023: Consentimento na hora de usar IA e bancos
- Data: 08/10/2026 (B2)
- Situação: Valendo
- Contexto: Gemini e Pluggy recebem dado financeiro, e não havia aviso de privacidade nem registro de consentimento.
- Decisão: `/privacidade` e `/termos` abertos, aceite no cadastro gravado com data e versão, e consentimento pedido no próprio ato (primeira leitura de recibo, antes de abrir o widget da Pluggy, primeiro uso do assistente).
- Alternativas: não registradas.
- Consequências: mudou o texto do aviso ou dos termos? Suba a versão, e quem já tem conta passa pelo reaceite.
- Onde ver: [relatório de LGPD, item 8](relatorio-lgpd-seguranca.md)

## D-024: Dados apagados sozinhos depois de um prazo
- Data: 08/10/2026 (B8)
- Situação: Valendo
- Contexto: nada era apagado por tempo, e conta revogada guardava tudo para sempre (LGPD art. 15 e 16).
- Decisão: jobs diários apagam sessões vencidas, contas sem acesso há 24 meses ou desativadas há 12, fotos órfãs e bancos parados há 90 dias.
- Alternativas: não registradas.
- Consequências: dado novo com prazo de vida entra nesses jobs.
- Onde ver: [relatório de LGPD, itens 13 e "Segunda rodada"](relatorio-lgpd-seguranca.md)

## D-025: Limite de chamadas em três camadas
- Data: 08/10/2026 (rotas abertas e por conta, B5); 19/10/2026 (gateway)
- Situação: Valendo
- Contexto: login e rotas abertas aceitavam volume ilimitado.
- Decisão: 600 por minuto por IP no gateway; login 20 e demais 120 por minuto por IP nas rotas abertas; por conta, escrita 120, envio 15 e busca cara 60 por minuto. A recusa é 429 com `Retry-After`.
- Alternativas: um teto apertado no gateway. É largo de propósito, porque muita gente no celular sai pelo mesmo IP (CGNAT).
- Consequências: rota aberta nova entra no limite por IP.
- Onde ver: [observabilidade, "Rate limit"](observabilidade.md#rate-limit)

## D-026: Caddy como única porta pública
- Data: 08/10/2026 (B6)
- Situação: Valendo
- Contexto: sem servidor web no repositório, o front não tinha CSP nem HSTS, e a fonte do Google entregava o IP de todo visitante.
- Decisão: o Caddy tira o certificado, manda HTTP para HTTPS e põe HSTS, CSP e os outros cabeçalhos. Gateway e Postgres só escutam em `127.0.0.1`. A fonte Sora é servida pelo próprio app.
- Alternativas: não registradas.
- Consequências: script ou frame de outro domínio exige mudar a CSP no `deploy/Caddyfile`.
- Onde ver: [implantação, seção 5](implantacao-producao.md#5-https-e-cabeçalhos), [revisão de segurança](revisao-seguranca-pre-publicacao.md)

## D-027: Login do Google no app pelo navegador do celular
- Data: 24/10/2026 ([PR #79](https://github.com/Piggubr/cofrinho-app/pull/79))
- Situação: Valendo
- Contexto: dentro do WebView do Capacitor, o botão do Google abria o Safari e a tela ficava branca. O Google também bloqueia login OAuth dentro de WebView.
- Decisão: seguir a RFC 8252. O app abre o Google no navegador do sistema com um verificador que não sai do aparelho, o identity guarda o resultado por 5 minutos sob um código de uso único e o app volta por `piggu://entrar?google=<codigo>`.
- Alternativas: o botão do Google de sempre, que continua só no site.
- Consequências: a URI `https://piggu.com.br/api/auth/google/app` precisa estar no cliente OAuth do Google Cloud. A rota tem uma entrada de CORS própria no gateway.
- Onde ver: [PR #79](https://github.com/Piggubr/cofrinho-app/pull/79)

## D-080: E-mail da conta sai depois do commit, fora da requisição
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: "esqueci a senha" chamava a API de e-mail dentro da requisição só quando a conta existia; o tempo da resposta dizia quem usa o Piggu, e o e-mail lento prendia uma conexão do banco.
- Decisão: link de senha nova, confirmação de e-mail e aviso de cadastro repetido saem depois do commit, numa virtual thread. O aviso de fim do teste continua dentro do webhook, porque a falha dele faz a Stripe reenviar.
- Alternativas: fila de e-mails no banco, que ainda não se paga.
- Consequências: o contexto de log da requisição não vai junto; e-mail que falha só aparece no log.
- Onde ver: `ConfirmacaoDeEmail.depoisDoCommit`

## D-144: A retenção não apaga quem paga um Premium que vale
- Data: 30/10/2026
- Situação: Valendo
- Contexto: a retenção apaga a conta sem acesso há 24 meses. O pai que paga o plano Família e não abre o app perdia a conta, a casa perdia o Premium e, pela Apple ou pelo Google, a loja seguia cobrando, porque o servidor não cancela a assinatura dela.
- Decisão: `semAcessoDesde` deixa de fora quem é o assinante de uma casa com Premium que ainda vale. Quando o Premium vence, a conta entra na próxima rodada.
- Alternativas: cancelar a assinatura antes de apagar, o que não dá nas lojas.
- Consequências: a conta de quem paga fica enquanto paga, mesmo sem uso.
- Onde ver: `UserAccountRepository.semAcessoDesde`, `RetencaoDeDadosTest`

# Dados

## D-028: Fora do identity, só o id da conta
- Data: 11/10/2026 (S3)
- Situação: Valendo
- Contexto: os serviços marcavam quem lançou cada coisa pelo e-mail, espalhando dado pessoal por seis bancos.
- Decisão: só o identity guarda e-mail. Nos outros serviços, quem lançou, dividiu ou avaliou é o UUID da conta. O que o Piggu faz sozinho tem o id zero.
- Alternativas: não registradas.
- Consequências: tabela nova fora do identity não ganha coluna de e-mail.
- Onde ver: [implantação, seção 3](implantacao-producao.md#3-senha-do-postgres), [relatório de LGPD, "Logs e correlação"](relatorio-lgpd-seguranca.md#logs-e-correlação)

## D-029: Migration aplicada nunca muda
- Data: 01/10/2026 (relatório de LGPD)
- Situação: Valendo
- Contexto: o Flyway confere o checksum de cada migration e para a subida em produção se uma mudou.
- Decisão: correção vira migration nova (a V6 apagou os e-mails que a V1 tinha gravado, sem tocar na V1). O perfil de teste usa `ddl-auto: validate`, e o `MigrationsTest` derruba qualquer diferença entre migration e entidade.
- Alternativas: editar a migration antiga.
- Consequências: o Sonar ignora o UPDATE sem WHERE nas migrations, porque é de propósito.
- Onde ver: [relatório de LGPD, item 12](relatorio-lgpd-seguranca.md), [qualidade-sonar, "Regras desligadas"](qualidade-sonar.md#regras-desligadas), [Três testes que merecem atenção](../backend/README.md#três-testes-que-merecem-atenção)

## D-030: Apagar ou renomear coluna em dois deploys
- Data: 22/10/2026
- Situação: Valendo
- Contexto: o rollback automático (D-035) volta o código, mas não o banco.
- Decisão: migration só acrescenta (tabela, coluna, índice). Apagar ou renomear exige dois deploys: primeiro a versão que para de usar a coluna, depois a que a remove.
- Alternativas: não registradas.
- Consequências: a versão anterior sempre sobe com o banco novo. É a mesma ideia da API que só acrescenta (D-059).
- Onde ver: [implantação, seção 8, "Rollback automático"](implantacao-producao.md#8-deploy-automático-pelo-github-actions)

## D-031: Painel analítico só lê contagens
- Data: 20/10/2026 ([PR #47](https://github.com/Piggubr/cofrinho-app/pull/47))
- Situação: Valendo
- Contexto: medir o uso do app sem expor dado de ninguém.
- Decisão: o painel "Uso do app" entra com o usuário `piggu_analitico`, só de leitura, e só lê views do schema `analitico`, que devolvem contagens. Nenhuma view traz e-mail, nome, documento, valor, descrição ou id de pessoa ou família.
- Alternativas: não registradas.
- Consequências: o `MigrationsTest` e o `MetricasDeUsoTest` quebram se uma coluna assim aparecer. View nova usa o placeholder `${esquema_analitico}`.
- Onde ver: [observabilidade, "Painel analítico"](observabilidade.md#painel-analítico)

## D-032: Backup diário cifrado, fora do servidor e testado
- Data: 11/10/2026
- Situação: Valendo
- Contexto: perder o disco do servidor seria perder o dinheiro registrado de todas as famílias (LGPD art. 46).
- Decisão: `backup.sh` cifra os seis bancos e as fotos num `.tar.gpg` diário, guarda 7 diários e 4 semanais e manda uma cópia para um bucket fora do servidor (Backblaze B2 sugerido). Toda semana, um teste restaura e confere tabela por tabela. O CI testa os scripts em todo PR.
- Alternativas: Cloudflare R2 ou S3 servem do mesmo jeito. `rclone sync` fica proibido, para um disco vazio não apagar a cópia de fora.
- Consequências: a senha do backup e a `PIGGU_CPF_CHAVE` ficam guardadas fora do servidor.
- Onde ver: [implantação, seção 6](implantacao-producao.md#6-backup-diário-testado)

## D-077: A família nova de quem sai tem id previsível
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: sair ou ser removido cria uma família nova e pede a cada serviço que mova os dados para ela. Com id aleatório, um serviço fora no meio desfazia o identity, mas não quem já tinha movido; a nova tentativa ia para outro id e os dados ficavam numa família que não existe.
- Decisão: o id sai da conta, da família de onde ela sai e de um contador que pula ids já usados. A nova tentativa manda para o mesmo lugar.
- Alternativas: saga com compensação em cada serviço.
- Consequências: se o convite vencer entre uma tentativa que falhou e a seguinte, o que já foi movido fica na família que convidou.
- Onde ver: `FamiliaService.mudarParaFamiliaPropria`

# Infraestrutura e deploy

## D-033: Um servidor Oracle Cloud Always Free, com Docker Compose
- Data: 11/10/2026 (estudo do alpha); produção desde ~20/10/2026
- Situação: Valendo
- Contexto: o Piggu são sete processos Java mais o Postgres, que pedem uns 4 a 6 GB de RAM, e a meta do alpha era custo zero.
- Decisão: tudo num servidor Oracle Cloud Always Free (ARM), com o `docker-compose.yml` do repositório e o Postgres 16 na mesma máquina.
- Alternativas: Cloudflare Pages ou Workers não rodam o backend Java. Postgres gerenciado grátis (Neon, Supabase) exigiria adaptar os seis bancos e tem limites pequenos.
- Consequências: as imagens precisam ser `linux/arm64` (D-035). O alpha fica atrás do Cloudflare Access.
- Onde ver: relatório "Alpha fechado do Piggu" na pasta do projeto (fora do repositório), [PR #69](https://github.com/Piggubr/cofrinho-app/pull/69), [implantação, seção 8](implantacao-producao.md#8-deploy-automático-pelo-github-actions)

## D-034: Só a `main` publica, com chave SSH presa ao script
- Data: 12/10/2026 ([PR #10](https://github.com/Piggubr/cofrinho-app/pull/10))
- Situação: Valendo
- Contexto: atualizar o servidor exigia entrar por SSH e rodar os comandos à mão.
- Decisão: cada merge na `main` com o CI todo verde publica sozinho. A chave do Actions só roda `deploy/atualizar.sh` (`command=` e `restrict` no `authorized_keys`), que só aceita commit que está na `main`. Os segredos ficam no ambiente `producao`, que só aceita a `main`.
- Alternativas: deploy à mão, que continua possível pelo mesmo script.
- Consequências: sem a variável `DEPLOY_LIGADO=true`, o job fica pulado.
- Onde ver: [implantação, seção 8](implantacao-producao.md#8-deploy-automático-pelo-github-actions), [branches](branches.md#por-que-assim)

## D-035: Imagens montadas no CI, para ARM, com rollback automático
- Data: 23/10/2026 ([PR #58](https://github.com/Piggubr/cofrinho-app/pull/58) e [PR #69](https://github.com/Piggubr/cofrinho-app/pull/69))
- Situação: Valendo
- Contexto: o servidor compilava Java e o site a cada deploy. Depois, imagens `amd64` derrubaram o servidor ARM, e o rollback caiu no mesmo erro.
- Decisão: o CI monta as imagens uma vez, passa o Trivy e publica no GHCR com o sha do commit, para `linux/arm64` (variável `PIGGU_PLATAFORMA`). Se um serviço não fica saudável em 5 minutos, o script volta sozinho para o commit anterior.
- Alternativas: sem imagem no registro, ou com imagem de outro processador, o script compila no servidor, como antes.
- Consequências: o que vai ao ar é o que o CI conferiu. O servidor guarda só as imagens da versão no ar e da anterior.
- Onde ver: [implantação, seção 8](implantacao-producao.md#8-deploy-automático-pelo-github-actions)

## D-036: Monitoramento no próprio servidor
- Data: 20/10/2026 ([PR #47](https://github.com/Piggubr/cofrinho-app/pull/47))
- Situação: Valendo
- Contexto: era preciso ver performance, erros, logs e uso sem mandar dado para fora.
- Decisão: Prometheus (1 ano), Loki (30 dias), Alloy, node-exporter e Grafana no perfil `observabilidade` do Compose, sem porta pública (Grafana em `127.0.0.1:3000`, por túnel SSH). Alertas por e-mail. O Alloy lê os arquivos de log só para leitura, não o socket do Docker.
- Alternativas: o socket do Docker, que daria controle total da máquina ao container.
- Consequências: cerca de 1,4 GB de memória a mais. Painel muda por JSON no repositório, nunca pela tela.
- Onde ver: [observabilidade](observabilidade.md)

## D-037: Versão de produção pela data
- Data: 23/10/2026 ([PR #58](https://github.com/Piggubr/cofrinho-app/pull/58))
- Situação: Substituída por D-204
- Contexto: faltava um histórico do que foi ao ar e quando.
- Decisão: depois de publicar, o job "Versao e notas" cria uma Release `vAAAA.MM.DD` (com `.2`, `.3` no mesmo dia), com as notas dos PRs que entraram.
- Alternativas: não registradas.
- Consequências: o sha de cada versão fica em *Releases*, para voltar à mão. Os apps têm a própria versão (1.0.0 desde 12/10/2026; o nativo será a 2.0.0, D-057).
- Onde ver: [implantação, seção 8, "Versões"](implantacao-producao.md#8-deploy-automático-pelo-github-actions)

## D-069: Repositório privado
- Data: confirmada em 26/10/2026
- Situação: Valendo
- Contexto: os documentos se contradiziam. O guia de implantação e o PR #58 tratavam o repositório como público; o `docs/qualidade-sonar.md`, o `docs/branches.md` e a revisão de segurança, como privado.
- Decisão: o repositório é privado (resposta do Dudu).
- Alternativas: público. A revisão de segurança pediu para não abrir enquanto o GitHub não limpar os commits antigos, de antes da reescrita do histórico.
- Consequências: o servidor busca o código com uma deploy key só de leitura. As imagens do GHCR ficam privadas, porque levam o código compilado. O CodeQL só avisa (sem o GitHub Code Security) e o Sonar fica no plano Free para privado (D-064).
- Onde ver: [implantação, seção 8](implantacao-producao.md#8-deploy-automático-pelo-github-actions), [revisão de segurança, seção 8](revisao-seguranca-pre-publicacao.md), [branches](branches.md)

## D-070: E-mails pela Resend
- Data: 11/10/2026
- Situação: Valendo
- Contexto: o Piggu manda e-mail de confirmação, de "esqueci minha senha", os avisos do dia e os alertas do monitoramento.
- Decisão: tudo sai pela API da Resend, com remetente `@piggu.com.br` (`PIGGU_EMAIL_API_KEY` e `PIGGU_EMAIL_REMETENTE`).
- Alternativas: a Resend foi escolha do Claude, sem comparação registrada com outros serviços (Dudu, 26/10/2026).
- Consequências: o domínio precisa de SPF, DKIM e DMARC verificados na Resend. Em 19/10/2026 o DNS não tinha nenhum deles, e o Dudu disse em 26/10/2026 que os e-mails parecem não estar funcionando. Sem e-mail configurado, o identity escreve no log o link que mandaria.
- Onde ver: [e-mail do domínio](email-do-dominio.md), [implantação, seção 4](implantacao-producao.md#4-demais-variáveis)

## D-149: Cada família guarda até 1 GB de fotos
- Data: 30/10/2026
- Situação: Valendo
- Contexto: as fotos ficam no mesmo disco do Postgres e só tinham o teto de 5 MB por foto e 15 por minuto. Uma conta, ou um app num laço de reenvio, enchia o disco em horas e o banco parava de gravar para todas as famílias.
- Decisão: o media soma o `size_bytes` da família toda (as fotos privadas também) e recusa a foto que passa de 1 GB (`PIGGU_FOTOS_POR_FAMILIA_MB`), igual no grátis e no Premium. Escolha do Dudu em 30/10/2026.
- Alternativas: teto por plano (500 MB grátis, 5 GB Premium), que pede o plano no media.
- Consequências: a soma não trava a família; duas fotos ao mesmo tempo passam um pouco do teto.
- Onde ver: `AssetService.guardar`, `AssetRepository.bytesDaFamilia`

# Pagamentos e Premium

## D-038: O backend aplica os limites do Premium
- Data: 01/10/2026
- Situação: Valendo
- Contexto: esconder um botão no front não impede ninguém de chamar a API.
- Decisão: o backend recusa com 422 `PLANO_PREMIUM`, e o front só esconde e convida. O plano vai no token (claim `plano`). O núcleo (gastos, cofrinho, compras, relatório do mês) é grátis. Ver, apagar, exportar e desconectar são sempre grátis, porque Premium vencido nunca prende dado da pessoa.
- Alternativas: não registradas.
- Consequências: recurso pago novo precisa do teste no backend, não só no front. A divisão completa e o porquê de cada linha estão na tabela de planos.
- Onde ver: [planos Premium, "Divisão"](planos-premium.md#divisão)

## D-039: Premium da família inteira
- Data: 01/10/2026
- Situação: Substituída por D-040
- Contexto: o Premium nasceu como coisa da casa.
- Decisão: o titular assinava e todos da família usavam.
- Alternativas: não registradas.
- Consequências: as assinaturas que já existiam viraram individuais de quem pagou (migration `V18`).
- Onde ver: [planos Premium, "Preços"](planos-premium.md#preços)

## D-040: Três planos: individual, casal e família
- Data: 11/10/2026 (individual e família); 22/10/2026 (casal, [PR #57](https://github.com/Piggubr/cofrinho-app/pull/57))
- Situação: Valendo
- Contexto: decisão do Eduardo de cobrar diferente por quem usa.
- Decisão: individual libera só quem assinou; casal libera quem assinou e o parceiro; família libera até 5 pessoas, contando convites pendentes. Uma assinatura por casa. O tipo vem do preço na Stripe ou do produto da loja ("casal" ou "familia" no id).
- Alternativas: não registradas.
- Consequências: trocar de plano pelo Portal do Cliente funciona sem código novo. Sem os preços do casal na Stripe, o card some.
- Onde ver: [planos Premium, "Preços"](planos-premium.md#preços)

## D-041: Stripe no site, RevenueCat nas lojas
- Data: 01/10/2026 (Stripe); 09/10/2026 (RevenueCat)
- Situação: Valendo; a interface `ProvedorDePagamento` saiu (D-081)
- Contexto: Apple e Google exigem compra dentro do app para assinatura digital vendida no app.
- Decisão: no site, Stripe (Checkout e Portal do Cliente, API REST sem SDK) atrás da interface `ProvedorDePagamento`. Nas lojas, RevenueCat, que valida o recibo e avisa o backend por webhook. O preço do app é 15% maior por causa da taxa das lojas, e a tela web só mostra o preço do site.
- Alternativas: trocar de provedor é escrever outra implementação de `ProvedorDePagamento`.
- Consequências: a conta no RevenueCat ainda não foi criada. O preço do iPhone está em aberto (D-048).
- Onde ver: [planos Premium, "Como funciona"](planos-premium.md#como-funciona)

## D-042: Premium só muda pelo webhook assinado
- Data: 01/10/2026
- Situação: Valendo
- Contexto: voltar da página de pagamento não prova que a pessoa pagou.
- Decisão: o Premium só muda por webhook assinado (HMAC, tolerância de 5 minutos). Aviso antigo que chega depois de um mais novo é ignorado. O webhook do RevenueCat é idempotente pelo id do aviso.
- Alternativas: confiar na volta do Checkout.
- Consequências: sem o webhook configurado, ninguém vira Premium.
- Onde ver: [planos Premium, "Como funciona"](planos-premium.md#como-funciona)

## D-043: Cobrar pelo Open Finance sim, pela desconexão nunca
- Data: 01/10/2026
- Situação: Valendo
- Contexto: a Resolução Conjunta nº 1/2020 do Banco Central proíbe tarifa pelo compartilhamento de dados.
- Decisão: o Open Finance pode ser Premium, porque a resolução permite cobrar pela agregação. Desconectar o banco é sempre grátis e a qualquer momento (art. 15).
- Alternativas: não registradas.
- Consequências: é leitura da norma, não parecer jurídico; vale um advogado antes de cobrar. Falta desconectar sozinho o banco 30 dias depois do Premium vencer.
- Onde ver: [planos Premium, "Posso cobrar pelo Open Finance?"](planos-premium.md#posso-cobrar-pelo-open-finance)

## D-044: Sete dias de teste e sete de arrependimento
- Data: 01/10/2026 (teste); 09/10/2026 (arrependimento)
- Situação: Substituída por D-146 no prazo do teste; o arrependimento de 7 dias segue valendo
- Contexto: o Código de Defesa do Consumidor (art. 49) dá 7 dias de arrependimento.
- Decisão: 7 dias de teste grátis (`PIGGU_DIAS_DE_TESTE`), uma vez por conta. Nos 7 primeiros dias pagos, o botão "Cancelar e pedir reembolso" cancela e devolve pela Stripe. Cancelar é tão fácil quanto assinar.
- Alternativas: não registradas.
- Consequências: o teste fica marcado quando a Stripe avisa que começou.
- Onde ver: [planos Premium, "Falta antes de cobrar de verdade"](planos-premium.md#falta-antes-de-cobrar-de-verdade)

## D-045: Open Finance desligado por enquanto
- Data: 11/10/2026, antes da 1.0.0
- Situação: Valendo (com lembrete de reverter)
- Contexto: custo (resposta do Dudu em 26/10/2026). A Pluggy cobra por conexão (planos Premium, "Divisão").
- Decisão: `PIGGU_OPEN_FINANCE=false` por padrão: o card de bancos some, conexão nova é recusada e o recurso sai da lista do Premium.
- Alternativas: deixar ligado com a Pluggy configurada, como antes.
- Consequências: para voltar, `PIGGU_OPEN_FINANCE=true`, as variáveis `PLUGGY_*` e o perfil `open-finance`, sem mexer no código. Quando religar ainda não foi definido (veja as perguntas).
- Onde ver: [planos Premium, "Desligado por enquanto"](planos-premium.md#desligado-por-enquanto-lembrar-de-reverter)

## D-046: Leitor próprio de nota primeiro, Gemini de reserva
- Data: 01/10/2026 (branch `feature/leitor-nota-ocr`)
- Situação: Substituída por D-047
- Contexto: cada leitura pelo Gemini custa, e a foto sai do servidor.
- Decisão: o leitor próprio (Tesseract) lia primeiro, grátis até 10 por mês por família; o Gemini ficava de reserva no Premium.
- Alternativas: só o Gemini.
- Consequências: o código continua e volta com `PIGGU_LEITOR_PROPRIO=true`.
- Onde ver: [planos Premium, "Divisão"](planos-premium.md#divisão)

## D-047: Nota fiscal direto no Gemini
- Data: 11/10/2026 ([PR #11](https://github.com/Piggubr/cofrinho-app/pull/11))
- Situação: Valendo (com lembrete de reverter)
- Contexto: custo (resposta do Dudu em 26/10/2026). O Gemini foi a primeira opção de IA considerada, sem comparação com outros provedores.
- Decisão: `PIGGU_LEITOR_PROPRIO=false` por padrão: toda foto vai ao Gemini, com o mesmo consentimento, 10 por mês por família no grátis e sem limite no Premium.
- Alternativas: o leitor próprio de D-046.
- Consequências: ao religar o leitor próprio, volte também o texto do aviso de privacidade ("Foto da nota fiscal" e Google Gemini).
- Onde ver: [planos Premium, "Desligado por enquanto"](planos-premium.md#desligado-por-enquanto-lembrar-de-reverter)

## D-048: Preço do Premium no iPhone
- Data: 25/10/2026
- Situação: Em aberto
- Contexto: a Apple fica com 15% a 30% da assinatura vendida no app. A tabela atual põe o preço do app 15% acima do site (D-041).
- Decisão: ainda não tomada.
- Alternativas: manter os +15%, subir mais, ou outro modelo.
- Consequências: precisa estar decidido antes de publicar o app nativo com StoreKit.
- Onde ver: [planos Premium, "Preços"](planos-premium.md#preços)

## D-078: Quem paga o Premium não muda de família com ele valendo
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: o aviso da Stripe vale para a família atual de quem assinou. Quem aceitava convite levava a renovação para a família nova, trocava o plano dela e tirava do titular dela o direito ao reembolso.
- Decisão: quem é o assinante de um Premium que ainda vale não aceita convite (409, `ASSINATURA_ATIVA`). Aviso de fim de outra assinatura não derruba o plano de quem paga agora.
- Alternativas: deixar entrar e mover a assinatura; o identity não sabe se a assinatura foi cancelada e só vale até o fim do período.
- Consequências: quem cancelou o anual espera o fim do período para entrar em outra família.
- Onde ver: `FamiliaService.aceitarConvite`, `Household.aplicarAssinatura`

## D-079: Cartão recusado dá 7 dias de Premium
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: em `past_due` a Stripe já moveu `current_period_end` para o fim do período que não foi pago; o anual recusado ganhava até um ano.
- Decisão: em `past_due`, o Premium vale até `current_period_start` mais 7 dias de carência.
- Alternativas: confiar só na régua de cobrança do painel da Stripe.
- Consequências: se a Stripe conseguir cobrar depois dos 7 dias, o aviso de `active` devolve o Premium.
- Onde ver: `StripePagamentos`

## D-081: Stripe e RevenueCat sem interface
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: `ProvedorDePagamento` e `LojaDeApps` tinham uma implementação cada, e os testes já mockavam pelo Mockito.
- Decisão: o código usa `StripePagamentos` e `RevenueCatLoja` direto. A interface volta quando houver um segundo provedor.
- Alternativas: manter as interfaces "para depois" (D-041).
- Consequências: trocar de provedor é extrair a interface antes; o resto de D-041 continua valendo.
- Onde ver: `backend/piggu-identity/.../billing/`

## D-143: Premium que vale só muda pela mesma origem e pelo mesmo assinante
- Data: 30/10/2026
- Situação: Valendo
- Contexto: a regra "Premium de outra origem segue valendo" só existia para as lojas. Um aviso da Stripe (o fim de uma assinatura antiga, ou uma cobrança que entrou depois) derrubava ou tomava um Premium pago na Apple ou no Google. E dois avisos da Stripe ao mesmo tempo (created e updated no mesmo segundo) corriam: o último a gravar ganhava, mesmo sendo o mais velho.
- Decisão: enquanto o Premium vale, `Household.aplicarAssinatura` só aceita aviso da mesma origem e do mesmo assinante, venha de onde vier. Os avisos de pagamento travam a linha da casa (`HouseholdRepository.travar`) e, no empate de horário, não encurtam o Premium.
- Alternativas: repetir a guarda no caminho da Stripe; `@Version` na casa, que transforma a corrida em erro e depende do reenvio.
- Consequências: quem paga em dois lugares ao mesmo tempo continua cobrado nos dois; vale o primeiro até vencer. Generaliza D-078.
- Onde ver: `Household.aplicarAssinatura`, `AssinaturaService`, `PlanoFamiliaTest`

## D-145: RevenueCat sai do backend
- Data: 30/10/2026
- Situação: Valendo
- Contexto: a compra nos apps passou a ir direto à Apple (D-094) e ao Google (D-132, D-133). O caminho do RevenueCat nunca foi configurado e gravava o Premium sem a guarda de D-143.
- Decisão: saem `RevenueCatLoja`, a rota `POST /api/billing/stores/{loja}/purchases` e `REVENUECAT_WEBHOOK_SECRET`. O plano do produto passa a sair de `TipoDePlano.doProduto`.
- Alternativas: manter o caminho desligado, com a guarda.
- Consequências: nenhum app chama a rota. A tabela `billing_events` continua, para os avisos da Stripe e da Apple. D-081 fica só com a Stripe.
- Onde ver: `docs/api/identity.yaml`, `TipoDePlano`

## D-146: Catorze dias de teste grátis
- Data: 30/10/2026
- Situação: Valendo
- Contexto: D-044 dizia 7 dias de teste, mas o servidor dava 14 desde o commit 26c7aad9 e a tela do Premium já mostrava "14 dias grátis". O Dudu confirmou os 14 em 30/10/2026.
- Decisão: 14 dias de teste grátis (`PIGGU_DIAS_DE_TESTE`), uma vez por conta. O arrependimento continua em 7 dias da primeira cobrança (D-044).
- Alternativas: voltar o servidor para 7.
- Consequências: os documentos falam em 14 dias.
- Onde ver: `application.yml` do identity, [planos Premium](planos-premium.md)

# Apps (site, iOS e Android)

## D-049: Site em Angular, com telas sob demanda
- Data: 14/09/2026
- Situação: Valendo
- Contexto: o app original entregava tudo num `index.html` de 678 linhas, e o navegador baixava todas as abas mesmo abrindo uma só.
- Decisão: Angular 22 com componentes standalone, signals e uma rota carregada sob demanda por tela. O guard é conveniência; quem decide o acesso é o backend, que recusa com 403.
- Alternativas: outros frameworks. Angular foi escolhido por ser a tecnologia que o Dudu conhece (resposta de 26/10/2026).
- Consequências: tela nova entra como rota sob demanda em `app.routes.ts`.
- Onde ver: [frontend/README.md, "Telas"](../frontend/README.md#telas)

## D-050: Só o login conhece os tokens; uma renovação por vez
- Data: 14/09/2026
- Situação: Valendo
- Contexto: o refresh é trocado a cada uso (D-012), então duas renovações em paralelo invalidam uma à outra e derrubam a sessão.
- Decisão: só o `AuthService` e o `authInterceptor` sabem dos tokens. Num 401, o interceptor renova e repete a chamada uma vez, e chamadas simultâneas dividem a mesma renovação (`shareReplay`).
- Alternativas: cada tela cuidar do token.
- Consequências: o `auth.interceptor.spec.ts` protege esse caso. O app nativo precisa da mesma regra.
- Onde ver: [Dois tokens, escondidos do resto do app](../frontend/README.md#dois-tokens-escondidos-do-resto-do-app)

## D-051: Textos em português do Brasil, prontos para tradução
- Data: 09/10/2026
- Situação: Valendo
- Contexto: o público é brasileiro (D-020), mas uma tradução futura não deveria exigir mexer em cada tela.
- Decisão: o idioma de origem é `pt-BR`. Todo texto leva `i18n` no template ou `$localize` no TypeScript, e `npm run i18n` extrai o catálogo.
- Alternativas: traduzir agora.
- Consequências: texto novo já entra em português do Brasil e marcado. `scripts/conferir-acentos.sh` pega acento quebrado.
- Onde ver: [Textos e tradução](../frontend/README.md#textos-e-tradução)

## D-052: Lista de compras risca antes da resposta
- Data: 14/09/2026
- Situação: Valendo
- Contexto: a lista é mais usada de pé, no supermercado, muitas vezes com sinal ruim.
- Decisão: riscar um item muda a tela na hora e desfaz se o servidor recusar.
- Alternativas: esperar a resposta, o que deixaria a tela lenta.
- Consequências: a mesma ideia vale para o gasto lançado sem sinal, que fica numa fila no aparelho.
- Onde ver: [Lista de compras marca antes de confirmar](../frontend/README.md#lista-de-compras-marca-antes-de-confirmar)

## D-053: Apps em Capacitor abrindo o site no ar
- Data: 17/10/2026 ([PR #39](https://github.com/Piggubr/cofrinho-app/pull/39))
- Situação: Substituída por D-181
- Contexto: ter app nas lojas sem manter outro código.
- Decisão: o app de produção (Capacitor 8, `appId br.com.piggu.app`) abre `https://piggu.com.br` dentro do WebView (`server.url`) e acompanha cada deploy sem binário novo. A demo empacota o site com dados de exemplo.
- Alternativas: empacotar o site dentro do app, o que pediria um binário novo a cada mudança.
- Consequências: o que só o navegador do sistema faz (login do Google) precisa de caminho próprio (D-027).
- Onde ver: o histórico do Git antes de D-181 (`frontend/capacitor.config.ts`, `docs/app-ios-demo.md`)

## D-054: Barra de abas nativa com Liquid Glass no Capacitor
- Data: 10/10/2026 ([PR #5](https://github.com/Piggubr/cofrinho-app/pull/5))
- Situação: Substituída por D-181
- Contexto: o Liquid Glass do iOS 26 não existe em HTML.
- Decisão: no iOS, a barra de baixo é um `UITabBar` nativo (plugin `AbasNativasPlugin`), e o resto continua sendo o Angular no WebView. No iOS 26 ela ganha o Liquid Glass sozinha.
- Alternativas: só o vidro em CSS, que continua no navegador.
- Consequências: o Swift foi escrito sem Xcode; altura e espaçamento precisam ser conferidos no aparelho.
- Onde ver: o histórico do Git antes de D-181 (`frontend/ios/LIQUID-GLASS-NATIVO.md`)

## D-055: iOS reescrito em SwiftUI
- Data: 25/10/2026
- Situação: Valendo
- Contexto: o próximo grande passo é ter apps nativos, mantendo o backend.
- Decisão: SwiftUI puro, mínimo iOS 17. Liquid Glass no iOS 26 e 27, e os materiais translúcidos do sistema no 17 e 18. Só SDKs da Apple, mais o login do Google. `@Observable`, async/await e SwiftData para o cache.
- Alternativas: continuar no Capacitor (D-053).
- Consequências: as regras de cada etapa ficam em `ios-nativo/AGENTS.md` (antes `CLAUDE.md`), criado na etapa 0 do plano.
- Onde ver: plano do iOS nativo (documento do projeto, fora do repositório), `ios-nativo/` quando existir

## D-056: Android reescrito em Kotlin, com Material 3
- Data: 25/10/2026
- Situação: Valendo
- Contexto: o mesmo de D-055, no Android.
- Decisão: Kotlin com Material 3 (Material You e Expressive), com o rosa do Piggu. Mínimo API 26 (Android 8.0), que cobre cerca de 96% dos aparelhos.
- Alternativas: continuar no Capacitor (D-053).
- Consequências: o Capacitor do Android fica até o Kotlin ficar pronto (D-057). Conta pessoal nova no Google Play exige um teste fechado de 12 pessoas por 14 dias.
- Onde ver: plano do Android nativo (documento do projeto, fora do repositório)

## D-057: Nativo entra como versão 2.0.0 no mesmo app das lojas
- Data: 25/10/2026
- Situação: Substituída em parte por D-181 (o Capacitor saiu antes do prazo)
- Contexto: quem já instalou o app não deveria ter que baixar outro.
- Decisão: o nativo é a versão 2.0.0 do mesmo app, com o mesmo Bundle ID `br.com.piggu.app`. O Capacitor sai do iOS um mês depois de o 2.0.0 estar na loja sem problemas. O Capacitor do Android fica até o Kotlin ficar pronto.
- Alternativas: um app novo nas lojas.
- Consequências: por um tempo, versões velhas e novas falam com a mesma API (D-059).
- Onde ver: plano do app nativo (documento do projeto, fora do repositório)

## D-058: Tokens no app nativo
- Data: 25/10/2026
- Situação: Valendo
- Contexto: o app nativo não tem o cookie HttpOnly do navegador (D-014).
- Decisão: o access token fica só na memória e o refresh vai para o Keychain (iOS) ou o Keystore (Android). Para apps nativos, o backend devolve o refresh no corpo da resposta.
- Alternativas: o cookie do site.
- Consequências: na `develop` de hoje, `/api/auth/refresh` só lê o cookie; a etapa 1 do plano iOS implementa a resposta para o nativo no identity, que serve aos dois apps. Feito em 26/10/2026 (D-072).
- Onde ver: `backend/piggu-identity/.../api/AuthController.java`, plano do iOS nativo

## D-059: A API só acrescenta campos
- Data: 25/10/2026
- Situação: Valendo
- Contexto: app instalado não atualiza junto com o servidor (D-057).
- Decisão: a API nunca remove nem renomeia campos, só acrescenta. Um aviso de "atualize o app" aparece quando a versão instalada for velha demais.
- Alternativas: não registradas.
- Consequências: mudança que precisaria tirar um campo vira um campo novo, e o antigo continua. É a regra de D-030 aplicada à API. O contrato fica em `docs/API_SPEC.md`.
- Onde ver: `docs/API_SPEC.md`

## D-060: Features novas no site durante a migração
- Data: 25/10/2026
- Situação: Em aberto
- Contexto: enquanto o iOS e o Android nativos são escritos, toda feature nova no site também teria que ir para os dois apps.
- Decisão: ainda não tomada.
- Alternativas: congelar features novas no site durante a migração, ou fazer só no site e anotar para o nativo.
- Consequências: até decidir, toda feature nova no site deve ser anotada para o nativo.
- Onde ver: este registro

## D-075: Só sessão recusada encerra a sessão; só dado inválido tira gasto da fila
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: qualquer erro da chamada repetida depois de renovar deslogava a pessoa, e a fila sem sinal apagava os gastos guardados quando a sessão tinha acabado (401).
- Decisão: no front, a sessão só acaba quando a renovação volta 401 ou 403; sem sinal, servidor fora ou 429 só repassam o erro. A fila só descarta gasto que volta 400 ou 422; qualquer outra falha para a fila e guarda o resto. Ao abrir o app com a renovação recusada, o perfil guardado e as listas do service worker saem; sem sinal, ficam.
- Alternativas: não registradas.
- Consequências: gastos de quem saiu continuam guardados no aparelho até essa pessoa entrar de novo.
- Onde ver: `auth.interceptor.ts`, `fila-de-gastos.ts`

## D-076: O campo de valor do site lê igual ao app nativo
- Data: 26/10/2026 ([PR #89](https://github.com/Piggubr/cofrinho-app/pull/89))
- Situação: Valendo
- Contexto: "0.500" virava R$ 500 no site e era recusado no iPhone; o arredondamento em ponto flutuante dava "1,005" → 1,00 e "10,005" → 10,01.
- Decisão: `lerValor` segue as regras do `Formatos.lerValor` do app nativo: grupos de milhar com três dígitos e sem "0" na frente, no máximo dois decimais, sem sinal de menos. Fora disso, o campo fica vazio.
- Alternativas: arredondar no texto e aceitar mais casas.
- Consequências: valor negativo não entra mais pelo campo; nenhuma tela usava.
- Onde ver: `campo-de-valor.ts`, `ios-nativo/Piggu/Core/Formatos/Formatos.swift`

## D-071: Chiclete como cor padrão e Porquinho Neon como ícone
- Data: 20/10/2026 ([PR #42](https://github.com/Piggubr/cofrinho-app/pull/42))
- Situação: Valendo
- Contexto: o app abria no Rosa Piggu, em tons pastel.
- Decisão: o app abre no Chiclete, um rosa-choque, e o ícone padrão é o Porquinho Neon. Segundo o Dudu (26/10/2026), é uma cor mais chamativa, que pega mais as pessoas.
- Alternativas: o Rosa Piggu e o ícone Clássico continuam disponíveis e grátis.
- Consequências: quem não escolheu cor vê o Chiclete; quem tinha escolhido Rosa continua no Rosa.
- Onde ver: [PR #42](https://github.com/Piggubr/cofrinho-app/pull/42)

## D-072: Refresh no corpo só para quem pede, e Apple pelo e-mail
- Data: 26/10/2026
- Situação: Valendo
- Contexto: etapa 1 do plano iOS. O app nativo não tem o cookie do site (D-058), e o site não pode passar a ver o refresh (D-014).
- Decisão: o login (`/api/auth/google`, `/entrar` e `/apple`) com `refreshNoCorpo: true` devolve `refreshToken` no corpo e não põe cookie. `/api/auth/refresh`, `/logout` e `/me/senha` aceitam `refreshToken` no corpo; renovar pelo corpo devolve o novo no corpo. O refresh que chegou pelo cookie nunca volta no corpo, peça o cliente o que pedir: um XSS no site consegue renovar, mas não leva o refresh. Entrar com Apple confere o identity token contra o JWKS da Apple (emissor, Bundle ID, validade, e-mail verificado e o nonce, que é o SHA-256 do valor que o app manda) e acha a conta pelo e-mail, como o Google. Sem `APPLE_CLIENT_IDS` a rota responde 501.
- Alternativas: um cabeçalho `X-Piggu-Cliente: nativo`, que pediria abrir o CORS do gateway e que o próprio site poderia mandar. Guardar o `sub` da Apple numa coluna nova, que fica para quando o e-mail não bastar.
- Consequências: quem escolhe "Ocultar meu e-mail" na Apple recebe um e-mail de retransmissão (`privaterelay.appleid.com`) e ganha uma conta separada da que tem pelo Google. A revogação do token na Apple ao apagar a conta veio na D-142, que a App Store exige: precisa da chave do Sign in with Apple e entra antes da revisão.
- Onde ver: `backend/piggu-identity/.../api/AuthController.java`, `.../apple/AppleIdTokenVerifier.java`, [API_SPEC, "Entrar e manter a sessão"](API_SPEC.md#entrar-e-manter-a-sessão)

## D-083: Termos e Aviso do app nativo copiados do site pelo CI
- Data: 26/10/2026
- Situação: Valendo
- Contexto: etapa 3 do plano iOS. O app nativo mostra os Termos de Uso e o Aviso de Privacidade em telas próprias, com o mesmo texto do site, e o aceite grava a versão (`VERSAO_DO_AVISO`). Duas cópias escritas à mão acabariam diferentes.
- Decisão: o texto do site (`features/legal/*.html` e a versão de `aviso.ts`) é a fonte. `ios-nativo/scripts/textos-legais.py` gera `ios-nativo/Piggu/Recursos/Termos.md` e `Privacidade.md`, e o CI do iOS falha se eles ficarem diferentes do HTML. A versão no Swift (`Conta.versaoDosTermos`) é conferida contra o texto nos testes.
- Alternativas: abrir o site numa web view, que não abre sem internet e fica fora do visual do app, ou guardar os textos no String Catalog, onde cada parágrafo vira uma chave solta.
- Consequências: mudou o texto no site, roda o script e faz o commit no mesmo PR. O Android vai precisar do mesmo script.
- Onde ver: `ios-nativo/scripts/textos-legais.py`, `ios-nativo/Piggu/Telas/Entrada/TextoLegalView.swift`, `.github/workflows/ios-nativo.yml`

## D-084: Google no app nativo com o ID do site no `aud`
- Data: 26/10/2026
- Situação: Valendo
- Contexto: etapa 3 do plano iOS. O login do Google no app usa um ID OAuth do tipo iOS, e o backend só aceita ID tokens cuja audiência esteja em `GOOGLE_CLIENT_ID`. Pôr os dois IDs nessa variável, separados por vírgula, não funciona: o `application.yml` a lê como um item só da lista, e o login do site pararia.
- Decisão: o app abre o login com o ID do iOS e pede o token para o ID do site (`GIDServerClientID`), então o `aud` é o que o backend já aceita e o servidor não muda. Os dois IDs ficam em `ios-nativo/Config/Piggu.xcconfig`, no Git: são públicos e vão dentro do app. O site publica o `apple-app-site-association` com o Team `H766LA27ZJ` para os links de confirmar e-mail e de redefinir senha abrirem o app.
- Alternativas: aceitar uma lista de IDs no backend, que mexe no servidor sem necessidade; guardar o ID do iOS fora do Git, que só escondia o botão nos builds sem o arquivo.
- Consequências: trocar o ID do site exige trocar também o `GOOGLE_SERVER_CLIENT_ID` do app. O ID do iOS precisa estar no mesmo projeto do Google Cloud que o do site.
- Onde ver: `ios-nativo/Config/Piggu.xcconfig`, `ios-nativo/Piggu/Core/Auth/EntradaComGoogle.swift`, `frontend/public/.well-known/apple-app-site-association`, `deploy/Caddyfile`

## D-090: Etapa 4 do iOS: o que ainda não é nativo abre no site
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa 4 do plano iOS (Painel, Gastos e Receitas com paridade com o site). Os cartões do Painel e os formulários levam a telas que só chegam ao app nas etapas 5 a 7 (orçamentos, contas do mês, cartões e bancos, metas, Girls Math, calendário, Premium), e duas funções dependem de algo que o app ainda não tem: a leitura de nota por foto (etapa 7) e o widget da Pluggy para conectar banco.
- Decisão: esses atalhos abrem a página do `piggu.com.br` no navegador, com um ícone de "abre fora"; o resto da tela é nativo. A importação de extrato (nativa desde a D-140) e a leitura de nota ficam fora do app por enquanto. Os gráficos do Painel usam o Swift Charts (SDK da Apple). A ordem do Painel fica no aparelho na mesma chave e no mesmo JSON do site (`piggu_painel_<id>`); no iOS 27 os cartões se arrastam no próprio Painel (`reorderable`), antes pela tela de personalizar (`List` com `onMove`). Gasto lançado sem internet vai para uma fila no SwiftData, com o mesmo `idDoEnvio` no reenvio, e a fila não é apagada ao sair da conta: só a pessoa que lançou envia, quando entrar de novo.
- Alternativas: esconder os atalhos até a etapa certa, que deixaria cartões sem saída; abrir o site numa web view, que pede login de novo dentro dela.
- Consequências: cada etapa seguinte troca o link do site pela tela nativa. Os links ficam em `LinkDoSite`, fáceis de achar.
- Onde ver: `ios-nativo/Piggu/Telas/Componentes/Componentes.swift` (`LinkDoSite`), `ios-nativo/Piggu/Core/Painel/PainelOrganizado.swift`, `ios-nativo/Piggu/Core/Offline/FilaDeGastos.swift`

## D-091: Conectar banco no app nativo pela página do site, num ASWebAuthenticationSession
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa 5 do plano iOS. O site conecta bancos pelo widget da Pluggy, que só existe em JavaScript e avisa o banco conectado por callback, sem redirecionar. O app nativo não pode abrir um WebView para isso (a pessoa digita a senha do banco), e a Pluggy não tem uma página hospedada que devolva o item por redirecionamento (o `oauthRedirectUri` dela só cobre a volta do OAuth do banco dentro do widget).
- Decisão: o site ganha a página pública `/conectar-banco`. O app pede o token em `POST /api/banking/connect-token` (com a autorização, como o site), abre `https://piggu.com.br/conectar-banco#token=...` num `ASWebAuthenticationSession` efêmero e espera `piggu://banco-conectado?item=...` (ou `?fechou=1`, `?erro=...`). A página não tem sessão nem chama a API: lê o token do fragmento (que não vai ao servidor nem aos logs), tira ele do histórico, abre o widget com o mesmo `PluggyConnectService` do site e redireciona com o resultado. O app registra o item em `POST /api/banking/items`.
- Alternativas: o SDK nativo da Pluggy, que é uma biblioteca nova (o app só usa os SDKs da Apple e o Google Sign-In, D-055) e por dentro é um WebView; um WebView próprio, proibido pelo plano.
- Consequências: o backend não muda e o CSP do site já permite o script e os frames da Pluggy. Bancos que fazem OAuth dentro do widget abrem a página do banco a partir do navegador do sistema; vale testar com um banco de verdade antes do TestFlight.
- Onde ver: `frontend/src/app/features/conectar-banco/`, `frontend/src/app/core/banking/pluggy-connect.service.ts`, `ios-nativo/Piggu/Core/Bancos/OpenFinance.swift`

## D-092: Etapa 6 do iOS: Mais nos grupos do site, módulos no Perfil e ícone escolhido à parte da cor
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa 6 do plano iOS (metas, Girls Math, Planejar, Prêmios, Família e Perfil). O site não tem tela para ligar e desligar os módulos de estilo de vida (só a rota `PUT /auth/me/modules`), troca o ícone do app num seletor próprio, separado da cor, e Compras, Lugares, Filmes e Fotos ainda não estão em nenhuma etapa do plano.
- Decisão: o Mais segue os grupos e a ordem do menu do site (Planejar, Contas, Estilo de vida, Conta), com o Perfil no topo e o Premium só para o titular. O Perfil ganha "Telas do menu", com os seis módulos, e o Mais esconde o que estiver desligado (ausente liga todos, como no site). O ícone do app tem o seu seletor, como no site, com os mesmos 12 ícones do app Capacitor (`AppIcon-<id>` e `setAlternateIconName`); ele não muda sozinho com a cor, porque o iOS mostra um aviso a cada troca. Compras, Lugares, Filmes e Fotos abrem no site (D-090). Quem é membro vê as mesmas abas e telas, sem o Premium, e na Família a lista com "Sair da família", como no site.
- Alternativas: trocar o ícone junto com a cor, que mostraria o aviso do sistema a cada troca de cor e não cobre os ícones que não têm cor (Clássico, P de Piggu, Silhueta, Namorados).
- Consequências: o site pode ganhar a mesma tela de módulos depois; o app já usa o campo `preferencias.modulos`.
- Onde ver: `ios-nativo/Piggu/Telas/MaisView.swift`, `ios-nativo/Piggu/Telas/Conta/PerfilView.swift`, `ios-nativo/Piggu/Core/Design/IconeDoApp.swift`

## D-093: Etapa 7 do iOS: widgets pelo App Group, Siri com a sessão do app e push que abre o Painel
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa 7 do plano iOS (Compras, Lugares, Filmes e Fotos, widgets, Siri, Face ID, notificações, TipKit, leitura da nota e Spotlight). Os widgets rodam fora do app, sem sessão; o push do backend é o resumo do dia (fatura, orçamento, contas) e não diz a tela; o tour do site tem uma dica do assistente, que o app ainda não tem.
- Decisão: um alvo novo, `PigguWidgetsExtension`, lê só um resumo do mês (gasto, limite, a próxima meta, a cor) que o app grava no App Group `group.br.com.piggu.app` ao abrir, ao voltar e depois de lançar, e recarrega com `WidgetCenter.reloadAllTimelines()`; nada de token, e-mail ou lista de gastos, e o resumo some ao sair da conta. O "Lançar gasto" (Siri, Atalhos e o controle da Central de Controle) é o `LancarGastoIntent` do app Capacitor, compartilhado com o widget, e abre a folha nativa. "Quanto gastei este mês" responde em voz sem abrir o app, com a sessão do próprio app (o refresh no cookie ou no Keychain) e, sem rede, com o último resumo e a hora dele. Tocar numa notificação abre o Painel ("Para ficar de olho"), ou a tela de uma chave `rota` se o backend mandar no futuro. A permissão de notificação é pedida ao ligar "Notificação neste iPhone" no Perfil, como no site. O tour vira dicas do TipKit perto do que explicam, sem a do assistente. A leitura da nota usa o `DataScannerViewController` e só preenche total e data quando acha uma linha de total; senão a pessoa digita. Os gastos do mês vão para o Spotlight e saem ao sair da conta.
- Alternativas: o widget chamar a API com um token guardado no App Group, que deixaria uma credencial fora do Keychain e de qualquer controle de sessão; pedir a permissão de notificação ao abrir o app, que o site não faz e que a Apple desaconselha.
- Consequências: para o TestFlight, o App Group, o alvo do widget (`br.com.piggu.app.PigguWidgets`) e o Push Notifications precisam estar no App ID; a assinatura automática do Xcode registra. O backend pode mandar `rota` no push quando quiser abrir uma tela específica.
- Onde ver: `ios-nativo/PigguWidgets/`, `ios-nativo/Compartilhado/`, `ios-nativo/Piggu/Core/Sistema/`

## D-094: Premium no iPhone pela compra da Apple, conferida no backend com a biblioteca da Apple
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa 8 do plano iOS. No site o Premium é vendido pela Stripe; no app, assinatura digital tem que ser pela compra da Apple. O backend já recebia compras das lojas pelo RevenueCat (`/api/billing/stores/{loja}/purchases`), que nunca chegou a ser configurado. No Brasil, desde 18/06/2026 (iOS 26.5), a Apple deixa pôr um link para pagar fora do app, mas com o entitlement de compra externa, a folha de aviso, a compra da Apple sempre ao lado e comissão de 15% (10% depois do primeiro ano da assinatura) sobre o que for vendido até 7 dias depois do toque.
- Decisão: o app usa o StoreKit 2 (`SubscriptionStoreView`) com dois produtos individuais, `br.com.piggu.premium.mensal` e `br.com.piggu.premium.anual`, no grupo "Piggu Premium". A compra leva o id da conta Piggu como `appAccountToken`, e o app manda a transação assinada a `POST /api/billing/app-store/transactions` antes de finalizá-la. As App Store Server Notifications V2 chegam em `POST /api/billing/webhooks/app-store`. Os dois conferem o JWS com a `app-store-server-library` oficial (5.2.0, sem o cliente HTTP) contra a Apple Root CA - G3 e gravam no mesmo plano da casa que a Stripe atualiza, com origem `APP_STORE`. A compra só vale para a conta do `appAccountToken` (409 `OUTRA_CONTA`). Premium vigente de outra origem (o site) não é trocado nem derrubado por aviso da Apple. O sandbox é aceito também em produção, porque a revisão da Apple compra no sandbox; o ambiente do Xcode, só fora da produção. Quem já é Premium, pelo site ou por outra pessoa da casa, vê o plano e não vê a loja. Os links do app para `/plano` no site viraram a tela nativa. O app não oferece o Stripe por enquanto.
- Alternativas: o RevenueCat (mais um operador de dados e uma conta paga para o que a biblioteca da Apple faz); conferir só no aparelho (qualquer um forjaria o Premium no backend); oferecer o Stripe no iPhone pelo link externo do Brasil (dá para fazer, mas exige o entitlement, a compra da Apple igualmente visível, relatório mensal pela External Purchase Server API e comissão de 15%, então o ganho sobre os 26% da compra da Apple é pequeno perto do trabalho; fica para depois).
- Consequências (Casal e Família entraram no iPhone pela D-198): no App Store Connect falta criar o grupo, os produtos e os preços, e apontar as notificações V2 para a URL acima (produção e sandbox). O servidor precisa de `APP_STORE_APP_APPLE_ID` para aceitar compras de produção. Casal e família continuam só no site. O RevenueCat segue para o Android.
- Onde ver: `backend/piggu-identity/src/main/java/com/piggu/identity/billing/AppStoreLoja.java`, `ios-nativo/Piggu/Core/Loja/LojaDaApple.swift`, `ios-nativo/Piggu/Telas/Conta/PremiumView.swift`, `ios-nativo/PigguTests/Piggu.storekit`

## D-136: Android nativo compila com o SDK 37 e mira o 36
- Data: 27/10/2026
- Situação: Valendo
- Contexto: o plano da etapa A0 pedia compileSdk 36 e as bibliotecas estáveis mais novas. O Compose BOM 2026.09.00 (Material 3 1.4) e o Navigation 3 1.2.0 só aceitam compilar com o SDK 37 ou mais novo.
- Decisão: `compileSdk = 37` e `targetSdk = 36`. O compileSdk só muda as APIs que o código enxerga ao compilar; o comportamento no aparelho segue o targetSdk. As cores do tema saem do Material Color Utilities (esquema Vibrant) a partir da `--primaria` de cada tema do site, com a primária e o texto sobre ela iguais aos do site (`core/designsystem/gerar-cores.mjs`).
- Alternativas: voltar para bibliotecas mais velhas que ainda compilam com o 36, ficando sem o Material 3 1.4 e o Navigation 3 estável mais novo.
- Consequências: o build precisa da plataforma `android-37.0` do SDK, que o Gradle baixa sozinho. Subir o targetSdk para 37 é uma decisão à parte, com teste das mudanças de comportamento.
- Onde ver: `android-nativo/app/build.gradle.kts`, `android-nativo/gradle/libs.versions.toml`

## D-138: Etapa A2 do Android: o que ainda não é nativo abre no site num Custom Tab
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A2 do plano Android (fundação e moldura). As telas chegam nas etapas A3 a A7, mas o menu, os links e o + já precisam levar a algum lugar. O iOS resolveu o mesmo com o navegador (D-090 de lá).
- Decisão: cada rota de `app.routes.ts` vira uma rota tipada (`Tela`, Navigation 3) com a flag `nativa`. A que ainda não é nativa abre a página do `piggu.com.br` num Custom Tab, com o ícone de "abre fora"; as quatro abas mostram o aviso com "Abrir no site", e o + abre a folha com Lançar gasto (`/gastos?rapido=1&valor=`) e Lançar receita no site. A busca e o assistente ficam no topo e avisam que chegam na A4. Os App Links de `https://piggu.com.br` cobrem só as telas nativas (hoje as quatro abas): uma tela que abre no site num Custom Tab voltaria para o app. O Mais segue os grupos do site com o Perfil no topo; no tablet, o trilho (largura média) e a gaveta fixa com os grupos (tela larga). Os módulos de estilo de vida seguem a D-092 do iOS: ausente liga todos, e a lista (até vazia) esconde o que não está nela; o `shell.ts` do site ainda mostra todos.
- Alternativas: esconder o que não é nativo, que deixaria o menu pela metade; WebView, que pede login de novo e fica fora do visual.
- Consequências: a página do site no Custom Tab pede login (o app não passa a sessão). Cada etapa troca o link pela tela, acrescenta o caminho no `intent-filter` dos App Links e muda `nativa`. O `assetlinks.json` precisa estar publicado no site para os App Links abrirem o app.
- Onde ver: `android-nativo/app/src/main/kotlin/br/com/piggu/app/navegacao/`, `android-nativo/app/src/main/kotlin/br/com/piggu/app/moldura/`, `android-nativo/core/ui/.../Site.kt`

## D-100: Sessão do Android: refresh cifrado pelo Keystore e uma renovação por vez
- Data: 28/10/2026
- Situação: Valendo
- Contexto: o app Android entra com `refreshNoCorpo: true` (D-072) e precisa guardar o refresh sem o Keychain do iOS. O backend troca o refresh a cada uso, então duas renovações ao mesmo tempo derrubam a sessão.
- Decisão: o access token fica só na memória. Com "Continuar conectado", o refresh vai para o DataStore cifrado com AES-GCM numa chave do Android Keystore, junto com o perfil; sem, fica só na memória. Refresh que não decifra vale como sessão nenhuma. O `Authenticator` do OkHttp renova no 401 uma única vez por chamada, com um `Mutex`: quem chega durante a renovação espera e usa o token novo. A renovação é uma chamada síncrona na thread de quem esperava, fora da fila do OkHttp, que tem 5 chamadas por servidor e ficaria cheia das que esperam por ela. Só a renovação recusada com 401 ou 403 encerra a sessão (D-075); com o perfil guardado, o app abre logado na hora e renova por trás (D-095 do iOS). Sair manda o refresh para `/api/auth/logout` e apaga o cofre e o cache.
- Alternativas: EncryptedSharedPreferences, que o Google descontinuou; renovar pela chamada `suspend` do Retrofit, que travava com 5 chamadas simultâneas (teste em `SessaoTest`).
- Consequências: a fila de gastos, o resumo dos widgets e a conversa do assistente ainda não existem; quem os trouxer apaga ao sair. A chave do Keystore não vai para o backup (o backup do app está desligado).
- Onde ver: `android-nativo/core/data/.../Sessao.kt`, `AutenticacaoDaSessao.kt`, `android-nativo/core/datastore/`

## D-101: Contrato da API no Android: datas em texto, números em BigDecimal e enum desconhecido
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A2. O app copia `models.ts` e os `docs/api/*.yaml` com kotlinx.serialization e precisa sobreviver a campos e valores novos da API (D-059).
- Decisão: datas ficam em `String`, como no site e no iOS. Todo `number` do contrato vira `BigDecimal` (também registrado como serializador contextual, para respostas que são só um mapa de números), e todo enum tem `DESCONHECIDO`, também dentro de listas. Os serviços lançam só `ErroDaApi` (sem internet, resposta fora do contrato ou o erro do servidor), e as mensagens seguem `mensagem-de-erro.ts`. O app manda `User-Agent: Piggu-Android/<versão>`, e um 426 com `ATUALIZE_O_APP` abre a tela de atualizar com a ficha do Play, antes do backend mandar esse código. A variante demo põe a API falsa (`ApiDaDemo`, porte de `api-da-demo.ts`) como o último interceptador do OkHttp.
- Alternativas: `java.time` nos modelos, que quebraria com uma variação do formato que o servidor mande; `Double` para dinheiro.
- Consequências: o `ContratoTest` confere os nomes dos campos contra os yaml, e o `DemoContraModelosTest` lê toda resposta da demo com os modelos. Uma tela que precise da data a converte onde usa.
- Onde ver: `android-nativo/core/model/`, `android-nativo/core/network/`, `android-nativo/core/testing/`

## D-102: Visual do Android: 13 cores, cor no aparelho e Material Symbols
- Data: 28/10/2026
- Situação: Valendo
- Contexto: o site tem 13 cores (4 grátis e 9 do Premium), guardadas no aparelho, e a A0 só tinha quatro.
- Decisão: as 13 saem do `gerar-cores.mjs` com o esquema Vibrant, menos o Grafite, que usa o Neutral (no Vibrant as superfícies ficavam azuis). A cor, o modo (Automático, Claro e Escuro) e a marca de "voltou ao padrão" ficam no DataStore com as chaves do `localStorage` do site; quando o Premium acaba, a cor Premium volta ao Chiclete e o app avisa uma vez. "Cores do celular" (Android 12 ou mais novo) fica só no Android. Os ícones de `icone.ts` são do Material Symbols Outlined, gerados por `gerar-icones.mjs`. O `lerValor` devolve duas casas, e data impossível (30/02) é inválida.
- Alternativas: o Vibrant também no Grafite; desenhar os ícones do Lucide do site, que não têm equivalente oficial no Android.
- Consequências: a escolha da cor e do modo no Perfil chega com o Perfil nativo.
- Onde ver: `android-nativo/core/designsystem/`, `android-nativo/core/ui/.../formatos/`, `android-nativo/core/datastore/.../PreferenciasDoAparelho.kt`

## D-103: Cache do Android: respostas da API em JSON no Room
- Data: 28/10/2026
- Situação: Valendo
- Contexto: o app tem que abrir sem internet com o resumo e os gastos do mês e lançar com as listas guardadas (`listas-guardadas.ts`).
- Decisão: como o iOS (`RespostaGuardada`), o Room guarda a resposta como veio, em JSON, por chave (`resumo/aaaa-mm`, `gastos/aaaa-mm`, `categorias`, `contas`, `pessoas-da-familia`), com a hora. Os repositórios mostram o guardado, buscam na rede e trocam; sem rede, fica o guardado com a hora. Versão nova do banco começa vazia em vez de migrar. O cache sai ao entrar com outra conta e ao sair.
- Alternativas: uma tabela por tipo, que só vale quando alguma tela precisar consultar o cache (busca sem internet, por exemplo).
- Consequências: nenhuma migração de banco por enquanto.
- Onde ver: `android-nativo/core/database/`, `android-nativo/core/data/.../Carga.kt`, `Repositorios.kt`

## D-104: Google no Android pelo Credential Manager, com o botão escondido até o ID do Android existir
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A3 do plano Android. O Google no Android só autoriza um app com um ID OAuth do tipo Android (pacote e SHA-1 da chave) no mesmo projeto do Google Cloud do ID do site, e esse ID ainda não foi criado. Sem ele, o login falha com `DEVELOPER_ERROR`.
- Decisão: o app usa o Sign in with Google do Credential Manager, com `serverClientId` igual ao ID do site, então o `aud` do ID token é o que o backend já confere (D-084) e o servidor não muda. O botão só aparece com `piggu.googleNoAndroid=true` (Gradle); até lá, só e-mail e senha. Na primeira vez, o TERMOS_NECESSARIOS pede o aceite na própria tela, como o site. Depois de entrar com a senha, o app oferece guardá-la no gerenciador de senhas do aparelho; ao sair, esquece a conta do Google escolhida.
- Alternativas: o Google pelo navegador, como o app Capacitor (#79), que pede o vai e volta pelo `piggu://`; mostrar o botão e deixar falhar.
- Consequências: com o ID OAuth do Android criado (os passos estão no PR #107), basta ligar a propriedade e gerar o app de novo. `GOOGLE_CLIENT_ID_ANDROID` no servidor continua opcional.
- Onde ver: `android-nativo/feature/login/.../Credenciais.kt`, `LoginViewModel.kt`, `android-nativo/feature/login/build.gradle.kts`

## D-105: Etapa A3 do Android: a entrada nativa, fora da moldura
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A3 (login, criar conta, aceite, Sobre você, CPF, links do e-mail, termos e excluir a conta). O Perfil, onde o site oferece reenviar a confirmação, informar o CPF e excluir a conta, só fica nativo mais adiante, e o Google Play exige excluir a conta dentro do app.
- Decisão: as telas da entrada são telas cheias, sem a moldura, numa pilha própria: sem sessão (login e as telas abertas), com uma pendência (o aceite ou o "Sobre você", na ordem do `auth.guard.ts`) e por cima das abas (termos, CPF, links do e-mail). Um 403 `CADASTRO_PENDENTE` de qualquer serviço marca a conta como incompleta e leva ao "Sobre você". Os App Links passam a cobrir `/confirmar-email`, `/redefinir-senha`, `/esqueci-senha`, `/termos`, `/privacidade` e `/cpf`. Até o Perfil nativo, o Mais mostra o aviso de confirmar o e-mail com o reenviar, o "Informar agora" do documento e "Excluir minha conta", com o texto do site e a palavra EXCLUIR.
- Alternativas: mandar essas três ações do Mais para o site, que pede login de novo no Custom Tab e não cumpre a regra do Google Play.
- Consequências: o Perfil nativo leva as três ações para ele e o Mais volta a ficar como o site.
- Onde ver: `android-nativo/app/.../Entrada.kt`, `PigguApp.kt`, `android-nativo/core/data/.../AutenticacaoDaSessao.kt`, `android-nativo/feature/login/`

## D-106: Termos e Aviso do Android copiados do site pelo CI
- Data: 28/10/2026
- Situação: Valendo
- Contexto: a D-083 do iOS: o app mostra os Termos e o Aviso sem internet e sem login, com o texto do site.
- Decisão: `android-nativo/scripts/textos-legais.py` gera `Termos.md` e `Privacidade.md` em `feature/legal/src/main/assets/`, no mesmo formato do iOS, e o CI do Android falha se ficarem diferentes do HTML do site. A tela tem um sumário "Nesta página" que leva a cada seção, e as linhas das tabelas viram cartões. O script corrige um `}` que o do iOS deixa num título do Aviso.
- Alternativas: abrir o site, que pede internet.
- Consequências: mudou o texto no site, roda o script e faz o commit no mesmo PR. Vale levar a correção do `}` para o script do iOS.
- Onde ver: `android-nativo/scripts/textos-legais.py`, `android-nativo/feature/legal/`, `.github/workflows/android-nativo.yml`

## D-107: Formulários da entrada no Android com o erro no campo
- Data: 28/10/2026
- Situação: Valendo
- Contexto: no site, criar conta, "Sobre você" e CPF mostram um aviso só no topo.
- Decisão: no app, o primeiro campo com problema ganha o foco, a borda vermelha e a mensagem embaixo; um erro do servidor também vai para o campo (o primeiro de `campos` no `VALIDACAO`, ou pelo código: `IDADE_MINIMA`, `SENHA_FRACA`, `TELEFONE_INVALIDO`, `CPF_NECESSARIO`, `CPF_EM_USO`). Sem campo (sem internet, erro genérico), o aviso fica no topo. As validações e a ordem são as do site; o nascimento sai de um calendário que não deixa escolher o futuro, e a tela do CPF não tem "Sair", como no iOS.
- Alternativas: o aviso único no topo, como o site.
- Consequências: o leitor de tela lê o erro junto do campo certo.
- Onde ver: `android-nativo/feature/login/.../cadastro/`, `sobrevoce/`, `cpf/`, `android-nativo/core/ui/.../formatos/`

## D-108: Fila de gastos do Android no Room, com o WorkManager, e "Sair" apaga
- Data: 28/10/2026
- Situação: Substituída em parte por D-123 (o "Sair" não apaga mais a fila)
- Contexto: etapa A4. Gasto lançado sem internet vai para uma fila (D-073 e D-075 do iOS). No iOS a fila não sai ao sair da conta (D-090 de lá); o Dudu pediu, no plano da A2, que o "Sair" do Android apague a fila.
- Decisão: a fila fica numa tabela do Room (banco na versão 2, com migração), de cada pessoa, e sobe na ordem por um Worker do WorkManager com a rede como restrição, agendado ao guardar, ao abrir o app, ao entrar e quando a rede volta. Cada toque em "Lançar" tem um `idDoEnvio` novo, e só 400 e 422 tiram da fila e contam como recusados. O "Sair" pelo botão (do Mais e do Aceite) apaga a fila da pessoa antes de sair; a sessão que só caiu não apaga. Os gastos da fila aparecem na lista com "aguardando envio" e não entram no total.
- Alternativas: guardar até a pessoa voltar, como o iOS.
- Consequências: quem sai com gastos sem enviar perde esses gastos. Num processo aberto só pelo WorkManager ninguém renova a sessão (duas renovações ao mesmo tempo derrubariam a sessão), então com o app fechado o envio espera a próxima abertura.
- Onde ver: `android-nativo/core/data/.../FilaNoRoom.kt`, `EnvioDaFila.kt`, `android-nativo/core/database/`, `AppViewModel.sair`

## D-109: Painel do Android com gráficos em Canvas e organizar no próprio Painel
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A4. O site organiza os cartões no Perfil, e o Perfil nativo ainda não existe.
- Decisão: as barras e o anel são desenhados em Canvas do Compose, sem biblioteca (Vico seria grande para três desenhos). Os cartões se organizam numa folha dentro do Painel, arrastando ou com "mover para cima/baixo" (TalkBack), e a ordem vai para o DataStore na mesma chave e no mesmo JSON do site (`piggu_painel_<id>`), assim como o "pular" dos primeiros passos (`piggu_guia_<id>`). Para o membro da família ficam escondidos o resumo, o mês, as categorias e os objetivos (o site só diz isso num comentário). Cartão que depende de dados some quando eles faltam; conectar banco abre o site, porque o widget da Pluggy só existe lá. O limite de objetivos do plano grátis chega como 422 `PLANO_PREMIUM` e abre o convite do Premium.
- Alternativas: o Vico; esperar o Perfil nativo para organizar.
- Consequências: quando o Perfil for nativo, ele pode abrir a mesma folha.
- Onde ver: `android-nativo/feature/painel/`, `android-nativo/core/ui/.../Graficos.kt`, `android-nativo/core/datastore/.../PainelDoAparelho.kt`

## D-110: Gastos do Android: apagar com Desfazer, busca e filtros no aparelho
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A4. O site confirma antes de apagar e não tem busca nem filtros na lista; o iOS tem.
- Decisão: deslizar apaga na hora e oferece "Desfazer" na Snackbar; o pedido só vai ao servidor quando ela some. Parcela com próximas pergunta antes ("só esta" ou "esta e as próximas"). A busca (sem acento, por item, estabelecimento e categoria) e os filtros de categoria e de forma de pagamento rodam no aparelho, como no iOS. Editar abre uma folha com item, categoria, valor e compartilhado; o link `piggu://gastos?id=...&mes=...` abre o mês e a edição do gasto. O CSV do mês sai pelo compartilhamento do Android (FileProvider próprio), e o extrato entra pelo seletor de arquivos com a prévia do site.
- Alternativas: confirmar antes, como o site.
- Consequências: "apagar as próximas" vale só para parcelas, como no backend.
- Onde ver: `android-nativo/feature/gastos/.../lista/`

## D-111: Lançar no Android: vários itens numa folha só, e a receita pelo +
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A4. O + abre a folha com Lançar gasto e Lançar receita (D-098 do iOS).
- Decisão: o formulário de gasto tem vários itens (descrição, categoria e valor), com parcelas e outra moeda valendo para todos e um POST só; data e estabelecimento ficam em "Mais opções", para o lançamento rápido. A última conta usada fica no aparelho, como no site. Sem internet, o gasto vai direto para a fila. A receita é lançada só pela folha do + (também pelo botão da aba), e a aba Receitas segue a ordem do iOS: o seletor de mês fixo no topo, a lista, "Entram todo mês" e "A receber". Lançou, a folha fecha, um aviso curto confirma e as abas recarregam pelo `Lancamentos`.
- Alternativas: o formulário dentro de cada aba, como o site no computador.
- Consequências: a foto do recibo chega na A7.
- Onde ver: `android-nativo/feature/gastos/.../formulario/`, `android-nativo/feature/receitas/`, `PigguApp.kt` (`FolhaDeLancar`)

## D-112: Busca e assistente do Android, e as capturas com o Hilt de verdade
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A4 (topo da D-097 do iOS). As telas do dia a dia carregam dados por ViewModels do Hilt, que as capturas do Robolectric não tinham.
- Decisão: a busca abre em tela cheia, com telas, gastos de todos os meses (pelo servidor) e lugares, filmes e compras só com o módulo ligado, filtrados no aparelho. O assistente é uma folha, só para o Premium, com a autorização do Gemini no primeiro uso; a conversa fica no DataStore por 30 dias (sem cifra, como o `localStorage` do site) e sai ao sair da conta. As capturas da A4 sobem o grafo do Hilt de verdade (`app/src/testDemo`), com a API falsa da demonstração sem atraso, no dia 28/10/2026, e a rede marcada como conectada.
- Alternativas: capturas só das telas sem estado, com dados escritos à mão.
- Consequências: as capturas mostram o que a demonstração mostra; mudar os dados da demo muda as imagens.
- Onde ver: `android-nativo/feature/assistente/`, `android-nativo/app/src/testDemo/`

## D-113: Contas do mês do Android em três grupos, com a nova conta numa folha
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A5. O site mostra as contas numa lista só, com etiquetas, e o formulário embaixo.
- Decisão: as contas aparecem em três cartões (Vencidas, A vencer e Pagas), e a nova conta fixa abre numa folha pelo + do topo, como no iOS. "Marcar como paga" lança o gasto do mês (`POST /api/bills/{id}/pay?mes=`). A categoria da conta usa o mesmo campo do lançar, com "+ Nova categoria…". As receitas fixas aparecem como no iOS, com "Parar de repetir".
- Alternativas: a lista única do site.
- Consequências: o "pagar várias de uma vez" do site e do iOS ainda não entrou; o seletor de mês não avança além do mês atual.
- Onde ver: `android-nativo/feature/contasfixas/`

## D-114: Orçamento do Android com um guardado só e o alerta escrito
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A5 (`features/budgets` com `features/goals` no topo).
- Decisão: os limites do mês, o gasto do mês e os limites por categoria são buscados juntos e guardados numa chave só (`orcamento/aaaa-mm`), para a tela abrir inteira sem internet. Os alertas de 80% e 100% aparecem também em texto, não só na cor da barra. Ver e apagar limites é livre; criar limite por categoria sem Premium mostra o convite. O mês do limite vai até 12 meses adiante.
- Alternativas: avisos de erro separados por bloco, como o site.
- Consequências: se uma das três buscas falha e não há nada guardado, a tela mostra o erro inteira.
- Onde ver: `android-nativo/feature/orcamentos/`

## D-115: Calendário do Android lado a lado pela largura e a grade com limite de fonte
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A5. O plano pedia a cena de lista e detalhe do Navigation 3 no tablet.
- Decisão: a partir da largura média, a grade e o gráfico ficam à esquerda e o dia escolhido, a nota nova e as notas sem data à direita, numa `Row` pelo WindowSizeClass, e não numa cena do Navigation 3: o "detalhe" é só o dia, e uma pilha de navegação dentro da tela não traria nada. A grade mostra gasto, receita e lembrete do dia, e o mês avança para o futuro por causa dos lembretes. A fonte da grade para em 1,3x, e o TalkBack lê o dia inteiro (D-095 do iOS); o gráfico tem as ações de dia anterior e próximo e a tabela por semana.
- Alternativas: a cena de lista e detalhe.
- Consequências: a demonstração não liga notas a gastos, então o aviso de "o gasto vai junto" só aparece com dados de verdade.
- Onde ver: `android-nativo/feature/calendario/`

## D-116: Relatórios do Android com o CSV do mês e tabela também no mês
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A5. No site o CSV do mês sai por Gastos; o iOS o põe também em Relatórios.
- Decisão: a aba Relatórios exporta o CSV do mês pela mesma rota (`/expenses/export`) e com o mesmo nome de arquivo do site, compartilhado por `ACTION_SEND` com um FileProvider próprio. O mês por categoria contra o anterior, com projeção, tem "Ver em tabela", como o ano; o ano mês a mês é do Premium, com o convite para os outros. Os números ficam em linhas (rótulo e valor), para aguentar fonte grande.
- Alternativas: o CSV só em Gastos.
- Consequências: as cores de receita (verde do site) e gasto (primária do tema) ficam no módulo até o tema ter cores de série.
- Onde ver: `android-nativo/feature/relatorios/`

## D-117: Cartões e bancos do Android: fatura numa folha e conectar banco pelo site
- Data: 28/10/2026
- Situação: Valendo (conectar banco agora pelo D-150)
- Contexto: etapa A5. A página `/conectar-banco` do site (D-091 do iOS) só existe na `feature/ios-nativo`, não na `develop`, e o Open Finance está desligado (`PIGGU_OPEN_FINANCE`).
- Decisão: a fatura do cartão (entre os fechamentos, porte de `fatura.ts`) abre numa folha, com "Marcar como paga" e "Desfazer" (D-085). "Conectar banco" só aparece com o Open Finance ligado e abre `/contas-e-cartoes` do site num Custom Tab, nunca num WebView; "Atualizar" e "Desconectar" aparecem sempre para quem já tem banco. Os textos de cada módulo têm nomes próprios: um teste do app falha se dois módulos usarem o mesmo nome com textos diferentes (aconteceu com `contas_titulo`).
- Alternativas: esperar a página do site.
- Consequências: quando `/conectar-banco` chegar à `develop`, o Android faz como o iOS: `POST /api/banking/connect-token`, a página num Custom Tab e a volta por `piggu://banco-conectado`.
- Onde ver: `android-nativo/feature/contas/`, `android-nativo/core/ui/.../formatos/Fatura.kt`, `TextosDosModulosTest.kt`

## D-118: Tour do Android em diálogos, no primeiro acesso e pelo Perfil
- Data: 28/10/2026
- Situação: Substituída por D-130
- Contexto: etapa A6. O tour do site (`tutorial.ts`) destaca cada parte da tela; no Compose, apontar para a aba, o + e a busca em cada tamanho de tela seria muito código para um passo a passo de oito cartões.
- Decisão: os oito passos, com os textos do site, aparecem em diálogos em sequência, com Próximo (Concluir no último) e Pular. Abre sozinho no primeiro acesso de cada pessoa no aparelho (a chave `piggu_tutorial_<id>` do site, no DataStore) e pelo "Tour do Piggu" do Perfil.
- Alternativas: destacar os alvos na tela como o site; só abrir pelo Perfil.
- Consequências: o tour não aponta onde está cada coisa; o texto de cada passo diz.
- Onde ver: `android-nativo/app/.../moldura/Tour.kt`, `AppViewModel.tourNovo`

## D-119: O ícone do app troca quando a pessoa sai do app
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A6. O seletor de ícone liga um dos 12 activity-alias do Capacitor e desliga os outros. Desligar o alias que abriu a tarefa faz o Android fechar o app na hora, como acontecia no Capacitor.
- Decisão: a escolha fica guardada e a tela já mostra o ícone marcado. A troca no lançador só acontece quando o app sai da frente (`ProcessLifecycleOwner`, `onStop`), e o texto do Perfil avisa. Os ícones do Premium voltam ao Neon quando o Premium acaba, como a cor (D-101).
- Alternativas: trocar na hora e deixar o app fechar; reabrir o app pelo link `piggu://perfil` (a tarefa nova também morria).
- Consequências: alguns lançadores levam uns segundos para mostrar o ícone novo.
- Onde ver: `android-nativo/feature/perfil/.../IconesDoApp.kt`, `PigguApplication.kt`

## D-120: Metas, Prêmios e Girls Math do Android: criar e editar numa folha
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A6. No site, o formulário é um cartão acima da lista; no celular ele empurra a lista para baixo.
- Decisão: criar e editar abrem numa folha, como no iOS. A foto do Girls Math é posta em pé pelo EXIF, reduzida a 1600 px no lado maior e regravada em JPEG (some a localização) antes de ir para a API. Todo papel usa o Girls Math, o membro também, com foto, como no site e no backend. O Planejar só tem atalhos, como no site, e por isso não tem estados de carregando nem de erro.
- Alternativas: o cartão do site; mandar a foto original.
- Consequências: a foto que sai do aparelho é menor que a original.
- Onde ver: `android-nativo/feature/metas/`, `feature/premios/`, `feature/girlsmath/`, `feature/planejar/`

## D-121: Premium do Android sem a Stripe: "Em breve" até a A8
- Data: 28/10/2026
- Situação: Substituída por D-133
- Contexto: etapa A6. A regra de pagamentos do Google Play não deixa o app abrir outro meio de pagamento para um produto digital. A compra pelo Google Play Billing fica para a A8.
- Decisão: a tela do Premium (`features/plan`) é só do titular, como o `perfilGuard` do site. Ela mostra o plano e os preços, e onde o site tem "Assinar" mostra "Em breve". O checkout e o Portal do Cliente da Stripe nunca abrem no app: quem assinou pelo site lê que deve trocar o cartão ou cancelar pelo navegador. O cancelamento com reembolso nos 7 dias (CDC art. 49) continua no app, como no site.
- Alternativas: abrir o checkout num Custom Tab (contra a regra do Google Play); esconder a tela até a A8.
- Consequências: até a A8, ninguém assina pelo app Android.
- Onde ver: `android-nativo/feature/plano/`

## D-122: Perfil do Android com o que estava no Mais
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A6. Até a A5, o Mais tinha o aviso de confirmar o e-mail, o CPF e o "Excluir minha conta", porque o Perfil abria no site.
- Decisão: com o Perfil nativo, esses três voltam para o Perfil, como no site e no iOS. "Organizar o Painel" abre o Painel com a folha de organizar. Definir ou trocar a senha passa pela sessão (`Sessao.definirSenha`), que manda o refresh token e guarda a sessão nova. A família do Perfil busca o histórico só quando a pessoa pede.
- Alternativas: deixar os três também no Mais.
- Consequências: o Mais fica só com o menu, os textos legais, o Sair e a versão.
- Onde ver: `android-nativo/feature/perfil/`, `android-nativo/app/.../moldura/Mais.kt`

## D-123: "Sair" do Android guarda a fila, como no iOS
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A6. O D-108 fazia o "Sair" apagar os gastos guardados sem internet. O Dudu preferiu o comportamento do iOS (D-090 de lá).
- Decisão: sair, pelo Mais, pelo Perfil ou pelo Aceite, não apaga a fila. Cada pessoa só vê e envia os seus gastos guardados, quando entrar de novo neste aparelho.
- Alternativas: apagar ao sair (D-108).
- Consequências: o gasto lançado sem internet não se perde ao sair da conta; ele fica no aparelho até a mesma pessoa entrar de novo.
- Onde ver: `android-nativo/core/data/.../FilaNoRoom.kt`, `AppViewModel.sair`

## D-124: Compras do Android com leitor de código de barras
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. O site busca no catálogo aberto (`/api/shopping/catalog`) só pelo nome.
- Decisão: um botão de câmera no campo de busca abre o leitor de código de barras do Google Play services (`GmsBarcodeScanning`, só EAN-13, EAN-8, UPC-A e UPC-E), que não pede permissão de câmera ao app; o código lido vai para a busca. Se o leitor não abrir (sem Google Play services), aparece um aviso para buscar pelo nome. Compras e Desejos ficam em botões segmentados, a linha inteira marca e desmarca, e apagar não pede confirmação, como no site.
- Alternativas: a câmera do próprio app com o ML Kit Barcode Scanning (pediria permissão de câmera).
- Consequências: o leitor depende do Google Play services; sem ele, só a busca pelo nome.
- Onde ver: `android-nativo/feature/listas/.../compras/`

## D-125: Lugares e Filmes do Android: mapa pelo app de mapas, formulário numa folha
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. Ainda não há chave do Google Maps para o Android, e o `Lugar` não tem latitude e longitude no contrato.
- Decisão: "Abrir no mapa" abre o app de mapas do aparelho por `geo:0,0?q=<nome>, <localização>`, e só aparece quando há localização. Criar e editar um lugar abrem numa folha, como Prêmios (D-120). A foto do lugar é reduzida a 1600 px e regravada sem EXIF. Os gêneros do sorteio de Filmes ficam em chips, e a nota de cada pessoa aparece separada, com "Ex-membro" para quem saiu da família. Lugares e marcadores ficam guardados juntos, então os marcadores também aparecem sem internet.
- Alternativas: Maps Compose com uma chave do Google Maps.
- Consequências: quando a chave existir, o mapa pode entrar dentro do app (README, seção do mapa).
- Onde ver: `android-nativo/feature/listas/.../lugares/`, `.../filmes/`

## D-126: Fotos do Android: foto reduzida e legenda que se salva sozinha
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. O site manda o arquivo original (até 5 MB) e salva a legenda ao sair do campo; o iOS salva no "Concluir".
- Decisão: a foto (Photo Picker ou câmera) é posta em pé pelo EXIF, reduzida a 1600 px e regravada em JPEG antes de enviar, então o limite de 5 MB não aparece e a localização não sai do aparelho. A legenda se salva 800 ms depois da última letra, no escopo do app, para não se perder se a pessoa sair da tela. O seletor de mês não passa do mês atual. Sem Premium, a pessoa vê, legenda e apaga, e "Adicionar fotos" leva ao Premium.
- Alternativas: mandar o arquivo original; salvar só ao sair do campo.
- Consequências: a foto guardada tem menos resolução que a original.
- Onde ver: `android-nativo/feature/fotos/`

## D-127: Imagens do Android pelo Coil, com o token só para a API do Piggu
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. As fotos de Lugares e do mural vêm de `/api/assets/{id}/content`, que pede a sessão; as do catálogo de compras e os pôsteres são de outros servidores.
- Decisão: o Coil carrega e guarda em cache todas as imagens. Uma imagem do Piggu (`AssetDoPiggu`) vai pelo OkHttp da API, com o token; qualquer outro endereço vai por um cliente sem a sessão, e um teste confere que o token nunca sai para outro servidor. O SVG das fotos da demonstração é lido pelo `coil-svg`.
- Alternativas: o mesmo cliente para tudo (mandaria o token para o servidor de fora).
- Consequências: quem mostrar imagem nova usa `ImagemDoAsset` ou `AsyncImage`, nunca o OkHttp da API direto.
- Onde ver: `android-nativo/app/.../PigguApplication.kt`, `core/ui/.../ImagemDoAsset.kt`, `ImagensSemTokenTest.kt`

## D-128: Foto do recibo no Android: os itens lidos preenchem o formulário
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. No site, "Lançar N itens" do "Conferir recibo" grava na hora.
- Decisão: "Usar N itens" leva os itens, o estabelecimento e a data para o formulário de gasto, e só o "Lançar" grava, com `reciboId` e `origem: "Foto"`. Assim valem a conta ou cartão, as parcelas, a fila sem internet e o `idDoEnvio`. "Tirar foto" usa o recorte do ML Kit Document Scanner, sem permissão de câmera; sem ele, a câmera do sistema com a foto inteira. A galeria manda a foto inteira. A foto é reduzida a 1600 px, sem EXIF. A autorização do Gemini aparece quando o servidor responde `CONSENTIMENTO_NECESSARIO`, com a `versaoDoAviso` do site.
- Alternativas: lançar direto do "Conferir recibo", como o site.
- Consequências: um toque a mais para gravar; o link do Premium com as leituras esgotadas abre o site (conferir a regra do Google Play antes de publicar, A8).
- Onde ver: `android-nativo/feature/gastos/.../formulario/FotoDoRecibo.kt`

## D-129: Widgets, atalhos e bloco das Configurações rápidas do Android
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. O iOS tem os widgets de gasto do mês e de meta e o controle "Lançar gasto" (D-093 de lá).
- Decisão: três widgets do Jetpack Glance: Gasto do mês, Meta do mês e Lançar gasto (o iOS tem esse só como controle), em tamanho pequeno e médio. Eles leem só um resumo já calculado, num DataStore próprio, sem token nem lista de gastos. O resumo é gravado ao abrir o app, ao voltar para a frente e depois de lançar, e some ao sair da conta. O widget segue o claro ou escuro do aparelho e mostra "Atualizado às HH:mm". Os atalhos "Lançar gasto" e "Ver gastos" (os ids do Capacitor) estão nos 12 activity-alias do ícone, e o bloco "Lançar gasto" das Configurações rápidas abre o formulário. O "Quanto gastei este mês" da Siri não tem equivalente; o widget cobre.
- Alternativas: widgets da tela de bloqueio (o Android não tem para apps de terceiros).
- Consequências: o widget só mostra números depois que a pessoa abre o app logada.
- Onde ver: `android-nativo/widget/`, `app/src/main/res/xml/shortcuts.xml`

## D-130: Tour do Android em balões que saem da moldura
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. O D-118 deixou o tour em diálogos, sem apontar onde fica cada coisa. O Material 3 1.4 tem o `TooltipBox` com o `RichTooltip`, que ancora o balão num elemento.
- Decisão: os oito passos do site (`tutorial.ts`), com os mesmos textos e alvos, viram balões persistentes com seta, Pular, Próximo e Concluir. Cada balão sai do alvo que está na tela, na ordem de preferência do site: o +, a aba, o item do trilho ou da gaveta, a busca e o assistente. No celular e no trilho, Planejar e Família apontam para o Mais, com a dica "Fica dentro de Mais"; na gaveta, cada um tem o seu item, e a gaveta rola até ele. O "Bem-vindo" não tem alvo e fica num diálogo no centro. Tocar fora fecha o tour, como o fundo do site. Abre no primeiro acesso de cada pessoa (`piggu_tutorial_<id>`), só depois de desbloquear a trava (D-131), e pelo Perfil, que volta ao Painel antes.
- Alternativas: manter os diálogos (D-118); desenhar o recorte escuro do site por cima da tela.
- Consequências: o fundo não escurece em volta do alvo como no site. O contador "1/8", o "Voltar" e o "Lançar meu primeiro gasto" do site ficaram de fora.
- Onde ver: `android-nativo/app/.../moldura/Tour.kt`, `Moldura.kt`, `AppLogado`

## D-131: Trava do Android com 1 minuto fora e esconder nos recentes
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A7. O iOS trava com Face ID a cada ida ao fundo (`TravaDoApp`). No Android, o site em Custom Tab, a câmera, a galeria e a tela de PIN do próprio BiometricPrompt também tiram o app da frente.
- Decisão: "Travar com a biometria ou o bloqueio de tela" no Perfil vale para este aparelho, com a chave do iOS. Pede a prova ao abrir o app e ao voltar depois de 1 minuto ou mais fora, com BIOMETRIC_STRONG ou o bloqueio de tela (antes do Android 11, a biometria fraca). Ligar pede a prova antes; sem biometria nem bloqueio de tela, a opção fica desligada com a explicação. A trava é uma janela por cima de tudo, com o porquinho e "Desbloquear", e um link (widget, atalho, bloco) que chega com o app travado espera o desbloqueio. "Esconder nos apps recentes", só no Android, liga o `FLAG_SECURE`, e o texto avisa que isso também bloqueia o print e a gravação da tela.
- Alternativas: travar a cada ida ao fundo, como no iOS (travaria na volta do site e da câmera, e o PIN entraria em laço); travar ao sair, não ao voltar.
- Consequências: até 1 minuto fora, o app volta sem pedir a prova. Sem o "Esconder nos recentes", a miniatura dos recentes mostra os valores.
- Onde ver: `android-nativo/app/.../Trava.kt`, `feature/perfil/.../Biometria.kt`

## D-132: Premium no Android pela compra do Google Play, conferida no backend com a Play Developer API
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A8. No app, a assinatura digital tem que ser pela compra do Google Play. O caminho pelo RevenueCat (`/api/billing/stores/play-store/purchases`) nunca foi configurado, e para o iPhone a D-094 do iOS (trazida para esta branch junto com o backend da Apple) já trocou o intermediário pela biblioteca da Apple.
- Decisão: o app compra `premium_mensal` ou `premium_anual` pelo Play Billing, com o id da conta Piggu no `obfuscatedExternalAccountId`, e manda o `purchaseToken` para `POST /api/billing/google-play/purchases`. Os avisos em tempo real (RTDN) chegam pelo push autenticado do Pub/Sub em `POST /api/billing/webhooks/google-play`, provado pelo token OIDC do Google (`aud` e `email` configurados) com o mesmo `GoogleIdTokenVerifier` do login. O aviso só diz qual token consultar: o estado sempre vem de `purchases.subscriptionsv2.get` (biblioteca oficial `google-api-services-androidpublisher`, conta de serviço). A compra grava no mesmo plano da casa que a Stripe atualiza, com origem `PLAY_STORE` e `premiumAte` = `expiryTime`. Dão Premium ACTIVE, IN_GRACE_PERIOD e CANCELED (até o fim do período). A compra só vale para a conta do `obfuscatedExternalAccountId` (409 `OUTRA_CONTA`). Depois de aplicar, o backend faz o acknowledge, se pendente; se falhar, a compra vale e o próximo aviso tenta de novo. Premium vigente de outra origem (site ou Apple) não é trocado nem derrubado. Sem configuração, as rotas respondem 501 `EM_BREVE`.
- Alternativas: o RevenueCat (mais um operador de dados e uma conta paga); conferir só no aparelho (qualquer um forjaria o Premium); confiar no conteúdo do RTDN (o aviso não traz validade nem dono).
- Consequências: o servidor precisa de `GOOGLE_PLAY_PACOTE`, `GOOGLE_PLAY_CREDENCIAIS`, `GOOGLE_PLAY_PUSH_AUDIENCIA` e `GOOGLE_PLAY_PUSH_EMAIL`, e o Google Cloud e o Play Console precisam da conta de serviço, do tópico e da assinatura push (README do android-nativo, seção Premium). Casal e família continuam só no site.
- Onde ver: `backend/piggu-identity/src/main/java/com/piggu/identity/billing/GooglePlayLoja.java`, `PlayDeveloperApi.java`, `CompraNoGoogleTest.java`

## D-133: Premium do Android pelo Google Play Billing, e o Stripe fora do app
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A8. A D-121 deixava "Em breve" no lugar de assinar até a compra pelo Google Play. No Brasil, o Google Play aceita o faturamento alternativo (user choice billing) para apps que não são jogos: o sistema próprio ao lado do Google Play, com a tela de escolha, as APIs de faturamento alternativo, o relatório de cada venda em até 24 h, e a taxa só 4 pontos menor (cerca de 11% em vez de 15% nas assinaturas). O programa novo de 2026 (links externos com 10%) ainda não inclui o Brasil.
- Decisão: o app usa a Google Play Billing Library 9.1.0 com as assinaturas `premium_mensal` e `premium_anual`, cada uma com um plano básico, e a oferta de teste grátis quando a pessoa tem direito. A compra leva o id da conta Piggu no `obfuscatedAccountId` e o `purchaseToken` vai ao backend (D-132); a tela só mostra o Premium depois da resposta dele, e o app nunca faz acknowledge. A compra que não chegou ao backend vai sozinha quando a tela abre, e "Restaurar compras" manda todas as ativas. Pagamento pendente só avisa; cancelar não é erro. O preço é o do Google Play (sem ele, o `app` do `/billing/plan`). Quem já é Premium pelo site, pela Apple ou pela casa vê o plano e nenhum botão de compra; quem assinou pelo Google Play gerencia nas assinaturas do Google Play. Casal e família continuam só no site, e o app diz que não os vende, sem apontar o site. O Stripe não é oferecido no app, e nenhum link do app leva ao `/plano` do site: os pedidos de "/plano" abrem a tela nativa.
- Alternativas: oferecer o Stripe no app pelo faturamento alternativo do Brasil (pagaria cerca de 11% ao Google mais a taxa da Stripe, quase o mesmo que os 15% do Google Play, com a tela de escolha, o relatório diário e o PCI por nossa conta); o RevenueCat.
- Consequências: no Play Console falta criar as duas assinaturas com os preços do app (R$ 22,89 e R$ 228,85). Até lá, a compra responde "Não foi possível falar com o Google Play". Substitui a D-121.
- Onde ver: `android-nativo/feature/plano/` (`LojaDoGooglePlay.kt`, `PlanoViewModel.kt`), `android-nativo/app/src/{producao,demo}/.../ModuloDaVariante.kt`

## D-134: A cor do texto do tema no Android passa no WCAG AA
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A9. O rosa do Chiclete do site (`#D1006B`), usado como texto, fica com 4,14:1 sobre o fundo dos cartões do Material 3 (surfaceContainerHighest), abaixo do 4,5:1 do WCAG AA. O mesmo acontece no Chiclete escuro e no Tangerina e Turquesa claros.
- Decisão: no Android, a `primary` dessas variantes é a cor do site com a luminosidade ajustada só o necessário para 4,5:1 sobre o fundo e todos os containers: Chiclete `#C60065` (claro) e `#FF64B2` (escuro), Tangerina `#B73A00` e Turquesa `#00707B` (claros). O resto do esquema continua saindo da cor do site (`texto` em `gerar-cores.mjs`), e o `ContrasteTest` falha se uma cor nova ficar abaixo de 4,5:1. Os títulos das telas são anunciados como título, a barra de abas diminui o rótulo em vez de cortar, e o `AcessibilidadeTest` falha se um nó tocável não tiver rótulo.
- Alternativas: manter a cor do site no texto (abaixo do AA em 4 variantes); escurecer também os botões e os containers.
- Consequências: o rosa do app fica um pouco mais escuro que o do site nessas variantes; o site não muda.
- Onde ver: `android-nativo/core/designsystem/` (`Cores.kt`, `gerar-cores.mjs`, `ContrasteTest.kt`), `app/src/testDemo/.../AcessibilidadeTest.kt`

## D-135: Release do Android: chave de upload por variável, AAB no CI e abertura medida no Painel
- Data: 28/10/2026
- Situação: Valendo
- Contexto: etapa A9. A 2.0.0 nativa substitui o app Capacitor no mesmo pacote (D-057), cujo único APK distribuído tem `versionCode` 1.
- Decisão: a versão é 2.0.0 com `versionCode` 200. A release usa R8 e o Baseline Profile gerado na demo (entrar, Painel e abas), que vale para as duas variantes (`mergeIntoMain`). A chave de upload é lida de variáveis de ambiente (`PIGGU_UPLOAD_*`) e nunca entra no repositório; no CI, um job gera o AAB de produção como artefato, e o envio ao Play Console é manual, com a confirmação do Dudu. O fim da abertura é o Painel com os números (`ReportDrawnWhen`), não o primeiro quadro: num emulador de API 26 com 2 GB, com o perfil compilado como o Play compila, o Painel abre em ~500 ms (mediana de 8 aberturas a frio). Os links do app para "/plano", "/contas-e-cartoes" e "/privacidade" abrem a tela nativa (`LocalAbrirCaminho`), e a marca do topo segue o ícone escolhido no Perfil, como no iOS (D-097 de lá).
- Alternativas: publicar pelo CI direto no Play Console (decidido manual até o primeiro lançamento); medir só o primeiro quadro.
- Consequências: gerar o perfil de novo quando a abertura mudar (`./gradlew :app:generateBaselineProfile`, com um emulador do Android 13 ou mais novo).
- Onde ver: `android-nativo/app/build.gradle.kts`, `.github/workflows/android-nativo.yml`, `android-nativo/baselineprofile/`, README do android-nativo (Lançamento)
## D-139: Push no Android pela API HTTP v1 do FCM, sem o SDK do Firebase
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa A1 do plano Android. O app Android já registrava o token do FCM (identity V36), mas o lembrete diário só mandava para o iPhone.
- Decisão: `CanalFcm` assina um JWT RS256 com a chave da conta de serviço (o JSON em `FCM_CONTA_DE_SERVICO`), troca por um access token no Google (reaproveitado por 50 minutos) e chama `projects/{id}/messages:send`. O lembrete manda para cada aparelho da plataforma pelo canal dela. O token é apagado só quando o FCM responde `UNREGISTERED` ou um 400 que aponta o token; um 404 sem isso (projeto errado) não apaga nada.
- Alternativas: o Firebase Admin SDK, que traria dezenas de dependências para uma chamada HTTP que o serviço já sabe fazer, como faz com o APNs.
- Consequências: o envio só liga com `FCM_CONTA_DE_SERVICO` preenchida. A troca do token sempre vai para `oauth2.googleapis.com`, ignorando o `token_uri` do JSON. A mensagem é só notificação (título e resumo), sem dados para o app abrir uma tela.
- Onde ver: `backend/piggu-identity/.../avisos/CanalFcm.java`, `LembretesDiarios.java`, [implantacao-producao.md](implantacao-producao.md)

## D-147: O 404 do Piggu também tira o gasto da fila
- Data: 30/10/2026
- Situação: Valendo
- Contexto: o gasto guardado sem sinal num cartão que alguém apagou no site volta 404 `NotFoundException` para sempre. Por D-075, ele parava a fila: esse gasto e todos os guardados depois dele nunca subiam, sem aviso.
- Decisão: no site e no Android, o 404 com o código `NotFoundException` conta como recusado, como o 400 e o 422: sai da fila e entra na contagem de recusados. O 404 sem esse código (de proxy, rota que não existe) segue parando a fila. Complementa D-075.
- Alternativas: mandar o gasto de novo sem o cartão; perde a escolha da pessoa sem ela saber.
- Consequências: a pessoa vê "recusado" e lança de novo com outro cartão.
- Onde ver: `fila-de-gastos.ts`, `FilaNoRoom.recusado`

## D-150: Conectar banco no Android pela página do site num Custom Tab em tarefa própria
- Data: 30/10/2026
- Situação: Valendo
- Contexto: a página `/conectar-banco` chegou à `develop`, e D-117 dizia que o Android faria como o iOS quando ela chegasse. O Android não tem um equivalente ao `ASWebAuthenticationSession`, que fecha sozinho no link de volta.
- Decisão: "Conectar banco" pede o token (`POST /api/banking/connect-token`, com a autorização) e abre `/conectar-banco#token=...` num Custom Tab lançado com `FLAG_ACTIVITY_NEW_TASK`. A página responde em `piggu://banco-conectado?item=...` (ou `?fechou=1`, `?erro=...`); com a aba noutra tarefa, o link acha a MainActivity no topo da tarefa do app (`singleTop`) em vez de abrir outra por cima da aba. A MainActivity entrega a volta ao `RetornoDoBanco` (singleton), que Cartões e bancos lê e registra com `POST /api/banking/items`. Na página, o "Voltar ao app" passa a levar o mesmo resultado da ida automática, porque o Chrome pode barrar a ida ao app sem um toque.
- Alternativas: `launchMode="singleTask"`, que fecharia qualquer Custom Tab do app ao tocar no ícone; uma activity só para receber a volta, que brigaria com o `intent-filter` de `piggu://` da MainActivity.
- Consequências: a aba de conectar aparece como uma tarefa à parte nos recentes. Não foi testado num aparelho com a Pluggy de verdade (o Open Finance está desligado na produção); entra no teste da fase 6 do manual.
- Onde ver: `android-nativo/core/data/.../RetornoDoBanco.kt`, `android-nativo/feature/contas/`, `android-nativo/core/ui/.../Site.kt`, `frontend/src/app/features/conectar-banco/`

# Processo

## D-061: `develop` junta, `main` é produção
- Data: 12/10/2026 ([PR #10](https://github.com/Piggubr/cofrinho-app/pull/10))
- Situação: Valendo
- Contexto: nenhuma branch tinha regra, e qualquer uma recebia push direto.
- Decisão: todo trabalho sai da `develop` e volta para ela por PR. A `main` só recebe PR da `develop` ou de `hotfix/...` (conferido pelo job "Origem do PR para a main"). Ninguém dá push direto, força push ou apaga as duas.
- Alternativas: não registradas.
- Consequências: hotfix volta da `main` para a `develop` em outro PR. As regras pedem 0 aprovações enquanto o trabalho é de uma pessoa só.
- Onde ver: [branches](branches.md)

## D-062: Dependabot abre PR na `develop`
- Data: 17/10/2026 ([PR #35](https://github.com/Piggubr/cofrinho-app/pull/35))
- Situação: Valendo
- Contexto: o Dependabot abriu 9 PRs contra a `main`, e todos falharam no check de origem.
- Decisão: `target-branch: develop` em cada bloco do `.github/dependabot.yml`.
- Alternativas: aceitar PR do Dependabot na `main`, o que furaria D-061.
- Consequências: o Dependabot lê o arquivo da branch padrão, então mudança nele só vale depois de chegar na `main`.
- Onde ver: [PR #35](https://github.com/Piggubr/cofrinho-app/pull/35)

## D-063: CI completo em todo PR
- Data: 23/10/2026 ([PR #58](https://github.com/Piggubr/cofrinho-app/pull/58))
- Situação: Valendo
- Contexto: o deploy precisa de confiança de que o código está bom.
- Decisão: o CI roda tudo a cada PR. Lint (ESLint e Checkstyle), testes do backend e do front, ponta a ponta, smoke e regressão, backup, monitoramento, OSV, gitleaks e imagens travam o merge e o deploy. CodeQL, Sonar e Trivy da imagem web só informam por enquanto. Push novo num PR cancela o CI anterior.
- Alternativas: o Prettier só avisa nos arquivos do PR, porque formatar tudo de uma vez embolaria os PRs abertos.
- Consequências: renomeou um job? Atualize os rulesets, senão o PR espera um check que nunca chega.
- Onde ver: [branches, "Ligar as regras no GitHub"](branches.md#ligar-as-regras-no-github-uma-vez-por-quem-é-admin), [PR #58](https://github.com/Piggubr/cofrinho-app/pull/58)

## D-064: SonarQube Cloud grátis, analisando a `develop`
- Data: 23/10/2026 ([PR #66](https://github.com/Piggubr/cofrinho-app/pull/66))
- Situação: Valendo
- Contexto: faltava uma visão de bugs, duplicação e cobertura comentada nos PRs.
- Decisão: plano Free do SonarQube Cloud, até 50 mil linhas (42,6 mil em 23/10/2026). Ele só analisa a branch principal do projeto no Sonar, que é a `develop`, e os PRs para ela. O backend vai num relatório só, montado pelo `piggu-cobertura`.
- Alternativas: o SonarQube Community Build, que pede uns 2 GB de RAM e um Postgres no servidor, fica exposto na internet e não comenta nos PRs.
- Consequências: passando de 50 mil linhas, a análise para.
- Onde ver: [qualidade-sonar](qualidade-sonar.md)

## D-065: Cobertura com piso que só sobe
- Data: 01/10/2026
- Situação: Valendo
- Contexto: evitar que a cobertura caia sem ninguém ver.
- Decisão: o piso fica no `angular.json` (`coverageThresholds`) e nas propriedades `cobertura.linhas` e `cobertura.ramos` do `pom.xml` de cada módulo. Teste novo, piso novo.
- Alternativas: não registradas.
- Consequências: nunca baixe um piso para o CI passar.
- Onde ver: [README.md, "Testes"](../README.md#testes)

## D-066: Testes com Postgres de verdade
- Data: 14/09/2026
- Situação: Valendo
- Contexto: as migrations usam `jsonb`, arrays de texto, índice GIN e `gen_random_uuid`.
- Decisão: os testes sobem um PostgreSQL de verdade com Testcontainers e aplicam as migrations reais. Um container compartilhado por módulo.
- Alternativas: H2, que fingiria ser Postgres e esconderia os erros que queremos pegar.
- Consequências: rodar os testes do backend exige Docker. O POM fixa a versão da API do Docker em 1.43.
- Onde ver: [Testes (backend)](../backend/README.md#testes)

## D-067: Bug corrigido vira teste de regressão com data
- Data: 20/10/2026 ([PR #44](https://github.com/Piggubr/cofrinho-app/pull/44))
- Situação: Valendo
- Contexto: alguns bugs só aparecem com a stack inteira de pé (o 401 no login de 14/10, o cookie do refresh, CORS).
- Decisão: `scripts/smoke.sh` sobe a stack como vai para o servidor e roda o smoke e a regressão. Corrigiu um bug que a stack pega? Um teste lá, com a data e o que quebrou.
- Alternativas: não registradas.
- Consequências: o CI roda os dois a cada PR.
- Onde ver: [README.md, "Testes"](../README.md#testes)

## D-068: Toda decisão nova vira um D-0xx no mesmo PR
- Data: 25/10/2026
- Situação: Valendo
- Contexto: a memória do projeto no Claude está desligada, então o repositório é o único lugar que toda sessão nova lê.
- Decisão: este arquivo é o registro das decisões. Quem decidir algo novo acrescenta um D-0xx no mesmo PR, e o `AGENTS.md` da raiz (antes `CLAUDE.md`) manda ler este arquivo antes de mudar algo.
- Alternativas: decisões espalhadas em PRs e documentos fora do repositório.
- Consequências: decisão antiga nunca é apagada; se mudar, vira "Substituída por".
- Onde ver: [AGENTS.md](../AGENTS.md)

## D-089: App iOS nativo junta na `feature/ios-nativo` antes da `develop`
- Data: 27/10/2026
- Situação: Valendo
- Contexto: as etapas do iOS nativo saem uma por PR, empilhadas umas nas outras, e o Dudu quer testar o app com tudo junto antes de levar para a `develop`.
- Decisão: os PRs das etapas (`swift/etapa-N`) vão para a `feature/ios-nativo`, criada a partir da `develop`. Quando o conjunto estiver testado, um PR leva a `feature/ios-nativo` para a `develop`, pelo caminho normal da D-061.
- Alternativas: cada etapa direto na `develop`, que levaria app pela metade para a branch que junta as features.
- Consequências: a `feature/ios-nativo` precisa receber a `develop` de tempos em tempos para não divergir. O CI do iOS (`ios-nativo.yml`) roda em PR para qualquer branch.
- Onde ver: [ios-nativo/AGENTS.md](../ios-nativo/AGENTS.md), [branches.md](branches.md)

---

## D-137: Etapas do Android juntam em `feature/android-nativo`
- Data: 27/10/2026
- Situação: Valendo
- Contexto: o app Kotlin vai crescer por várias etapas (A0 a A9) antes de estar pronto para substituir o Capacitor (D-057).
- Decisão: cada etapa sai numa `android/etapa-N` a partir da `feature/android-nativo`, com PR para ela. A `feature/android-nativo` vai para a `develop` por PR quando o Dudu pedir.
- Alternativas: PR de cada etapa direto para a `develop`, como no plano original.
- Consequências: a `feature/android-nativo` precisa receber a `develop` de tempos em tempos para não divergir. O workflow `android-nativo.yml` roda em PR para qualquer branch.
- Onde ver: `android-nativo/AGENTS.md`, `docs/branches.md`

# Perguntas para o Dudu

Decisões que parecem tomadas, mas sem o porquê escrito em lugar nenhum. Quando a resposta
vier, ela entra como Contexto ou Alternativas da decisão citada (ou vira uma decisão nova).

1. **O que precisa acontecer para religar o Open Finance e o leitor próprio de nota?** Por
   exemplo, um número de assinantes Premium ou uma receita mínima. (D-045, D-047)

As oito perguntas de 25/10/2026 foram respondidas em 26/10/2026 e estão em D-001, D-006,
D-008, D-045, D-047, D-049, D-069, D-070 e D-071.

## D-095: Etapa 9 do iOS: abrir com o perfil guardado e empilhar no texto grande
- Data: 27/10/2026
- Situação: Valendo
- Contexto: etapa 9 do plano iOS (acabamento antes do TestFlight 2.0.0). Abrindo o app, a sessão esperava a renovação do token na rede antes de mostrar qualquer tela, então nem o Painel guardado aparecia antes da resposta do servidor; o plano pede menos de 1 segundo até o Painel com cache. A auditoria de acessibilidade (a mesma do Accessibility Inspector) e os prints no maior tamanho de texto mostraram valores e palavras quebrados no meio em linhas lado a lado, o calendário com os dias partidos e o anel das metas estourando.
- Decisão: com o perfil guardado no aparelho, o app abre logado na hora, com o que cada tela guardou, e a renovação segue por trás; só o refresh recusado (401) encerra a sessão, e sem rede ou com o servidor fora a sessão continua. As chamadas feitas antes de o token chegar esperam a renovação em curso, em vez de levar um 401 cada uma. Nos tamanhos de texto de acessibilidade, as linhas lado a lado viram uma embaixo da outra (`LadoALado`), o seletor de mês encurta o nome ("Out. de 2026" ou "10/2026", lendo o nome inteiro no VoiceOver), e o calendário e o número dentro do anel param no tamanho xxLarge e xxxLarge (o VoiceOver lê cada dia e o percentual). As estrelas viram um só elemento ajustável no VoiceOver, e os avisos que somem sozinhos são lidos na hora. O alvo `PigguUITests` roda a auditoria em todas as telas (texto padrão, maior e escuro), tira os prints e mede a abertura pelo intervalo "Abrir ate o Painel" (os_signpost). A versão nativa é a 2.0.0 (D-057), build 2.
- Alternativas: manter a espera pela renovação (o Painel guardado só servia sem internet); limitar o tamanho do texto no app inteiro, que tira o Dynamic Type de quem precisa dele.
- Consequências: quem teve a sessão revogada em outro lugar vê por um instante o que estava guardado antes de voltar ao login, como já acontecia sem internet; a trava com Face ID continua cobrindo a tela. Medido no simulador com a build otimizada e o cache cheio: 0,63 a 0,75 s do `init` do app ao Painel com dados, também com 3.000 gastos no mês; o carregamento do sistema antes do `init` no simulador não representa o aparelho e precisa ser conferido no iPhone pelo Instruments (App Launch). Os avisos de contraste em textos sob a barra de abas de vidro e nos rótulos de seção do sistema ficam como estão.
- Onde ver: `ios-nativo/Piggu/Core/Auth/Sessao.swift`, `ios-nativo/Piggu/Core/Design/LadoALado.swift`, `ios-nativo/Piggu/Core/Sistema/Desempenho.swift`, `ios-nativo/PigguUITests/`

## D-096: CI do iOS nativo no Xcode 27
- Data: 27/10/2026
- Situação: Valendo
- Contexto: o `macos-latest` do GitHub ainda vem com o Xcode 26.6 (SDK do iOS 26.5), e o app usa APIs do iOS 27 desde a etapa 4 (arrastar os cartões do Painel). O build da CI quebrava em todos os PRs das etapas 4 a 9, embora compilasse no Mac do Dudu, que tem o Xcode 27. O archive da 2.0.0 também sai do Xcode 27.
- Decisão: o job do iOS nativo roda no runner `xcode-27` do GitHub, com o mesmo Xcode do archive.
- Alternativas: cercar as APIs do iOS 27 com `#if compiler(>=6.4)`, o que faz a CI testar um app diferente do enviado.
- Consequências: o `xcode-27` ainda é uma imagem de prévia do GitHub e pode demorar mais na fila. Quando o `macos-latest` passar a ter o Xcode 27, o job volta para ele.
- Onde ver: `.github/workflows/ios-nativo.yml`

## D-097: Topo das abas com a marca, a busca e o assistente; trava em janela própria
- Data: 27/10/2026
- Situação: Valendo
- Contexto: no primeiro teste no iPhone (build 2.0.0 Ad Hoc), o Dudu achou o topo vazio, sentiu falta da IA e não conseguiu fechar o teclado do valor depois de o aparelho bloquear. A revisão de paridade da etapa 9 percorreu só as rotas, e o assistente e a busca do site ficam no cabeçalho, sem rota. O SwiftUI não fecha o teclado ao tocar fora, e o teclado numérico não tem tecla para fechar. A trava do Face ID era um overlay na raiz, e folhas como o lançar gasto abrem por cima dele. O Dudu também pediu para criar categoria nas regras de categoria e para a barra de abas não sumir ao rolar.
- Decisão: cada aba ganha o cabeçalho do site: o ícone do app que a pessoa escolheu no Perfil, à esquerda, ocupando uma bolha de vidro, sem o nome ao lado (volta ao Painel) e, à direita, a busca global (telas, gastos de todos os meses pelo servidor, lugares, filmes e compras) e o assistente de IA, numa folha, com a mesma autorização, os mesmos limites e a conversa só no aparelho por 30 dias (no cache, que sai ao sair da conta). Tocar fora de um campo ou arrastar a lista fecha o teclado no app inteiro. A trava abre numa janela própria, acima de qualquer folha, e fecha o teclado ao travar. As regras de categoria usam o mesmo campo do lançar gasto, com "+ Nova categoria…". A barra de abas fica sempre inteira, e encolher ao rolar vira um ajuste no Perfil, desligado.
- Alternativas: uma aba própria para o assistente, que tirava espaço de outra aba; o botão OK sobre o teclado numérico, que o iOS 27 não mostrou numa folha (`ToolbarItemGroup(placement: .keyboard)`).
- Consequências: o link de um gasto aceita o mês (`piggu://gastos?id=...&mes=aaaa-mm`); sem ele, continua o mês atual, como no Spotlight. Na demonstração o assistente responde com um texto de exemplo.
- Onde ver: `ios-nativo/Piggu/Telas/Topo/`, `ios-nativo/Piggu/Core/Sistema/Janela.swift`, `ios-nativo/PigguUITests/TopoETecladoUITests.swift`, `ios-nativo/Piggu.xcodeproj/project.pbxproj` (`INFOPLIST_KEY_NSCameraUsageDescription`)

## D-098: O + do iOS nativo abre as opções, como no site
- Data: 28/10/2026
- Situação: Valendo
- Contexto: no app Capacitor, o + abre um balão com Lançar gasto, Lançar receita e Foto do recibo. No nativo, o + abria direto o gasto, e a receita só saía pelo botão da aba Receitas. O Dudu sentiu falta no teste do iPhone.
- Decisão: o + vira um menu com Lançar gasto e Lançar receita, de qualquer aba. A receita abre a mesma folha da aba Receitas, que agora busca a família ela mesma, para saber se mostra "Compartilhada". A foto do recibo fica para um PR à parte, porque precisa de câmera, permissão e consentimento, e no gasto o nativo já lê a nota pela câmera.
- Alternativas: tocar no + lança gasto e segurar abre o menu, que é mais rápido para o gasto, mas esconde a receita; o + da aba Receitas lançar receita, que muda o botão conforme a aba.
- Consequências: o gasto passa a pedir um toque a mais pelo +. O atalho, a Siri, o widget e o link `piggu://gasto` continuam abrindo o gasto direto.
- Onde ver: `ios-nativo/Piggu/Core/Design/Vidro.swift` (`BotaoDeLancar`), `ios-nativo/Piggu/Telas/PrincipalView.swift`, `ios-nativo/PigguUITests/TopoETecladoUITests.swift`, `ios-nativo/Piggu.xcodeproj/project.pbxproj` (`INFOPLIST_KEY_NSCameraUsageDescription`)

## D-099: Mês que acompanha o puxar, barras por categoria num desenho só e vazios dos cartões no centro
- Data: 28/10/2026
- Situação: Valendo
- Contexto: os primeiros testers do TestFlight acharam três coisas. Ao puxar para recarregar, a lista descia e o seletor de mês ficava parado no topo. Nos gráficos por categoria (Relatórios do mês e do ano, Por categoria no Painel), o valor ficava colado no fim da barra e o nome solto em cima, com folgas diferentes em cada gráfico. E os botões de primeiro passo dos cartões do Painel não tinham padrão: "Fazer o primeiro depósito" no centro e "Criar o primeiro objetivo" à esquerda.
- Decisão: o seletor de mês continua flutuando no topo, mas desce junto com a lista ao puxar (`comSeletorDeMes`, pela geometria da rolagem, no iOS 18 ou mais novo), nas sete telas com mês. As barras por categoria viram um componente só (`BarrasPorCategoria`): o nome à esquerda e o valor à direita na mesma linha, e a barra embaixo, de 8 pt, contra a maior, com o traço do mês anterior quando houver. O desenho é o mesmo das barras de orçamento e de objetivo. O vazio de um cartão do Painel (`VazioDoCartao`) fica no centro, como o vazio das listas: ícone com título, texto curto e o botão pequeno.
- Alternativas: o mês como primeiro item da lista, que desce ao puxar mas some ao rolar (o Dudu preferiu fixo); manter o Swift Charts com mais folga, que segue cortando o valor com nomes longos e textos grandes; os vazios à esquerda, como o resto do cartão.
- Consequências: no iOS 17 o mês segue parado ao puxar. O gráfico do ano, mês a mês, continua no Swift Charts.
- Onde ver: `ios-nativo/Piggu/Core/Design/SeletorDeMes.swift`, `ios-nativo/Piggu/Telas/Componentes/Componentes.swift`

## D-140: Importar extrato no app iOS, sem passar pelo site
- Data: 29/10/2026
- Situação: Valendo
- Contexto: pela D-090, "Importar extrato" (vazio de Gastos e guia de primeiros passos) abria o `piggu.com.br/gastos#importar` no Safari. Quem testou achou que era bug: tocava num botão do app e caía no site.
- Decisão: a importação de OFX ou CSV fica nativa, numa folha (`ImportarExtratoView`) aberta pelos Gastos (uma linha acima das regras de categoria) e pelo guia do Painel. Segue o `importar-extrato.ts`: o arquivo vem do app Arquivos (`fileImporter`), até 2 MB, lido em UTF-8 e, se não for UTF-8 válido, em Latin-1; a prévia (`POST /expenses/import/preview`) vem com o já importado desmarcado; cada linha troca de categoria e todas podem ir para uma conta; `POST /expenses/import` grava os marcados e mostra importados e pulados. Substitui essa parte da D-090. Com isso o `LinkDoSite` ficou sem uso e saiu.
- Alternativas: esconder o botão no iOS (a pessoa teria que lembrar do site); manter o link com um aviso de que abre o site.
- Consequências: o OFX não tem tipo do sistema, então o `Info.plist` declara o `com.intuit.ofx` (`.ofx` e `.qfx`); sem isso, o `.ofx` poderia aparecer apagado no app Arquivos. O "Trazer do banco" (Open Finance, Premium) e o "Exportar CSV do mês" desse bloco do site não entram aqui: o CSV já sai pelos Relatórios, e o do banco fica para depois. Nenhuma rota nova no backend.
- Onde ver: `ios-nativo/Piggu/Telas/Gastos/ImportarExtratoView.swift`, `ios-nativo/Piggu/Telas/GastosView.swift`, `ios-nativo/Piggu/Telas/Painel/PrimeirosPassos.swift`

## D-141: iPhone deitado, aba e pilhas por janela (iPhone Duo)
- Data: 29/10/2026
- Situação: Valendo
- Contexto: o iPhone Duo aberto pede a tela deitada, e o projeto do iOS nativo só aceitava retrato no iPhone. Ao abrir e fechar o aparelho, ou com duas janelas do Piggu lado a lado, a aba e a tela aberta não podiam se perder nem ser a mesma nas duas janelas.
- Decisão: o iPhone aceita retrato e as duas paisagens. Sem o retrato de cabeça para baixo, que é o padrão da Apple no iPhone. A aba e as pilhas do Painel e do Mais ficam no `@SceneStorage` de cada janela. As pilhas são guardadas como texto (`orcamento,cartoes`), e uma tela que não existe mais some da pilha. A sessão continua sendo uma só para o app: a segunda janela não restaura de novo. Na tela estreita (a de fora do Duo e o iPhone mini), quando não cabem lado a lado, as ações da linha do filme descem para baixo do título e os botões de foto (galeria e câmera) ficam um embaixo do outro. O cartão do leitor de nota tem no máximo 520 pt de largura com a tela deitada.
- Alternativas: só retrato, que deixa o Duo aberto de lado; guardar a aba no `@AppStorage`, que faria as duas janelas pularem juntas.
- Consequências: o simulador do iPhone Duo do Xcode 27.1 não dobra nem gira, então a troca de tamanho é testada girando o iPhone (`GirarUITests`), e abrir e fechar o Duo fica para o aparelho. As pilhas das abas Gastos, Receitas e Relatórios não são guardadas, porque não empilham telas. As folhas abertas (lançar gasto, receita) não voltam se o sistema fechar a janela.
- Onde ver: `ios-nativo/Piggu.xcodeproj/project.pbxproj` (`INFOPLIST_KEY_UISupportedInterfaceOrientations_iPhone`), `ios-nativo/Piggu/Telas/PrincipalView.swift`, `ios-nativo/Piggu/Telas/TelaDoMais.swift` (`Binding.guardada`), `ios-nativo/Piggu/Telas/Estilo/FilmesView.swift`

## D-142: Revogar o Entrar com Apple ao excluir a conta
- Data: 29/10/2026
- Situação: Valendo
- Contexto: a Apple exige, para app com o Entrar com Apple, que excluir a conta revogue o acesso dado ao app (Diretriz 5.1.1(v)). A D-072 deixou isso para depois, e a revisão da Apple recusaria o app sem ele.
- Decisão: o app manda o `authorizationCode` em `codigo` no `POST /api/auth/apple`. O identity troca o código por um refresh token da Apple (`/auth/token`) e o guarda na conta (`users.apple_refresh_token`, com o Bundle ID em `apple_client_id`). Ao excluir a conta, manda esse token para `/auth/revoke`. Os dois pedidos levam um client secret: um JWT ES256 de 5 minutos assinado com uma chave `.p8` com o Entrar com Apple ligado (`APPLE_TEAM_ID`, `APPLE_KEY_ID`, `APPLE_CHAVE`). Pode ser a mesma chave do APNs, se ela tiver o Entrar com Apple marcado. A troca é refeita a cada login com a Apple, então fica sempre o token mais novo. Se a Apple recusar ou estiver fora do ar, nem o login nem a exclusão param: a falha fica no log.
- Alternativas: pedir o Entrar com Apple de novo na hora de excluir e trocar o código ali, sem guardar token, o que não cobre quem exclui pelo site; guardar o token cifrado como o CPF, o que não vale a pena, porque o token sozinho não serve sem a chave `.p8` do Piggu.
- Consequências: contas que entraram com a Apple antes desta mudança só ganham o token no próximo login com a Apple. Sem as três variáveis, o servidor não guarda token nem revoga, e o login segue igual. O token não vai no arquivo de "exportar meus dados", porque é uma credencial e não um dado da pessoa.
- Onde ver: `backend/piggu-identity/.../apple/RevogacaoDaApple.java`, `.../domain/MinhaContaService.java` (`excluir`), `.../domain/AuthService.java` (`entrarComApple`), `ios-nativo/Piggu/Core/Auth/EntradaComApple.swift`

## D-151: O Xcode só entra com opção ligada, e o deploy exige o modo de produção
- Data: 01/11/2026
- Situação: Valendo
- Contexto: a auditoria de segurança (run-1) achou que as proteções de produção dependem de `PIGGU_AMBIENTE=producao`. Com o valor faltando ou escrito diferente, o identity aceitava o verificador do Xcode da App Store, que não confere assinatura, e o webhook aberto `/api/billing/webhooks/app-store` daria ou tiraria o Premium de qualquer conta. As outras proteções (senha do banco, chave do CPF, chave do JWT, links no log) também se desligavam sem aviso.
- Decisão: o verificador do Xcode só entra com `piggu.app-store.aceitar-xcode=true` (`APP_STORE_ACEITAR_XCODE`), desligado por padrão e nunca ligado no servidor. O `deploy/atualizar.sh` recusa subir se o `backend/.env` não tiver `PIGGU_AMBIENTE=producao`.
- Alternativas: inverter todas as proteções para valer quando o modo não é `dev`, o que quebraria o desenvolvimento e os testes, que não definem o modo.
- Consequências: no desenvolvimento, quem testa compra pelo StoreKit do Xcode liga a opção à mão. Um servidor sem a linha no `.env` para de receber deploy até ela entrar.
- Onde ver: `backend/piggu-identity/.../billing/AppStoreLoja.java`, `backend/piggu-identity/src/main/resources/application.yml`, `deploy/atualizar.sh`

## D-152: O link de confirmação só confirma com a sessão da própria conta
- Data: 01/11/2026
- Situação: Valendo
- Contexto: qualquer pessoa pode cadastrar o e-mail de outra com uma senha dela. O login com Google ou Apple e o link de nova senha devolvem a conta ao dono (`devolverAoDono`), mas o link de confirmação só marcava o e-mail como confirmado, e a senha de quem cadastrou continuava valendo (pré-tomada de conta).
- Decisão: `POST /api/auth/confirmar-email` segue aberto, mas conta com senha só confirma quando o pedido vem com a sessão dela. Sem sessão, ou com a de outra conta, a resposta é 403 `ENTRE_PARA_CONFIRMAR`, e o link continua valendo. O site renova a sessão antes de mandar o pedido, e o iOS passa a mandar o token quando há sessão (o Android já mandava).
- Alternativas: apagar a senha ao confirmar, o que tiraria a senha de quem se cadastrou certo e abriu o link em outro aparelho; pedir a senha na página do link, que daria mais tela nos três apps para o mesmo efeito.
- Consequências: quem abre o link num aparelho sem sessão vê "entre no Piggu com a conta deste e-mail e abra o link de novo". Quem não sabe a senha usa "esqueci a senha" ou o Google, que já devolvem a conta ao dono.
- Onde ver: `backend/piggu-identity/.../domain/ConfirmacaoDeEmail.java`, `.../api/AuthController.java`, `frontend/src/app/core/auth/auth.service.ts`, `ios-nativo/Piggu/Core/Auth/Sessao.swift`

## D-153: A chave de upload do Android só no ambiente assinatura-android, na main
- Data: 01/11/2026
- Situação: Valendo
- Contexto: o job `aab` de `android-nativo.yml` rodava em todo PR que mexe no Android, com a chave de upload do Play e as senhas, executando o Gradle do próprio PR. Qualquer código de PR podia levar a chave.
- Decisão: o job `aab` só roda à mão (`workflow_dispatch`) na `main`, no ambiente `assinatura-android`. Os quatro secrets `PIGGU_UPLOAD_*` passam a ser secrets desse ambiente, que só libera para a `main`. Os PRs seguem compilando todas as variantes no job `build`, sem chave.
- Alternativas: deixar o `if` sem ambiente, o que não protege, porque quem pode empurrar um workflow para outra branch ainda leria um secret do repositório.
- Consequências: o AAB para o Play Console sai de "Run workflow" na `main` (D-135). No GitHub é preciso criar o ambiente `assinatura-android` com a regra de branch `main`, mover os quatro secrets para ele e apagar os do repositório.
- Onde ver: `.github/workflows/android-nativo.yml`

## D-154: O histórico de mudanças vai com a pessoa, e o que é só dela fica só com ela
- Data: 01/11/2026
- Situação: Valendo
- Contexto: quando um membro saía, era removido ou excluía a conta, os eventos de auditoria dele ficavam na família sem autor, e o titular e o parceiro passavam a ver até 400 dias de gastos que nunca puderam ver. Os eventos de orçamento e de meta do mês, que são só da pessoa (`SO_DA_PESSOA`), apareciam para o titular que vê os menores.
- Decisão: no financeiro, `eventos_de_auditoria` é tabela pessoal: vai com a pessoa quando ela muda de família e sai quando ela é excluída. No identity, os eventos da conta (`conta`) saem com a pessoa, e os da família (entrou, mudou de papel) ficam sem autor. Os eventos de `orcamento`, `meta` e `conta` só aparecem, no histórico e na exportação, para quem os fez. As migrações apagam os eventos sem autor que já existiam no financeiro e os de `conta` no identity.
- Alternativas: manter os eventos sem autor só para quem foi excluído, como dizia o javadoc antigo, o que ainda mostraria ao titular o que ele nunca viu.
- Consequências: o titular deixa de ver no histórico o que um membro excluído fez. A exportação do identity passa a levar o mesmo que a tela mostra.
- Onde ver: `backend/piggu-common/.../auditoria/TrilhaDeAuditoria.java`, `.../dados/DadosDaFamilia.java`, `backend/piggu-finance/.../config/DadosDoTitularConfig.java`, `V25__historico_vai_com_a_pessoa.sql` (finance), `V38__dados_da_conta_vao_com_a_pessoa.sql` (identity)

## D-155: A ordem da App Store é por conta, e o Google Play guarda o token que vale
- Data: 01/11/2026
- Situação: Valendo
- Contexto: a ordem dos eventos da App Store era guardada por família (`billing_event_at`). Depois de um reembolso, quem pagou podia ir para uma família nova e reenviar a transação de antes do reembolso, reativando o Premium. No Google Play, o fim de um token era tratado como "token antigo" sempre que o Premium guardado vencia depois dele, e assim a revogação do token que vale podia ser ignorada.
- Decisão: a conta guarda a hora do último evento da App Store (`users.app_store_event_at`), e transação ou aviso mais antigo é ignorado, em qualquer família. A família guarda o `purchaseToken` do Google Play que deu o Premium (`households.play_purchase_token`). Só o fim de outro token é ignorado; sem token guardado (Premium de antes desta mudança), vale a regra antiga do vencimento.
- Alternativas: perguntar o estado à App Store Server API a cada transação, o que exige outra chave e deixa a compra dependente da Apple estar no ar.
- Consequências: a primeira compra do Google depois deste deploy grava o token. Uma transação da Apple restaurada com assinatura antiga não muda nada quando já chegou um aviso mais novo.
- Onde ver: `backend/piggu-identity/.../billing/AssinaturaService.java`, `.../domain/UserAccount.java`, `.../domain/Household.java`, `V39__ordem_das_lojas.sql`

## D-156: Leitura de nota que o Gemini já leu conta na cota
- Data: 01/11/2026
- Situação: Valendo
- Contexto: a cota grátis de leitura de nota era devolvida em qualquer falha (D-074), inclusive quando o Gemini já tinha lido a foto, e cobrado, mas não achou itens. Com o leitor próprio desligado (D-047), uma conta grátis lia sem limite mandando fotos sem nota.
- Decisão: a falha depois da chamada paga (`LeituraCobrada`, sem itens; `RespostaCobrada`, resposta fora do formato) mantém a leitura na cota. As falhas antes da chamada (Gemini desligado, sem consentimento, sem conexão, erro da API) seguem devolvendo.
- Alternativas: contar toda tentativa, o que puniria quem pegou a API fora do ar.
- Consequências: no gratuito, uma foto sem nota gasta uma das leituras do mês.
- Onde ver: `backend/piggu-finance/.../integration/LeitorDeRecibos.java`, `.../integration/GeminiReceiptReader.java`

## D-157: Aviso por e-mail só para endereço confirmado
- Data: 01/11/2026
- Situação: Valendo
- Contexto: uma conta cadastrada por senha com o e-mail de outra pessoa podia ligar os avisos por e-mail. O lembrete diário mandava a esse endereço, pelo remetente do Piggu, o texto das contas fixas e dos a receber que a conta escreveu.
- Decisão: ligar o aviso por e-mail exige o e-mail confirmado (`EMAIL_NAO_CONFIRMADO`), como o aparelho de push. O lembrete só sai por e-mail para conta confirmada, mesmo que o aviso tenha sido ligado antes desta regra.
- Alternativas: só barrar na hora de ligar, o que deixaria quem já estava ligado recebendo.
- Consequências: quem não confirmou o e-mail recebe o 403 ao ligar o aviso e vê o pedido para confirmar.
- Onde ver: `backend/piggu-identity/.../domain/AuthService.java` (`escolherAvisos`), `.../avisos/LembretesDiarios.java`

## D-158: As ações de titular conferem o papel e a família no banco
- Data: 01/11/2026
- Situação: Valendo
- Contexto: o `FamiliaService` decidia quem é titular pelo token, que dura até 5 minutos. Quem saía da família aceitando outro convite ainda agia como titular da família antiga (removia, convidava) e renomeava a nova, onde é só membro.
- Decisão: `exigirTitular` exige, além do papel no token, que a conta no banco seja titular ou ADMIN e que a família dela seja a do token. Os convites pendentes da família só aparecem para quem é titular no banco.
- Alternativas: revogar o token de acesso na hora, o que precisaria de uma lista de tokens revogados em todos os serviços.
- Consequências: nos outros serviços, o token antigo segue valendo até vencer (5 minutos), como sempre foi.
- Onde ver: `backend/piggu-identity/.../domain/FamiliaService.java`

## D-159: Convite vencido renovado passa pelos limites
- Data: 01/11/2026
- Situação: Valendo
- Contexto: renovar o convite de um e-mail já convidado pulava o limite de 10 convites e o de 5 pessoas do plano família, e aceitar o convite não conferia a vaga. Convites vencidos voltavam a valer acima dos limites.
- Decisão: renovar convite que ainda vale segue livre. O convite vencido passa pelos mesmos limites de um convite novo. Aceitar o convite confere de novo se a família, no plano família Premium, já tem 5 pessoas.
- Alternativas: só conferir na hora de aceitar, o que deixaria a família com mais convites do que cabe.
- Consequências: uma família cheia recebe `LIMITE_DO_FAMILIA` ao renovar convite vencido ou quando alguém tenta aceitar.
- Onde ver: `backend/piggu-identity/.../domain/FamiliaService.java` (`convidar`, `aceitarConvite`)

## D-160: Poucas tentativas de CPF que já está em outra conta
- Data: 01/11/2026
- Situação: Valendo
- Contexto: o 409 `CPF_EM_USO` (D-018) diz se um CPF tem conta no Piggu, e qualquer conta sem CPF, ou o cadastro aberto, podia testar CPFs vazados um atrás do outro. O e-mail já não é revelado no cadastro.
- Decisão: a resposta continua, porque o dono do CPF precisa saber por que não entra. Mas, depois de 3 recusas em 24 horas para a mesma conta ou o mesmo IP, a próxima tentativa recebe 429 `CPF_TENTATIVAS` antes de o CPF ser procurado.
- Alternativas: responder igual com ou sem CPF em uso, o que deixaria quem tem conta duplicada sem saber o que fazer.
- Consequências: a contagem fica em memória, por instância, como as travas de login. Uma consulta isolada de um CPF segue possível, e isso é aceito.
- Onde ver: `backend/piggu-identity/.../domain/TentativasDeCpf.java`, `.../domain/MinhaContaService.java` (`prenderCpf`)

## D-161: Atrás do túnel da Cloudflare, o IP vem do CF-Connecting-IP, e IPv6 conta por /64
- Data: 01/11/2026
- Situação: Valendo
- Contexto: em produção, o tráfego chega ao Caddy pelo `cloudflared` (túnel da Cloudflare, no `docker-compose.override.yml` do servidor, com o `web` sem porta pública). O Caddy escrevia no X-Forwarded-For o IP do `cloudflared`, e todo mundo virava um IP só: o limite de 20 logins por minuto valia para o site inteiro, e 5 senhas erradas travavam a entrada por senha de uma conta para todos. E um cliente IPv6 escapava dos limites trocando o fim do endereço.
- Decisão: o Caddy confia nos proxies de `PIGGU_PROXIES_CONFIAVEIS` (no servidor, `private_ranges`, que é de onde o `cloudflared` conecta) e, vindo deles, lê o IP de quem chamou no `CF-Connecting-IP`. O X-Forwarded-For sai com esse IP só. Sem a variável, o Caddy não confia em ninguém e usa o IP da conexão, como antes. O gateway e os serviços contam IPv6 pelo /64.
- Alternativas: IPv6 na rede do compose, que só ajuda quando o Caddy publica porta direto, o que não é o caso em produção; confiar só no IP do `cloudflared`, que muda a cada recriação do container.
- Consequências: o `.env` do servidor precisa de `PIGGU_PROXIES_CONFIAVEIS=private_ranges`. Ninguém chega ao Caddy sem passar pela Cloudflare, porque o `web` não publica porta, e por isso o cabeçalho não tem como ser inventado. Se um dia o Caddy voltar a publicar porta, a variável tem que sair.
- Onde ver: `deploy/Caddyfile`, `backend/docker-compose.yml` (`web`), `backend/piggu-common/.../web/LimiteDeRequisicoes.java`, `backend/piggu-gateway/.../LimitePorIpGlobalFilter.java`

## D-162: Siri, widget e busca do iPhone respeitam o bloqueio e a trava
- Data: 01/11/2026
- Situação: Valendo
- Contexto: o atalho "Quanto gastei" falava o gasto e o limite do mês com o iPhone bloqueado e com a trava do Piggu ligada. E o resumo do widget e a busca do iPhone podiam ser regravados com os dados da conta depois de sair dela, quando a resposta da API chegava atrasada.
- Decisão: o atalho pede o iPhone desbloqueado (`authenticationPolicy = .requiresAuthentication`) e, com a trava do Piggu ligada, manda abrir o app. Com a trava ligada, o app não grava o resumo do widget nem indexa os gastos na busca. A atualização só grava se a mesma pessoa continua na sessão depois das respostas.
- Alternativas: pedir o Face ID dentro do atalho, o que a Siri não mostra sem abrir o app.
- Consequências: com a trava ligada, os widgets ficam sem números e a busca do iPhone não acha os gastos.
- Onde ver: `ios-nativo/Piggu/Core/Sistema/Siri.swift`, `ios-nativo/Piggu/Core/Sistema/AtualizadorDoSistema.swift`

## D-163: Piso de cobertura nos apps nativos, que só sobe até 85%
- Data: 02/11/2026
- Situação: Valendo
- Contexto: só o backend tinha piso de cobertura. Medido em 02/11/2026, o Android tinha 77,9% das linhas cobertas e o iOS 7,5% com os testes de unidade (52% somando os de interface, que levam uns 26 minutos).
- Decisão: o CI de cada app confere um piso de linhas cobertas do app inteiro, telas incluídas: Kover no Android (`koverVerify`, piso no `build.gradle.kts` da raiz) e `xccov` no iOS (piso no `ios-nativo.yml`). O piso só sobe, até chegar a 85%. No iOS, a cobertura vem dos testes de unidade (`PigguTests`), que também renderizam as telas; os testes de interface continuam fora do CI. Fica fora da conta só o que não escrevemos ou não é do app: código gerado (Hilt, Room, Compose, recursos), o perfil de inicialização e a API falsa de `:core:testing`, que os próprios testes exercitam.
- Alternativas: rodar os testes de interface do iOS no CI, que já dariam 52%, mas somariam meia hora de macOS a cada PR.
- Consequências: um PR que baixa a cobertura quebra o CI. Cada PR seguinte sobe o piso até onde a cobertura chegou.
- Onde ver: `android-nativo/build.gradle.kts`, `.github/workflows/android-nativo.yml`, `.github/workflows/ios-nativo.yml`

## D-164: Painel com "Ainda dá para gastar" fixo e quatro abas no celular
- Data: 02/11/2026
- Situação: Valendo no Android, no iOS e no site (que também é o app Capacitor)
- Contexto: quem testou o app disse que não entende o Painel, não acha as coisas e não sabe por onde começar. O Painel tinha nove cartões possíveis e nenhum dizia o que fazer agora, o menu tinha 18 telas, e o tour de oito passos explicava onde ficam as coisas sem pedir nenhuma ação. Das três propostas (protótipo "Três caminhos do Piggu"), ficaram a A (um número que responde "posso gastar?") e a C (primeiros passos dentro do Painel).
- Decisão:
  - No topo do Painel, fixo e fora do "Personalizar o Painel", o cartão "Ainda dá para gastar": o teto do mês menos o gasto e as contas fixas de gasto ainda não pagas. O teto é o limite do mês ou, sem limite, as receitas do mês. No mês de hoje, mostra também quanto dá por dia até o fim do mês. Passou do teto, o valor aparece negativo, em vermelho, com "Já passou do que dava para gastar este mês". Sem limite e sem receita, convida a definir um dos dois. O membro da família não vê o cartão, porque o resto do mês dele já vem zerado.
  - Logo abaixo do número, o guia de primeiros passos que já existia, até a pessoa terminar ou pular. O tour do Android não abre mais sozinho no primeiro acesso (continua no Perfil); no iOS, sai a dica de boas-vindas do Painel.
  - Os outros cartões continuam trocáveis. "Resumo do mês" e "Gasto e limite do mês" nascem desligados, porque o número do topo já diz o que eles diziam.
  - Quatro abas no celular: Painel, Lançamentos (Gastos e Receitas, com um seletor no topo), Planejar (Orçamento, Contas do mês, Relatórios e Metas do mês) e Mais. As telas de estilo de vida viram o grupo "Extras", o último do Mais.
  - Nomes: "Cofrinhos por objetivo" vira "Objetivos do cofrinho" e "Minhas metas" vira "Metas do mês".
- Alternativas:
  - A opção B (três abas por intenção) muda a navegação inteira nas três plataformas; fica para depois do teste.
  - Juntar gastos e receitas numa lista só, com filtro, exige uma tela nova; o seletor reaproveita as duas telas que existem.
- Consequências: no site, "Gasto e limite do mês" continua ligado por padrão, porque é nele que fica a troca de mês do Painel; só o "Resumo do mês" nasce desligado. No site, Relatórios abre por dentro do Planejar, com voltar, e Gastos e Receitas saem da folha do Mais, como nos apps. Quem já tinha organizado o Painel continua com a própria ordem.
- Onde ver: `android-nativo/feature/painel/` (`CartaoAindaDaParaGastar`, `EstadoDoPainel.aindaDaParaGastar`), `android-nativo/app/src/main/kotlin/br/com/piggu/app/moldura/`, `ios-nativo/Piggu/Telas/Painel/` (`CartaoAindaDaParaGastar`, `AindaDaParaGastar`), `ios-nativo/Piggu/Telas/PrincipalView.swift`, `frontend/src/app/features/dashboard/ainda-da-para-gastar.ts`, `frontend/src/app/layout/shell/` (abas e troca de Lançamentos) e os prints em `docs/prints/painel-a-c/`

## D-165: Começo do mês mostra o mês passado no Painel
- Data: 03/11/2026
- Situação: Valendo no Android, no iOS e no site (que também é o app Capacitor)
- Contexto: no dia 1º o Painel fica sem nada de gasto, e quem testou o app estranhou ("sentiram falta dos dados na tela"). A sugestão veio de um usuário: mostrar os gastos mais recentes do mês anterior.
- Decisão:
  - No mês de hoje, enquanto ele não tem nenhum gasto, aparece o cartão "Como foi outubro de 2026" logo abaixo do "Ainda dá para gastar" e dos primeiros passos. Ele fica fora do "Personalizar o Painel", porque o "Por categoria" nasce desligado e quase ninguém veria.
  - O cartão mostra, em tom apagado, as categorias do mês anterior e os cinco gastos mais recentes dele (por data e hora do registro), com "Lançar um gasto" e "Ver o ano" (Relatórios, onde está o "Ano de 2026", que continua Premium).
  - O cartão some no primeiro gasto do mês. Em meses passados nada muda, e sem gasto também no mês anterior fica o Painel de sempre.
  - O "Ainda dá para gastar" não usa o mês passado: a conta continua só com o mês de hoje.
- Alternativas:
  - Mostrar o mês passado até um dia fixo (o dia 5, por exemplo): mistura os dois meses quando a pessoa já lançou gastos.
  - Usar o vazio do "Por categoria": esse cartão nasce desligado, então a maioria não veria.
  - Um resumo do ano novo e gratuito: o "Ano de 2026" já existe em Relatórios, então o cartão só leva até lá.
- Consequências: com o mês de hoje vazio, o Painel faz uma busca a mais (os gastos do mês anterior, na mesma visão). Se ela falhar, o cartão não aparece e nada mais muda. A API não muda.
- Onde ver: `frontend/src/app/features/dashboard/dashboard.ts` (`gastosDoMesPassado`), `ios-nativo/Piggu/Telas/Painel/` (`CartaoDoMesPassado`, `ModeloDoPainel.gastosDoMesPassado`), `android-nativo/feature/painel/` (`CartaoDoMesPassado`, `EstadoDoPainel.mostraMesPassado`)

## D-166: Push no app Android nativo pelo Firebase Messaging, sem o google-services.json no repositório
- Data: 04/11/2026
- Situação: Valendo no Android
- Contexto: o backend já manda push para o Android pelo FCM (D-139), mas o app nativo nunca registrava o aparelho; quem registrava era o app Capacitor.
- Decisão:
  - O app usa só o `firebase-messaging`, para pegar o token e mostrar a notificação com o app aberto. Fechado, o próprio FCM mostra no canal "Avisos do dia", com o ícone do cofrinho.
  - Sem o plugin google-services: o build lê o `google-services.json` do caminho em `PIGGU_GOOGLE_SERVICES` e liga o Firebase com `FirebaseOptions`. O arquivo fica fora do repositório, como a chave de upload; no CI vem do secret `PIGGU_GOOGLE_SERVICES_BASE64`, no ambiente `assinatura-android`. Sem ele, e na demo, o app sai sem push.
  - `AparelhoDoPush` registra o aparelho (`POST /api/auth/me/devices`, `ANDROID`) quando a pessoa entra ou liga o aviso no celular no Perfil, a cada abertura e quando o FCM troca o token. O token fica no `CofreDaSessao`.
  - Ao sair, a `Sessao` tira o aparelho (`DELETE /api/auth/me/devices/{token}`) antes de encerrar, fora da trava, porque a rota pede o token e renová-lo também pede a trava. Falhar não impede de sair.
- Alternativas: o plugin google-services com o arquivo no repositório (mais simples, mas o projeto guarda as chaves fora dele); registrar no `AppViewModel` (a classe vive só com a tela aberta, e o `onNewToken` chega sem tela).
- Consequências: o AAB só sai com push se o secret `PIGGU_GOOGLE_SERVICES_BASE64` existir. A notificação abre o app no Painel, porque a mensagem do backend não traz uma rota (D-139).
- Onde ver: `android-nativo/core/data/.../AparelhoDoPush.kt`, `android-nativo/app/.../PushDoFirebase.kt`, `Sessao.sair`, `.github/workflows/android-nativo.yml` (job "AAB de produção")

## D-167: Regras para IA no AGENTS.md, lido pelo Claude e pelo Codex
- Data: 05/11/2026
- Situação: Valendo
- Contexto: as regras estavam só nos arquivos `CLAUDE.md`, que o Codex não lê. O `AGENTS.md` da raiz era uma cópia fora do git.
- Decisão: as regras ficam em `AGENTS.md` (raiz, `android-nativo/` e `ios-nativo/`). Cada `CLAUDE.md` tem só `@AGENTS.md`, que o Claude Code importa.
- Alternativas: manter as duas cópias (uma acaba diferente da outra); links simbólicos (falham no Windows e em alguns clones).
- Consequências: mudar uma regra é mexer só no `AGENTS.md`. As decisões antigas passam a apontar para ele.
- Onde ver: `AGENTS.md`, `android-nativo/AGENTS.md`, `ios-nativo/AGENTS.md`

## D-168: O repositório é a fonte; o segundo cérebro é a memória entre projetos
- Data: 05/11/2026
- Situação: Valendo
- Decidido por: Dudu, na conversa do projeto em 05/11/2026: deixou o Notion de lado e pediu que todas as sessões do Claude voltem a escrever no cofre "Segundo Cerebro". A checagem do número e os campos novos foram escolha do Claude, dentro da autonomia que recebeu, e valem com o merge deste PR.
- Registrado por: Claude
- Contexto: o Dudu mantém um cofre Obsidian no OneDrive como memória de longo prazo de todos os projetos. A regra de ler e registrar no cofre só estava no `~/.claude/CLAUDE.md` e no `~/.codex/AGENTS.md` de cada computador, então as sessões na nuvem não a recebiam, e de 22/10 a 05/11/2026 nada do cofrinho-app foi registrado lá. Branches em paralelo já usaram o mesmo número de decisão: as `android/etapa-*` repetiram números do iOS (commits `196c6bce` e `828c43ce`), e este PR nasceu como D-167, número que o PR #153 usou primeiro.
- Decisão:
  - Decisões técnicas, API, modelo de dados e roadmap continuam no repositório. O cofre guarda o resumo do projeto, a linha do tempo e o que liga os projetos (padrões, preferências, aprendizados), apontando para as D-xxx em vez de copiá-las.
  - A regra do cofre também fica no `AGENTS.md` (D-167), para valer em qualquer sessão que abra o projeto, local ou na nuvem, do Claude ou do Codex.
  - Antes de abrir um PR com decisão nova, conferir o maior número nas branches e PRs abertos.
  - Decisões a partir desta trazem "Decidido por" e "Registrado por". As anteriores ficam como estão.
- Alternativas: o Notion como registro compartilhado (montado e deixado de lado pelo Dudu em 05/11/2026); deixar a regra só no `~/.claude/CLAUDE.md` local, que não chega nas sessões na nuvem.
- Consequências: uma sessão na nuvem só alcança o cofre com o computador do Dudu conectado e o OneDrive aberto; sem isso, avisa que não registrou. A checagem do número reduz, mas não elimina, a colisão entre PRs abertos ao mesmo tempo.
- Reavaliar quando: o cofre sair do OneDrive, ou as colisões de número continuarem.
- Onde ver: `AGENTS.md` (seção "Segundo cérebro e outros assistentes")

## D-169: Sem réplica do banco por enquanto; aviso de falha no backup e backup antes de migrar
- Data: 05/11/2026
- Situação: Valendo
- Decidido por: Dudu, na conversa do projeto em 05/11/2026: perguntou se precisava de redundância no banco e pediu o aviso de falha e o backup antes do deploy. Os nomes das variáveis e os detalhes foram escolha do Claude e valem com o merge deste PR.
- Registrado por: Claude
- Contexto: produção é um servidor só (Oracle arm64, Postgres 16 em Docker), antes do lançamento. Já existiam o backup diário cifrado com cópia fora do servidor e o teste semanal de restauração (seção 6 da `docs/implantacao-producao.md`), mas nada avisava quando o cron falhava, e o deploy rodava migrações sem guardar o banco antes, embora o rollback não as desfaça.
- Decisão:
  - Não ter réplica do Postgres agora. Ela protege a disponibilidade, não os dados: um DELETE errado ou uma migração ruim chegam na réplica na hora. Contra perda, valem o backup fora do servidor e a restauração testada.
  - `backup.sh` e `testar-restauracao.sh` avisam um monitor de fora (healthchecks.io) pela URL em `PIGGU_BACKUP_AVISO_URL` e `PIGGU_RESTAURACAO_AVISO_URL`: `/start` ao começar e o código de saída ao terminar. O monitor alerta na falha e quando o aviso não chega.
  - `deploy/atualizar.sh` roda o `backup.sh` antes de publicar um commit que traz migração e desiste do deploy se o backup falhar. Esse backup fica só no servidor.
- Alternativas: réplica em streaming numa segunda VM (custo e manutenção, e não protege contra erro humano); WAL contínuo para o bucket (pgBackRest ou wal-g), que dá volta a qualquer minuto, deixado para depois do lançamento; `curl` no fim da linha do cron, que não avisa o início e se perde quando o crontab muda.
- Consequências: no pior caso perde-se até um dia de dados (o intervalo entre backups) e o tempo de subir uma VM nova e restaurar. Cada deploy com migração leva o tempo de um backup a mais.
- Reavaliar quando: o app tiver usuários pagantes ou quando um dia de dados perdido deixar de ser aceitável (aí, WAL contínuo); réplica só se ficar fora do ar por horas passar a ser um problema.
- Onde ver: `docs/implantacao-producao.md` (seção 6), `backend/scripts/comum-backup.sh` (`avisar`), `deploy/atualizar.sh` (`backup_antes_de_migrar`)

## D-170: Painéis de funil, receita, retenção e plataformas, só com contagens
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Dudu, na conversa de 06/11/2026: escolheu os painéis "Funil e receita", "Retenção por semana" e "Aparelhos e plataformas" (o de Open Finance ficou para depois). Como montar cada um foi escolha do Claude, dentro da autonomia que recebeu.
- Registrado por: Claude
- Contexto: o Grafana (D-036) mostrava saúde, erros e uso, mas não respondia às perguntas do dia a dia do negócio: quantos viram pagantes, quanto entra por mês, se as famílias continuam lançando e em qual app vale investir.
- Decisão:
  - Views novas no schema `analitico`, com o mesmo combinado do V32/V18: só contagens, sem e-mail, nome, documento, id ou valor em dinheiro. No identity (V40): `funil`, `conversao_por_mes`, `assinaturas_encerradas_por_dia`, `pagantes_por_plano`, `sessoes_por_plataforma`, `versoes_do_app` e `aparelhos_com_push`. No finance (V26): `familias_ativas_por_semana` e `retencao_por_semana`.
  - A receita estimada é calculada no painel, com o preço de tabela de `docs/planos-premium.md`. O banco não guarda preço, e a view continua só com contagens.
  - A família não guarda o período do plano, então ele é deduzido do vencimento: mais de 45 dias à frente conta como anual.
  - Família ativa é a que lançou um gasto ou uma receita na semana. Gasto que entrou sozinho (Open Finance, conta fixa) não conta.
  - A plataforma vem do User-Agent da sessão aberta e sai só como rótulo. A versão só passa se for número; qualquer outro texto vira "outra".
- Alternativas: guardar o preço numa tabela do banco (mais uma fonte de verdade para manter); medir a retenção por pessoa (o identity e o finance são bancos separados, sem junção).
- Consequências: mudou o preço de um plano? Atualize as consultas do painel "Funil e receita". A receita é bruta, antes da taxa da loja e dos impostos. Família excluída sai do funil e das encerradas.
- Reavaliar quando: a família passar a guardar o período do plano, ou o preço mudar com frequência.
- Onde ver: [observabilidade](observabilidade.md#painéis), `backend/observabilidade/grafana/paineis/`

## D-172: Conferir a fatura do cartão em PDF
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Dudu (06/11/2026)
- Registrado por: Claude
- Contexto: quem usa cartão quer saber se lançou tudo o que está na fatura. Digitar de novo é trabalho, e mandar o PDF inteiro para uma IA expõe dados demais e custa por leitura.
- Decisão:
  - Leitura híbrida: o servidor extrai o texto do PDF (PDFBox) e lê com regras. O Gemini só entra no Premium, quando as regras não fecham a soma, com a autorização do usuário (finalidade `GEMINI_FATURA`) e recebendo só o texto extraído, nunca o PDF. O PDF vai até 40 páginas e 5 MB, não é gravado nem entra em log. PDF escaneado (sem texto) dá erro em vez de ir ao Gemini, porque não há texto para mandar.
  - Conciliação com os gastos já lançados: mesma data com tolerância de 3 dias conta como já lançado; de 4 a 10 dias, ou empate entre candidatos, vai para "Confira", que não consome o gasto. Parcela casa pelo mesmo n/m e valor com tolerância de R$ 0,01; a data esperada é a da compra mais (n-1) meses, dentro do período do cartão com 3 dias de folga. Parcela com o mesmo n/m fora dessa janela também vai para "Confira".
  - Linhas de tarifa são reconhecidas só pelas palavras no começo da descrição (a descrição "PORTO SEGURO AUTO" continua compra). Estorno, crédito e devolução abatem da soma; pagamento e saldo anterior não entram.
  - O período do cartão sai do mês do vencimento (volta um mês quando o vencimento é antes do fechamento).
  - Ao adicionar uma parcela n/m, o app grava de n até m, como nos parcelados lançados à mão. Importar de novo a mesma fatura não duplica.
  - Plano gratuito vê só as contagens (já lançadas, faltando, para conferir), barrado no servidor, sem Gemini e sem gastar cota. O Premium vê e adiciona as linhas.
  - O consentimento usa a finalidade `GEMINI_FATURA` com a versão atual do aviso: `Consentimentos.VERSAO_DO_AVISO` não sobe. O aviso de privacidade ganha a linha "Fatura do cartão em PDF" nas três plataformas. A autorização se retira como a do recibo (`DELETE /api/expenses/import/card-statement/consent`), na linha "Fatura do cartão" das "Autorizações da IA" do perfil.
  - No Android a entrada fica só na fatura do cartão, porque o módulo de gastos não depende do de contas.
- Alternativas: mandar o PDF direto ao Gemini (expõe o documento inteiro e custa por leitura); ler só com regras, sem reserva (faturas de layout estranho ficariam sem leitura); liberar a leitura completa no gratuito (o custo da IA cresce com o uso).
- Consequências: a maioria das faturas é lida no servidor e não sai dele. Fatura que não fecha pede a autorização do envio do texto ao Google, só no Premium. O merge espera o teste com faturas reais (Nubank, Itaú, Inter e outras), porque os leitores por regra dependem do layout de cada banco.
- Reavaliar quando: algum banco mudar o layout da fatura, ou o teste com faturas reais mostrar muita linha indo para o Gemini.
- Onde ver: `docs/superpowers/specs/2026-11-06-leitor-de-fatura-design.md`, [planos Premium](planos-premium.md#divisão), `docs/api/`

## D-173: A família guarda a assinatura da Stripe que deu o Premium
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: o `customer.subscription.deleted` (ou um aviso sem pagamento) de qualquer assinatura do cliente zerava o Premium da família, mesmo quando a assinatura que pagava era outra (uma antiga que encerrou depois, por exemplo).
- Decisão: a família guarda o id da assinatura da Stripe que deu o Premium (`households.stripe_subscription_id`, V41), gravado quando um aviso pago é aplicado. O fim (aviso sem pagamento) de outra assinatura é ignorado; o da guardada derruba. Sem id guardado (Premium de antes desta mudança), vale a regra de antes. É o mesmo desenho do token do Google Play (D-155).
- Alternativas: perguntar à Stripe a assinatura viva a cada aviso, o que deixa o webhook dependente da Stripe estar no ar.
- Consequências: o primeiro aviso pago depois do deploy grava o id. Um aviso pago de outra assinatura do mesmo cliente passa a ser a assinatura guardada.
- Onde ver: `backend/piggu-identity/.../billing/AssinaturaService.java` (`aplicarWebhook`), `.../domain/Household.java`, `V41__assinatura_da_stripe.sql`

## D-174: O cadastro confere o CPF antes de olhar o e-mail
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: no cadastro por senha, o e-mail que já tem conta respondia 202 antes de o CPF ser conferido, e o e-mail novo com CPF de outra conta respondia 409 (ou 429). Quem tinha um CPF em uso descobria se um e-mail tinha conta no Piggu.
- Decisão: o CPF em uso é conferido primeiro, com o mesmo limite da D-160 (sem conta ainda, conta só pelo IP). E-mail novo ou e-mail que já tem conta recebem a mesma recusa `CPF_EM_USO`; só depois o e-mail repetido responde como cadastro novo.
- Alternativas: responder 202 a tudo e avisar por e-mail, o que deixaria o dono do CPF sem saber por que não entra (o motivo da D-160).
- Consequências: quem se cadastra de novo com o próprio e-mail e o próprio CPF recebe `CPF_EM_USO` em vez do 202 e do aviso por e-mail. Complementa D-160.
- Onde ver: `backend/piggu-identity/.../domain/AuthService.java` (`cadastrar`), `.../domain/MinhaContaService.java` (`exigirCpfLivre`)

## D-175: Lançar de novo sem mudar nada repete o id do envio
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: pela D-073 cada toque em "Lançar" gerava um `idDoEnvio` novo. Depois de um 5xx ou do tempo esgotado, o servidor podia ter gravado, e o segundo toque lançava o gasto de novo.
- Decisão: no iOS e no Android, o formulário guarda o último pedido enviado. Tocar "Lançar" de novo com o mesmo pedido repete o `idDoEnvio`, e o servidor devolve os gastos da primeira vez. Se algum campo mudou, o envio é outro e ganha id novo. Depois de lançar, o próximo pedido igual também é outro gasto.
- Alternativas: manter o id até fechar o formulário, o que juntaria um gasto editado depois do erro com o primeiro.
- Consequências: se o primeiro envio gravou e a pessoa mudou o valor antes de tocar de novo, entram os dois. O site segue com um id por toque. Complementa D-073.
- Onde ver: `ios-nativo/Piggu/Core/API/Modelos.swift` (`comIdDoEnvio`), `ios-nativo/Piggu/Telas/LancarGastoView.swift`, `android-nativo/feature/gastos/.../formulario/FormularioDeGastoViewModel.kt`

## D-176: O widget do Android também respeita a trava
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: a D-162 tirou os números dos widgets do iPhone com a trava ligada, mas o widget do Android seguia gravando o gasto e o limite do mês.
- Decisão: com a trava do Piggu ligada, o Android apaga o resumo do widget e não grava outro até a trava ser desligada, como no iOS.
- Alternativas: esconder só os valores no desenho do widget, o que deixaria os números guardados no aparelho.
- Consequências: com a trava ligada, os widgets do Android ficam sem números. Estende D-162 ao Android.
- Onde ver: `android-nativo/widget/.../AtualizadorDoWidget.kt`

## D-177: A mesma linha de extrato vale uma vez por cartão
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: a importação de extrato pulava a linha cujo id externo (FITID, coluna id ou hash da linha) já existia na família da pessoa, em qualquer conta. Dois cartões com a mesma linha (mesmo FITID ou a mesma compra no mesmo dia) ficavam com um gasto só.
- Decisão: a conta entra na chave: o índice único passa a ser família, pessoa, conta e id externo (V27), sem COALESCE, porque apagar um cartão deixa `account_id` nulo (ON DELETE SET NULL) e as linhas de dois cartões apagados colidiriam. Com nulos distintos no índice, o "sem conta" é deduplicado na aplicação: importar pula só o que já entrou na mesma conta (ou sem conta, quando não há conta). A prévia (`/import/preview` e `/import/preview-lines`) aceita `contaId`, opcional: com ele, "já importada" é só o que entrou nessa conta. O id externo continua no mesmo formato, então o que já foi importado antes desta mudança segue sendo pulado no mesmo cartão.
- Alternativas: pôr a conta dentro do id externo (`ofx:<conta>:<FITID>`), que faria a prévia deixar de marcar o que já entrou e obrigaria a conferir os dois formatos.
- Consequências: o site e os apps ainda não mandam o `contaId` na prévia; sem ele, ela marca como "já importada" a linha que entrou em qualquer cartão. Duas importações sem conta ao mesmo tempo podem repetir uma linha, porque o banco não barra nulos. Gasto importado e depois movido para outro cartão pode entrar de novo se o mesmo extrato for importado no cartão de antes.
- Onde ver: `backend/piggu-finance/.../domain/ExpenseService.java` (`importar`), `V27__importacao_por_conta.sql`

## D-178: Data do OFX com fuso vira o dia de Brasília; sem fuso fica o dia escrito
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: o OFX traz a data como `AAAAMMDDHHMMSS[-3:BRT]`. O leitor usava só os oito primeiros dígitos, ignorando o fuso (uma compra às 23h de Brasília escrita em GMT caía no dia seguinte), e uma data curta ou vazia dava 500.
- Decisão: com o fuso escrito, a hora é convertida para Brasília e o dia sai de lá. Sem fuso, fica o dia escrito, embora a especificação do OFX diga que sem fuso é GMT: banco brasileiro que omite o fuso grava a hora local, e converter jogaria toda compra da meia-noite para o dia anterior. Data que não dá para ler vira 400.
- Alternativas: seguir a especificação também sem fuso, o que mudaria o dia de quase todas as compras dos bancos que gravam `000000` sem fuso.
- Consequências: extrato sem FITID com fuso fora de Brasília pode gerar um hash diferente do de uma importação antiga (a data entra no hash) e repetir a linha uma vez.
- Onde ver: `backend/piggu-finance/.../domain/LeitorDeExtrato.java` (`diaDoOfx`)

## D-179: Todos os serviços com healthcheck, e o deploy atualiza o banking com o Open Finance ligado
- Data: 06/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: correções da auditoria do repositório que o Dudu pediu em 06/11/2026.
- Registrado por: Claude
- Contexto: só o Postgres e o identity tinham `healthcheck` no Compose, e o `esperar_saude` do `deploy/atualizar.sh` aprovava os outros só por estarem no ar, mesmo sem responder. E o banking (perfil `open-finance`) nunca era atualizado pelo deploy.
- Decisão: finance, rewards, lifestyle, media, banking e gateway ganham o mesmo healthcheck do identity (`wget` no `/actuator/health`). Com `PIGGU_OPEN_FINANCE=true` no `backend/.env`, o deploy sobe também o perfil `open-finance` e compila a imagem do banking no próprio servidor, porque o CI não a publica.
- Alternativas: publicar a imagem do banking no CI, que custa um build a mais em todo merge enquanto o Open Finance está desligado.
- Consequências: com o Open Finance ligado, cada deploy leva o tempo de compilar o banking no servidor. Se o CI passar a publicar a imagem dele, ela entra em `SERVICOS_DO_APP` e o build no servidor sai.
- Onde ver: `backend/docker-compose.yml`, `deploy/atualizar.sh` (`publicar`, `esperar_saude`)

## D-180: Anúncios não personalizados no plano gratuito dos apps, com transição de 60 dias na versão do aviso
- Data: 08/11/2026
- Situação: Valendo (textos e transição); os anúncios entram nos PRs do Android e do iOS
- Decidido por: Dudu (anúncios no plano gratuito, só nos apps, sem anúncio para menores, Europa fora dos planos, e a transição na versão do aviso)
- Registrado por: Claude
- Contexto: o Dudu quer anúncios no plano gratuito. O aviso de privacidade dizia "não mostramos anúncios", e mudar o texto exige subir a versão do aviso. O backend só aceitava a versão vigente, então cada app instalado (que leva a versão no código) deixaria de criar conta, aceitar os termos e autorizar a IA ou o banco até a pessoa atualizar.
- Decisão: só os apps nativos mostram anúncio, só no plano gratuito, só um banner adaptativo do Google AdMob nas abas Painel e Lançamentos, sempre não personalizado (`npa=1`), com classificação máxima PG, sem pedido de rastreamento no iOS e sem a permissão `AD_ID` no Android. Nenhum dado do Piggu vai para o SDK. Premium, ADMIN, a demonstração e quem tem menos de 18 anos (ou ainda não informou o nascimento) não veem anúncio; a idade sai do `nascimento` que o app já recebe, no fuso de Brasília. O site continua sem anúncios. Bloqueamos na AdMob empréstimos e crédito, apostas, criptomoedas, "dinheiro rápido", namoro e conteúdo sensível. O aviso e os termos passam à versão `2026-11-08`, e "Sem anúncios nos apps" entra na lista do Premium (`PlanoResponse`). A versão anterior (`2026-10-16`) continua aceita até 07/01/2027 no cadastro, no aceite dos termos e nos consentimentos (`Consentimentos.versaoAceita`), e o consentimento dado nela segue valendo nesse prazo. O plano das etapas está em `docs/superpowers/plans/2026-11-08-anuncios-plano-gratuito.md`.
- Alternativas: anúncio personalizado com o pedido de rastreamento da Apple, que rende mais mas pede consentimento e monta perfil a partir de um app de finanças; AdSense no site, que obrigaria a abrir a CSP e a ter cookies de terceiros; anúncio de tela cheia; subir a versão sem transição, que quebraria os apps instalados.
- Consequências: quem usa o site ou um app novo aceita os termos de novo. Na transição, quem usa um app antigo e um novo ao mesmo tempo pode ver o aceite nos dois, alternando entre as versões, até atualizar o antigo. Na próxima mudança do aviso, a vigente vira a `VERSAO_ANTERIOR` e a data limite é refeita. Sem o formulário de consentimento do Google (UMP): a distribuição é só no Brasil; publicar no Espaço Econômico Europeu ou no Reino Unido pede o UMP antes. Menores ficam sem anúncio pelo ECA Digital (Lei 15.211/2025) e pelas regras do Google para público infantil; a classificação PG fica como segunda proteção. Brasileiro usando o app na Europa: a AdMob reconhece pela localização e, sem o UMP, entrega anúncio limitado ou nenhum; o banner some (altura zero) e não há outro efeito.
- Onde ver: `backend/piggu-common/.../dados/Consentimentos.java`, `frontend/src/app/features/legal/privacidade.html` e `termos.html`, `backend/piggu-identity/.../api/dto/PlanoResponse.java`

## D-181: O app Capacitor sai do repositório; o site mantém a ponte para quem ainda tem ele instalado
- Data: 08/11/2026
- Situação: Valendo
- Decidido por: Dudu, em 08/11/2026 ("limpa as pastas do app antigo, já que não usamos mais ele")
- Registrado por: Claude
- Contexto: o iOS e o Android nativos (2.0.0) substituem o app Capacitor (D-057), que previa apagar o iOS um mês depois de o 2.0.0 estar na loja. O Dudu pediu para limpar antes.
- Decisão: saem `frontend/ios`, `frontend/android`, `frontend/capacitor.config.ts`, a arte de origem do Capacitor (`frontend/resources/icon-only.png` e `splash.png`), os workflows `ios-demo.yml`, `ios-producao.yml` e `android-demo.yml`, `docs/app-ios-demo.md` e os pacotes `@capacitor/android`, `@capacitor/ios` e `@capacitor/cli`. O `gerar-icones.mjs` passa a gerar só os ícones do site. Ficam `@capacitor/core`, `@capacitor/push-notifications` e o `core/nativo` do site: o app instalado abre o piggu.com.br no WebView (D-053), e sem essa ponte quem ainda não atualizou perde o push, as abas nativas e o ícone.
- Alternativas: esperar o prazo da D-057; apagar também a ponte do site, o que quebraria o app instalado de quem não atualizou.
- Consequências: não dá mais para gerar um binário novo do app Capacitor sem voltar a pasta do histórico do Git. A ponte do site sai quando o 2.0.0 estiver nas duas lojas e o painel de plataformas não mostrar mais acesso pelo app Capacitor.
- Onde ver: `frontend/src/app/core/nativo/`, `frontend/package.json`

## D-182: Rotas de ADMIN pedem o código do app autenticador
- Data: 08/11/2026
- Situação: Valendo
- Decidido por: Claude, dentro da autonomia que recebeu: o Dudu pediu em 08/11/2026 para fechar os itens da conferência de segurança e LGPD, entre eles "ADMIN sem MFA".
- Registrado por: Claude
- Contexto: o ADMIN entra só com senha, Google ou Apple. As duas rotas que só ele usa (`GET /api/users` e `PATCH /api/users/{id}`) devolvem o e-mail de todas as contas e desativam qualquer uma. Nenhum app nem o site chamam essas rotas; o operador usa pelo terminal.
- Decisão: cada chamada a `/api/users` leva no cabeçalho `X-Codigo-Admin` o código de 6 dígitos (TOTP, RFC 6238, SHA-1, 30 s) do segredo base32 em `PIGGU_ADMIN_TOTP`. Vale o passo anterior e o seguinte, o mesmo passo não vale duas vezes, e 5 erros seguidos bloqueiam por 15 minutos. Sem o segredo, as rotas recusam sempre. Código errado ou ausente dá 403 com `codigo: CODIGO_DO_ADMIN`. O resto do que o ADMIN faz (as rotas de titular da própria família) não muda.
- Alternativas: verificação em duas etapas no login do ADMIN, com cadastro do autenticador e uma etapa nova no site, no iOS e no Android, para proteger as mesmas duas rotas; um segredo por conta no banco, que só faz diferença com mais de um operador.
- Consequências: o segredo é um só para todos os ADMIN; com mais de um operador, vira um por conta. Se um dia o site ganhar uma tela de administração, o `X-Codigo-Admin` entra no `allowedHeaders` do CORS do gateway.
- Onde ver: `backend/piggu-identity/.../domain/CodigoDoAdmin.java`, `UserController.java`

## D-183: A tertiary do Chiclete no Android sai da paleta rosa
- Data: 08/11/2026
- Situação: Valendo
- Decidido por: Dudu, em 08/11/2026
- Registrado por: Claude
- Contexto: o esquema Vibrant (D-102) gira o tom da cor terciária, e no Chiclete ela saía um terracota (`#8B4E3A`) que não existe no site. Ela aparece nas estrelas das avaliações e nos avisos em `tertiaryContainer`.
- Decisão: no Chiclete, a paleta terciária sai do `--destaque-3` do site (`#a1005a`): `tertiary` `#B31A67` no claro e `#FFB0CA` no escuro. As outras 12 cores continuam com a terciária do Vibrant.
- Alternativas: usar o mesmo croma do Vibrant com o tom rosa, que deixava um rosa acinzentado.
- Consequências: no Chiclete, as estrelas e os avisos terciários ficam rosa-escuro, perto da cor principal.
- Onde ver: `android-nativo/core/designsystem/gerar-cores.mjs` (`terciaria`), `Cores.kt`

## D-185: A edição do gasto muda também a data
- Data: 10/11/2026
- Situação: Valendo
- Decidido por: Dudu, em 10/11/2026 ("no editar não tem como editar a data")
- Registrado por: Claude
- Contexto: o `PUT /api/expenses/{id}` só mudava item, categoria, valor e o compartilhado. Gasto lançado no dia errado precisava ser apagado e lançado de novo.
- Decisão: o `UpdateExpenseRequest` ganha `data` (aaaa-mm-dd), opcional: nula mantém a data. O iOS e o Android mostram a data na edição e só mandam o campo quando ela mudou. Na parcela, muda só aquela parcela.
- Alternativas: mudar a data de todas as parcelas juntas, que mexe em meses que a pessoa não está vendo.
- Consequências: o gasto pode trocar de mês; a tela recarrega e ele some do mês aberto. O site ainda não mostra a data na edição.
- Onde ver: `backend/piggu-finance/.../domain/ExpenseService.java` (`atualizar`), `ios-nativo/Piggu/Telas/Gastos/EditarGastoView.swift`, `android-nativo/feature/gastos/.../lista/Partes.kt` (`EditarGasto`)

## D-186: Fundo preto opcional no modo escuro
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: Dudu, em 11/11/2026 ("achei excelente, pode seguir com isso")
- Registrado por: Claude
- Contexto: no escuro, o fundo das telas é um cinza bem escuro puxado para a cor do tema (`#14060D` no Chiclete). Parte das pessoas prefere o preto puro, que economiza bateria em telas OLED e é o fundo escuro do próprio iOS.
- Decisão: Perfil > Aparência ganha "Fundo preto no modo escuro", desligado por padrão e guardado no aparelho (`piggu_fundo_preto`). Ligado, só o fundo das telas vira `#000` no escuro (no Android, também o `surface`). Cartões, campos, bordas e barras ficam como estão, com a cor do tema, porque já sobressaem no preto. Nenhuma cor perde contraste num fundo mais escuro, então o `ContrasteTest` e os ajustes da D-134 continuam valendo. No site, a barra do navegador também fica preta.
- Alternativas: trocar o fundo escuro de todos para preto (perde o tom do tema e pode deixar um rastro ao rolar em OLED); preto com os cartões um degrau mais claros (não precisou).
- Consequências: com o modo Claro a opção fica desligada. Os widgets do iOS e do Android também ficam pretos no escuro (no Android, pelo `secondaryContainer`, de onde o Glance tira o fundo do widget); mudam quando o app grava o resumo de novo, o que a chave já pede.
- Onde ver: `ios-nativo/Compartilhado/Tema.swift` (`comFundoPreto`), `frontend/src/app/core/ui/tema.ts` e o fim do `frontend/src/styles.scss`, `android-nativo/core/designsystem/.../Tema.kt` (`PigguTheme`)

## D-187: A primeira senha de conta do Google ou da Apple só pelo e-mail, e a sessão do iOS no Keychain
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: Dudu, em 11/11/2026 (aprovou as correções F2 e F7 do scan de segurança de 10/11 e pediu para ligar o Keychain no iOS)
- Registrado por: Claude
- Contexto: em `POST /api/auth/senha`, a conta sem senha (só Google ou Apple) criava a primeira só com o token de acesso. Um token vazado virava uma entrada permanente por e-mail e senha. No iOS, com o Keychain desligado, o refresh de 30 dias ficava no cookie, em `Library/Cookies`, que vai para o backup do aparelho.
- Decisão: conta sem senha recebe o link de "Esqueci minha senha" no e-mail e a resposta 403 com `codigo: CRIAR_SENHA_PELO_EMAIL`; trocar a senha que já existe não muda. No iOS, `PIGGU_REFRESH_NO_CORPO = YES` em Debug e Release (D-072), e a pasta `Library/Cookies` fica marcada fora do backup.
- Alternativas: pedir a senha do Google ou da Apple de novo (reautenticação) antes de criar a senha, o que exige uma etapa nova nos três apps; só tirar o cookie do backup, deixando o refresh fora do Keychain.
- Consequências: criar a primeira senha passa a exigir o e-mail, e usar o link derruba todas as sessões. No iOS, quem já estava logado entra de novo uma vez, e um backup restaurado não leva a sessão.
- Onde ver: `backend/piggu-identity/.../domain/AuthService.java` (`definirSenha`), `ios-nativo/Piggu/Core/API/ClienteDaAPI.swift` (`TransporteURLSession`), `ios-nativo/Piggu.xcodeproj/project.pbxproj`

## D-188: O aparelho de push fica preso à sessão de login
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: Dudu, em 11/11/2026 (escolheu ligar o aparelho à sessão e deixar os aparelhos de antes se ligarem sozinhos)
- Registrado por: Claude
- Contexto: o scan de segurança de 10/11 (F5) achou que o aparelho de push não tinha ligação com a sessão de login. Quando o `DELETE /api/auth/me/devices` falhava ao sair, o app esquecia o token e o aparelho seguia recebendo os avisos da conta. Sessões derrubadas pelo servidor (troca ou redefinição de senha, sessões revogadas) também não tiravam o aparelho.
- Decisão: `push_devices.session_id` aponta para `refresh_sessions` com `ON DELETE CASCADE`: apagar a sessão apaga o aparelho. O access token leva o id da sessão em `sid`, e `POST /api/auth/me/devices` prende o aparelho a ela; uma sessão que já saiu não cadastra nada. A renovação passa a trocar o refresh na mesma linha (`rotacionar`), sem criar sessão nova, para o id não mudar a cada 5 minutos. Os aparelhos de antes ficam sem sessão e continuam recebendo; os apps cadastram de novo ao abrir, e os que seguirem sem sessão por 30 dias (`seen_at`) saem na retenção diária.
- Alternativas: o app guardar o token e tentar apagar de novo quando o `DELETE` falha, que não cobre as sessões derrubadas pelo servidor; apagar todos os aparelhos de uma vez na migração, que deixa todo mundo sem push até abrir o app.
- Consequências: nenhum app muda, e a API não perde nem renomeia campo. A sessão guarda a data do login, não a da última renovação; o `criadaEm` da exportação passa a mostrar quando a pessoa entrou. De duas renovações simultâneas com o mesmo refresh, só uma passa, como antes.
- Onde ver: `backend/piggu-identity/src/main/resources/db/migration/V42__push_preso_a_sessao.sql`, `.../avisos/Aparelhos.java` (`registrar`, `esquecerSoltos`), `.../domain/AuthService.java` (`renovar`), `.../domain/TokenService.java` (`CLAIM_SESSAO`)

## D-189: Valor a partir de R$ 0,01 e data entre 2000 e hoje + 2 anos
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (mínimo, tetos e faixa de datas); o assistente, dentro da autonomia recebida, no detalhe da importação
- Registrado por: Claude
- Contexto: a auditoria (BUG-008, BUG-023, C-5) achou o gasto de R$ 0,00 aceito pela API e pelos três apps, enquanto o depósito e a receita exigiam mais que zero; a edição do gasto e a receita sem teto nos apps; e 01/01/1900 e 31/12/2099 aceitos sem aviso em gasto e receita. As mensagens vinham cruas e sem acento ("O valor e alto demais.").
- Decisão: todo campo de valor vai de R$ 0,01 até o teto: 1.000.000,00 no gasto (lançar, editar, item de recibo e de nota, linha de importação, conta fixa), no orçamento, na meta do mês, no limite e no valor do evento da nota; 10.000.000,00 na receita, no valor a receber e no depósito. Os textos são "Digite um valor a partir de R$ 0,01." e "O valor máximo é R$ 1.000.000,00." (ou R$ 10.000.000,00), iguais nos apps. Gasto (lançar e editar), receita, valor a receber e depósito só aceitam data de 01/01/2000 até hoje em Brasília mais 2 anos, com "Confira a data: use uma data entre 2000 e <ano>." no campo `data`. Na importação de extrato, a linha de valor zero sai da prévia e da gravação em vez de derrubar o arquivo.
- Alternativas: aceitar zero só no item de nota, que deixava duas regras para o mesmo campo; recusar o extrato inteiro com uma linha zero, que trava a importação por causa de um estorno.
- Consequências: o app que mandar 0 recebe 400 `VALIDACAO`; os apps conferem o mesmo mínimo e teto antes de enviar e pedem confirmação para data futura ou com mais de um ano. O teto da data anda com o calendário. As constantes ficam num lugar só (`Valores`).
- Onde ver: `backend/piggu-common/.../web/Valores.java`, `DataDeLancamento.java`, os DTOs do finance e do lifestyle, `ExpenseService.previa` e `importar`

## D-190: Projeção do mês com os fixos uma vez e comparação até o mesmo dia
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026
- Registrado por: Claude
- Contexto: a projeção levava tudo pelo ritmo (gasto até hoje ÷ dia × dias do mês). No dia 11, o aluguel lançado no dia 5 entrava quase três vezes e a projeção passava muito do limite (C-2). A variação comparava o mês pela metade com o mês anterior inteiro.
- Decisão: no mês corrente, `projecaoDeGastos` = gastos do tipo `Fixo` do mês, uma vez, + variáveis até hoje ÷ dia de hoje × dias do mês + variáveis já lançados para depois de hoje, uma vez (a projeção nunca fica abaixo do que já foi lançado). O `ResumoDoMes` ganha `gastosFixos` (todo mês), `gastosAteMesmoDiaAnterior` (mês anterior do dia 1 ao mesmo dia de hoje, limitado ao último dia dele) e `variacaoAteMesmoDia` (% contra esse valor; nula se ele for zero). Os dois últimos e a projeção são nulos fora do mês corrente.
- Alternativas: projetar só pelas contas fixas cadastradas, que deixa de fora o gasto marcado Fixo à mão.
- Consequências: só acrescenta campos (D-059). Os apps usam `variacaoAteMesmoDia` no mês corrente ("contra o mesmo dia de <mês anterior>") e `variacao` nos meses fechados; sem os campos (backend antigo), seguem como antes. Quatro somas a mais no mês corrente.
- Onde ver: `backend/piggu-finance/.../domain/RelatorioService.java` (`resumo`, `projetar`, `mesmoDia`), `ExpenseRepository.somarFixosNoPeriodo`

## D-191: Gateway responde 503 ou 504 com SERVICO_INDISPONIVEL, com prazo por rota, e o status do banking desligado sai dele
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (503, 504 e o banking desligado); o assistente, dentro da autonomia recebida, nos prazos
- Registrado por: Claude
- Contexto: serviço fora do ar virava 500 fora do `ApiError` (BUG-005), e o Painel gerava um 500 a cada abertura porque o banking não sobe com o Open Finance desligado. Sem prazo, um serviço travado deixava a chamada pendurada por mais de 50 s (BUG-006).
- Decisão: conexão recusada, nome que não resolve ou conexão fechada no meio viram 503; tempo esgotado vira 504; os dois com o corpo `ApiError` e o código `SERVICO_INDISPONIVEL` ("Essa parte do Piggu está fora do ar agora. Tente de novo em instantes."). A conexão tem 2 s e a resposta 20 s, acima dos 15 s que o lifestyle espera pelo TMDB e pelo catálogo. Prazo maior só onde é lento de verdade: 90 s no assistente, na leitura de recibo e na importação de extrato (Gemini até 45 s e OCR até 20 s); 120 s em exportar e apagar a conta (o identity chama cada serviço em sequência, até 30 s cada); 40 s no banking (Pluggy até 30 s). Com `PIGGU_OPEN_FINANCE=false`, o gateway responde `GET /api/banking/status` com `200 {"habilitado": false}` sem chamar o banking; o Compose passa a mesma variável ao gateway.
- Alternativas: os apps pararem de chamar o status com o Open Finance desligado, que precisa de uma versão nova de cada app e não ajuda quem não atualizar; um prazo só, grande, que volta a deixar a tela pendurada.
- Consequências: as rotas lentas são rotas próprias no gateway (`finance-lento`, `identity-lento`), que aparecem separadas nas métricas por rota. O 504 não desfaz o que o serviço já gravou: o app tenta de novo com o mesmo `idDoEnvio`. Religar o Open Finance pede `PIGGU_OPEN_FINANCE=true` também no gateway (já vem do `.env`).
- Onde ver: `backend/piggu-gateway/.../ServicoForaDoAr.java`, `BankingDesligadoGlobalFilter.java`, `application.yml` (`httpclient`, rotas), `ServicoForaDoArTest`

## D-192: Receita com idDoEnvio, mês validado, dividir só com a família, fotos com dono certo e mensagens com acento
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (receita sem duplicar e corrigir os achados); o assistente, dentro da autonomia recebida, nos detalhes técnicos
- Registrado por: Claude
- Contexto: a auditoria achou a receita sem proteção contra reenvio (BUG-011), `2026-13` aceito como mês e meta do mês sem mês virando 409 (BUG-007), `dividirCom` aceitando ids de outra família (BUG-022), o volume de fotos nascendo com dono root (BUG-001), o script de init sem permissão de execução (BUG-030), o `--premium` dos dados de exemplo sem assinante (BUG-031) e 112 mensagens sem acento (BUG-009). Também o token de conta excluída aceito por até 5 min (BUG-021).
- Decisão:
  - `POST /api/incomes` aceita `idDoEnvio`, com a mesma regra do gasto (D-073), na tabela `income_submissions`.
  - Mês é `AAAA-MM` com o mês de 01 a 12 (`Meses.FORMATO`), no corpo e na URL; a meta do mês e a foto do feed exigem o mês.
  - A lista de membros mora no identity. O finance guarda quem já viu: cada chamada com token grava a pessoa na família do token (`household_people`, que nasce com quem já tem dado na família). Quando o `dividirCom` traz alguém que não está lá (o parceiro que acabou de entrar e nunca abriu o app), o finance faz uma chamada só ao identity, `GET /api/family` com o token de quem divide (prazo de 2 s para conectar e 5 s para responder), grava quem vier e segue. Quem nem o identity confirma: 400 "Só dá para dividir com pessoas da sua família.". Identity fora do ar: 503 `SERVICO_INDISPONIVEL`, sem gravar a divisão. O caminho comum segue sem chamada entre serviços (D-003).
  - O Dockerfile cria `/dados/fotos` com dono `piggu` antes do `USER piggu`, e os `.sh` do Git têm o bit de execução.
  - O `dados-de-exemplo.sh --premium` grava a conta como assinante do plano individual, e o `GET /api/family` usa a regra do `planoPara`: a casa só é PREMIUM se a assinatura cobre alguém.
  - Toda mensagem que chega ao usuário vem acentuada, e o `scripts/conferir-acentos.sh` (agora em Python, que também roda no Mac) falha se uma string Java do backend voltar a ter palavra comum sem acento.
  - Risco aceito (BUG-021): o access token de uma conta excluída continua aceito nos serviços de domínio até vencer, no máximo 5 min. Os serviços validam o token sozinhos pelo JWKS, sem chamar o identity (D-003), e o refresh da conta já não renova. Uma lista de tokens revogados exigiria uma chamada ou um cache compartilhado em toda requisição, para fechar uma janela de 5 min em que a pessoa que pediu a exclusão continua com o próprio token.
- Alternativas: pedir os membros ao identity a cada `dividirCom`, que põe uma chamada entre serviços em toda divisão; só a tabela local, que barrava o parceiro recém-entrado que ainda não abriu o app (o app oferece a pessoa, pela lista do `/api/family`, e o finance recusava); recusar só ids que não aparecem em nenhum gasto, com o mesmo problema.
- Consequências: o finance passa a chamar o identity, mas só quando falta alguém na tabela, uma vez por pessoa (depois ela consta). Com o identity fora, dividir com quem ainda não consta dá 503; com quem já consta, segue. Quem sai da família leva a linha junto (dado pessoal). Volume de fotos que já nasceu com dono root (servidor antigo) não muda com a imagem nova: conferir com `docker exec <media> ls -ld /dados/fotos` e, se for root, `chown` uma vez. Testes que comparam texto passaram a usar a mensagem acentuada.
- Onde ver: `backend/piggu-finance/.../domain/IncomeService.umaVezSo`, `PessoasDaFamilia.java`, `integration/FamiliaNoIdentity.java`, `V28__envio_unico_de_receitas.sql`, `V29__pessoas_da_familia.sql`, `backend/piggu-common/.../web/Meses.java`, `backend/Dockerfile`, `backend/scripts/dados-de-exemplo.sh`, `FamiliaResponse.java`, `scripts/conferir-acentos.sh`

## D-193: Refresh já trocado que volta derruba aquela sessão
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (derrubar só aquele login, com 30 s de tolerância); a tabela separada foi do assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a auditoria (BUG-020) mostrou que um refresh já rotacionado, apresentado de novo, só recebia `401`: quem tivesse copiado o refresh e renovado antes do dono seguia com a sessão viva, sem nenhum sinal.
- Decisão: cada renovação guarda o hash do refresh trocado em `refresh_rotated`, ligado à sessão (`ON DELETE CASCADE`). Se um refresh desses volta mais de 30 s depois da troca, a sessão é apagada (o login daquele aparelho e, pela D-188, o aparelho de push dela) e a resposta é o mesmo `401` de sempre. Dentro dos 30 s, só o `401`, para duas abas que renovam juntas não derrubarem o próprio login. As outras sessões da conta continuam.
- Alternativas: revogar todas as sessões da conta, que tira do ar aparelhos que não têm nada com a cópia; guardar só o último refresh trocado numa coluna de `refresh_sessions`, que deixa de reconhecer a cópia depois de duas renovações do invasor.
- Consequências: nenhum app muda, e a API não perde nem renomeia campo. Um cliente que reenviar um refresh antigo por erro, depois de 30 s, perde o login e volta para a tela de entrada. A tabela cresce uma linha por renovação; sai com a sessão e, na retenção diária, depois de 30 dias.
- Onde ver: `backend/piggu-identity/src/main/resources/db/migration/V43__refresh_reaproveitado.sql`, `.../domain/AuthService.java` (`renovar`, `TOLERANCIA_DE_REUSO`), `.../domain/RefreshSessionRepository.java`, `.../domain/RetencaoDeDados.java`
## D-194: Site corrige os achados da auditoria de 11/11/2026
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (limites de valor e data, projeção, "Ainda dá", texto da família, moeda de exibição, nomes); o assistente, dentro da autonomia recebida, nos detalhes técnicos abaixo
- Registrado por: Claude
- Contexto: a auditoria de 11/11/2026 achou no site a data presa no formulário de gasto (BUG-003), o Perfil passando de 390px (BUG-004), as Contas do mês sobrepostas (BUG-012), o "+" cobrindo o fim das páginas (BUG-013), valores e datas sem regra (BUG-008, BUG-023), o "Ainda dá" inflado quando as contas falham (BUG-002) e outros acabamentos (BUG-016, 024, 025, 026, 032, 036).
- Decisão:
  - Valor e data seguem o contrato comum (D-189): `core/ui/limites.ts` confere de R$ 0,01 até o teto de cada campo, com os textos do contrato, e a data entre 2000 e hoje + 2 anos. Gasto e receita pedem confirmação ("Essa data é dd/mm/aaaa. Lançar mesmo assim?") para data futura ou de mais de 1 ano atrás. No "a receber" a data combinada costuma ser futura, então lá a confirmação só aparece passando de 1 ano para frente ou para trás. O depósito do cofrinho é sempre de hoje no site, então não pergunta. A confirmação usa o `confirm()` do navegador, como o resto do site: os botões ficam OK e Cancelar.
  - Depois de lançar, a data do gasto, da receita e do "a receber" volta para hoje. O rascunho do gasto (descrição, valor, categoria e data) fica no `sessionStorage` da aba e some ao lançar ou ao fechar a aba; conta, cartão e sessão não entram.
  - A receita manda `idDoEnvio` (D-192): o mesmo id ao tentar de novo com o mesmo pedido; mudou o pedido, id novo.
  - 503 e 504 sem a mensagem da API viram "Essa parte do Piggu está fora do ar agora. Tente de novo em instantes." (D-191).
  - "Ainda dá para gastar": a fórmula do site continua a referência; o cartão fica em carregando até as contas chegarem e, se elas falham, mostra o erro com "Tentar de novo". O "por dia" continua arredondado para baixo, como no iOS e no Android, agora em centavos inteiros.
  - Relatórios: no mês corrente, com o backend novo (D-190), a comparação é até o mesmo dia do mês anterior e a projeção explica que os fixos entram uma vez; sem os campos novos, fica como antes.
  - O tour "Bem-vindo ao Piggu" só começa no Painel; `/aceite` e `/cpf` já em dia voltam ao Painel.
  - Alvos de toque de 24px (caixas de seleção, estrelas e links soltos) e o aviso de cookies mais baixo em celular pequeno.
- Alternativas: um diálogo próprio para a data, com os botões "Lançar" e "Corrigir a data", ficou para quando o site tiver um componente de diálogo; guardar o rascunho no `localStorage` deixaria o formulário no aparelho depois de fechar a aba.
- Consequências: a demonstração (`api-da-demo.ts`) recusa o mesmo que o backend e devolve os campos novos da projeção. O site passa a esperar os campos de D-190 a D-192, mas funciona sem eles.
- Onde ver: `frontend/src/app/core/ui/limites.ts`, `frontend/src/app/features/expenses/formulario-de-gasto.ts`, `frontend/src/app/features/incomes/formulario-de-receita.ts`, `frontend/src/app/features/dashboard/ainda-da-para-gastar.ts`, `frontend/src/app/features/reports/reports.ts`, `frontend/src/app/core/ui/mensagem-de-erro.ts`, `frontend/src/app/core/auth/auth.guard.ts`
## D-195: Correções da auditoria no iOS: um só "Ainda dá", a fila que mostra o recusado e as regras de valor e data
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (mínimo R$ 0,01, tetos, confirmação de data, projeção, "Moeda de exibição", texto neutro da família, build 7); o assistente, dentro da autonomia recebida, nos detalhes técnicos
- Registrado por: Claude
- Contexto: a auditoria de 11/11/2026 achou no iOS o "Ainda dá para gastar" diferente na Siri e inflado enquanto as contas carregavam (BUG-002), gasto recusado na fila sumindo sem dizer qual (BUG-010), regras de valor e data soltas (BUG-008, BUG-011, BUG-023), texto grande, contraste e o + cobrindo conteúdo (BUG-013, BUG-014, BUG-015), textos cortados e nomes diferentes do site (BUG-025, BUG-027) e o teste de desempenho quebrado (BUG-019).
- Decisão:
  - O `AindaDaParaGastar.calcular` vai para `Compartilhado/` e é a única conta do Painel, da Siri e dos widgets (a mesma do `calcularContaDoMes` do site). O cartão fica carregando até as contas fixas e os membros chegarem; se as contas falham, mostra o erro com "Tentar de novo". O widget só mostra o número quando o app gravou as contas a pagar. Nome sem a lista de membros vira "…", nunca "Ex-membro".
  - A fila guarda o gasto recusado (400, 422 e o 404 do Piggu) com o motivo, fora do envio, até a pessoa tocar em "Dispensar"; sobrevive a fechar o app. O que está na fila entra no total do mês e no "Ainda dá", marcado como pendente (o parcelado conta a 1ª parcela no mês da data).
  - `Limites`: mínimo R$ 0,01 e tetos do contrato em lançar, editar, receita, a receber, depósito, conta fixa e orçamento, com os textos do contrato; o seletor de data vai de 01/01/2000 a hoje + 2 anos; data futura ou de mais de 1 ano atrás pede "Lançar mesmo assim?". A demonstração recusa o mesmo que o backend.
  - A receita manda `idDoEnvio`, gerado uma vez por envio e reaproveitado ao tentar de novo; sem internet ela não vai para a fila (só o gasto vai) e o texto diz isso.
  - 503 e 504 (ou `SERVICO_INDISPONIVEL`) mostram o texto do contrato. Os Relatórios usam `variacaoAteMesmoDia` e a explicação da projeção quando o backend manda os campos novos (D-190).
  - O link vencido de senha é conferido ao abrir: sem rota própria no backend, o app manda uma senha que o backend sempre recusa e olha se a resposta é `LINK_INVALIDO` (o backend confere o link antes da senha).
  - Botões em pílula com o estilo `.pilula` (fundo `suave`, texto na cor principal; destrutivo só com contorno), no lugar do `.bordered`. No texto grande: segmentados viram menu, folhas mostram o título em cima, o título grande da barra para em 36 pt, o calendário cresce até o 2º tamanho de acessibilidade, nome e e-mail encolhem em vez de quebrar a palavra.
  - Nomes do site: "Lançamentos", "Metas do mês", "Fotos do mês"; o Mais tem os grupos do menu do site e o Planejar mostra o mesmo nos dois lugares. O Premium deixa a escolha do plano como ação principal; "Restaurar compras", "Termos de Uso" e "Aviso de Privacidade" ficam embaixo, discretos.
- Alternativas: mandar a receita para a fila sem internet, como o gasto (fica para depois: precisa de outra fila e do aviso de recusa); pedir uma rota de conferência do link de senha ao backend (melhor, mas é outro PR); deixar o calendário parado no xxLarge (D-095), que a auditoria apontou.
- Consequências: o número do "Ainda dá" demora o tempo das contas fixas para aparecer; o widget antigo, gravado antes desta versão, pede para abrir o app até a próxima atualização. Build 7, não enviado.
- Onde ver: `ios-nativo/Compartilhado/AindaDaParaGastar.swift`, `ios-nativo/Piggu/Telas/Painel/ModeloDoPainel.swift` (`aindaDa`), `ios-nativo/Piggu/Core/Offline/FilaDeGastos.swift`, `ios-nativo/Piggu/Core/Formatos/Limites.swift`, `ios-nativo/Piggu/Core/Design/Vidro.swift` (`EstiloPilula`), `ios-nativo/Piggu/Core/Design/Fonte.swift`
## D-196: Correções da auditoria no Android nativo
- Data: 11/11/2026
- Situação: Valendo
- Decidido por: o Dudu, nas perguntas da auditoria de 11/11/2026 (mínimo, tetos, datas, projeção, textos da família e da moeda, versão 205); os detalhes técnicos, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a auditoria de 11/11/2026 achou no Android (AND-1 a AND-12) gasto de R$ 0,00 e receita de R$ 999.999.999,99 aceitos, formulário perdido ao matar o processo ou ao tocar em Voltar, link sem sessão descartado, o "Ainda dá para gastar" com "R$ 0,00 de contas a pagar" quando as contas falham, gasto recusado na fila sumindo sem dizer qual, o "mês atual" pelo fuso do aparelho e os textos do Material em inglês.
- Decisão:
  - Valores: mínimo R$ 0,01 e os tetos do backend (D-189) em lançar, editar, receita, a receber, depósito, orçamento e limite, conferidos no app com "Digite um valor a partir de R$ 0,01." e "O valor máximo é R$ 1.000.000,00." (ou R$ 10.000.000,00). Data futura ou de mais de um ano atrás pergunta "Essa data é dd/mm/aaaa. Lançar mesmo assim?" no gasto, na edição (só se a data mudou) e na receita; no a receber, a data é o vencimento e costuma ser futura, então não pergunta. A `ApiDaDemo` recusa o que o backend recusa (valor e data fora de 2000 até hoje + 2 anos).
  - Formulários de gasto e receita guardam o rascunho no `SavedStateHandle`; o `CampoDeValor` não apaga mais o texto restaurado. Com algo digitado, Voltar, tocar fora ou arrastar a folha pergunta "Descartar este gasto?" (ou receita). O "Lançar" fica fora da rolagem.
  - Receita leva `idDoEnvio` (D-192), repetido ao tentar de novo o mesmo pedido.
  - Fila sem internet: o gasto recusado (400, 422, 404 do Piggu) fica no Room (versão 3, coluna `recusadoPor`) com item, valor, data e motivo até a pessoa tocar em "Dispensar". Os que esperam entram no total da lista e no "Ainda dá", marcados como aguardando envio.
  - "Ainda dá para gastar": a conta do Painel do site (`calcularContaDoMes`, em `core:data`), a mesma do widget. Enquanto as contas do mês (ou, sem limite, as receitas) não chegam, o cartão fica carregando; se falham, mostra o erro com "Tentar de novo". Uma linha diz de onde vem o número, e a "Sobra do mês" diz "Receitas menos gastos".
  - "Hoje" e o "mês atual" pelo fuso da conta (`America/Sao_Paulo`), não pelo do aparelho. O app força o pt-BR na Activity, para os textos do Material (folhas, calendário, busca) não saírem em inglês.
  - Link recebido sem sessão (ou com pendência) fica guardado e abre depois do login; link para tela já aberta volta até ela em vez de empilhar outra.
  - 503/504 sem texto ou com `SERVICO_INDISPONIVEL` mostram "Essa parte do Piggu está fora do ar agora. Tente de novo em instantes.".
  - Projeção nos Relatórios: no mês corrente, compara com o mesmo dia do mês anterior (`variacaoAteMesmoDia`) e explica a projeção; sem os campos novos, fica como antes (D-190).
  - Telas: insets fora da rolagem nas telas de entrada, folga do + no fim das listas das abas, números em uma linha só com a fonte grande, `primaryContainer` ajustado no gerador das cores para o rosa dar 4,5:1 (par conferido no `ContrasteTest`), "Lançamentos" e "Fotos do mês" no menu, seção Planejar do Mais igual à aba (com Relatórios), 3 depósitos no Painel com "Ver todos", "Saldo" no chip, bancos conectados antes da conta nova, "Dar" e "Tirar" Fofocoins, estrelas vazias em Lugares, campo de data que abre o calendário ao tocar em qualquer parte, "Limites dos outros meses" sem o mês atual, texto da família neutro e "Moeda de exibição" com a explicação.
  - `versionCode` 205.
- Alternativas: guardar o rascunho só no `rememberSaveable` (não sobrevive com o ViewModel recriado vazio); apagar o recusado da fila e só avisar (a pessoa não sabe qual gasto refazer); manter o "Ainda dá" sem as contas enquanto carrega (o número inflado da auditoria).
- Consequências: o `docs/api` só muda com o PR do backend (D-190, D-192), que regrava o contrato; até lá, o `ContratoTest` do Android aceita `IncomeRequest.idDoEnvio` e os três campos novos do `ResumoDoMes` como "ainda não no contrato" (opcionais: o backend antigo ignora e não manda), e a lista sai quando o contrato regravado chegar à develop. O banco local vai para a versão 3 por migração automática, sem perder a fila. O widget passa a pedir as contas fixas e o resumo do mês; sem eles, fica com o último resumo.
- Onde ver: `android-nativo/core/ui/.../formatos/Limites.kt`, `CampoDeData.kt`, `core/data/.../AindaDaParaGastar.kt`, `FilaNoRoom.kt`, `core/database/.../BancoDoPiggu.kt`, `feature/gastos/.../formulario/FormularioDeGastoViewModel.kt`, `feature/receitas/.../FormularioDeReceitaViewModel.kt`, `app/.../PigguApp.kt` (`FolhaDeLancar`, `LinkPendente`), `app/.../MainActivity.kt`

## D-197: Exigências das lojas: manifesto de privacidade do iOS e página pública de excluir a conta
- Data: 13/11/2026
- Situação: Valendo
- Decidido por: o Dudu, que levantou os ajustes no guia de lançamento; os detalhes técnicos, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a Apple exige o `PrivacyInfo.xcprivacy` de quem usa APIs com motivo obrigatório (o app e o widget usam `UserDefaults`) e o Google Play pede um link que funcione sem instalar o app, dizendo como excluir a conta e o que acontece com os dados.
- Decisão:
  - `ios-nativo/Piggu/PrivacyInfo.xcprivacy`: sem rastreamento, `UserDefaults` com os motivos CA92.1 (do próprio app) e 1C8F.1 (o grupo com o widget), e os dados coletados para o app funcionar (nome, e-mail, celular, id da conta, informações financeiras, fotos, compras, conteúdo lançado; diagnóstico sem identificar). `PigguWidgets/PrivacyInfo.xcprivacy`: só o `UserDefaults` do grupo (1C8F.1). Os SDKs de terceiros (Google, AdMob) trazem os deles. Nenhum uso de data de arquivo, tempo desde o boot ou espaço em disco no código do app.
  - Página aberta `/excluir-conta` no site: o caminho no app e no site (Perfil → Excluir minha conta, digitando EXCLUIR), o pedido por e-mail para quem perdeu o acesso, o que é apagado, o que fica (a marca do CPF do teste grátis, 5 anos, e as cópias de segurança cifradas, até 5 semanas) e o aviso de cancelar na loja a assinatura feita pelo app.
  - O Keychain no iOS (D-187) e a revogação da Apple (D-142) já estavam feitos; o README do iOS deixa de listá-los como pendentes.
  - `ios-nativo/scripts/prints-das-lojas.sh` grava os prints da App Store pela demonstração (iPhone 6,9" e iPad 13"), com a barra de status limpa.
  - `android-nativo/scripts/prints-das-lojas.sh` grava os do Google Play em 1080 × 1920 (9:16). O build `-Ppiggu.prints=true` da variante demo esconde a faixa "Demonstração" (`BuildConfig.PRINTS`); o APK normal da demonstração continua com ela.
  - Prints que vendem: telas Painel, Gastos, Receitas, Relatórios, Orçamento, Metas, Calendário e Plano (Android) ou Família (iOS, onde a loja de teste não carrega fora do Xcode). Fora Contas e Cartões, que mostra nomes de bancos. A demonstração do iOS passa a ser da Ana Lima, com limite de R$ 4.500 como no Android (o "Ainda dá para gastar" fica positivo), "Banco Exemplo" no lugar de Nubank e Itaú e "Casa da Ana". O simulador fica em português, para a data do iPad.
  - App Store pelas regras da Apple (asset best practices): cada print tem fundo na cor do Piggu, uma frase curta que acrescenta à tela e a tela no centro, no tamanho de cada aparelho e sem canal alfa (`ios-nativo/scripts/montar-prints.swift`). Aparelhos: iPhone com Dynamic Island médio (obrigatório) e grande, iPhone Duo por fora e iPad 13". A tela de dentro do Duo não sai do simulador, que não abre: fica para o aparelho. Sem preço, selo nem marca de terceiros: os gastos da demonstração do iOS deixam de citar lojas reais (Pão de Açúcar, Uber, Enel, Cinemark, Drogasil, Fnac, Shell, Arezzo, Centauro).
  - Artes do iOS 27 (`ios-nativo/scripts/montar-criativos.swift`): cabeçalho da página do produto em 21:9 (3840 × 1646, uma ideia só: o porquinho e "O dinheiro da família, sem susto" na área segura central de 1646 × 661, telas do app nas laterais como ambiente) e resultado de busca em 3:2 (3840 × 2560, o app em uso: "Controle os gastos da família" e o Painel na área segura de 2168 × 1030). Uma cópia com a área segura marcada sai em `guias/`, só para conferir.
  - Android, Relatórios: o detalhe ("1,6% a menos…", "Os gastos fixos entram uma vez…") desce para baixo do valor, na largura toda. Ao lado do valor ele espremia o rótulo, que quebrava letra a letra; as capturas da etapa 5 foram gravadas de novo.
- Alternativas: um manifesto só, compartilhado pelos dois alvos (o widget declararia dados que não coleta); explicar a exclusão só no Aviso de Privacidade (o Google pede uma página própria).
- Consequências: as respostas de privacidade no App Store Connect e a Segurança dos dados no Google Play precisam bater com o manifesto e com a página. O pedido por e-mail para quem não tem acesso é atendido à mão, confirmando pelo e-mail da conta.
- Onde ver: `ios-nativo/Piggu/PrivacyInfo.xcprivacy`, `ios-nativo/PigguWidgets/PrivacyInfo.xcprivacy`, `frontend/src/app/features/legal/excluir-conta.html`, `ios-nativo/scripts/prints-das-lojas.sh`, `android-nativo/scripts/prints-das-lojas.sh`, `android-nativo/app/build.gradle.kts`

## D-198: Casal e Família também pela compra da Apple no iPhone
- Data: 13/11/2026
- Situação: Valendo
- Decidido por: o Dudu, que criou no App Store Connect os seis produtos e os preços (Individual R$ 24,90, Casal R$ 34,90 e Família R$ 49,90 por mês; o anual é 10 vezes o mês); os ids e o teste, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a D-094 vendia no iPhone só o Premium individual (mensal e anual), e Casal e Família ficavam no site. A revisão da Apple pede um print de cada produto do grupo "Piggu Premium".
- Decisão: `LojaDaApple.produtos` lista os seis: `br.com.piggu.premium.mensal` e `.anual` (Individual, os ids de antes) e `br.com.piggu.premium.casal.mensal`, `.casal.anual`, `.familia.mensal` e `.familia.anual`. O backend já tira o plano do id (`TipoDePlano.doProduto`: "casal" ou "familia" no id), sem mudança. O `Piggu.storekit` repete os nomes e os preços do App Store Connect, sem teste grátis (o sandbox mostrou o Individual Mensal sem oferta). O `PrintsUITests` carrega o `Piggu.storekit` pelo `SKTestSession` (o `xcodebuild test` ignora o arquivo do esquema e caía no sandbox, em inglês e em dólar) e grava um print com cada produto escolhido.
- Alternativas: manter Casal e Família só no site (a Apple recusa produto enviado à revisão que não aparece no app).
- Consequências: os ids de Casal e Família precisam bater com os do App Store Connect antes do próximo build; se forem outros, só muda a lista e o `.storekit`. Se houver teste grátis no App Store Connect, ele volta ao `.storekit`.
- Onde ver: `ios-nativo/Piggu/Core/Loja/LojaDaApple.swift`, `ios-nativo/PigguTests/Piggu.storekit`, `ios-nativo/PigguUITests/PrintsUITests.swift`, `backend/piggu-identity/src/main/java/com/piggu/identity/billing/TipoDePlano.java`

## D-199: Apagar e "Era uma receita" dentro da edição do gasto
- Data: 14/11/2026
- Situação: Valendo
- Decidido por: o Dudu (seguir com a proposta, 14/11/2026); os detalhes técnicos, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: uma usuária lançou um gasto no lugar de uma receita e não conseguiu apagar. Nos apps nativos o apagar só existia deslizando a linha; tocar no gasto abre a edição, que não tinha "Apagar". Também não havia como trocar gasto por receita.
- Decisão:
  - iOS e Android: a folha "Editar gasto" ganha "Apagar gasto" (fecha a folha e faz a mesma pergunta do deslize, com "só esta" ou "esta e as próximas" na parcela) e "Era uma receita". Os dois só aparecem para quem pode apagar (do compartilhado, quem lançou). O deslize continua.
  - Site: a lixeira já ficava visível na linha; a edição ganha só "Era uma receita".
  - Backend: `POST /api/expenses/{id}/virar-receita` cria a receita e apaga o gasto numa transação (mesma data, descrição, valor e compartilhamento; categoria de receita com o mesmo nome ou `Outros`). O histórico registra o gasto apagado e a receita criada. Parcela é recusada com `422`.
- Alternativas: o app lançar a receita e apagar o gasto em duas chamadas (uma falha no meio duplica ou some com o lançamento); deixar trocar também a parcela (a receita não tem parcelas; cada parcela viraria uma receita solta).
- Consequências: o gasto recorrente (que liga uma conta fixa automática) vira receita só no mês dele; a conta fixa continua e é apagada em Contas do mês. O gasto vindo do banco (Open Finance) que vira receita pode voltar na próxima sincronização, como já acontece ao apagar.
- Onde ver: `backend/piggu-finance/.../domain/ExpenseService.java` (`virarReceita`), `GastoViraReceitaTest`, `ios-nativo/Piggu/Telas/Gastos/EditarGastoView.swift`, `android-nativo/feature/gastos/.../lista/Partes.kt` (`EditarGasto`) e `GastosViewModel.kt`, `frontend/src/app/features/expenses/expenses.ts`

## D-200: Leitor de nota do iOS remonta as linhas e separa os itens
- Data: 17/11/2026
- Situação: Valendo
- Decidido por: o Dudu pediu a opção de pegar cada item da nota; o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: uma usuária leu um cupom português do Lidl de € 17,72 e o leitor da câmera (D-093) mostrou € 7,32 e € 3,59. A câmera entrega a coluna dos nomes e a dos preços em blocos separados, e o leitor juntava tudo como linhas soltas: o "Val.Total" da tabela do IVA casava com "TOTAL" e o valor de baixo virava o total. Ela também queria lançar cada item da nota, não só o total.
- Decisão: o leitor remonta as linhas do cupom pela posição de cada linha (a caixa que o Vision dá para cada linha do bloco), seguindo a inclinação do papel, antes de procurar o total. "Val.Total" não conta como total, e o valor na linha de baixo só vale se ela não tiver letras. Das linhas com descrição e valor no fim, até o total, saem os itens; a linha negativa ou de desconto ("Poupança Lidl Plus -0,80") tira do item de cima, e o código do começo e a quantidade do fim saem da descrição. Na câmera, "Usar o total" preenche o valor como antes e "Separar os itens" leva a lista ao formulário, onde dá para corrigir descrição e valor, apagar com o gesto e voltar a um valor só. Tudo sai num POST só, um item por linha da nota, com a categoria escolhida para todos ou automática por item.
- Alternativas: tirar uma foto e ler com o Vision à parte (mais um passo para a pessoa, e o mesmo problema das colunas); mandar a foto para o leitor do backend (D-171), que depende do Premium e do consentimento do Gemini.
- Consequências: a câmera só vê a parte do cupom que está na tela; a lista fica com a leitura de mais itens, então cupom comprido pede afastar o aparelho. A API não muda.
- Onde ver: `ios-nativo/Piggu/Core/Formatos/LeitorDeCupom.swift`, `ios-nativo/Piggu/Telas/Gastos/LeitorDeNota.swift`, `ios-nativo/Piggu/Telas/LancarGastoView.swift`, `ios-nativo/PigguTests/SistemaTests.swift`

## D-201: Gateway recusa com 426 o app abaixo da versão mínima, e o iOS mostra a tela de atualizar
- Data: 26/11/2026
- Situação: Valendo
- Decidido por: o Dudu escolheu o item no roadmap; o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: o contrato previa o aviso de "atualize o app" (API_SPEC, Compatibilidade, item 4) e o Android já mandava `User-Agent: Piggu-Android/<versão>` e tratava o 426 desde a A2 (D-101), mas o backend não recusava nada e o iOS não mandava a versão. Sem isso, uma mudança que quebre o app antigo, ou o fim da versão `2026-10-16` do aviso de privacidade (D-180), não tem como chegar a quem não atualizou.
- Decisão: o gateway (`VersaoMinimaGlobalFilter`, logo depois da correlação e do limite por IP) lê o `User-Agent` `Piggu-Android/<versão>` ou `Piggu-iOS/<versão>` e, abaixo da mínima da plataforma, responde `426` com `codigo` `ATUALIZE_O_APP`, no corpo de erro de sempre, sem chamar o serviço. As mínimas vêm de `PIGGU_VERSAO_MINIMA_ANDROID` e `PIGGU_VERSAO_MINIMA_IOS`; vazias (o padrão), o filtro não faz nada, e uma mínima que não é versão (`2.0.0-beta`) impede o gateway de subir. A comparação é número a número (2.10 > 2.9, 2.0 = 2.0.0), com a versão de marketing (`versionName` do Android, `MARKETING_VERSION` do iOS), e o sufixo da variante (`-demo`) não conta. O site, o app Capacitor antigo e qualquer outro cliente nunca casam com o padrão e passam sempre. O iOS passa a mandar `User-Agent: Piggu-iOS/<versão>` em todo pedido; um 426 com esse código, em qualquer chamada, inclusive a renovação ao abrir, cobre o app com a tela "Atualize o Piggu" e o botão "Abrir a App Store", os mesmos textos do Android. Com `PIGGU_APP_STORE_ID` (o Apple ID do app no App Store Connect) o botão abre a ficha; vazio, a busca da loja.
- Alternativas: mandar a versão num header próprio (`X-Piggu-Versao`), que o Android antigo não manda; comparar pelo `versionCode` e pelo build, que são diferentes nas duas lojas e não dizem nada a quem lê; recusar no serviço em vez do gateway, que repetiria a regra em sete lugares; deixar a mínima no banco para trocar sem reiniciar, que pede tela de admin e cache, e o deploy já reinicia o gateway em segundos.
- Consequências: para forçar a atualização, a versão nova precisa de uma versão de marketing maior (2.0.1, não só o build ou o `versionCode` seguinte), e só se liga a mínima depois que a versão nova está nas duas lojas. Quem está com a versão velha não consegue usar nada até atualizar, nem sair da conta. O app iOS de hoje (2.0.0) não manda o `User-Agent` e passa sempre: o aviso só alcança quem tiver uma versão a partir desta.
- Onde ver: `backend/piggu-gateway/src/main/java/com/piggu/gateway/VersaoMinimaGlobalFilter.java`, `backend/piggu-gateway/src/test/java/com/piggu/gateway/VersaoMinimaGlobalFilterTest.java`, `backend/docker-compose.yml`, `backend/.env.example`, `ios-nativo/Piggu/Core/API/ClienteDaAPI.swift`, `ios-nativo/Piggu/Telas/Entrada/AtualizeView.swift`, `ios-nativo/Piggu/PigguApp.swift`, `ios-nativo/PigguTests/ClienteDaAPITests.swift`, `docs/API_SPEC.md`

## D-202: Banner do plano gratuito no Android; release sem ids da AdMob sai sem banner
- Data: 26/11/2026
- Situação: Valendo
- Decidido por: o Dudu pediu as Tarefas 2 e 3 do plano de anúncios (D-180); o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a D-180 fixou o banner não personalizado do gratuito e o plano (`docs/superpowers/plans/2026-11-08-anuncios-plano-gratuito.md`) pedia que o build de release falhasse sem os ids reais. A conta AdMob ainda não existe (Tarefa 6, com o Dudu), e o CI e o job do AAB de produção montam o release em todo PR e em toda versão.
- Decisão: `Usuario?.deveMostrarAnuncios(demo, hoje)` em `core:data` decide como a D-180 (gratuito, nem Premium nem ADMIN, fora da demo, 18 anos ou mais pelo `nascimento` no fuso de Brasília; o resto não mostra), e o `AppViewModel` põe o resultado em `PerfilDaMoldura.mostraAnuncios` a cada mudança da sessão. A moldura desenha `BannerDeAnuncio` acima da barra de abas, ou no pé do conteúdo com o trilho e a gaveta, só no Painel e nos Lançamentos. O SDK (`play-services-ads` 25.5.0) sobe uma vez, fora da thread principal, no primeiro banner, com classificação máxima PG; todo pedido leva `npa=1`; o tamanho é o adaptativo ancorado grande (`getLargeAnchoredAdaptiveBannerAdSize`, que substitui o de orientação atual, obsoleto na 25.0.0), pela largura da moldura; altura zero até chegar um anúncio. A permissão `AD_ID` sai do manifesto. O debug usa os ids de teste do Google. O release usa `ADMOB_APP_ID` e `ADMOB_BANNER_ID` (propriedade do Gradle ou variável de ambiente), os dois juntos ou nenhum: sem eles, o banner não aparece e o id do app fica o de teste, que o SDK exige para abrir.
- Alternativas: falhar o release sem os ids, como o plano dizia, que quebraria o CI e o AAB até a conta AdMob existir; deixar os ids reais no código, que espalha configuração por versão; pedir o anúncio só quando a aba aparece, sem iniciar o SDK antes, que atrasaria o primeiro banner sem ganho de privacidade.
- Consequências: o AAB de produção gerado sem os ids sai sem anúncio, e ninguém percebe pelo build: antes de enviar a versão com anúncios ao Play, conferir que o job recebeu `ADMOB_APP_ID` e `ADMOB_BANNER_ID` (o job do AAB lê as variáveis do repositório de mesmo nome, em Settings > Secrets and variables > Actions > Variables). O formulário de segurança dos dados do Play precisa declarar a AdMob (Tarefa 6). Os prints em aparelho (conta gratuita, Premium, modo avião, demo, fonte grande e tablet) ficam para a revisão, porque o ambiente que fez o PR não tem o SDK do Android.
- Onde ver: `android-nativo/core/data/src/main/kotlin/br/com/piggu/core/data/RegrasDaConta.kt`, `android-nativo/core/data/src/test/kotlin/br/com/piggu/core/data/AnunciosTest.kt`, `android-nativo/app/src/main/kotlin/br/com/piggu/app/moldura/BannerDeAnuncio.kt`, `android-nativo/app/src/main/kotlin/br/com/piggu/app/moldura/Moldura.kt`, `android-nativo/app/src/main/kotlin/br/com/piggu/app/AppViewModel.kt`, `android-nativo/app/src/test/kotlin/br/com/piggu/app/AnunciosNaMolduraTest.kt`, `android-nativo/app/build.gradle.kts`, `android-nativo/app/src/main/AndroidManifest.xml`

## D-203: Banner do plano gratuito no iOS; Release sem id do banner sai sem banner
- Data: 26/11/2026
- Situação: Valendo
- Decidido por: o Dudu pediu as Tarefas 4 e 5 do plano de anúncios (D-180); o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a D-180 fixou o banner não personalizado do gratuito, e o plano (`docs/superpowers/plans/2026-11-08-anuncios-plano-gratuito.md`) pedia os ids reais da AdMob no Release. A conta AdMob ainda não existe (Tarefa 6, com o Dudu), e o CI monta o app em todo PR. O Android seguiu o mesmo caminho na D-202.
- Decisão: `Conta.deveMostrarAnuncios(usuario, demo:, hoje:)` decide como a D-180 (gratuito, nem Premium nem ADMIN, fora do `-PigguDemo`, 18 anos ou mais pelo `nascimento`, contados no calendário gregoriano no fuso de Brasília; quem nasceu em 29/02 faz 18 em 28/02; sem usuário ou com nascimento ausente ou ilegível, não mostra). O `PrincipalView` lê a regra a cada desenho, então assinar o Premium ou trocar de conta muda o banner na hora. `BannerDeAnuncio` fica no pé das abas Painel e Lançamentos, por `safeAreaInset`, acima da barra de abas e abaixo do botão de lançar. O Google Mobile Ads (`swift-package-manager-google-mobile-ads` 13.13.0, que traz o User Messaging Platform 3.1.0, travados no `Package.resolved`) sobe uma vez, no primeiro banner, com classificação máxima PG; todo pedido leva `npa=1`; o tamanho é o adaptativo ancorado grande (`largeAnchoredAdaptiveBanner(width:)`, padrão da versão 13, que deixa obsoletos os de orientação atual), pela largura que a tela dá; altura zero até chegar um anúncio. Sem pedido de rastreamento (ATT) e sem `NSUserTrackingUsageDescription`. O `Info.plist` leva `GADApplicationIdentifier`, `PigguAdMobBanner` e os `SKAdNetworkItems` da lista do Google. No `Piggu.xcconfig`, o id do app é o de teste e o banner só tem o id de teste no Debug: o Release sai sem banner até alguém pôr os ids reais em `ADMOB_APP_ID` e `ADMOB_BANNER_ID[config=Release]`.
- Alternativas: falhar o Release sem os ids, que quebraria o CI até a conta AdMob existir; deixar os ids no código Swift, que espalha configuração; iniciar o SDK na abertura do app, que carrega o Google para quem é Premium ou menor sem necessidade.
- Consequências: um Arquivo para o TestFlight sem os ids reais sai sem anúncio, e ninguém percebe pelo build: antes de enviar a versão com anúncios, conferir o `Piggu.xcconfig`. O SDK traz o próprio manifesto de privacidade, que o Xcode junta ao do app; o formulário de privacidade da App Store precisa declarar a AdMob (Tarefa 6). Os testes rodam no CI; a verificação no simulador e no iPad (conta gratuita, Premium, modo avião, demo, fonte grande, iPad redimensionado) e os prints ficam para a revisão, porque o ambiente que fez o PR não tem Xcode.
- Onde ver: `ios-nativo/Piggu/Core/Auth/Conta.swift`, `ios-nativo/PigguTests/AnunciosTests.swift`, `ios-nativo/Piggu/Telas/Componentes/BannerDeAnuncio.swift`, `ios-nativo/Piggu/Telas/PrincipalView.swift`, `ios-nativo/Piggu/Info.plist`, `ios-nativo/Config/Piggu.xcconfig`, `ios-nativo/Piggu.xcodeproj/project.pbxproj`

## D-204: Toda subida para produção leva uma versão nova X.Y.Z, no arquivo VERSION
- Data: 02/12/2026
- Situação: Valendo
- Decidido por: o Dudu pediu que cada subida para produção exija uma versão nova (1.0.0, depois 1.0.1...); o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a versão de produção era a data da publicação (D-037), criada depois do deploy, e nada obrigava a dizer qual versão estava saindo. Os poms do backend e o `package.json` do site estavam parados em 1.0.0 desde 12/10/2026, em 13 lugares que ninguém mudava.
- Decisão: a versão de produção (backend e site, que saem juntos no mesmo deploy) mora no arquivo `VERSION`, na raiz, no formato X.Y.Z. O job "Versao do projeto" do CI, obrigatório na `main` e na `develop`, roda `scripts/conferir-versao.sh`: em todo PR e push, o `VERSION` precisa ser X.Y.Z e igual ao `backend/pom.xml`, à versão do pai nos poms dos serviços e ao `frontend/package.json` e `package-lock.json`; no PR para a `main` (da `develop` ou de um `hotfix/...`), também maior que o `VERSION` da `main`, número a número (1.0.10 > 1.0.9). "Publicar no servidor" depende dele, e "Versao e notas" passa a criar a Release `vX.Y.Z` com o `VERSION` do commit publicado (falha se a tag já existir). Para subir, `bash scripts/subir-versao.sh` (correção, 1.0.0 → 1.0.1), `minor`, `major` ou uma versão exata, que muda os 14 arquivos de uma vez; o commit vai para a `develop` antes do PR para a `main`. A primeira versão é a 1.0.0, a que os poms e o site já tinham; como a `main` ainda não tem `VERSION`, ela conta como 0.0.0 no primeiro PR.
- Alternativas: tirar a versão do `backend/pom.xml` como fonte única, que obriga o CI e o site a ler XML do Maven; subir a versão sozinho no merge, pelo CI, que precisa de um token com permissão de push na `main` protegida e esconde de quem abre o PR qual versão sai; exigir uma etiqueta no PR, que fica fora do código; controlar também os apps nativos, que já têm a versão das lojas (`MARKETING_VERSION` e `versionName`, hoje 2.0.0), sobem por outro caminho e são comparados pelo gateway (D-201).
- Consequências: todo PR da `develop` para a `main` precisa de um commit de versão antes; sem ele, o check fica vermelho e diz o comando. Depois de um hotfix, o PR da `main` para a `develop` leva a versão nova junto. As Releases antigas ficam com o nome por data; as novas são `v1.0.0`, `v1.0.1`... Os apps nativos continuam com a própria versão e o próprio número de build. Os checks obrigatórios mudaram: acrescentar "Versao do projeto" nas regras da `main` e da `develop` no GitHub (`docs/branches.md`).
- Onde ver: `VERSION`, `scripts/conferir-versao.sh`, `scripts/subir-versao.sh`, `.github/workflows/ci.yml` (jobs "Versao do projeto" e "Versao e notas"), `.github/rulesets/main.json`, `.github/rulesets/develop.json`, `docs/branches.md`, [implantação, seção 8, "Versões"](implantacao-producao.md#8-deploy-automático-pelo-github-actions)

## D-205: Foto do recibo no + do iOS abre o gasto já lendo a nota
- Data: 16/12/2026
- Situação: Valendo
- Decidido por: o Dudu pediu (item do roadmap); o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: a D-098 deixou a terceira opção do + do site, "Foto do recibo", para um PR à parte. O lançar gasto do iOS já lê a nota pela câmera ("Ler a nota pela câmera", `LeitorDeNota`, com o `DataScannerViewController` do VisionKit no próprio aparelho, sem enviar a foto a ninguém, então sem consentimento do Gemini).
- Decisão: o + ganha "Foto do recibo", com o símbolo `camera`, como o ícone do site. A opção abre a mesma folha de lançar gasto com `PedidoDeLancamento(lerNota: true)`, e a folha abre a câmera ao aparecer, no lugar de pôr o foco no valor. A leitura, a permissão da câmera e o preenchimento são os que o gasto já tinha. Onde o aparelho não lê texto pela câmera (`LeitorDeNota.disponivel` falso: sem suporte, câmera negada ou no simulador), a opção continua no menu e abre o formulário com o foco no valor, como "Lançar gasto". O texto do pedido de câmera (`NSCameraUsageDescription`) passa a citar a leitura da nota, que já usava a câmera sem dizer.
- Alternativas: esconder a opção onde o leitor não existe, que deixa o menu diferente do site e não dá para testar no simulador; mandar a foto ao leitor do servidor como o site faz, que traria câmera nova, envio da imagem e consentimento, para o mesmo resultado que o leitor do aparelho já dá.
- Consequências: o iOS lê a nota no aparelho e o site lê no servidor, então o que cada um acha no mesmo cupom pode diferir. Com a câmera negada, quem toca em "Foto do recibo" cai no formulário sem aviso. O teste de interface cobre só a abertura da folha, porque o simulador não tem o leitor; a câmera abrindo direto foi conferida só no código.
- Onde ver: `ios-nativo/Piggu/Core/Design/Vidro.swift` (`BotaoDeLancar`), `ios-nativo/Piggu/Telas/PrincipalView.swift`, `ios-nativo/Piggu/Telas/LancarGastoView.swift`, `ios-nativo/PigguUITests/TopoETecladoUITests.swift`, `ios-nativo/Piggu.xcodeproj/project.pbxproj` (`INFOPLIST_KEY_NSCameraUsageDescription`)

## D-206: WhatsApp pela Cloud API da Meta: lançar por mensagem e receber os avisos do dia
- Data: 18/12/2026
- Situação: MVP, desligado até a conta da Meta existir
- Decidido por: o Dudu pediu o MVP de lançar e avisar pelo WhatsApp; o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: anotar o gasto na hora, sem abrir o app, é o que mais falta para quem esquece de lançar, e os avisos do dia chegam melhor no WhatsApp do que no e-mail. O número do cadastro (`users.phone`) não tem prova de que é da pessoa.
- Decisão: a API oficial da Meta (Cloud API), no identity, ao lado dos outros canais de aviso. Ligar: o perfil pede um código (`POST /api/auth/me/whatsapp`, 6 caracteres, 15 minutos) e abre o WhatsApp com "PIGGU código" para o número do Piggu; quando a mensagem chega, o número de quem mandou, que a Meta já provou, fica em `users.whatsapp` (único: ligar de novo tira o número da conta anterior). O webhook (`/api/whatsapp/webhook`) é aberto e o POST só vale com o `X-Hub-Signature-256` certo. Cada texto com valor vira gasto ou receita: o primeiro número é o valor, "recebi", "ganhei", "salário" e parecidos fazem receita, o resto vira a descrição; entra com a data de hoje, à vista, sem conta. O identity lança pelas rotas de sempre do financeiro (`POST /api/expenses` com `origem` "WhatsApp" e `POST /api/incomes`) com o token de cinco minutos da pessoa, como no lembrete diário, então a categoria automática, a família e o histórico valem como no app; o id da mensagem na Meta vira o `idDoEnvio`, e o webhook repetido não lança duas vezes. A resposta confirma valor, descrição e categoria. "PARAR" desliga. Com o número ligado, o lembrete diário também sai pelo modelo aprovado (`WHATSAPP_MODELO`, padrão `piggu_avisos`, com as linhas numa variável só). O membro não liga, como fica de fora do resto do financeiro.
- Alternativas: provedores não oficiais (Z-API, Evolution, Baileys), mais baratos e sem aprovação, mas contra os termos do WhatsApp, com risco de o número ser banido; Twilio, que é a mesma API da Meta com uma taxa por cima; ler a mensagem com o Gemini e ferramenta de lançar, que entende data, parcela e cartão, mas pede Premium, consentimento (D-023) e custa por mensagem, e fica para quando as regras fixas não bastarem; usar `users.phone` sem prova, que deixaria qualquer um lançar na conta de outro cadastrando o número dele.
- Consequências: nada funciona até o Dudu criar o app e o número na Meta (Business verificado), aprovar o modelo na categoria Utilidade e preencher as `WHATSAPP_*`. A Meta cobra por modelo enviado (Utilidade, no Brasil); as respostas dentro de 24 h da mensagem da pessoa não pagam. O webhook trata as mensagens na hora; com volume, passar para uma fila. Só o site tem o botão de ligar; os apps nativos mostram o estado em `avisos.whatsapp`, mas o botão fica para depois. Sem decidir ainda se é do Premium.
- Onde ver: `backend/piggu-identity/src/main/java/com/piggu/identity/whatsapp/`, `backend/piggu-identity/src/main/java/com/piggu/identity/avisos/CanalWhatsApp.java`, `backend/piggu-identity/src/main/java/com/piggu/identity/api/WhatsappController.java`, `backend/piggu-identity/src/main/resources/db/migration/V44__whatsapp.sql`, `backend/piggu-identity/src/test/java/com/piggu/identity/whatsapp/`, `frontend/src/app/features/profile/profile.html`

## D-207: Editar receita no site, no iOS e no Android; a folha de editar gasto do Android rola
- Data: 18/12/2026
- Situação: Valendo
- Decidido por: o Dudu pediu a correção da edição no Android e a edição de receita nos três apps; o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: um usuário relatou problema ao editar receita e despesa no Android. O backend já tinha `PUT /api/incomes/{id}` (data, descrição, categoria, valor e, só de quem lançou, o compartilhado), mas nenhum app o usava: a receita só podia ser apagada. No Android, a folha de editar gasto não rolava, e com o teclado aberto ou a fonte grande o "Salvar" e o "Apagar" ficavam fora de alcance.
- Decisão: os três apps editam a receita do mês com valor, descrição, categoria e data e, para quem lançou e tem mais alguém na casa, "Compartilhada"; para os outros, o compartilhado não vai no corpo e fica como está. Cada um do seu jeito, como já edita o gasto: no site, o lápis abre a edição na própria linha; no iOS, tocar na linha (ou deslizar e "Editar") abre uma folha; no Android, tocar na receita abre uma folha que rola. As categorias só são buscadas quando a edição abre. No site e no iOS, a data trocada para o futuro ou para mais de um ano atrás pergunta antes, como no gasto. A recorrente ("Entram todo mês") não se edita aqui: só a receita do mês. A API não muda.
- Alternativas: tela cheia para editar, mais código para quatro campos; esperar o redesenho de Lançamentos, que deixaria o usuário sem correção.
- Consequências: a receita lançada por engano não precisa mais ser apagada e lançada de novo. As demonstrações dos três apps aceitam a edição.
- Onde ver: `frontend/src/app/features/incomes/incomes.ts`, `frontend/src/app/features/incomes/incomes.html`, `frontend/src/app/core/api/finance.service.ts`, `ios-nativo/Piggu/Telas/Receitas/EditarReceitaView.swift`, `ios-nativo/Piggu/Telas/Receitas/ReceitasView.swift`, `ios-nativo/Piggu/Core/API/Financas.swift`, `android-nativo/feature/receitas/src/main/kotlin/br/com/piggu/feature/receitas/ReceitasViewModel.kt`, `android-nativo/feature/receitas/src/main/kotlin/br/com/piggu/feature/receitas/TelaDeReceitas.kt`, `android-nativo/feature/gastos/src/main/kotlin/br/com/piggu/feature/gastos/lista/Partes.kt`

## D-208: Enfeites de fim de ano pela data do aparelho, com chave para desligar
- Data: 25/12/2026
- Situação: Valendo
- Decidido por: o Dudu (Natal e Ano Novo nos três apps, com chave para desligar; no Ano Novo, confete, chapéu de festa e o cartão da meta; o caminho pela data do aparelho e as datas); o como, o assistente, dentro da autonomia recebida
- Registrado por: Claude
- Contexto: o Dudu pediu um toque de festa simples no fim do ano, que a pessoa pode desligar. O design e o plano estão em `docs/superpowers/specs/2026-12-25-enfeites-de-fim-de-ano-design.md` e `docs/superpowers/plans/2026-12-25-enfeites-de-fim-de-ano.md`.
- Decisão: cada app decide pela data do aparelho, todo ano, com a mesma função pura (`enfeitesDe` no site e no Android, `Enfeites.de` no iOS): neve e gorro de Papai Noel no porquinho do topo de 1/12 a 26/12; chapéu de festa de 27/12 a 6/1; confete na primeira abertura entre 1/1 e 6/1, uma vez por ano por aparelho (`piggu_confete_ano`); cartão "Meta para AAAA" no Painel de 27/12 a 31/1, com o ano que começa, que leva ao formulário de objetivo (no gratuito que já tem um, ao convite do Premium) e some com o X até o próximo fim de ano (`piggu_meta_ano_fechado`). A chave "Enfeites de fim de ano" fica em Perfil > Aparência, ligada de começo, só no aparelho (`piggu_enfeites`), e desliga tudo. Neve e confete só com a sessão aberta, por cima das telas, sem receber toque e fora do leitor de tela; com movimento reduzido não aparecem (o gorro e o chapéu, sim). O cartão não aparece para o membro nem com o cartão dos objetivos escondido do Painel.
- Alternativas: o servidor dizer qual enfeite vale, que liga e desliga sem versão nova mas pede rota e publicação para um enfeite; guardar a escolha de desligar na conta, que também mexe no servidor para pouco ganho.
- Consequências: mudar uma data pede versão nova dos apps; o site muda no deploy. Os apps nativos saem depois do Natal de 2026, então a neve deles só aparece em 2027. As capturas Roborazzi do Android (`android-nativo/docs/prints/enfeites/`) mostram só o topo, porque as do Painel fixam 28/10; o cartão foi conferido no emulador com a data mudada e no simulador com a data fixada num build temporário.
- Onde ver: `frontend/src/app/core/ui/enfeites.ts`, `frontend/src/app/core/ui/enfeites-de-hoje.ts`, `frontend/src/app/layout/shell/enfeites-na-tela.ts`, `frontend/src/app/layout/shell/chapeu-da-marca.ts`, `frontend/src/app/features/dashboard/meta-do-ano.ts`, `ios-nativo/Piggu/Core/Design/Enfeites.swift`, `ios-nativo/Piggu/Telas/Componentes/EnfeitesNaTela.swift`, `ios-nativo/Piggu/Telas/Painel/CartaoDaMetaDoAno.swift`, `android-nativo/core/ui/src/main/kotlin/br/com/piggu/core/ui/Enfeites.kt`, `android-nativo/core/datastore/src/main/kotlin/br/com/piggu/core/datastore/PreferenciasDoAparelho.kt`, `android-nativo/feature/painel/src/main/kotlin/br/com/piggu/feature/painel/PainelViewModel.kt`
