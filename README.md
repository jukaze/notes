# Anotações

Aplicativo de anotações em **Markdown** com 9 temas personalizáveis (padrão **Monokai Pro** e suporte aos modos automático, claro e escuro conforme disponibilidade de cada tema), entregue em duas versões idênticas e sincronizadas:

- **Android nativo em Java puro (`android.*`)** — sem Gradle, sem Kotlin, sem WebView e sem bibliotecas externas.
- **Web em arquivo único (`index.html`)** — HTML, CSS e JavaScript puros, pronto para hospedar no GitHub Pages.

Versão atual: **`2.2.0`** (consulte o [`CHANGELOG.md`](./CHANGELOG.md) para o histórico completo).

---

## Funcionalidades

- **Editor Markdown com 4 modos**: `Inline` (edição linha a linha ao vivo), `Dividido`, `Visualizar` e `Fonte`, com barra rápida de formatação.
- **9 paletas de cores nas Configurações**: `Monokai Pro (Padrão)`, `Nord Theme`, `Tokyo Night`, `Modus`, `Everforest`, `Gruvbox`, `Srcery`, `Gotham` e `Sakura`, com desativação automática dos modos Claro/Escuro/Automático indisponíveis em cada tema.
- **Syntax highlighting nativo**: destaque colorido conforme o tema ativo para `HTML`, `CSS`, `JavaScript` e `C`, com botão de copiar código.
- **Pastas, subpastas e fixação**: hierarquia colorida, notas fixadas (`★`) e reordenação por **drag-and-drop** (mouse e toque) para mover entre pastas, promover à raiz ou enviar à lixeira.
- **Tags e busca instantânea**: adicione `#tags` abaixo do título e filtre toda a barra lateral por texto ou tag.
- **Interface responsiva**: menu hambúrguer em telas pequenas que vira barra lateral fixa em tablets e desktops (`≥ 768px` / `768dp`), com o botão **Configurações** sempre na última posição.
- **UI 100% feita do zero**: menus suspensos, caixas de seleção, modais, seletores de cor, ícones vetoriais e notificações toast.
- **Lixeira dedicada**: restauração de pastas/subpastas/notas e exclusão definitiva.
- **Tela de boas-vindas e Changelog integrados**: guia inicial exibido na primeira abertura e visualizador do `CHANGELOG.md` preservando a formatação.
- **Backup e portabilidade**:
  - **Android Auto Backup**: `BackupAgentHelper` + `backup_rules.xml` e `data_extraction_rules.xml` (Android 12+), notificando o `BackupManager` automaticamente ao salvar.
  - **JSON compatível (v3/v4)**: exportar arquivo `.json` (via Storage Access Framework no Android), copiar para a área de transferência e importar (mesclar ou substituir), disponível exclusivamente na página **Configurações**.
  - **Exportação `.md`**: exporte notas individuais em Markdown direto do editor.

---

## Estrutura do projeto

```text
.
├── .github/
│   └── workflows/
│       └── build-and-deploy.yml   # CI/CD: APK nas Releases + deploy no GitHub Pages
├── AndroidManifest.xml            # Manifesto Android (API 31–35, BackupAgent e insets)
├── Anotacoes.java                 # App Android completo em Java puro
├── CHANGELOG.md                   # Histórico de versões e correções
├── index.html                     # Versão Web completa em arquivo único
├── Makefile                       # Bootstrap de JDK 17 + Android SDK 35 e build do APK
└── README.md
```

---

## Versão Web (GitHub Pages)

A versão web está inteiramente contida em [`index.html`](./index.html) com o ícone do aplicativo como favicon embutido.

Para testar localmente:

```bash
python3 -m http.server 3000 --bind 0.0.0.0
```

E acesse `http://localhost:3000`.

Para validar a sintaxe do JavaScript embutido:

```bash
npm run lint
```

---

## Compilação Android (Debian 12+)

O projeto compila diretamente com `aapt2`, `javac`, `d8`, `zipalign` e `apksigner` — sem Gradle.

### Dependências do sistema

```bash
sudo apt-get update
sudo apt-get install -y curl unzip zip ca-certificates tar
```

### Comandos do `Makefile`

Na primeira execução, o `Makefile` baixa automaticamente o **Eclipse Temurin JDK 17 portátil** e o **Android SDK 35** (incluindo `adb`) dentro da pasta `.build/` na raiz do projeto:

```bash
make            # Compila o APK Debug (.build/out/app-debug.apk)
make release    # Compila o APK Release (.build/out/app-release.apk)
make install    # Compila e instala o APK Debug via adb
make log        # Exibe os logs do app via adb
make clean      # Remove apenas saídas temporárias (.build/out e .build/tmp)
make distclean  # Remove toda a pasta .build/
make help       # Lista todos os comandos disponíveis
```

---

## Automação com GitHub Actions

O workflow [`.github/workflows/build-and-deploy.yml`](./.github/workflows/build-and-deploy.yml) é executado automaticamente em pushes na branch `main`, em tags `v*` ou manualmente pela aba **Actions** (`workflow_dispatch`):

1. **Compilação e publicação do APK nas Releases**
   - Executa `make release` (com cache de `.build/jdk` e `.build/android-sdk`).
   - Gera o checksum `.sha256` e salva o APK também como artefato do workflow.
   - Publica `anotacoes-v<VERSÃO>.apk` e `anotacoes-v<VERSÃO>.apk.sha256` nas **GitHub Releases** com as notas extraídas automaticamente do [`CHANGELOG.md`](./CHANGELOG.md).
2. **Deploy da versão Web no GitHub Pages**
   - Valida a sintaxe JS do `index.html` com `npm run lint`.
   - Publica apenas `index.html` (e `.nojekyll`) no **GitHub Pages**.

### Configuração inicial no GitHub

1. **Ativar GitHub Pages**: vá em **Settings → Pages → Build and deployment** e selecione **Source: GitHub Actions**.
2. **Permissões do workflow**: vá em **Settings → Actions → General → Workflow permissions** e confirme **Read and write permissions** (o workflow também declara `contents: write`, `pages: write` e `id-token: write`).
3. **Assinatura própria de Release (opcional)**: por padrão, o workflow assina com a keystore gerada automaticamente pelo `Makefile`. Para assinar com sua chave de produção, adicione em **Settings → Secrets and variables → Actions**:
   - `ANDROID_KEYSTORE_BASE64`: conteúdo da sua `.keystore` codificado em Base64 (`base64 -w 0 sua.keystore`).
   - `ANDROID_KEYSTORE_PASSWORD`: senha do arquivo keystore.
   - `ANDROID_KEY_ALIAS`: alias da chave.
   - `ANDROID_KEY_PASSWORD`: senha da chave (opcional se for igual à senha da keystore).

---

## Licença

Consulte o arquivo [`LICENSE`](./LICENSE).
