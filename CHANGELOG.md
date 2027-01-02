# Changelog

## 2.2.0 - 2027-01-02 - 06:25: 2 mudanças
- Adição do seletor de temas na página de Configurações nas versões web e Android com 9 paletas:
  - `Monokai Pro (Padrão)`, `Tokyo Night`, `Modus`, `Everforest` e `Gruvbox` com modos claro e escuro
  - `Nord Theme`, `Srcery` e `Gotham` (somente modo escuro) e `Sakura` (somente modo claro)
- Bloqueio automático dos botões de modo Claro, Escuro e Automático nas Configurações conforme a disponibilidade do tema selecionado
- Correções de bugs: 0 erros corrigidos

## 2.1.2 - 2026-12-30 - 13:05: 1 mudança
- Suporte aprimorado para keystore em base64 via GitHub Secrets no workflow de compilação do APK
  - Decodificação segura com remoção de quebras de linha e suporte a nomes alternativos de secrets
- Correções de bugs: 0 erros corrigidos

## 2.1.1 - 2026-12-30 - 04:57: 1 mudança
- Tratamento de variáveis de assinatura vazias no `Makefile` e no workflow do GitHub Actions
- Correções de bugs: 1 erro corrigido
  - Correção do erro `Key password must be at least 6 characters` no `keytool` quando os Secrets de assinatura não estão configurados

## 2.1.0 - 2026-12-30 - 04:55: 3 mudanças
- Criação do `README.md` com documentação das funcionalidades, compilação local no Debian 12+ e configuração de CI/CD
- Adição do workflow do GitHub Actions (`.github/workflows/build-and-deploy.yml`)
  - Compilação automática do APK Release via `Makefile` com cache de JDK/SDK e publicação nas GitHub Releases com SHA-256 e notas do changelog
  - Deploy automático da versão web (`index.html`) no GitHub Pages com validação de sintaxe JS
- Suporte opcional a `STORE_PASS` separado de `KEY_PASS` no `Makefile` para assinatura com keystore de produção via Secrets
- Correções de bugs: 0 erros corrigidos

## 2.0.3 - 2026-12-29 - 07:39: 1 mudança
- Ajuste da hierarquia de elevação (`translationZ`/`elevation`) das camadas no Android para que modais, janelas de confirmação, menus suspensos, toasts e prévia de arraste fiquem acima do painel lateral
- Correções de bugs: 1 erro corrigido
  - Correção da sobreposição do painel lateral sobre janelas de confirmação e modais na versão Android

## 2.0.2 - 2026-12-29 - 07:34: 2 mudanças
- Remoção do sombreamento indevido na lateral esquerda da versão web mobile quando o menu está fechado
- Renderização inicial da árvore de pastas e notas ao abrir o aplicativo Android
- Correções de bugs: 2 erros corrigidos
  - Eliminação da sombra residual do menu lateral oculto no layout mobile web
  - Correção da ausência inicial de pastas e notas no painel de navegação Android até a primeira atualização

## 2.0.1 - 2026-12-29 - 07:20: 1 mudança
- Remoção do subtítulo `Gerenciamento` e dos botões `Changelog` e `Boas-vindas` da barra lateral e do menu hambúrguer
  - Acesso ao Changelog e às Boas-vindas mantido pela página de Configurações
- Correções de bugs: 0 erros corrigidos

## 2.0.0 - 2026-12-29 - 07:05: 9 mudanças
- Versão nativa Android em Java puro (`android.*`, sem Gradle, Kotlin ou WebView) com paridade 1:1 com a versão web
  - Interface desenhada do zero no tema Monokai Pro (menus suspensos, modais, seletores de cor, checkboxes e toasts)
  - Tratamento de `WindowInsets` e `safe-area` para evitar sobreposição com barras do sistema
  - Backup automático na nuvem via `BackupAgent`, Auto Backup e `BackupManager`
  - Portabilidade JSON v3/v4 via Storage Access Framework (exportar, copiar e importar)
- Versão web consolidada em arquivo único (`index.html`) com favicon do aplicativo
- Menu hambúrguer em telas pequenas convertido em barra lateral fixa em tablets e desktops
  - Botão de Configurações mantido sempre na última posição do menu
- Página dedicada de Configurações com seletor de tema (Automático, Claro e Escuro) e backup JSON
- Página dedicada de Lixeira com restauração de pastas e notas e limpeza definitiva
- Tela de boas-vindas exibida na primeira inicialização explicando os recursos do app
- Página de Changelog integrada ao app preservando a formatação do `CHANGELOG.md`
- Animações rápidas e suaves para transições de páginas, modais, menu lateral e acionamento de botões
- Correções de bugs: 3 erros corrigidos
  - Prevenção de sobreposição da interface pelas barras de status, navegação e recorte de tela
  - Compatibilidade completa ao importar arquivos JSON v3 sem campos de tags ou lixeira
  - Atualização imediata do filtro de tags ao remover a última tag de uma anotação

## 1.0.0 - 2026-12-28 - 12:00: 6 mudanças
- Editor Markdown no tema Monokai Pro com suporte aos modos Claro e Escuro
  - Modos de visualização Inline, Dividido, Visualizar e Fonte com barra de atalhos
  - Syntax highlighting nativo para HTML, CSS, JavaScript e C
- Pastas e subpastas coloridas com fixação de anotações importantes
- Reordenação e movimentação por drag-and-drop para pastas, raiz e lixeira
- Sistema de `#tags` com autocompletar, busca e filtragem instantânea
- Lixeira local com restauração, exportação em `.md` e backup JSON
- Correções de bugs: 0 erros corrigidos
