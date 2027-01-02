package com.anotacoes.app;

import android.app.Activity;
import android.app.backup.BackupAgentHelper;
import android.app.backup.BackupManager;
import android.app.backup.FileBackupHelper;
import android.app.backup.SharedPreferencesBackupHelper;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.text.style.AbsoluteSizeSpan;
import android.text.style.BackgroundColorSpan;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StrikethroughSpan;
import android.text.style.StyleSpan;
import android.text.style.TypefaceSpan;
import android.text.style.URLSpan;
import android.text.style.UnderlineSpan;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.window.OnBackInvokedDispatcher;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Anotacoes extends Activity {

    public static final String PREFS_NAME = "anotacoes_prefs";
    public static final String DATA_FILE = "anotacoes_data.json";
    private static final int REQ_EXPORT_JSON = 1001;
    private static final int REQ_IMPORT_JSON = 1002;
    private static final int REQ_EXPORT_MD = 1003;

    private static final String[] FOLDER_COLORS = {
        "#FFD866", "#FF6188", "#A9DC76", "#78DCE8", "#AB9DF2", "#FC9867"
    };

    private static final String CHANGELOG_MD =
        "# Changelog\n\n" +
        "## 2.2.0 - 2027-01-02 - 06:25: 2 mudanças\n" +
        "- Adição do seletor de temas na página de Configurações nas versões web e Android com 9 paletas:\n" +
        "  - `Monokai Pro (Padrão)`, `Tokyo Night`, `Modus`, `Everforest` e `Gruvbox` com modos claro e escuro\n" +
        "  - `Nord Theme`, `Srcery` e `Gotham` (somente modo escuro) e `Sakura` (somente modo claro)\n" +
        "- Bloqueio automático dos botões de modo Claro, Escuro e Automático nas Configurações conforme a disponibilidade do tema selecionado\n" +
        "- Correções de bugs: 0 erros corrigidos\n\n" +
        "## 2.1.2 - 2026-12-30 - 13:05: 1 mudança\n" +
        "- Suporte aprimorado para keystore em base64 via GitHub Secrets no workflow de compilação do APK\n" +
        "  - Decodificação segura com remoção de quebras de linha e suporte a nomes alternativos de secrets\n" +
        "- Correções de bugs: 0 erros corrigidos\n\n" +
        "## 2.1.1 - 2026-12-30 - 04:57: 1 mudança\n" +
        "- Tratamento de variáveis de assinatura vazias no `Makefile` e no workflow do GitHub Actions\n" +
        "- Correções de bugs: 1 erro corrigido\n" +
        "  - Correção do erro `Key password must be at least 6 characters` no `keytool` quando os Secrets de assinatura não estão configurados\n\n" +
        "## 2.1.0 - 2026-12-30 - 04:55: 3 mudanças\n" +
        "- Criação do `README.md` com documentação das funcionalidades, compilação local no Debian 12+ e configuração de CI/CD\n" +
        "- Adição do workflow do GitHub Actions (`.github/workflows/build-and-deploy.yml`)\n" +
        "  - Compilação automática do APK Release via `Makefile` com cache de JDK/SDK e publicação nas GitHub Releases com SHA-256 e notas do changelog\n" +
        "  - Deploy automático da versão web (`index.html`) no GitHub Pages com validação de sintaxe JS\n" +
        "- Suporte opcional a `STORE_PASS` separado de `KEY_PASS` no `Makefile` para assinatura com keystore de produção via Secrets\n" +
        "- Correções de bugs: 0 erros corrigidos\n\n" +
        "## 2.0.3 - 2026-12-29 - 07:39: 1 mudança\n" +
        "- Ajuste da hierarquia de elevação (`translationZ`/`elevation`) das camadas no Android para que modais, janelas de confirmação, menus suspensos, toasts e prévia de arraste fiquem acima do painel lateral\n" +
        "- Correções de bugs: 1 erro corrigido\n" +
        "  - Correção da sobreposição do painel lateral sobre janelas de confirmação e modais na versão Android\n\n" +
        "## 2.0.2 - 2026-12-29 - 07:34: 2 mudanças\n" +
        "- Remoção do sombreamento indevido na lateral esquerda da versão web mobile quando o menu está fechado\n" +
        "- Renderização inicial da árvore de pastas e notas ao abrir o aplicativo Android\n" +
        "- Correções de bugs: 2 erros corrigidos\n" +
        "  - Eliminação da sombra residual do menu lateral oculto no layout mobile web\n" +
        "  - Correção da ausência inicial de pastas e notas no painel de navegação Android até a primeira atualização\n\n" +
        "## 2.0.1 - 2026-12-29 - 07:20: 1 mudança\n" +
        "- Remoção do subtítulo `Gerenciamento` e dos botões `Changelog` e `Boas-vindas` da barra lateral e do menu hambúrguer\n" +
        "  - Acesso ao Changelog e às Boas-vindas mantido pela página de Configurações\n" +
        "- Correções de bugs: 0 erros corrigidos\n\n" +
        "## 2.0.0 - 2026-12-29 - 07:05: 9 mudanças\n" +
        "- Versão nativa Android em Java puro (`android.*`, sem Gradle, Kotlin ou WebView) com paridade 1:1 com a versão web\n" +
        "  - Interface desenhada do zero no tema Monokai Pro (menus suspensos, modais, seletores de cor, checkboxes e toasts)\n" +
        "  - Tratamento de `WindowInsets` e `safe-area` para evitar sobreposição com barras do sistema\n" +
        "  - Backup automático na nuvem via `BackupAgent`, Auto Backup e `BackupManager`\n" +
        "  - Portabilidade JSON v3/v4 via Storage Access Framework (exportar, copiar e importar)\n" +
        "- Versão web consolidada em arquivo único (`index.html`) com favicon do aplicativo\n" +
        "- Menu hambúrguer em telas pequenas convertido em barra lateral fixa em tablets e desktops\n" +
        "  - Botão de Configurações mantido sempre na última posição do menu\n" +
        "- Página dedicada de Configurações com seletor de tema (Automático, Claro e Escuro) e backup JSON\n" +
        "- Página dedicada de Lixeira com restauração de pastas e notas e limpeza definitiva\n" +
        "- Tela de boas-vindas exibida na primeira inicialização explicando os recursos do app\n" +
        "- Página de Changelog integrada ao app preservando a formatação do `CHANGELOG.md`\n" +
        "- Animações rápidas e suaves para transições de páginas, modais, menu lateral e acionamento de botões\n" +
        "- Correções de bugs: 3 erros corrigidos\n" +
        "  - Prevenção de sobreposição da interface pelas barras de status, navegação e recorte de tela\n" +
        "  - Compatibilidade completa ao importar arquivos JSON v3 sem campos de tags ou lixeira\n" +
        "  - Atualização imediata do filtro de tags ao remover a última tag de uma anotação\n\n" +
        "## 1.0.0 - 2026-12-28 - 12:00: 6 mudanças\n" +
        "- Editor Markdown no tema Monokai Pro com suporte aos modos Claro e Escuro\n" +
        "  - Modos de visualização Inline, Dividido, Visualizar e Fonte com barra de atalhos\n" +
        "  - Syntax highlighting nativo para HTML, CSS, JavaScript e C\n" +
        "- Pastas e subpastas coloridas com fixação de anotações importantes\n" +
        "- Reordenação e movimentação por drag-and-drop para pastas, raiz e lixeira\n" +
        "- Sistema de `#tags` com autocompletar, busca e filtragem instantânea\n" +
        "- Lixeira local com restauração, exportação em `.md` e backup JSON\n" +
        "- Correções de bugs: 0 erros corrigidos";

    public static class AnotacoesBackupAgent extends BackupAgentHelper {
        @Override
        public void onCreate() {
            addHelper("prefs_backup", new SharedPreferencesBackupHelper(this, PREFS_NAME));
            addHelper("files_backup", new FileBackupHelper(this, DATA_FILE));
        }
    }

    private static final String[] THEME_IDS = {
        "monokai", "nord", "tokyo-night", "modus", "everforest", "gruvbox", "srcery", "gotham", "sakura"
    };
    private static final String[] THEME_LABELS = {
        "Monokai Pro (Padrão)", "Nord Theme", "Tokyo Night", "Modus", "Everforest", "Gruvbox", "Srcery", "Gotham", "Sakura"
    };

    private static boolean isValidColorScheme(String id) {
        if (id == null) return false;
        for (String t : THEME_IDS) if (t.equals(id)) return true;
        return false;
    }

    private static String getColorSchemeLabel(String id) {
        for (int i = 0; i < THEME_IDS.length; i++) {
            if (THEME_IDS[i].equals(id)) return THEME_LABELS[i];
        }
        return THEME_LABELS[0];
    }

    private static boolean themeSupportsLight(String id) {
        return !("nord".equals(id) || "srcery".equals(id) || "gotham".equals(id));
    }

    private static boolean themeSupportsDark(String id) {
        return !"sakura".equals(id);
    }

    static class Palette {
        boolean isLight;
        int bgApp, bgSidebar, bgElevated, bgHover, bgActive, bgInput;
        int bgCodeHeader, bgInlineEditing, bgSplitSource, bgBackdrop;
        int bgSelectedNote, borderSelectedNote, borderSubtle, borderStrong;
        int textPrimary, textStrong, textSecondary, textMuted;
        int mkPink, mkOrange, mkYellow, mkGreen, mkCyan, mkPurple;
        int btnPrimaryBg, btnPrimaryFg, btnDangerFg, checkMarkFg;
        int markBg, quoteBg, tagBg, tagBorder;
        int cyanSoft, cyanSoftStrong, greenSoft, pinkSoft, orangeSoft;

        private static int withAlpha(int color, int alpha) {
            return (color & 0x00FFFFFF) | ((alpha & 0xFF) << 24);
        }

        private static int contrastFg(int rgb) {
            double r = ((rgb >> 16) & 0xFF) / 255.0;
            double g = ((rgb >> 8) & 0xFF) / 255.0;
            double b = (rgb & 0xFF) / 255.0;
            r = r <= 0.03928 ? r / 12.92 : Math.pow((r + 0.055) / 1.055, 2.4);
            g = g <= 0.03928 ? g / 12.92 : Math.pow((g + 0.055) / 1.055, 2.4);
            b = b <= 0.03928 ? b / 12.92 : Math.pow((b + 0.055) / 1.055, 2.4);
            double lum = 0.2126 * r + 0.7152 * g + 0.0722 * b;
            return lum > 0.34 ? 0xFF19181A : 0xFFFFFFFF;
        }

        static Palette of(boolean light) {
            return of("monokai", light);
        }

        static Palette of(String schemeId, boolean requestedLight) {
            String s = isValidColorScheme(schemeId) ? schemeId : "monokai";
            boolean light = !themeSupportsDark(s) || (themeSupportsLight(s) && requestedLight);
            Palette p = new Palette();
            p.isLight = light;
            int accentSel = 0xFFFFD866;
            int borderSel = 0xFFFFD866;

            if ("nord".equals(s)) {
                p.bgApp = 0xFF2E3440; p.bgSidebar = 0xFF242933; p.bgElevated = 0xFF3B4252;
                p.bgHover = 0xFF434C5E; p.bgActive = 0xFF4C566A; p.bgInput = 0xFF1E232C;
                p.textPrimary = 0xFFECEFF4; p.textStrong = 0xFFFFFFFF; p.textSecondary = 0xFFD8DEE9; p.textMuted = 0xFF7E8BA3;
                p.mkPink = 0xFFBF616A; p.mkOrange = 0xFFD08770; p.mkYellow = 0xFFEBCB8B;
                p.mkGreen = 0xFFA3BE8C; p.mkCyan = 0xFF88C0D0; p.mkPurple = 0xFFB48EAD;
                p.btnPrimaryBg = 0xFF88C0D0; p.btnPrimaryFg = 0xFF1E232C;
                accentSel = 0xFF88C0D0; borderSel = 0xFF88C0D0;
            } else if ("tokyo-night".equals(s)) {
                if (!light) {
                    p.bgApp = 0xFF1A1B26; p.bgSidebar = 0xFF16161E; p.bgElevated = 0xFF24283B;
                    p.bgHover = 0xFF292E42; p.bgActive = 0xFF343B58; p.bgInput = 0xFF13141C;
                    p.textPrimary = 0xFFC0CAF5; p.textStrong = 0xFFE2E8FF; p.textSecondary = 0xFFA9B1D6; p.textMuted = 0xFF565F89;
                    p.mkPink = 0xFFF7768E; p.mkOrange = 0xFFFF9E64; p.mkYellow = 0xFFE0AF68;
                    p.mkGreen = 0xFF9ECE6A; p.mkCyan = 0xFF7DCFFF; p.mkPurple = 0xFFBB9AF7;
                    p.btnPrimaryBg = 0xFF7AA2F7; p.btnPrimaryFg = 0xFF13141C;
                    accentSel = 0xFF7AA2F7; borderSel = 0xFF7AA2F7;
                } else {
                    p.bgApp = 0xFFE1E2E7; p.bgSidebar = 0xFFD5D6DB; p.bgElevated = 0xFFC8CAD3;
                    p.bgHover = 0xFFBDC0CC; p.bgActive = 0xFFB1B5C4; p.bgInput = 0xFFF2F3F7;
                    p.textPrimary = 0xFF343B58; p.textStrong = 0xFF1F2335; p.textSecondary = 0xFF4C506B; p.textMuted = 0xFF737A99;
                    p.mkPink = 0xFFF52A65; p.mkOrange = 0xFFB15C00; p.mkYellow = 0xFF8C6C3E;
                    p.mkGreen = 0xFF587539; p.mkCyan = 0xFF007197; p.mkPurple = 0xFF7847BD;
                    p.btnPrimaryBg = 0xFF2E7DE9; p.btnPrimaryFg = 0xFFFFFFFF;
                    accentSel = 0xFF2E7DE9; borderSel = 0xFF2E7DE9;
                }
            } else if ("modus".equals(s)) {
                if (!light) {
                    p.bgApp = 0xFF000000; p.bgSidebar = 0xFF121212; p.bgElevated = 0xFF1E1E1E;
                    p.bgHover = 0xFF2B2B2B; p.bgActive = 0xFF373737; p.bgInput = 0xFF0A0A0A;
                    p.textPrimary = 0xFFFFFFFF; p.textStrong = 0xFFFFFFFF; p.textSecondary = 0xFFC4C4C4; p.textMuted = 0xFF8E8E8E;
                    p.mkPink = 0xFFFF5F59; p.mkOrange = 0xFFFF9560; p.mkYellow = 0xFFD0BC00;
                    p.mkGreen = 0xFF44BC44; p.mkCyan = 0xFF00D3D0; p.mkPurple = 0xFFB6A0FF;
                    p.btnPrimaryBg = 0xFF2F94FF; p.btnPrimaryFg = 0xFF000000;
                    accentSel = 0xFF2F94FF; borderSel = 0xFF2F94FF;
                } else {
                    p.bgApp = 0xFFFFFFFF; p.bgSidebar = 0xFFF2F2F2; p.bgElevated = 0xFFE6E6E6;
                    p.bgHover = 0xFFDBDBDB; p.bgActive = 0xFFCECECE; p.bgInput = 0xFFFAFAFA;
                    p.textPrimary = 0xFF000000; p.textStrong = 0xFF000000; p.textSecondary = 0xFF404040; p.textMuted = 0xFF6E6E6E;
                    p.mkPink = 0xFFA60000; p.mkOrange = 0xFF884900; p.mkYellow = 0xFF6F5500;
                    p.mkGreen = 0xFF006800; p.mkCyan = 0xFF005E8B; p.mkPurple = 0xFF721045;
                    p.btnPrimaryBg = 0xFF0031A9; p.btnPrimaryFg = 0xFFFFFFFF;
                    accentSel = 0xFF0031A9; borderSel = 0xFF0031A9;
                }
            } else if ("everforest".equals(s)) {
                if (!light) {
                    p.bgApp = 0xFF2D353B; p.bgSidebar = 0xFF232A2E; p.bgElevated = 0xFF343F44;
                    p.bgHover = 0xFF3D484D; p.bgActive = 0xFF475258; p.bgInput = 0xFF1E2428;
                    p.textPrimary = 0xFFD3C6AA; p.textStrong = 0xFFEDE3CE; p.textSecondary = 0xFFB5AD99; p.textMuted = 0xFF7A8478;
                    p.mkPink = 0xFFE67E80; p.mkOrange = 0xFFE69875; p.mkYellow = 0xFFDBBC7F;
                    p.mkGreen = 0xFFA7C080; p.mkCyan = 0xFF7FBBB3; p.mkPurple = 0xFFD699B6;
                    p.btnPrimaryBg = 0xFFA7C080; p.btnPrimaryFg = 0xFF232A2E;
                    accentSel = 0xFFA7C080; borderSel = 0xFFA7C080;
                } else {
                    p.bgApp = 0xFFFDF6E3; p.bgSidebar = 0xFFF4F0D9; p.bgElevated = 0xFFEFEBD4;
                    p.bgHover = 0xFFE6E2CC; p.bgActive = 0xFFDDD9C4; p.bgInput = 0xFFFFFBEF;
                    p.textPrimary = 0xFF5C6A72; p.textStrong = 0xFF3D484D; p.textSecondary = 0xFF708089; p.textMuted = 0xFF939F91;
                    p.mkPink = 0xFFF85552; p.mkOrange = 0xFFF57D26; p.mkYellow = 0xFFDFA000;
                    p.mkGreen = 0xFF8DA101; p.mkCyan = 0xFF35A77C; p.mkPurple = 0xFFDF69BA;
                    p.btnPrimaryBg = 0xFF8DA101; p.btnPrimaryFg = 0xFFFFFFFF;
                    accentSel = 0xFF8DA101; borderSel = 0xFF8DA101;
                }
            } else if ("gruvbox".equals(s)) {
                if (!light) {
                    p.bgApp = 0xFF282828; p.bgSidebar = 0xFF1D2021; p.bgElevated = 0xFF32302F;
                    p.bgHover = 0xFF3C3836; p.bgActive = 0xFF504945; p.bgInput = 0xFF181A1B;
                    p.textPrimary = 0xFFEBDBB2; p.textStrong = 0xFFFBF1C7; p.textSecondary = 0xFFBDAE93; p.textMuted = 0xFF928374;
                    p.mkPink = 0xFFFB4934; p.mkOrange = 0xFFFE8019; p.mkYellow = 0xFFFABD2F;
                    p.mkGreen = 0xFFB8BB26; p.mkCyan = 0xFF8EC07C; p.mkPurple = 0xFFD3869B;
                    p.btnPrimaryBg = 0xFFFABD2F; p.btnPrimaryFg = 0xFF1D2021;
                    accentSel = 0xFFFABD2F; borderSel = 0xFFFABD2F;
                } else {
                    p.bgApp = 0xFFFBF1C7; p.bgSidebar = 0xFFF2E5BC; p.bgElevated = 0xFFEBDBB2;
                    p.bgHover = 0xFFE0CFA2; p.bgActive = 0xFFD5C4A1; p.bgInput = 0xFFFFF9E2;
                    p.textPrimary = 0xFF3C3836; p.textStrong = 0xFF282828; p.textSecondary = 0xFF504945; p.textMuted = 0xFF7C6F64;
                    p.mkPink = 0xFF9D0006; p.mkOrange = 0xFFAF3A03; p.mkYellow = 0xFFB57614;
                    p.mkGreen = 0xFF79740E; p.mkCyan = 0xFF427B58; p.mkPurple = 0xFF8F3F71;
                    p.btnPrimaryBg = 0xFFD79921; p.btnPrimaryFg = 0xFF1D2021;
                    accentSel = 0xFFB57614; borderSel = 0xFFB57614;
                }
            } else if ("srcery".equals(s)) {
                p.bgApp = 0xFF1C1B19; p.bgSidebar = 0xFF121212; p.bgElevated = 0xFF262421;
                p.bgHover = 0xFF302E2A; p.bgActive = 0xFF3A3834; p.bgInput = 0xFF141312;
                p.textPrimary = 0xFFFCE8C3; p.textStrong = 0xFFFFF5DF; p.textSecondary = 0xFFBAA67F; p.textMuted = 0xFF918175;
                p.mkPink = 0xFFEF2F27; p.mkOrange = 0xFFFF5F00; p.mkYellow = 0xFFFBB829;
                p.mkGreen = 0xFF519F50; p.mkCyan = 0xFF0AAEB3; p.mkPurple = 0xFFE02C6D;
                p.btnPrimaryBg = 0xFFFBB829; p.btnPrimaryFg = 0xFF1C1B19;
                accentSel = 0xFFFBB829; borderSel = 0xFFFBB829;
            } else if ("gotham".equals(s)) {
                p.bgApp = 0xFF0C1014; p.bgSidebar = 0xFF090D12; p.bgElevated = 0xFF11151C;
                p.bgHover = 0xFF19212A; p.bgActive = 0xFF24303D; p.bgInput = 0xFF070A0E;
                p.textPrimary = 0xFF99D1CE; p.textStrong = 0xFFD3EBE9; p.textSecondary = 0xFF599CAB; p.textMuted = 0xFF4E6A75;
                p.mkPink = 0xFFC23127; p.mkOrange = 0xFFD26937; p.mkYellow = 0xFFEDB443;
                p.mkGreen = 0xFF2AA889; p.mkCyan = 0xFF33859E; p.mkPurple = 0xFF888CA6;
                p.btnPrimaryBg = 0xFF2AA889; p.btnPrimaryFg = 0xFF090D12;
                accentSel = 0xFF2AA889; borderSel = 0xFF2AA889;
            } else if ("sakura".equals(s)) {
                p.bgApp = 0xFFFEEDF3; p.bgSidebar = 0xFFF8E2EA; p.bgElevated = 0xFFF0D4DE;
                p.bgHover = 0xFFE6C4D1; p.bgActive = 0xFFD9B2C1; p.bgInput = 0xFFFFF7FA;
                p.textPrimary = 0xFF42383A; p.textStrong = 0xFF2E1E22; p.textSecondary = 0xFF5E4B50; p.textMuted = 0xFF8A6D74;
                p.mkPink = 0xFFDF2D52; p.mkOrange = 0xFFD95414; p.mkYellow = 0xFFA6753B;
                p.mkGreen = 0xFF2E916D; p.mkCyan = 0xFF1D8991; p.mkPurple = 0xFF7A359E;
                p.btnPrimaryBg = 0xFFDF2D52; p.btnPrimaryFg = 0xFFFFFFFF;
                accentSel = 0xFFDF2D52; borderSel = 0xFFDF2D52;
            } else {
                // Monokai Pro (Padrão)
                if (!light) {
                    p.bgApp = 0xFF2D2A2E; p.bgSidebar = 0xFF221F22; p.bgElevated = 0xFF363337;
                    p.bgHover = 0xFF403E41; p.bgActive = 0xFF49464B; p.bgInput = 0xFF19181A;
                    p.textPrimary = 0xFFFCFCFA; p.textStrong = 0xFFFFFFFF; p.textSecondary = 0xFFC1C0C0; p.textMuted = 0xFF727072;
                    p.mkPink = 0xFFFF6188; p.mkOrange = 0xFFFC9867; p.mkYellow = 0xFFFFD866;
                    p.mkGreen = 0xFFA9DC76; p.mkCyan = 0xFF78DCE8; p.mkPurple = 0xFFAB9DF2;
                    p.btnPrimaryBg = 0xFFFFD866; p.btnPrimaryFg = 0xFF19181A;
                    accentSel = 0xFFFFD866; borderSel = 0xFFFFD866;
                } else {
                    p.bgApp = 0xFFFAF8F5; p.bgSidebar = 0xFFF1EDE6; p.bgElevated = 0xFFE6E1D8;
                    p.bgHover = 0xFFDDD7CC; p.bgActive = 0xFFD1C9BC; p.bgInput = 0xFFFFFFFF;
                    p.textPrimary = 0xFF2D2A2E; p.textStrong = 0xFF19181A; p.textSecondary = 0xFF555058; p.textMuted = 0xFF847E87;
                    p.mkPink = 0xFFD93660; p.mkOrange = 0xFFD16024; p.mkYellow = 0xFFA87300;
                    p.mkGreen = 0xFF498727; p.mkCyan = 0xFF0D8396; p.mkPurple = 0xFF735BC9;
                    p.btnPrimaryBg = 0xFFF4C443; p.btnPrimaryFg = 0xFF19181A;
                    accentSel = 0xFFD99B00; borderSel = 0xFFB8860B;
                }
            }

            p.bgCodeHeader = withAlpha(p.textPrimary, 0x0A);
            p.bgInlineEditing = light ? withAlpha(p.mkYellow, 0x24) : withAlpha(p.bgInput, 0x8C);
            p.bgSplitSource = withAlpha(p.bgSidebar, light ? 0xA6 : 0x73);
            p.bgBackdrop = withAlpha(p.bgSidebar, light ? 0x73 : 0xBD);
            p.bgSelectedNote = withAlpha(accentSel, light ? 0x21 : 0x1C);
            p.borderSelectedNote = withAlpha(borderSel, light ? 0x59 : 0x4D);
            p.borderSubtle = withAlpha(p.textPrimary, light ? 0x1C : 0x17);
            p.borderStrong = withAlpha(p.textPrimary, light ? 0x38 : 0x2E);
            p.btnDangerFg = contrastFg(p.mkPink);
            p.checkMarkFg = contrastFg(p.mkGreen);
            p.markBg = withAlpha(p.mkYellow, light ? 0x5C : 0x38);
            p.quoteBg = withAlpha(p.mkOrange, 0x17);
            p.tagBg = withAlpha(p.mkPurple, 0x24);
            p.tagBorder = withAlpha(p.mkPurple, 0x47);
            p.cyanSoft = withAlpha(p.mkCyan, 0x1A);
            p.cyanSoftStrong = withAlpha(p.mkCyan, 0x38);
            p.greenSoft = withAlpha(p.mkGreen, 0x29);
            p.pinkSoft = withAlpha(p.mkPink, 0x26);
            p.orangeSoft = withAlpha(p.mkOrange, 0x24);
            return p;
        }
    }

    static class FolderItem {
        String id, parentId, name, color;
        boolean expanded = true;
        long createdAt;

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("parentId", parentId == null ? JSONObject.NULL : parentId);
            o.put("name", name);
            o.put("color", color);
            o.put("expanded", expanded);
            o.put("createdAt", createdAt);
            return o;
        }
        static FolderItem fromJson(JSONObject o) {
            FolderItem f = new FolderItem();
            f.id = o.optString("id", uid("fld"));
            if (f.id.isEmpty()) f.id = uid("fld");
            f.parentId = o.isNull("parentId") ? null : o.optString("parentId", null);
            if (f.parentId != null && f.parentId.isEmpty()) f.parentId = null;
            f.name = o.optString("name", "Sem nome");
            f.color = o.optString("color", "#FFD866");
            f.expanded = o.optBoolean("expanded", true);
            f.createdAt = o.optLong("createdAt", System.currentTimeMillis());
            return f;
        }
        FolderItem copy() {
            FolderItem f = new FolderItem();
            f.id = id; f.parentId = parentId; f.name = name; f.color = color; f.expanded = expanded; f.createdAt = createdAt;
            return f;
        }
    }

    static class NoteItem {
        String id, folderId, title, content;
        List<String> tags = new ArrayList<>();
        boolean pinned;
        long createdAt, updatedAt;

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("folderId", folderId);
            o.put("title", title);
            o.put("content", content);
            JSONArray ta = new JSONArray();
            for (String t : tags) ta.put(t);
            o.put("tags", ta);
            o.put("pinned", pinned);
            o.put("createdAt", createdAt);
            o.put("updatedAt", updatedAt);
            return o;
        }
        static NoteItem fromJson(JSONObject o, String fallbackFolderId) {
            NoteItem n = new NoteItem();
            n.id = o.optString("id", uid("nte"));
            if (n.id.isEmpty()) n.id = uid("nte");
            n.folderId = o.optString("folderId", fallbackFolderId);
            if (n.folderId.isEmpty()) n.folderId = fallbackFolderId;
            n.title = o.optString("title", "");
            n.content = o.optString("content", "");
            n.tags = normalizeTagArray(o.optJSONArray("tags"));
            n.pinned = o.optBoolean("pinned", false);
            n.createdAt = o.optLong("createdAt", System.currentTimeMillis());
            n.updatedAt = o.optLong("updatedAt", n.createdAt);
            return n;
        }
        NoteItem copy() {
            NoteItem n = new NoteItem();
            n.id = id; n.folderId = folderId; n.title = title; n.content = content;
            n.tags = new ArrayList<>(tags); n.pinned = pinned; n.createdAt = createdAt; n.updatedAt = updatedAt;
            return n;
        }
    }

    static class TrashEntry {
        String id, kind, originalParentName, originalFolderName;
        long deletedAt;
        FolderItem folder;
        List<FolderItem> subfolders = new ArrayList<>();
        List<NoteItem> notes = new ArrayList<>();
        NoteItem note;

        JSONObject toJson() throws JSONException {
            JSONObject o = new JSONObject();
            o.put("id", id);
            o.put("kind", kind);
            o.put("deletedAt", deletedAt);
            if ("folder".equals(kind)) {
                o.put("originalParentName", originalParentName == null ? JSONObject.NULL : originalParentName);
                if (folder != null) o.put("folder", folder.toJson());
                JSONArray sfa = new JSONArray();
                for (FolderItem sf : subfolders) sfa.put(sf.toJson());
                o.put("subfolders", sfa);
                JSONArray na = new JSONArray();
                for (NoteItem n : notes) na.put(n.toJson());
                o.put("notes", na);
            } else {
                o.put("originalFolderName", originalFolderName == null ? "Restauradas" : originalFolderName);
                if (note != null) o.put("note", note.toJson());
            }
            return o;
        }
        static TrashEntry fromJson(JSONObject o) {
            String kind = o.optString("kind", "");
            if (!"folder".equals(kind) && !"note".equals(kind)) return null;
            TrashEntry e = new TrashEntry();
            e.id = o.optString("id", uid("tr"));
            e.kind = kind;
            e.deletedAt = o.optLong("deletedAt", System.currentTimeMillis());
            if ("folder".equals(kind)) {
                e.originalParentName = o.isNull("originalParentName") ? null : o.optString("originalParentName", null);
                JSONObject fo = o.optJSONObject("folder");
                if (fo == null) return null;
                e.folder = FolderItem.fromJson(fo);
                JSONArray sfa = o.optJSONArray("subfolders");
                if (sfa != null) {
                    for (int i = 0; i < sfa.length(); i++) {
                        JSONObject sfo = sfa.optJSONObject(i);
                        if (sfo != null) e.subfolders.add(FolderItem.fromJson(sfo));
                    }
                }
                JSONArray na = o.optJSONArray("notes");
                if (na != null) {
                    for (int i = 0; i < na.length(); i++) {
                        JSONObject no = na.optJSONObject(i);
                        if (no != null) e.notes.add(NoteItem.fromJson(no, e.folder.id));
                    }
                }
            } else {
                e.originalFolderName = o.optString("originalFolderName", "Restauradas");
                JSONObject no = o.optJSONObject("note");
                if (no == null) return null;
                e.note = NoteItem.fromJson(no, "");
            }
            return e;
        }
    }

    static class MdBlock {
        String type; // "line", "code", "table"
        int startLine, endLine;
        String lang = "", raw = "", code = "";
    }

    static class FolderOption {
        String id, label;
        FolderOption(String id, String label) { this.id = id; this.label = label; }
    }

    static class DropdownOption {
        String value, label;
        DropdownOption(String value, String label) { this.value = value; this.label = label; }
    }

    interface OptionCallback { void onSelect(String value); }
    interface ConfirmCallback { void onConfirm(); }

    // App State
    private final List<FolderItem> folders = new ArrayList<>();
    private final List<NoteItem> notes = new ArrayList<>();
    private final List<TrashEntry> trash = new ArrayList<>();
    private String activeNoteId = null;
    private String viewMode = "inline"; // inline | split | preview | raw
    private String themePref = "auto";  // auto | light | dark
    private String colorScheme = "monokai"; // monokai | nord | tokyo-night | modus | everforest | gruvbox | srcery | gotham | sakura
    private String searchQuery = "";
    private String activeTagFilter = "";
    private String currentPage = "editor"; // editor | trash | settings | welcome | changelog
    private boolean welcomeSeen = false;
    private String importMode = "merge";
    private String importFeedbackText = "";
    private boolean importFeedbackError = false;
    private int editingBlockIndex = -1;
    private boolean sidebarCollapsed = false;
    private boolean drawerOpen = false;
    private Palette pal;

    // Insets state
    private int insetTop = 0, insetBottom = 0, insetLeft = 0, insetRight = 0, insetImeBottom = 0;

    // UI Root Views
    private FrameLayout rootOverlay;
    private LinearLayout shellLayout;
    private View drawerBackdrop;
    private LinearLayout sidebarContainer;
    private FrameLayout mainPane;
    private LinearLayout toastContainer;
    private View activeModalOverlay = null;
    private View activeDropdownOverlay = null;

    // Sidebar dynamic views
    private EditText searchInputView;
    private TextView clearSearchBtnView;
    private HorizontalScrollView tagFilterScroll;
    private LinearLayout tagFilterRow;
    private TextView rootDropZoneView;
    private LinearLayout folderTreeContainer;
    private TextView trashCountBadgeView;
    private LinearLayout navTrashBtn, navSettingsBtn;

    // Editor dynamic views
    private View emptyStateView;
    private LinearLayout activeEditorShell;
    private TextView folderBreadcrumbLabel, activeFolderDotView;
    private EditText noteTitleEdit, noteTagEdit;
    private LinearLayout noteTagsRow, markdownToolbarRow;
    private HorizontalScrollView markdownToolbarScroll;
    private LinearLayout editorContainer;
    private TextView statusWordCountView, statusSaveTimeView;
    private ImageView pinBtnIcon;
    private TextView modeBtnInline, modeBtnSplit, modeBtnPreview, modeBtnRaw;
    private EditText activeSplitSourceEdit, activeRawEdit;
    private LinearLayout activeSplitPreviewContainer;
    private boolean suppressTitleWatcher = false;
    private boolean suppressRawWatcher = false;

    // Drag & drop state
    private String dragType = null; // "folder" | "note"
    private String dragId = null;
    private TextView dragGhostView = null;
    private final Map<String, View> folderRowViews = new HashMap<>();
    private final Map<String, View> noteRowViews = new HashMap<>();
    private String dropTargetType = null; // "folder" | "note" | "root" | "trash"
    private String dropTargetId = null;
    private String dropPosition = null; // "before" | "after" | "inside"

    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Runnable pendingSaveRunnable = null;

    private static String uid(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().substring(0, 8);
    }

    private static String normalizeTag(String raw) {
        if (raw == null) return "";
        String s = raw.trim().replaceAll("^#+", "").replaceAll("\\s+", "-");
        return s.length() > 32 ? s.substring(0, 32) : s;
    }

    private static List<String> normalizeTagList(List<String> list) {
        List<String> out = new ArrayList<>();
        if (list == null) return out;
        Set<String> seen = new HashSet<>();
        for (String r : list) {
            String c = normalizeTag(r);
            String k = c.toLowerCase(Locale.ROOT);
            if (!c.isEmpty() && !seen.contains(k)) {
                seen.add(k);
                out.add(c);
            }
        }
        return out;
    }

    private static List<String> normalizeTagArray(JSONArray arr) {
        List<String> raw = new ArrayList<>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) raw.add(arr.optString(i, ""));
        }
        return normalizeTagList(raw);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private boolean isWideScreen() {
        return getResources().getConfiguration().screenWidthDp >= 768;
    }

    private String resolveEffectiveMode() {
        if (themeSupportsLight(colorScheme) && !themeSupportsDark(colorScheme)) return "light";
        if (!themeSupportsLight(colorScheme) && themeSupportsDark(colorScheme)) return "dark";
        if ("light".equals(themePref) || "dark".equals(themePref)) return themePref;
        return "auto";
    }

    private boolean resolveIsLightTheme() {
        String eff = resolveEffectiveMode();
        if ("light".equals(eff)) return true;
        if ("dark".equals(eff)) return false;
        int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return night != Configuration.UI_MODE_NIGHT_YES;
    }

    private int parseHexColor(String hex, int fallback) {
        try { return Color.parseColor(hex); } catch (Exception e) { return fallback; }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setDecorFitsSystemWindows(false);
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);

        loadState();
        pal = Palette.of(colorScheme, resolveIsLightTheme());

        buildRootShell();
        setContentView(rootOverlay);
        applyWindowInsetsListener();
        updateSystemBarsAppearance();
        renderFolderTree();

        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                this::handleBackAction
            );
        }

        if (!welcomeSeen) {
            navigateToPage("welcome", false);
        } else {
            navigateToPage("editor", false);
        }
    }

    @Override
    public void onBackPressed() {
        handleBackAction();
    }

    private void handleBackAction() {
        if (activeDropdownOverlay != null) { closeDropdown(); return; }
        if (activeModalOverlay != null) { closeModal(); return; }
        if (!isWideScreen() && drawerOpen) { closeDrawer(); return; }
        if (!"editor".equals(currentPage)) { navigateToPage("editor", true); return; }
        if (editingBlockIndex != -1) {
            editingBlockIndex = -1;
            renderEditorBody();
            return;
        }
        finish();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        pal = Palette.of(colorScheme, resolveIsLightTheme());
        updateSystemBarsAppearance();
        rebuildFullUi();
    }

    private void applyWindowInsetsListener() {
        rootOverlay.setOnApplyWindowInsetsListener((v, insets) -> {
            Insets sys = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            Insets ime = insets.getInsets(WindowInsets.Type.ime());
            insetTop = sys.top;
            insetBottom = sys.bottom;
            insetLeft = sys.left;
            insetRight = sys.right;
            insetImeBottom = ime.bottom;
            applySafeAreaPaddings();
            return insets;
        });
        rootOverlay.requestApplyInsets();
    }

    private void applySafeAreaPaddings() {
        int bottom = Math.max(insetBottom, insetImeBottom);
        if (sidebarContainer != null) {
            sidebarContainer.setPadding(insetLeft, insetTop, 0, insetBottom);
        }
        if (mainPane != null) {
            int mpLeft = isWideScreen() ? 0 : insetLeft;
            mainPane.setPadding(mpLeft, insetTop, insetRight, bottom);
        }
        if (toastContainer != null) {
            FrameLayout.LayoutParams tp = (FrameLayout.LayoutParams) toastContainer.getLayoutParams();
            tp.bottomMargin = bottom + dp(18);
            tp.rightMargin = insetRight + dp(16);
            tp.leftMargin = insetLeft + dp(16);
            toastContainer.setLayoutParams(tp);
        }
        if (activeModalOverlay != null) {
            activeModalOverlay.setPadding(insetLeft + dp(16), insetTop + dp(16), insetRight + dp(16), bottom + dp(16));
        }
    }

    private void updateSystemBarsAppearance() {
        getWindow().getDecorView().setBackgroundColor(pal.bgApp);
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController wic = getWindow().getInsetsController();
            if (wic != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                wic.setSystemBarsAppearance(pal.isLight ? mask : 0, mask);
            }
        }
    }

    /* =========================================================
       PERSISTÊNCIA & BACKUPMANAGER
       ========================================================= */
    private void createSeedData() {
        folders.clear();
        notes.clear();
        trash.clear();
        long now = System.currentTimeMillis();

        FolderItem f1 = new FolderItem();
        f1.id = uid("fld"); f1.parentId = null; f1.name = "Boas-vindas"; f1.color = "#FFD866"; f1.expanded = true; f1.createdAt = now;
        FolderItem f2 = new FolderItem();
        f2.id = uid("fld"); f2.parentId = null; f2.name = "Projetos"; f2.color = "#78DCE8"; f2.expanded = true; f2.createdAt = now;
        FolderItem f3 = new FolderItem();
        f3.id = uid("fld"); f3.parentId = f2.id; f3.name = "Documentação"; f3.color = "#A9DC76"; f3.expanded = true; f3.createdAt = now;
        folders.add(f1); folders.add(f2); folders.add(f3);

        NoteItem n1 = new NoteItem();
        n1.id = uid("nte"); n1.folderId = f1.id; n1.title = "Guia Rápido de Markdown"; n1.pinned = true;
        n1.tags.add("guia"); n1.tags.add("markdown");
        n1.createdAt = now; n1.updatedAt = now;
        n1.content =
            "# Bem-vindo ao Anotações\n\n" +
            "Este app possui **9 temas personalizáveis** nas Configurações (Monokai Pro, Nord, Tokyo Night, Modus, Everforest, Gruvbox, Srcery, Gotham e Sakura) e **pré-visualização inline ao vivo**.\n" +
            "Clique em qualquer linha para editá-la em Markdown — as demais permanecem formatadas!\n\n" +
            "## Recursos principais\n" +
            "- [x] Pastas e **subpastas** organizadas com cores\n" +
            "- [x] Reordenação por **drag-and-drop** (arraste pastas ou notas)\n" +
            "- [x] **Lixeira** com restauração de notas e pastas\n" +
            "- [x] Pré-visualização simultânea `Inline` ou modo `Dividido`\n" +
            "- [ ] Experimente marcar esta caixa clicando nela\n" +
            "- [ ] Exporte seus dados em **JSON** na página de **Configurações**\n\n" +
            "> Dica: Use `==destaque==` para marcar ==trechos importantes== rapidamente.\n\n" +
            "```javascript\nconst app = \"Anotações\";\nconsole.log(`${app} pronto para uso offline!`);\n```";

        NoteItem n2 = new NoteItem();
        n2.id = uid("nte"); n2.folderId = f2.id; n2.title = "Checklist de Ideias"; n2.pinned = false;
        n2.tags.add("ideias"); n2.tags.add("checklist");
        n2.createdAt = now - 3600000L; n2.updatedAt = now - 3600000L;
        n2.content =
            "## Próximos passos\n" +
            "1. Arrastar uma pasta sobre outra para criar subpastas\n" +
            "2. Usar o modo **Dividido** para textos longos\n" +
            "3. Salvar um backup periódico em `.json`\n\n" +
            "| Recurso | Atalho / Sintaxe |\n" +
            "| --- | --- |\n" +
            "| Negrito | `**texto**` |\n" +
            "| Código | `` `código` `` |\n" +
            "| Tarefa | `- [ ] item` |";

        NoteItem n3 = new NoteItem();
        n3.id = uid("nte"); n3.folderId = f3.id; n3.title = "Notas de Arquitetura"; n3.pinned = false;
        n3.tags.add("arquitetura");
        n3.createdAt = now - 7200000L; n3.updatedAt = now - 7200000L;
        n3.content = "Exemplo de anotação dentro de uma **subpasta** (`Projetos / Documentação`).";

        notes.add(n1); notes.add(n2); notes.add(n3);
        activeNoteId = n1.id;
        viewMode = "inline";
        themePref = "auto";
        colorScheme = "monokai";
    }

    private void loadState() {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        themePref = prefs.getString("theme", "auto");
        String savedScheme = prefs.getString("colorScheme", "monokai");
        colorScheme = isValidColorScheme(savedScheme) ? savedScheme : "monokai";
        viewMode = prefs.getString("viewMode", "inline");
        activeNoteId = prefs.getString("activeNoteId", null);
        welcomeSeen = prefs.getBoolean("welcomeSeen", false);

        File f = new File(getFilesDir(), DATA_FILE);
        if (f.exists()) {
            try (FileInputStream fis = new FileInputStream(f); ByteArrayOutputStream bos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int read;
                while ((read = fis.read(buf)) != -1) bos.write(buf, 0, read);
                JSONObject root = new JSONObject(new String(bos.toByteArray(), StandardCharsets.UTF_8));
                parseBackupObjectIntoState(root, "replace", false);
                if (activeNoteId == null && !notes.isEmpty()) activeNoteId = notes.get(0).id;
                return;
            } catch (Exception ignored) { }
        }
        createSeedData();
        saveStateImmediate(false);
    }

    private void scheduleSave(boolean updateLabel) {
        if (updateLabel && statusSaveTimeView != null) {
            statusSaveTimeView.setText("Salvo agora");
        }
        if (pendingSaveRunnable != null) mainHandler.removeCallbacks(pendingSaveRunnable);
        pendingSaveRunnable = () -> saveStateImmediate(false);
        mainHandler.postDelayed(pendingSaveRunnable, 220);
    }

    private void saveStateImmediate(boolean updateLabel) {
        try {
            SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
            prefs.edit()
                .putString("theme", themePref)
                .putString("colorScheme", colorScheme)
                .putString("viewMode", viewMode)
                .putString("activeNoteId", activeNoteId)
                .putBoolean("welcomeSeen", welcomeSeen)
                .apply();

            JSONObject payload = buildExportPayload();
            File f = new File(getFilesDir(), DATA_FILE);
            try (FileOutputStream fos = new FileOutputStream(f)) {
                fos.write(payload.toString().getBytes(StandardCharsets.UTF_8));
            }
            BackupManager.dataChanged(getPackageName());
            if (updateLabel && statusSaveTimeView != null) {
                statusSaveTimeView.setText("Salvo agora");
            }
        } catch (Exception e) {
            showToast("Erro ao salvar dados localmente!", true);
        }
    }

    private JSONObject buildExportPayload() throws JSONException {
        JSONObject root = new JSONObject();
        root.put("app", "Anotações");
        root.put("schemaVersion", 4);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US);
        sdf.setTimeZone(TimeZone.getDefault());
        root.put("exportedAt", sdf.format(new Date()));
        root.put("theme", themePref);
        root.put("colorScheme", colorScheme);

        JSONArray fa = new JSONArray();
        for (FolderItem f : folders) fa.put(f.toJson());
        root.put("folders", fa);

        JSONArray na = new JSONArray();
        for (NoteItem n : notes) na.put(n.toJson());
        root.put("notes", na);

        JSONArray ta = new JSONArray();
        for (TrashEntry t : trash) ta.put(t.toJson());
        root.put("trash", ta);
        return root;
    }

    private int[] parseBackupObjectIntoState(JSONObject parsed, String mode, boolean applyThemeFromJson) throws JSONException {
        JSONArray fa = parsed.optJSONArray("folders");
        JSONArray na = parsed.optJSONArray("notes");
        if (fa == null || na == null) throw new JSONException("Estrutura JSON inválida");

        List<FolderItem> cleanFolders = new ArrayList<>();
        for (int i = 0; i < fa.length(); i++) {
            JSONObject fo = fa.optJSONObject(i);
            if (fo != null) cleanFolders.add(FolderItem.fromJson(fo));
        }
        String firstCleanFolderId = cleanFolders.isEmpty() ? "" : cleanFolders.get(0).id;

        List<NoteItem> cleanNotes = new ArrayList<>();
        for (int i = 0; i < na.length(); i++) {
            JSONObject no = na.optJSONObject(i);
            if (no != null) cleanNotes.add(NoteItem.fromJson(no, firstCleanFolderId));
        }

        List<TrashEntry> cleanTrash = new ArrayList<>();
        JSONArray ta = parsed.optJSONArray("trash");
        if (ta != null) {
            for (int i = 0; i < ta.length(); i++) {
                JSONObject to = ta.optJSONObject(i);
                if (to != null) {
                    TrashEntry te = TrashEntry.fromJson(to);
                    if (te != null) cleanTrash.add(te);
                }
            }
        }

        if ("replace".equals(mode)) {
            folders.clear(); folders.addAll(cleanFolders);
            notes.clear(); notes.addAll(cleanNotes);
            trash.clear(); trash.addAll(cleanTrash);
            activeNoteId = notes.isEmpty() ? null : notes.get(0).id;
            if (applyThemeFromJson) {
                String t = parsed.optString("theme", "");
                String cs = parsed.optString("colorScheme", "");
                if ("auto".equals(t) || "light".equals(t) || "dark".equals(t)) themePref = t;
                if (isValidColorScheme(cs)) colorScheme = cs;
                pal = Palette.of(colorScheme, resolveIsLightTheme());
                updateSystemBarsAppearance();
            }
        } else {
            Set<String> existingF = new HashSet<>();
            for (FolderItem f : folders) existingF.add(f.id);
            Set<String> existingN = new HashSet<>();
            for (NoteItem n : notes) existingN.add(n.id);
            Map<String, String> fMap = new HashMap<>();

            for (FolderItem f : cleanFolders) {
                String newId = existingF.contains(f.id) ? uid("fld") : f.id;
                fMap.put(f.id, newId);
                existingF.add(newId);
            }
            for (FolderItem f : cleanFolders) {
                FolderItem copy = f.copy();
                copy.id = fMap.get(f.id);
                copy.parentId = f.parentId != null ? fMap.get(f.parentId) : null;
                folders.add(copy);
            }
            String fallbackFolder = folders.isEmpty() ? "" : folders.get(0).id;
            for (NoteItem n : cleanNotes) {
                NoteItem copy = n.copy();
                String newId = existingN.contains(n.id) ? uid("nte") : n.id;
                existingN.add(newId);
                copy.id = newId;
                String mappedF = fMap.get(n.folderId);
                copy.folderId = mappedF != null ? mappedF : fallbackFolder;
                notes.add(copy);
            }
            Set<String> existingT = new HashSet<>();
            for (TrashEntry t : trash) existingT.add(t.id);
            for (TrashEntry t : cleanTrash) {
                if (existingT.contains(t.id)) t.id = uid("tr");
                existingT.add(t.id);
                trash.add(t);
            }
            if (activeNoteId == null && !notes.isEmpty()) activeNoteId = notes.get(0).id;
        }
        return new int[]{cleanFolders.size(), cleanNotes.size()};
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();

        if (requestCode == REQ_EXPORT_JSON) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                if (os != null) {
                    os.write(buildExportPayload().toString(2).getBytes(StandardCharsets.UTF_8));
                    showToast("Backup JSON exportado!", false);
                }
            } catch (Exception e) {
                showToast("Erro ao exportar arquivo JSON.", true);
            }
        } else if (requestCode == REQ_EXPORT_MD) {
            NoteItem note = getActiveNote();
            if (note == null) return;
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                if (os != null) {
                    String title = note.title == null ? "" : note.title.trim();
                    String body = note.content == null ? "" : note.content;
                    boolean hasTop = Pattern.compile("^\\s*#\\s+").matcher(body).find();
                    String md = (!title.isEmpty() && !hasTop)
                        ? (body.isEmpty() ? "# " + title + "\n" : "# " + title + "\n\n" + body)
                        : body;
                    os.write(md.getBytes(StandardCharsets.UTF_8));
                    showToast("Nota exportada em Markdown!", false);
                }
            } catch (Exception e) {
                showToast("Erro ao exportar Markdown.", true);
            }
        } else if (requestCode == REQ_IMPORT_JSON) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return;
                BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) sb.append(line).append('\n');
                JSONObject parsed = new JSONObject(sb.toString());
                int[] counts = parseBackupObjectIntoState(parsed, importMode, true);
                editingBlockIndex = -1;
                saveStateImmediate(false);
                importFeedbackText = "Importação concluída: " + counts[0] + " pasta(s) e " + counts[1] + " anotação(ões).";
                importFeedbackError = false;
                rebuildFullUi();
                showToast("Dados importados com sucesso!", false);
            } catch (Exception e) {
                importFeedbackText = "Erro: arquivo JSON inválido ou incompatível.";
                importFeedbackError = true;
                if ("settings".equals(currentPage)) renderCurrentPage();
                showToast("Arquivo JSON inválido.", true);
            }
        }
    }

    private void startExportJsonSaf() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US);
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "anotacoes-backup-" + sdf.format(new Date()) + ".json");
        startActivityForResult(intent, REQ_EXPORT_JSON);
    }

    private void startImportJsonSaf() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "application/octet-stream"});
        startActivityForResult(intent, REQ_IMPORT_JSON);
    }

    private void startExportMarkdownSaf() {
        NoteItem note = getActiveNote();
        if (note == null) return;
        String clean = (note.title == null ? "" : note.title.trim())
            .replaceAll("[\\\\/:*?\"<>|]+", "")
            .replaceAll("\\s+", "-")
            .replaceAll("-+", "-")
            .replaceAll("^-|-$", "");
        if (clean.length() > 80) clean = clean.substring(0, 80);
        if (clean.isEmpty()) clean = "nota";
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/markdown");
        intent.putExtra(Intent.EXTRA_TITLE, clean + ".md");
        startActivityForResult(intent, REQ_EXPORT_MD);
    }

    private void copyJsonToClipboard() {
        try {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("Anotações JSON", buildExportPayload().toString(2)));
                showToast("JSON copiado para a área de transferência!", false);
            }
        } catch (Exception e) {
            showToast("Não foi possível copiar automaticamente.", true);
        }
    }

    /* =========================================================
       HIERARQUIA, TAGS & UTILITÁRIOS
       ========================================================= */
    private NoteItem getActiveNote() {
        if (activeNoteId == null) return null;
        for (NoteItem n : notes) if (activeNoteId.equals(n.id)) return n;
        return null;
    }

    private FolderItem findFolder(String id) {
        if (id == null) return null;
        for (FolderItem f : folders) if (id.equals(f.id)) return f;
        return null;
    }

    private boolean isDescendantFolder(String potentialChildId, String ancestorId) {
        FolderItem cur = findFolder(potentialChildId);
        Set<String> seen = new HashSet<>();
        while (cur != null && cur.parentId != null) {
            if (seen.contains(cur.id)) break;
            seen.add(cur.id);
            if (cur.parentId.equals(ancestorId)) return true;
            cur = findFolder(cur.parentId);
        }
        return false;
    }

    private List<String> getDescendantFolderIds(String rootId) {
        List<String> res = new ArrayList<>();
        res.add(rootId);
        for (int i = 0; i < res.size(); i++) {
            String pid = res.get(i);
            for (FolderItem f : folders) {
                if (TextUtils.equals(f.parentId, pid) && !res.contains(f.id)) res.add(f.id);
            }
        }
        return res;
    }

    private List<FolderOption> getHierarchicalFolderOptions(String excludeId) {
        List<FolderOption> opts = new ArrayList<>();
        walkFolderOptions(null, 0, excludeId, opts);
        return opts;
    }

    private void walkFolderOptions(String parentId, int depth, String excludeId, List<FolderOption> opts) {
        for (FolderItem f : folders) {
            if (TextUtils.equals(f.parentId, parentId)) {
                if (excludeId != null && (f.id.equals(excludeId) || isDescendantFolder(f.id, excludeId))) continue;
                StringBuilder sb = new StringBuilder();
                if (depth > 0) {
                    for (int i = 0; i < depth; i++) sb.append("  ");
                    sb.append("↳ ");
                }
                sb.append(f.name);
                opts.add(new FolderOption(f.id, sb.toString()));
                walkFolderOptions(f.id, depth + 1, excludeId, opts);
            }
        }
    }

    private List<NoteItem> getOrderedNotesForFolder(String folderId) {
        List<NoteItem> pinned = new ArrayList<>(), regular = new ArrayList<>();
        for (NoteItem n : notes) {
            if (TextUtils.equals(n.folderId, folderId)) {
                if (n.pinned) pinned.add(n); else regular.add(n);
            }
        }
        pinned.addAll(regular);
        return pinned;
    }

    private static class TagCount {
        String label; int count;
        TagCount(String l, int c) { label = l; count = c; }
    }

    private List<TagCount> getAllTags() {
        Map<String, TagCount> map = new LinkedHashMap<>();
        for (NoteItem n : notes) {
            for (String t : n.tags) {
                String k = t.toLowerCase(Locale.ROOT);
                TagCount tc = map.get(k);
                if (tc == null) { tc = new TagCount(t, 0); map.put(k, tc); }
                tc.count++;
            }
        }
        List<TagCount> list = new ArrayList<>(map.values());
        Collections.sort(list, Comparator.comparing(a -> a.label.toLowerCase(Locale.ROOT)));
        return list;
    }

    private boolean noteMatchesTag(NoteItem n, String filter) {
        if (filter == null || filter.isEmpty()) return true;
        String needle = filter.toLowerCase(Locale.ROOT);
        for (String t : n.tags) if (t.toLowerCase(Locale.ROOT).equals(needle)) return true;
        return false;
    }

    private boolean noteMatchesQuery(NoteItem n, String q) {
        if (q == null || q.isEmpty()) return true;
        String cq = q.replaceAll("^#+", "");
        if ((n.title != null && n.title.toLowerCase(Locale.ROOT).contains(q)) ||
            (n.content != null && n.content.toLowerCase(Locale.ROOT).contains(q))) return true;
        if (!cq.isEmpty()) {
            for (String t : n.tags) if (t.toLowerCase(Locale.ROOT).contains(cq)) return true;
        }
        return false;
    }

    private String formatRelativeTime(long ts) {
        if (ts <= 0) return "";
        long diff = Math.max(0, (System.currentTimeMillis() - ts) / 1000L);
        if (diff < 10) return "agora";
        if (diff < 60) return "há " + diff + "s";
        long mins = diff / 60;
        if (mins < 60) return "há " + mins + " min";
        long hours = mins / 60;
        if (hours < 24) return "há " + hours + "h";
        return new SimpleDateFormat("dd/MM", Locale.getDefault()).format(new Date(ts));
    }

    /* =========================================================
       DESENHO DE ÍCONES NATIVOS, BORDAS & ANIMAÇÕES DE BOTÃO
       ========================================================= */
    private GradientDrawable roundRect(int fillColor, int strokeColor, int strokePx, float radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        if (strokePx > 0) gd.setStroke(strokePx, strokeColor);
        gd.setCornerRadius(dp(Math.round(radiusDp)));
        return gd;
    }

    private GradientDrawable circleDrawable(int fillColor, int strokeColor, int strokePx) {
        GradientDrawable gd = new GradientDrawable();
        gd.setShape(GradientDrawable.OVAL);
        gd.setColor(fillColor);
        if (strokePx > 0) gd.setStroke(strokePx, strokeColor);
        return gd;
    }

    private void applyPressAnim(View v) {
        v.setOnTouchListener((view, event) -> {
            int act = event.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.95f).scaleY(0.95f).alpha(0.84f).setDuration(75).start();
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(120).start();
            }
            return false;
        });
    }

    static class VectorIconDrawable extends Drawable {
        final String type;
        final int color;
        final boolean extraFlag;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        final Path path = new Path();

        VectorIconDrawable(String type, int color, boolean extraFlag) {
            this.type = type; this.color = color; this.extraFlag = extraFlag;
        }
        @Override public void draw(Canvas c) {
            android.graphics.Rect b = getBounds();
            float w = b.width(), h = b.height(), s = Math.min(w, h) / 24f;
            c.save();
            c.translate(b.left + (w - 24f * s) / 2f, b.top + (h - 24f * s) / 2f);
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);

            if ("logo".equals(type)) {
                float ls = Math.min(w, h) / 200f;
                c.restore(); c.save();
                c.translate(b.left + (w - 200f * ls) / 2f, b.top + (h - 200f * ls) / 2f);
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(0xFF212121);
                c.drawRoundRect(new RectF(0, 0, 200 * ls, 200 * ls), 44 * ls, 44 * ls, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(9f * ls);
                paint.setColor(0xFFF7D560);
                path.reset();
                path.moveTo(64 * ls, 54 * ls); path.lineTo(118 * ls, 54 * ls); path.lineTo(144 * ls, 80 * ls);
                path.lineTo(144 * ls, 134 * ls);
                path.quadTo(144 * ls, 146 * ls, 132 * ls, 146 * ls);
                path.lineTo(64 * ls, 146 * ls);
                path.quadTo(52 * ls, 146 * ls, 52 * ls, 134 * ls);
                path.lineTo(52 * ls, 66 * ls);
                path.quadTo(52 * ls, 54 * ls, 64 * ls, 54 * ls);
                c.drawPath(path, paint);
                c.drawLine(118 * ls, 54 * ls, 118 * ls, 80 * ls, paint);
                c.drawLine(118 * ls, 80 * ls, 144 * ls, 80 * ls, paint);
                paint.setColor(0xFFF45D7A); c.drawLine(68 * ls, 94 * ls, 124 * ls, 94 * ls, paint);
                paint.setColor(0xFF7ED6E3); c.drawLine(68 * ls, 111 * ls, 115 * ls, 111 * ls, paint);
                paint.setColor(0xFFA3D36B); c.drawLine(68 * ls, 128 * ls, 96 * ls, 128 * ls, paint);
            } else if ("hamburger".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.2f * s);
                c.drawLine(3 * s, 6 * s, 21 * s, 6 * s, paint);
                c.drawLine(3 * s, 12 * s, 21 * s, 12 * s, paint);
                c.drawLine(3 * s, 18 * s, 21 * s, 18 * s, paint);
            } else if ("sidebar".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawRoundRect(new RectF(3 * s, 3 * s, 21 * s, 21 * s), 2 * s, 2 * s, paint);
                c.drawLine(9 * s, 3 * s, 9 * s, 21 * s, paint);
            } else if ("folder".equals(type)) {
                paint.setStyle(Paint.Style.FILL);
                path.reset();
                path.moveTo(10 * s, 4 * s); path.lineTo(4 * s, 4 * s);
                path.quadTo(2 * s, 4 * s, 2 * s, 6 * s); path.lineTo(2 * s, 18 * s);
                path.quadTo(2 * s, 20 * s, 4 * s, 20 * s); path.lineTo(20 * s, 20 * s);
                path.quadTo(22 * s, 20 * s, 22 * s, 18 * s); path.lineTo(22 * s, 8 * s);
                path.quadTo(22 * s, 6 * s, 20 * s, 6 * s); path.lineTo(12 * s, 6 * s); path.close();
                c.drawPath(path, paint);
            } else if ("folder_add".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                path.reset();
                path.moveTo(22 * s, 19 * s); path.lineTo(2 * s, 19 * s); path.lineTo(2 * s, 5 * s);
                path.lineTo(9 * s, 5 * s); path.lineTo(11 * s, 8 * s); path.lineTo(22 * s, 8 * s); path.close();
                c.drawPath(path, paint);
                c.drawLine(12 * s, 11 * s, 12 * s, 16 * s, paint);
                c.drawLine(9.5f * s, 13.5f * s, 14.5f * s, 13.5f * s, paint);
            } else if ("plus".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.4f * s);
                c.drawLine(12 * s, 5 * s, 12 * s, 19 * s, paint);
                c.drawLine(5 * s, 12 * s, 19 * s, 12 * s, paint);
            } else if ("search".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawCircle(11 * s, 11 * s, 7.5f * s, paint);
                c.drawLine(16.5f * s, 16.5f * s, 21 * s, 21 * s, paint);
            } else if ("chevron_right".equals(type) || "chevron_down".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2.2f * s);
                if ("chevron_down".equals(type)) {
                    c.drawLine(6 * s, 9 * s, 12 * s, 15 * s, paint);
                    c.drawLine(12 * s, 15 * s, 18 * s, 9 * s, paint);
                } else {
                    c.drawLine(9 * s, 6 * s, 15 * s, 12 * s, paint);
                    c.drawLine(15 * s, 12 * s, 9 * s, 18 * s, paint);
                }
            } else if ("grip".equals(type)) {
                paint.setStyle(Paint.Style.FILL);
                float r = 1.6f * s;
                c.drawCircle(8 * s, 5 * s, r, paint); c.drawCircle(16 * s, 5 * s, r, paint);
                c.drawCircle(8 * s, 12 * s, r, paint); c.drawCircle(16 * s, 12 * s, r, paint);
                c.drawCircle(8 * s, 19 * s, r, paint); c.drawCircle(16 * s, 19 * s, r, paint);
            } else if ("edit".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawLine(4 * s, 20 * s, 8 * s, 19 * s, paint);
                c.drawLine(8 * s, 19 * s, 19 * s, 8 * s, paint);
                c.drawLine(19 * s, 8 * s, 16 * s, 5 * s, paint);
                c.drawLine(16 * s, 5 * s, 5 * s, 16 * s, paint);
                c.drawLine(5 * s, 16 * s, 4 * s, 20 * s, paint);
            } else if ("trash".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawLine(3 * s, 6 * s, 21 * s, 6 * s, paint);
                c.drawLine(9 * s, 6 * s, 9 * s, 3.5f * s, paint);
                c.drawLine(9 * s, 3.5f * s, 15 * s, 3.5f * s, paint);
                c.drawLine(15 * s, 3.5f * s, 15 * s, 6 * s, paint);
                c.drawRect(6 * s, 6 * s, 18 * s, 20.5f * s, paint);
            } else if ("star".equals(type)) {
                paint.setStyle(extraFlag ? Paint.Style.FILL_AND_STROKE : Paint.Style.STROKE);
                paint.setStrokeWidth(2f * s);
                path.reset();
                path.moveTo(12 * s, 2 * s); path.lineTo(15.1f * s, 8.3f * s); path.lineTo(22 * s, 9.3f * s);
                path.lineTo(17 * s, 14.1f * s); path.lineTo(18.2f * s, 21 * s); path.lineTo(12 * s, 17.8f * s);
                path.lineTo(5.8f * s, 21 * s); path.lineTo(7 * s, 14.1f * s); path.lineTo(2 * s, 9.3f * s);
                path.lineTo(8.9f * s, 8.3f * s); path.close();
                c.drawPath(path, paint);
            } else if ("download".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawLine(12 * s, 3 * s, 12 * s, 15 * s, paint);
                c.drawLine(7 * s, 10 * s, 12 * s, 15 * s, paint);
                c.drawLine(17 * s, 10 * s, 12 * s, 15 * s, paint);
                c.drawLine(4 * s, 16 * s, 4 * s, 20 * s, paint);
                c.drawLine(4 * s, 20 * s, 20 * s, 20 * s, paint);
                c.drawLine(20 * s, 20 * s, 20 * s, 16 * s, paint);
            } else if ("settings".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawCircle(12 * s, 12 * s, 3.5f * s, paint);
                c.drawCircle(12 * s, 12 * s, 8.2f * s, paint);
                for (int a = 0; a < 360; a += 45) {
                    double rad = Math.toRadians(a);
                    c.drawLine((float)(12 + Math.cos(rad) * 7.5) * s, (float)(12 + Math.sin(rad) * 7.5) * s,
                               (float)(12 + Math.cos(rad) * 10.2) * s, (float)(12 + Math.sin(rad) * 10.2) * s, paint);
                }
            } else if ("doc".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                path.reset();
                path.moveTo(14 * s, 2 * s); path.lineTo(6 * s, 2 * s); path.lineTo(6 * s, 22 * s);
                path.lineTo(19 * s, 22 * s); path.lineTo(19 * s, 7 * s); path.close();
                c.drawPath(path, paint);
                c.drawLine(9 * s, 12 * s, 16 * s, 12 * s, paint);
                c.drawLine(9 * s, 16 * s, 14 * s, 16 * s, paint);
            } else if ("help".equals(type)) {
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(2f * s);
                c.drawCircle(12 * s, 12 * s, 9.5f * s, paint);
                c.drawLine(12 * s, 11 * s, 12 * s, 16.5f * s, paint);
                paint.setStyle(Paint.Style.FILL);
                c.drawCircle(12 * s, 7.5f * s, 1.3f * s, paint);
            }
            c.restore();
        }
        @Override public void setAlpha(int alpha) {}
        @Override public void setColorFilter(ColorFilter cf) {}
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    private ImageView makeIcon(String type, int sizeDp, int color, boolean extra) {
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(new VectorIconDrawable(type, color, extra));
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        return iv;
    }

    /* =========================================================
       CAIXA DE SELEÇÃO CUSTOMIZADA (CHECKBOX FEITO DO ZERO)
       ========================================================= */
    static class CustomCheckboxView extends View {
        boolean checked;
        int checkedColor, borderColor, bgColor, checkMarkColor;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        CustomCheckboxView(Context ctx, boolean checked, Palette pal) {
            super(ctx);
            this.checked = checked;
            this.checkedColor = pal.mkGreen;
            this.borderColor = pal.borderStrong;
            this.bgColor = pal.bgInput;
            this.checkMarkColor = pal.checkMarkFg;
        }
        @Override protected void onDraw(Canvas c) {
            float r = getResources().getDisplayMetrics().density * 4f;
            float pad = getResources().getDisplayMetrics().density * 1.5f;
            RectF rf = new RectF(pad, pad, getWidth() - pad, getHeight() - pad);
            if (checked) {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(checkedColor);
                c.drawRoundRect(rf, r, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(checkMarkColor);
                paint.setStrokeWidth(getResources().getDisplayMetrics().density * 2.1f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setStrokeJoin(Paint.Join.ROUND);
                float w = getWidth(), h = getHeight();
                Path p = new Path();
                p.moveTo(w * 0.25f, h * 0.52f);
                p.lineTo(w * 0.43f, h * 0.70f);
                p.lineTo(w * 0.76f, h * 0.32f);
                c.drawPath(p, paint);
            } else {
                paint.setStyle(Paint.Style.FILL);
                paint.setColor(bgColor);
                c.drawRoundRect(rf, r, r, paint);
                paint.setStyle(Paint.Style.STROKE);
                paint.setColor(borderColor);
                paint.setStrokeWidth(getResources().getDisplayMetrics().density * 1.5f);
                c.drawRoundRect(rf, r, r, paint);
            }
        }
    }

    /* =========================================================
       TOAST CUSTOMIZADO & DROPDOWN CUSTOMIZADO & MODAIS
       ========================================================= */
    private void showToast(String message, boolean isError) {
        if (toastContainer == null) return;
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setBackground(roundRect(pal.bgElevated, pal.borderStrong, dp(1), 6));
        card.setElevation(dp(8));

        View stripe = new View(this);
        stripe.setBackgroundColor(isError ? pal.mkPink : pal.mkGreen);
        card.addView(stripe, new LinearLayout.LayoutParams(dp(4), ViewGroup.LayoutParams.MATCH_PARENT));

        TextView tv = new TextView(this);
        tv.setText(message);
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(13.5f);
        tv.setPadding(dp(12), dp(9), dp(14), dp(9));
        card.addView(tv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(6);
        toastContainer.addView(card, lp);

        card.setAlpha(0f);
        card.setTranslationY(dp(12));
        card.animate().alpha(1f).translationY(0f).setDuration(180).start();

        mainHandler.postDelayed(() -> card.animate().alpha(0f).translationY(dp(8)).setDuration(180)
            .withEndAction(() -> toastContainer.removeView(card)).start(), 2600);
    }

    private void closeDropdown() {
        if (activeDropdownOverlay != null) {
            rootOverlay.removeView(activeDropdownOverlay);
            activeDropdownOverlay = null;
        }
    }

    private void showCustomDropdown(View anchor, List<DropdownOption> options, String selectedVal, OptionCallback cb) {
        closeDropdown();
        int[] loc = new int[2];
        anchor.getLocationInWindow(loc);

        FrameLayout backdrop = new FrameLayout(this);
        backdrop.setBackgroundColor(Color.TRANSPARENT);
        backdrop.setOnClickListener(v -> closeDropdown());

        ScrollView sv = new ScrollView(this);
        sv.setBackground(roundRect(pal.bgSidebar, pal.borderStrong, dp(1), 10));
        sv.setElevation(dp(12));

        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(4), dp(4), dp(4), dp(4));

        for (DropdownOption opt : options) {
            boolean isSel = TextUtils.equals(opt.value, selectedVal);
            TextView item = new TextView(this);
            item.setText(opt.label);
            item.setTextSize(14f);
            item.setTypeface(Typeface.SANS_SERIF, isSel ? Typeface.BOLD : Typeface.NORMAL);
            item.setTextColor(isSel ? pal.mkYellow : pal.textPrimary);
            item.setBackground(roundRect(isSel ? pal.bgSelectedNote : Color.TRANSPARENT, Color.TRANSPARENT, 0, 6));
            item.setPadding(dp(12), dp(10), dp(14), dp(10));
            applyPressAnim(item);
            item.setOnClickListener(v -> {
                closeDropdown();
                cb.onSelect(opt.value);
            });
            list.addView(item, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        sv.addView(list);

        int menuWidth = Math.max(anchor.getWidth(), dp(210));
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        if (menuWidth > screenW - dp(32)) menuWidth = screenW - dp(32);

        int maxH = Math.min(dp(260), screenH / 2);
        FrameLayout.LayoutParams mp = new FrameLayout.LayoutParams(menuWidth, ViewGroup.LayoutParams.WRAP_CONTENT);
        int left = Math.max(insetLeft + dp(8), Math.min(loc[0], screenW - insetRight - menuWidth - dp(8)));
        int top = loc[1] + anchor.getHeight() + dp(4);
        if (top + maxH > screenH - insetBottom - dp(16)) {
            top = Math.max(insetTop + dp(12), loc[1] - maxH - dp(4));
        }
        mp.leftMargin = left;
        mp.topMargin = top;

        sv.post(() -> {
            if (sv.getHeight() > maxH) {
                FrameLayout.LayoutParams p = (FrameLayout.LayoutParams) sv.getLayoutParams();
                p.height = maxH;
                sv.setLayoutParams(p);
            }
        });

        backdrop.addView(sv, mp);
        sv.setAlpha(0f);
        sv.setScaleY(0.92f);
        sv.setPivotY(0f);
        sv.animate().alpha(1f).scaleY(1f).setDuration(140).start();

        backdrop.setTranslationZ(dp(32));
        activeDropdownOverlay = backdrop;
        rootOverlay.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void closeModal() {
        if (activeModalOverlay != null) {
            View toRemove = activeModalOverlay;
            activeModalOverlay = null;
            toRemove.animate().alpha(0f).setDuration(120).withEndAction(() -> rootOverlay.removeView(toRemove)).start();
        }
    }

    private void showModalCard(View cardContent, int maxWidthDp) {
        closeModal();
        FrameLayout backdrop = new FrameLayout(this);
        backdrop.setBackgroundColor(pal.bgBackdrop);
        backdrop.setClickable(true);
        int bottom = Math.max(insetBottom, insetImeBottom);
        backdrop.setPadding(insetLeft + dp(16), insetTop + dp(16), insetRight + dp(16), bottom + dp(16));
        backdrop.setOnClickListener(v -> closeModal());

        ScrollView cardScroll = new ScrollView(this);
        cardScroll.setBackground(roundRect(pal.bgSidebar, pal.borderStrong, dp(1), 14));
        cardScroll.setElevation(dp(16));
        cardScroll.setClickable(true);
        cardScroll.addView(cardContent);

        int screenW = getResources().getDisplayMetrics().widthPixels;
        int targetW = Math.min(dp(maxWidthDp), screenW - insetLeft - insetRight - dp(32));
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(targetW, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
        backdrop.addView(cardScroll, cp);

        backdrop.setAlpha(0f);
        cardScroll.setScaleX(0.94f);
        cardScroll.setScaleY(0.94f);
        backdrop.animate().alpha(1f).setDuration(150).start();
        cardScroll.animate().scaleX(1f).scaleY(1f).setDuration(160).start();

        backdrop.setTranslationZ(dp(24));
        activeModalOverlay = backdrop;
        rootOverlay.addView(backdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /* =========================================================
       SHELL, MENU HAMBÚRGUER & BARRA LATERAL
       ========================================================= */
    private void buildRootShell() {
        rootOverlay = new FrameLayout(this);
        rootOverlay.setBackgroundColor(pal.bgApp);

        shellLayout = new LinearLayout(this);
        shellLayout.setOrientation(LinearLayout.HORIZONTAL);
        rootOverlay.addView(shellLayout, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        sidebarContainer = buildSidebarView();
        mainPane = new FrameLayout(this);
        mainPane.setBackgroundColor(pal.bgApp);

        drawerBackdrop = new View(this);
        drawerBackdrop.setBackgroundColor(pal.bgBackdrop);
        drawerBackdrop.setTranslationZ(dp(4));
        drawerBackdrop.setVisibility(View.GONE);
        drawerBackdrop.setOnClickListener(v -> closeDrawer());

        if (isWideScreen()) {
            int sw = dp(320);
            LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(sw, ViewGroup.LayoutParams.MATCH_PARENT);
            shellLayout.addView(sidebarContainer, sp);
            View divider = new View(this);
            divider.setBackgroundColor(pal.borderSubtle);
            shellLayout.addView(divider, new LinearLayout.LayoutParams(dp(1), ViewGroup.LayoutParams.MATCH_PARENT));
            shellLayout.addView(mainPane, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        } else {
            shellLayout.addView(mainPane, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            rootOverlay.addView(drawerBackdrop, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            int screenW = getResources().getDisplayMetrics().widthPixels;
            int dw = Math.min((int)(screenW * 0.86f), dp(330));
            FrameLayout.LayoutParams dpParams = new FrameLayout.LayoutParams(dw, ViewGroup.LayoutParams.MATCH_PARENT);
            sidebarContainer.setElevation(dp(8));
            sidebarContainer.setVisibility(View.GONE);
            sidebarContainer.setTranslationX(-dw);
            rootOverlay.addView(sidebarContainer, dpParams);
        }

        toastContainer = new LinearLayout(this);
        toastContainer.setOrientation(LinearLayout.VERTICAL);
        toastContainer.setGravity(Gravity.END);
        toastContainer.setTranslationZ(dp(40));
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.END);
        rootOverlay.addView(toastContainer, tp);

        applySafeAreaPaddings();
    }

    private void rebuildFullUi() {
        View oldRoot = rootOverlay;
        buildRootShell();
        setContentView(rootOverlay);
        applyWindowInsetsListener();
        renderFolderTree();
        renderCurrentPage();
        if (oldRoot != null) oldRoot.setOnApplyWindowInsetsListener(null);
    }

    private void openDrawer() {
        if (isWideScreen() || drawerOpen) return;
        drawerOpen = true;
        drawerBackdrop.setVisibility(View.VISIBLE);
        drawerBackdrop.setAlpha(0f);
        drawerBackdrop.animate().alpha(1f).setDuration(180).start();
        sidebarContainer.setVisibility(View.VISIBLE);
        sidebarContainer.animate().translationX(0f).setDuration(200).start();
    }

    private void closeDrawer() {
        if (isWideScreen() || !drawerOpen) return;
        drawerOpen = false;
        int w = sidebarContainer.getWidth();
        if (w <= 0) w = dp(330);
        drawerBackdrop.animate().alpha(0f).setDuration(160).withEndAction(() -> drawerBackdrop.setVisibility(View.GONE)).start();
        sidebarContainer.animate().translationX(-w).setDuration(180).withEndAction(() -> sidebarContainer.setVisibility(View.GONE)).start();
    }

    private void toggleWideSidebar() {
        if (!isWideScreen()) return;
        sidebarCollapsed = !sidebarCollapsed;
        sidebarContainer.setVisibility(sidebarCollapsed ? View.GONE : View.VISIBLE);
    }

    private void navigateToPage(String page, boolean animated) {
        currentPage = page;
        updateNavHighlights();
        renderCurrentPage();
        if (animated && mainPane.getChildCount() > 0) {
            View child = mainPane.getChildAt(0);
            child.setAlpha(0f);
            child.setTranslationY(dp(6));
            child.animate().alpha(1f).translationY(0f).setDuration(150).start();
        }
        closeDrawer();
    }

    private LinearLayout buildSidebarView() {
        LinearLayout sb = new LinearLayout(this);
        sb.setOrientation(LinearLayout.VERTICAL);
        sb.setBackgroundColor(pal.bgSidebar);

        // Header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(12), dp(12), dp(8));

        FrameLayout logoBox = new FrameLayout(this);
        logoBox.setBackground(roundRect(pal.bgSelectedNote, 0, 0, 6));
        logoBox.setPadding(dp(4), dp(4), dp(4), dp(4));
        logoBox.addView(makeIcon("logo", 22, pal.mkYellow, false));
        header.addView(logoBox);

        TextView title = new TextView(this);
        title.setText("Anotações");
        title.setTextColor(pal.textPrimary);
        title.setTextSize(17f);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.leftMargin = dp(9);
        header.addView(title, tlp);

        FrameLayout newFolderBtn = makeIconBtn("folder_add", pal.textSecondary, 34, v -> openFolderModal("create", null, null));
        header.addView(newFolderBtn);

        LinearLayout newNoteBtn = new LinearLayout(this);
        newNoteBtn.setOrientation(LinearLayout.HORIZONTAL);
        newNoteBtn.setGravity(Gravity.CENTER_VERTICAL);
        newNoteBtn.setBackground(roundRect(pal.btnPrimaryBg, 0, 0, 6));
        newNoteBtn.setPadding(dp(10), dp(6), dp(10), dp(6));
        newNoteBtn.addView(makeIcon("plus", 14, pal.btnPrimaryFg, false));
        TextView nnLbl = new TextView(this);
        nnLbl.setText("Nota");
        nnLbl.setTextColor(pal.btnPrimaryFg);
        nnLbl.setTextSize(13f);
        nnLbl.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        nnLbl.setPadding(dp(4), 0, 0, 0);
        newNoteBtn.addView(nnLbl);
        applyPressAnim(newNoteBtn);
        newNoteBtn.setOnClickListener(v -> createNewNote(null));
        LinearLayout.LayoutParams nnp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nnp.leftMargin = dp(4);
        header.addView(newNoteBtn, nnp);

        sb.addView(header);

        // Search box
        LinearLayout searchWrap = new LinearLayout(this);
        searchWrap.setOrientation(LinearLayout.HORIZONTAL);
        searchWrap.setGravity(Gravity.CENTER_VERTICAL);
        searchWrap.setBackground(roundRect(pal.bgInput, pal.borderSubtle, dp(1), 6));
        searchWrap.setPadding(dp(10), dp(4), dp(8), dp(4));
        searchWrap.addView(makeIcon("search", 15, pal.textMuted, false));

        searchInputView = new EditText(this);
        searchInputView.setBackground(null);
        searchInputView.setHint("Buscar pastas, notas ou #tags...");
        searchInputView.setHintTextColor(pal.textMuted);
        searchInputView.setTextColor(pal.textPrimary);
        searchInputView.setTextSize(13.5f);
        searchInputView.setSingleLine(true);
        searchInputView.setText(searchQuery);
        searchInputView.setPadding(dp(8), dp(4), dp(4), dp(4));
        searchInputView.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                searchQuery = s.toString();
                renderFolderTree();
            }
        });
        searchWrap.addView(searchInputView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        clearSearchBtnView = new TextView(this);
        clearSearchBtnView.setText("×");
        clearSearchBtnView.setTextColor(pal.textMuted);
        clearSearchBtnView.setTextSize(18f);
        clearSearchBtnView.setPadding(dp(6), 0, dp(4), 0);
        clearSearchBtnView.setVisibility(searchQuery.trim().isEmpty() ? View.GONE : View.VISIBLE);
        clearSearchBtnView.setOnClickListener(v -> {
            searchQuery = "";
            searchInputView.setText("");
            renderFolderTree();
        });
        searchWrap.addView(clearSearchBtnView);

        LinearLayout.LayoutParams swp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        swp.setMargins(dp(12), dp(2), dp(12), dp(6));
        sb.addView(searchWrap, swp);

        // Tag filter bar
        tagFilterScroll = new HorizontalScrollView(this);
        tagFilterScroll.setHorizontalScrollBarEnabled(false);
        tagFilterRow = new LinearLayout(this);
        tagFilterRow.setOrientation(LinearLayout.HORIZONTAL);
        tagFilterRow.setPadding(dp(12), 0, dp(12), dp(6));
        tagFilterScroll.addView(tagFilterRow);
        sb.addView(tagFilterScroll);

        // Root dropzone
        rootDropZoneView = new TextView(this);
        rootDropZoneView.setText("Soltar aqui para mover pasta para a raiz");
        rootDropZoneView.setTextColor(pal.mkCyan);
        rootDropZoneView.setTextSize(12.5f);
        rootDropZoneView.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        rootDropZoneView.setGravity(Gravity.CENTER);
        rootDropZoneView.setBackground(roundRect(pal.cyanSoft, pal.mkCyan, dp(1), 6));
        rootDropZoneView.setPadding(dp(10), dp(8), dp(10), dp(8));
        rootDropZoneView.setVisibility(View.GONE);
        LinearLayout.LayoutParams rdp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rdp.setMargins(dp(12), 0, dp(12), dp(6));
        sb.addView(rootDropZoneView, rdp);

        // Section Label: Pastas & Notas
        sb.addView(makeSectionLabel("PASTAS & NOTAS"));

        // Folder tree scroll
        ScrollView treeScroll = new ScrollView(this);
        folderTreeContainer = new LinearLayout(this);
        folderTreeContainer.setOrientation(LinearLayout.VERTICAL);
        folderTreeContainer.setPadding(dp(8), dp(2), dp(8), dp(12));
        treeScroll.addView(folderTreeContainer, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        sb.addView(treeScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        View div1 = new View(this);
        div1.setBackgroundColor(pal.borderSubtle);
        sb.addView(div1, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        LinearLayout navGroup = new LinearLayout(this);
        navGroup.setOrientation(LinearLayout.VERTICAL);
        navGroup.setPadding(dp(8), dp(6), dp(8), dp(6));

        trashCountBadgeView = makeBadgeText("0");
        navTrashBtn = makeNavRow("trash", "Lixeira", trashCountBadgeView, v -> navigateToPage("trash", true));
        navGroup.addView(navTrashBtn);
        sb.addView(navGroup);

        // Footer: Botão Configurações SEMPRE na última posição
        View div2 = new View(this);
        div2.setBackgroundColor(pal.borderSubtle);
        sb.addView(div2, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.VERTICAL);
        footer.setPadding(dp(8), dp(6), dp(8), dp(8));
        navSettingsBtn = makeNavRow("settings", "Configurações", null, v -> {
            importFeedbackText = "";
            navigateToPage("settings", true);
        });
        footer.addView(navSettingsBtn);
        sb.addView(footer);

        return sb;
    }

    private TextView makeSectionLabel(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(pal.textMuted);
        tv.setTextSize(10.5f);
        tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tv.setPadding(dp(14), dp(6), dp(14), dp(3));
        return tv;
    }

    private TextView makeBadgeText(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(pal.textMuted);
        tv.setTextSize(11f);
        tv.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        tv.setBackground(roundRect(pal.bgElevated, pal.borderSubtle, dp(1), 99));
        tv.setPadding(dp(7), dp(2), dp(7), dp(2));
        return tv;
    }

    private LinearLayout makeNavRow(String iconType, String label, TextView badge, View.OnClickListener onClick) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(10), dp(9), dp(10), dp(9));
        row.addView(makeIcon(iconType, 16, pal.textSecondary, false));
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(pal.textSecondary);
        tv.setTextSize(13.5f);
        tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(8);
        row.addView(tv, lp);
        if (badge != null) row.addView(badge);
        applyPressAnim(row);
        row.setOnClickListener(onClick);
        return row;
    }

    private void updateNavHighlights() {
        setNavActive(navTrashBtn, "trash".equals(currentPage));
        setNavActive(navSettingsBtn, "settings".equals(currentPage));
    }

    private void setNavActive(LinearLayout row, boolean active) {
        if (row == null) return;
        row.setBackground(roundRect(active ? pal.bgSelectedNote : Color.TRANSPARENT, active ? pal.borderSelectedNote : Color.TRANSPARENT, active ? dp(1) : 0, 6));
        for (int i = 0; i < row.getChildCount(); i++) {
            View c = row.getChildAt(i);
            if (c instanceof TextView && i == 1) {
                ((TextView) c).setTextColor(active ? pal.mkYellow : pal.textSecondary);
            }
        }
    }

    private FrameLayout makeIconBtn(String iconType, int color, int sizeDp, View.OnClickListener onClick) {
        FrameLayout btn = new FrameLayout(this);
        btn.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp), dp(sizeDp)));
        ImageView iv = makeIcon(iconType, Math.max(15, sizeDp - 14), color, false);
        FrameLayout.LayoutParams ip = new FrameLayout.LayoutParams(dp(Math.max(15, sizeDp - 14)), dp(Math.max(15, sizeDp - 14)), Gravity.CENTER);
        btn.addView(iv, ip);
        applyPressAnim(btn);
        btn.setOnClickListener(onClick);
        return btn;
    }

    /* =========================================================
       RENDERIZAÇÃO DA ÁRVORE DE PASTAS E TAG FILTER BAR
       ========================================================= */
    private void renderTagFilterBar() {
        List<TagCount> allTags = getAllTags();
        if (!activeTagFilter.isEmpty()) {
            boolean exists = false;
            for (TagCount tc : allTags) if (tc.label.equalsIgnoreCase(activeTagFilter)) { exists = true; break; }
            if (!exists) activeTagFilter = "";
        }
        tagFilterRow.removeAllViews();
        if (allTags.isEmpty()) {
            tagFilterScroll.setVisibility(View.GONE);
            return;
        }
        tagFilterScroll.setVisibility(View.VISIBLE);
        for (TagCount tc : allTags) {
            boolean active = !activeTagFilter.isEmpty() && tc.label.equalsIgnoreCase(activeTagFilter);
            TextView chip = new TextView(this);
            chip.setText("#" + tc.label + " (" + tc.count + ")");
            chip.setTextSize(11.5f);
            chip.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            chip.setTextColor(active ? pal.mkPurple : pal.textSecondary);
            chip.setBackground(roundRect(active ? pal.tagBg : pal.bgElevated, active ? pal.mkPurple : pal.borderSubtle, dp(1), 6));
            chip.setPadding(dp(8), dp(4), dp(8), dp(4));
            applyPressAnim(chip);
            chip.setOnClickListener(v -> {
                activeTagFilter = activeTagFilter.equalsIgnoreCase(tc.label) ? "" : tc.label;
                renderFolderTree();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = dp(5);
            tagFilterRow.addView(chip, lp);
        }
        if (!activeTagFilter.isEmpty()) {
            TextView clr = new TextView(this);
            clr.setText("× limpar");
            clr.setTextSize(11.5f);
            clr.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            clr.setTextColor(pal.mkPink);
            clr.setPadding(dp(6), dp(4), dp(6), dp(4));
            clr.setOnClickListener(v -> { activeTagFilter = ""; renderFolderTree(); });
            tagFilterRow.addView(clr);
        }
    }

    private void renderFolderTree() {
        if (folderTreeContainer == null) return;
        String q = searchQuery.trim().toLowerCase(Locale.ROOT);
        if (clearSearchBtnView != null) {
            clearSearchBtnView.setVisibility(q.isEmpty() ? View.GONE : View.VISIBLE);
        }
        if (trashCountBadgeView != null) {
            trashCountBadgeView.setText(String.valueOf(trash.size()));
            trashCountBadgeView.setTextColor(trash.isEmpty() ? pal.textMuted : pal.mkPink);
        }
        renderTagFilterBar();

        folderTreeContainer.removeAllViews();
        folderRowViews.clear();
        noteRowViews.clear();

        if (folders.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Nenhuma pasta criada.\nClique no ícone de pasta acima para começar.");
            empty.setTextColor(pal.textMuted);
            empty.setTextSize(12.5f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(dp(12), dp(24), dp(12), dp(24));
            folderTreeContainer.addView(empty);
            return;
        }

        int renderedCount = 0;
        for (FolderItem f : folders) {
            if (f.parentId == null) {
                View node = buildFolderNodeView(f, q, false, activeTagFilter);
                if (node != null) {
                    folderTreeContainer.addView(node);
                    renderedCount++;
                }
            }
        }
        if (renderedCount == 0) {
            TextView none = new TextView(this);
            none.setText("Nenhum resultado encontrado.");
            none.setTextColor(pal.textMuted);
            none.setTextSize(12.5f);
            none.setGravity(Gravity.CENTER);
            none.setPadding(dp(12), dp(20), dp(12), dp(20));
            folderTreeContainer.addView(none);
        }
    }

    private boolean folderMatchesTree(String folderId, String q, String tagFilter) {
        FolderItem f = findFolder(folderId);
        if (f == null) return false;
        if ((tagFilter == null || tagFilter.isEmpty()) && !q.isEmpty() && f.name.toLowerCase(Locale.ROOT).contains(q)) return true;
        for (NoteItem n : notes) {
            if (TextUtils.equals(n.folderId, folderId) && noteMatchesTag(n, tagFilter) && noteMatchesQuery(n, q)) return true;
        }
        for (FolderItem child : folders) {
            if (TextUtils.equals(child.parentId, folderId) && folderMatchesTree(child.id, q, tagFilter)) return true;
        }
        return false;
    }

    private View buildFolderNodeView(FolderItem folder, String q, boolean ancestorMatched, String tagFilter) {
        boolean fnm = (tagFilter == null || tagFilter.isEmpty()) && (q.isEmpty() || ancestorMatched || folder.name.toLowerCase(Locale.ROOT).contains(q));
        if ((!q.isEmpty() || (tagFilter != null && !tagFilter.isEmpty())) && !fnm && !folderMatchesTree(folder.id, q, tagFilter)) {
            return null;
        }

        List<FolderItem> childFolders = new ArrayList<>();
        for (FolderItem cf : folders) if (TextUtils.equals(cf.parentId, folder.id)) childFolders.add(cf);

        List<NoteItem> folderNotes = new ArrayList<>();
        for (NoteItem n : getOrderedNotesForFolder(folder.id)) {
            if (!noteMatchesTag(n, tagFilter)) continue;
            if (q.isEmpty() || fnm || noteMatchesQuery(n, q)) folderNotes.add(n);
        }

        int totalCount = folderNotes.size() + childFolders.size();
        boolean isOpen = (!q.isEmpty() || (tagFilter != null && !tagFilter.isEmpty())) || folder.expanded;

        LinearLayout group = new LinearLayout(this);
        group.setOrientation(LinearLayout.VERTICAL);

        // Folder row
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(7), dp(4), dp(7));
        row.setBackground(roundRect(Color.TRANSPARENT, Color.TRANSPARENT, 0, 6));
        folderRowViews.put(folder.id, row);

        View dragHandle = makeDragHandle("folder", folder.id);
        row.addView(dragHandle);

        ImageView chev = makeIcon(isOpen ? "chevron_down" : "chevron_right", 14, pal.textMuted, false);
        row.addView(chev);

        int fColor = parseHexColor(folder.color, pal.mkYellow);
        ImageView fIcon = makeIcon("folder", 16, fColor, false);
        LinearLayout.LayoutParams fip = new LinearLayout.LayoutParams(dp(16), dp(16));
        fip.leftMargin = dp(4);
        fip.rightMargin = dp(6);
        row.addView(fIcon, fip);

        TextView fName = new TextView(this);
        fName.setText(folder.name);
        fName.setTextColor(pal.textPrimary);
        fName.setTextSize(13.5f);
        fName.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        fName.setMaxLines(1);
        fName.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(fName, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView countTv = makeBadgeText(String.valueOf(totalCount));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.leftMargin = dp(4);
        cp.rightMargin = dp(2);
        row.addView(countTv, cp);

        // Quick actions on folder
        row.addView(makeMiniBtn("plus", pal.textMuted, v -> createNewNote(folder.id)));
        row.addView(makeMiniBtn("folder_add", pal.textMuted, v -> openFolderModal("create", null, folder.id)));
        row.addView(makeMiniBtn("edit", pal.textMuted, v -> openFolderModal("edit", folder, null)));
        row.addView(makeMiniBtn("trash", pal.mkPink, v -> requestDeleteFolder(folder.id)));

        row.setOnClickListener(v -> {
            folder.expanded = !folder.expanded;
            scheduleSave(false);
            renderFolderTree();
        });
        group.addView(row);

        if (isOpen) {
            LinearLayout childrenWrap = new LinearLayout(this);
            childrenWrap.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams cwp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cwp.leftMargin = dp(14);
            childrenWrap.setPadding(dp(8), dp(2), 0, dp(4));

            int addedChildren = 0;
            for (FolderItem cf : childFolders) {
                View cv = buildFolderNodeView(cf, q, fnm && (tagFilter == null || tagFilter.isEmpty()), tagFilter);
                if (cv != null) { childrenWrap.addView(cv); addedChildren++; }
            }
            for (NoteItem note : folderNotes) {
                childrenWrap.addView(buildNoteRowView(note));
                addedChildren++;
            }
            if (addedChildren == 0) {
                TextView emptyHint = new TextView(this);
                emptyHint.setText("Pasta vazia");
                emptyHint.setTextColor(pal.textMuted);
                emptyHint.setTextSize(12f);
                emptyHint.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
                emptyHint.setPadding(dp(8), dp(6), dp(8), dp(6));
                childrenWrap.addView(emptyHint);
            }
            group.addView(childrenWrap, cwp);
        }

        return group;
    }

    private FrameLayout makeMiniBtn(String iconType, int color, View.OnClickListener onClick) {
        FrameLayout b = new FrameLayout(this);
        b.setLayoutParams(new LinearLayout.LayoutParams(dp(26), dp(26)));
        ImageView iv = makeIcon(iconType, 13, color, false);
        b.addView(iv, new FrameLayout.LayoutParams(dp(13), dp(13), Gravity.CENTER));
        applyPressAnim(b);
        b.setOnClickListener(onClick);
        return b;
    }

    private View buildNoteRowView(NoteItem note) {
        boolean isSel = TextUtils.equals(note.id, activeNoteId) && "editor".equals(currentPage);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.TOP);
        card.setPadding(dp(6), dp(8), dp(8), dp(8));
        card.setBackground(roundRect(isSel ? pal.bgSelectedNote : Color.TRANSPARENT, isSel ? pal.borderSelectedNote : Color.TRANSPARENT, isSel ? dp(1) : 0, 6));
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.bottomMargin = dp(3);
        card.setLayoutParams(cardLp);
        noteRowViews.put(note.id, card);

        card.addView(makeDragHandle("note", note.id));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bp.leftMargin = dp(4);

        LinearLayout topRow = new LinearLayout(this);
        topRow.setOrientation(LinearLayout.HORIZONTAL);
        topRow.setGravity(Gravity.CENTER_VERTICAL);

        TextView titleTv = new TextView(this);
        titleTv.setText(TextUtils.isEmpty(note.title) ? "Sem título" : note.title);
        titleTv.setTextColor(isSel ? pal.mkYellow : pal.textPrimary);
        titleTv.setTextSize(13.5f);
        titleTv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        titleTv.setMaxLines(1);
        titleTv.setEllipsize(TextUtils.TruncateAt.END);
        topRow.addView(titleTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (note.pinned) {
            TextView pin = new TextView(this);
            pin.setText("★");
            pin.setTextColor(pal.mkOrange);
            pin.setTextSize(12f);
            pin.setPadding(dp(4), 0, 0, 0);
            topRow.addView(pin);
        }
        body.addView(topRow);

        TextView snip = new TextView(this);
        snip.setText(getNoteSnippet(note.content));
        snip.setTextColor(pal.textMuted);
        snip.setTextSize(12f);
        snip.setMaxLines(1);
        snip.setEllipsize(TextUtils.TruncateAt.END);
        body.addView(snip);

        if (!note.tags.isEmpty()) {
            LinearLayout tagsWrap = new LinearLayout(this);
            tagsWrap.setOrientation(LinearLayout.HORIZONTAL);
            tagsWrap.setPadding(0, dp(3), 0, dp(2));
            int showCount = Math.min(3, note.tags.size());
            for (int i = 0; i < showCount; i++) {
                TextView t = new TextView(this);
                t.setText("#" + note.tags.get(i));
                t.setTextColor(pal.mkPurple);
                t.setTextSize(10.5f);
                t.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
                t.setBackground(roundRect(pal.tagBg, pal.tagBorder, dp(1), 99));
                t.setPadding(dp(6), dp(1), dp(6), dp(1));
                LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                tlp.rightMargin = dp(4);
                tagsWrap.addView(t, tlp);
            }
            if (note.tags.size() > 3) {
                TextView more = new TextView(this);
                more.setText("+" + (note.tags.size() - 3));
                more.setTextColor(pal.textMuted);
                more.setTextSize(10.5f);
                more.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
                more.setBackground(roundRect(pal.bgElevated, pal.borderSubtle, dp(1), 99));
                more.setPadding(dp(6), dp(1), dp(6), dp(1));
                tagsWrap.addView(more);
            }
            body.addView(tagsWrap);
        }

        TextView meta = new TextView(this);
        meta.setText(formatRelativeTime(note.updatedAt));
        meta.setTextColor(pal.textMuted);
        meta.setTextSize(10.5f);
        meta.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        body.addView(meta);

        card.addView(body, bp);
        card.setOnClickListener(v -> {
            activeNoteId = note.id;
            editingBlockIndex = -1;
            scheduleSave(false);
            navigateToPage("editor", true);
            renderFolderTree();
        });
        return card;
    }

    private String getNoteSnippet(String content) {
        if (content == null || content.trim().isEmpty()) return "Sem conteúdo...";
        String[] lines = content.split("\n");
        for (String l : lines) {
            String clean = l.replaceFirst("^#{1,6}\\s+", "")
                .replaceFirst("^[-*+]\\s+(\\[[ xX]\\]\\s+)?", "").trim();
            if (!clean.isEmpty()) return clean;
        }
        return "Sem conteúdo...";
    }

    /* =========================================================
       DRAG-AND-DROP POR TOQUE (PASTAS, NOTAS, RAIZ & LIXEIRA)
       ========================================================= */
    private View makeDragHandle(String type, String id) {
        FrameLayout handle = new FrameLayout(this);
        handle.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(26)));
        handle.addView(makeIcon("grip", 13, pal.textMuted, false), new FrameLayout.LayoutParams(dp(13), dp(13), Gravity.CENTER));
        handle.setOnTouchListener((v, ev) -> {
            int act = ev.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN) {
                v.getParent().requestDisallowInterceptTouchEvent(true);
                startTouchDrag(type, id, ev.getRawX(), ev.getRawY());
                return true;
            } else if (act == MotionEvent.ACTION_MOVE && dragId != null) {
                updateTouchDrag(ev.getRawX(), ev.getRawY());
                return true;
            } else if ((act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_CANCEL) && dragId != null) {
                v.getParent().requestDisallowInterceptTouchEvent(false);
                finishTouchDrag();
                return true;
            }
            return false;
        });
        return handle;
    }

    private void startTouchDrag(String type, String id, float rx, float ry) {
        dragType = type;
        dragId = id;
        dropTargetType = null; dropTargetId = null; dropPosition = null;
        if ("folder".equals(type)) rootDropZoneView.setVisibility(View.VISIBLE);

        String label = "folder".equals(type)
            ? (findFolder(id) != null ? findFolder(id).name : "Pasta")
            : "Anotação";
        if ("note".equals(type)) {
            for (NoteItem n : notes) if (n.id.equals(id)) { label = TextUtils.isEmpty(n.title) ? "Sem título" : n.title; break; }
        }

        dragGhostView = new TextView(this);
        dragGhostView.setText(label);
        dragGhostView.setTextColor(pal.textPrimary);
        dragGhostView.setTextSize(13f);
        dragGhostView.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        dragGhostView.setBackground(roundRect(pal.bgElevated, pal.mkCyan, dp(1), 6));
        dragGhostView.setPadding(dp(12), dp(7), dp(12), dp(7));
        dragGhostView.setElevation(dp(14));
        dragGhostView.setTranslationZ(dp(34));
        FrameLayout.LayoutParams gp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        gp.leftMargin = (int) rx + dp(10);
        gp.topMargin = (int) ry - dp(20);
        rootOverlay.addView(dragGhostView, gp);
    }

    private void updateTouchDrag(float rx, float ry) {
        if (dragGhostView != null) {
            FrameLayout.LayoutParams gp = (FrameLayout.LayoutParams) dragGhostView.getLayoutParams();
            gp.leftMargin = (int) rx + dp(10);
            gp.topMargin = (int) ry - dp(20);
            dragGhostView.setLayoutParams(gp);
        }
        clearDragVisuals();

        int[] loc = new int[2];
        if (navTrashBtn != null) {
            navTrashBtn.getLocationOnScreen(loc);
            if (rx >= loc[0] && rx <= loc[0] + navTrashBtn.getWidth() && ry >= loc[1] && ry <= loc[1] + navTrashBtn.getHeight()) {
                dropTargetType = "trash";
                navTrashBtn.setBackground(roundRect(pal.pinkSoft, pal.mkPink, dp(1), 6));
                return;
            }
        }
        if ("folder".equals(dragType) && rootDropZoneView.getVisibility() == View.VISIBLE) {
            rootDropZoneView.getLocationOnScreen(loc);
            if (rx >= loc[0] && rx <= loc[0] + rootDropZoneView.getWidth() && ry >= loc[1] && ry <= loc[1] + rootDropZoneView.getHeight()) {
                dropTargetType = "root";
                rootDropZoneView.setBackground(roundRect(pal.cyanSoftStrong, pal.mkCyan, dp(2), 6));
                return;
            }
        }

        for (Map.Entry<String, View> e : folderRowViews.entrySet()) {
            View row = e.getValue();
            row.getLocationOnScreen(loc);
            if (rx >= loc[0] && rx <= loc[0] + row.getWidth() && ry >= loc[1] && ry <= loc[1] + row.getHeight()) {
                String tid = e.getKey();
                if ("folder".equals(dragType)) {
                    if (tid.equals(dragId) || isDescendantFolder(tid, dragId)) return;
                    float ratio = (ry - loc[1]) / Math.max(row.getHeight(), 1f);
                    dropTargetType = "folder"; dropTargetId = tid;
                    dropPosition = ratio < 0.25f ? "before" : (ratio > 0.75f ? "after" : "inside");
                    row.setBackground(roundRect(pal.greenSoft, pal.mkCyan, dp(1), 6));
                } else {
                    dropTargetType = "folder"; dropTargetId = tid; dropPosition = "inside";
                    row.setBackground(roundRect(pal.greenSoft, pal.mkGreen, dp(1), 6));
                }
                return;
            }
        }

        if ("note".equals(dragType)) {
            for (Map.Entry<String, View> e : noteRowViews.entrySet()) {
                View row = e.getValue();
                row.getLocationOnScreen(loc);
                if (rx >= loc[0] && rx <= loc[0] + row.getWidth() && ry >= loc[1] && ry <= loc[1] + row.getHeight()) {
                    String tid = e.getKey();
                    if (tid.equals(dragId)) return;
                    float ratio = (ry - loc[1]) / Math.max(row.getHeight(), 1f);
                    dropTargetType = "note"; dropTargetId = tid;
                    dropPosition = ratio < 0.5f ? "before" : "after";
                    row.setBackground(roundRect(pal.cyanSoftStrong, pal.mkCyan, dp(1), 6));
                    return;
                }
            }
        }
    }

    private void clearDragVisuals() {
        for (View v : folderRowViews.values()) v.setBackground(roundRect(Color.TRANSPARENT, Color.TRANSPARENT, 0, 6));
        for (Map.Entry<String, View> e : noteRowViews.entrySet()) {
            boolean isSel = TextUtils.equals(e.getKey(), activeNoteId) && "editor".equals(currentPage);
            e.getValue().setBackground(roundRect(isSel ? pal.bgSelectedNote : Color.TRANSPARENT, isSel ? pal.borderSelectedNote : Color.TRANSPARENT, isSel ? dp(1) : 0, 6));
        }
        rootDropZoneView.setBackground(roundRect(pal.cyanSoft, pal.mkCyan, dp(1), 6));
        updateNavHighlights();
    }

    private void finishTouchDrag() {
        if (dragGhostView != null) { rootOverlay.removeView(dragGhostView); dragGhostView = null; }
        rootDropZoneView.setVisibility(View.GONE);
        clearDragVisuals();

        String dType = dragType, dId = dragId, tType = dropTargetType, tId = dropTargetId, pos = dropPosition;
        dragType = null; dragId = null; dropTargetType = null; dropTargetId = null; dropPosition = null;
        if (dType == null || tType == null) return;

        if ("trash".equals(tType)) {
            if ("folder".equals(dType)) requestDeleteFolder(dId); else moveNoteToTrash(dId);
            return;
        }
        if ("folder".equals(dType)) {
            int di = -1;
            for (int i = 0; i < folders.size(); i++) if (folders.get(i).id.equals(dId)) { di = i; break; }
            if (di == -1) return;
            FolderItem df = folders.remove(di);
            if ("root".equals(tType)) {
                df.parentId = null;
                folders.add(0, df);
            } else if ("folder".equals(tType)) {
                int ti = -1;
                for (int i = 0; i < folders.size(); i++) if (folders.get(i).id.equals(tId)) { ti = i; break; }
                if (ti == -1) folders.add(df);
                else {
                    FolderItem tf = folders.get(ti);
                    if ("inside".equals(pos)) {
                        df.parentId = tf.id; tf.expanded = true;
                        folders.add(ti + 1, df);
                    } else {
                        df.parentId = tf.parentId;
                        folders.add("before".equals(pos) ? ti : ti + 1, df);
                    }
                }
            }
            showToast("Pasta reorganizada!", false);
        } else if ("note".equals(dType)) {
            int di = -1;
            for (int i = 0; i < notes.size(); i++) if (notes.get(i).id.equals(dId)) { di = i; break; }
            if (di == -1) return;
            NoteItem dn = notes.remove(di);
            if ("folder".equals(tType)) {
                dn.folderId = tId;
                FolderItem tf = findFolder(tId); if (tf != null) tf.expanded = true;
                notes.add(0, dn);
                showToast("Anotação movida!", false);
            } else if ("note".equals(tType)) {
                int ti = -1;
                for (int i = 0; i < notes.size(); i++) if (notes.get(i).id.equals(tId)) { ti = i; break; }
                if (ti == -1) notes.add(dn);
                else {
                    NoteItem tn = notes.get(ti);
                    dn.folderId = tn.folderId;
                    dn.pinned = tn.pinned;
                    notes.add("before".equals(pos) ? ti : ti + 1, dn);
                }
                showToast("Anotação reordenada!", false);
            }
        }
        scheduleSave(false);
        renderFolderTree();
        if ("editor".equals(currentPage)) renderCurrentPage();
    }

    /* =========================================================
       PÁGINAS DEDICADAS (EDITOR, LIXEIRA, CONFIGURAÇÕES, BOAS-VINDAS, CHANGELOG)
       ========================================================= */
    private void renderCurrentPage() {
        mainPane.removeAllViews();
        if ("trash".equals(currentPage)) mainPane.addView(buildTrashPage());
        else if ("settings".equals(currentPage)) mainPane.addView(buildSettingsPage());
        else if ("welcome".equals(currentPage)) mainPane.addView(buildWelcomePage());
        else if ("changelog".equals(currentPage)) mainPane.addView(buildChangelogPage());
        else mainPane.addView(buildEditorPage());
    }

    private LinearLayout buildPageTopbar(String titleText, View rightAction) {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setBackgroundColor(pal.bgApp);
        bar.setPadding(dp(12), dp(10), dp(12), dp(10));

        if (!isWideScreen()) {
            bar.addView(makeIconBtn("hamburger", pal.textSecondary, 34, v -> openDrawer()));
        }
        TextView tv = new TextView(this);
        tv.setText(titleText);
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(17f);
        tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.leftMargin = dp(8);
        bar.addView(tv, lp);

        if (rightAction != null) bar.addView(rightAction);

        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(bar);
        View div = new View(this);
        div.setBackgroundColor(pal.borderSubtle);
        wrap.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        return wrap;
    }

    private TextView makeBtn(String text, boolean primary, boolean danger, boolean small, View.OnClickListener onClick) {
        TextView b = new TextView(this);
        b.setText(text);
        b.setTextSize(small ? 12.5f : 14f);
        b.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        if (danger) {
            b.setTextColor(pal.btnDangerFg);
            b.setBackground(roundRect(pal.mkPink, 0, 0, 6));
        } else if (primary) {
            b.setTextColor(pal.btnPrimaryFg);
            b.setBackground(roundRect(pal.btnPrimaryBg, 0, 0, 6));
        } else {
            b.setTextColor(pal.textSecondary);
            b.setBackground(roundRect(Color.TRANSPARENT, pal.borderSubtle, dp(1), 6));
        }
        b.setPadding(dp(small ? 11 : 14), dp(small ? 7 : 9), dp(small ? 11 : 14), dp(small ? 7 : 9));
        applyPressAnim(b);
        b.setOnClickListener(onClick);
        return b;
    }

    /* ---------------- EDITOR PAGE ---------------- */
    private View buildEditorPage() {
        NoteItem note = getActiveNote();
        if (note == null) {
            LinearLayout wrap = new LinearLayout(this);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.addView(buildPageTopbar("Anotações", null));

            FrameLayout center = new FrameLayout(this);
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setBackground(roundRect(pal.bgSidebar, pal.borderSubtle, dp(1), 14));
            card.setPadding(dp(24), dp(28), dp(24), dp(28));

            TextView badge = new TextView(this);
            badge.setText("Anotações Markdown");
            badge.setTextColor(pal.mkPurple);
            badge.setTextSize(12f);
            badge.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            badge.setBackground(roundRect(pal.tagBg, 0, 0, 99));
            badge.setPadding(dp(10), dp(4), dp(10), dp(4));
            card.addView(badge);

            TextView h2 = new TextView(this);
            h2.setText("Nenhuma anotação selecionada");
            h2.setTextColor(pal.textPrimary);
            h2.setTextSize(18f);
            h2.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            h2.setPadding(0, dp(12), 0, dp(6));
            card.addView(h2);

            TextView p = new TextView(this);
            p.setText("Escolha uma anotação no menu lateral ou crie uma nova nota para começar.");
            p.setTextColor(pal.textSecondary);
            p.setTextSize(14f);
            p.setGravity(Gravity.CENTER);
            p.setPadding(0, 0, 0, dp(18));
            card.addView(p);

            LinearLayout acts = new LinearLayout(this);
            acts.setOrientation(LinearLayout.HORIZONTAL);
            acts.addView(makeBtn("Nova Anotação", true, false, false, v -> createNewNote(null)));
            View sp = new View(this);
            acts.addView(sp, new LinearLayout.LayoutParams(dp(10), 1));
            acts.addView(makeBtn("Nova Pasta", false, false, false, v -> openFolderModal("create", null, null)));
            card.addView(acts);

            FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            cp.setMargins(dp(20), dp(20), dp(20), dp(20));
            center.addView(card, cp);
            wrap.addView(center, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            return wrap;
        }

        activeEditorShell = new LinearLayout(this);
        activeEditorShell.setOrientation(LinearLayout.VERTICAL);

        // Topbar
        LinearLayout topbar = new LinearLayout(this);
        topbar.setOrientation(LinearLayout.HORIZONTAL);
        topbar.setGravity(Gravity.CENTER_VERTICAL);
        topbar.setBackgroundColor(pal.bgApp);
        topbar.setPadding(dp(10), dp(8), dp(10), dp(8));

        if (!isWideScreen()) {
            topbar.addView(makeIconBtn("hamburger", pal.textSecondary, 34, v -> openDrawer()));
        } else {
            topbar.addView(makeIconBtn("sidebar", pal.textSecondary, 34, v -> toggleWideSidebar()));
        }

        // Folder Breadcrumb custom dropdown
        LinearLayout breadcrumb = new LinearLayout(this);
        breadcrumb.setOrientation(LinearLayout.HORIZONTAL);
        breadcrumb.setGravity(Gravity.CENTER_VERTICAL);
        breadcrumb.setBackground(roundRect(pal.bgElevated, pal.borderSubtle, dp(1), 6));
        breadcrumb.setPadding(dp(8), dp(5), dp(8), dp(5));

        activeFolderDotView = new TextView(this);
        FolderItem curF = findFolder(note.folderId);
        activeFolderDotView.setBackground(circleDrawable(parseHexColor(curF != null ? curF.color : "#FFD866", pal.mkYellow), 0, 0));
        breadcrumb.addView(activeFolderDotView, new LinearLayout.LayoutParams(dp(9), dp(9)));

        folderBreadcrumbLabel = new TextView(this);
        folderBreadcrumbLabel.setText(curF != null ? curF.name : "Pasta");
        folderBreadcrumbLabel.setTextColor(pal.textSecondary);
        folderBreadcrumbLabel.setTextSize(12.5f);
        folderBreadcrumbLabel.setMaxLines(1);
        folderBreadcrumbLabel.setEllipsize(TextUtils.TruncateAt.END);
        folderBreadcrumbLabel.setPadding(dp(6), 0, dp(4), 0);
        breadcrumb.addView(folderBreadcrumbLabel);
        breadcrumb.addView(makeIcon("chevron_down", 12, pal.textMuted, false));
        applyPressAnim(breadcrumb);
        breadcrumb.setOnClickListener(v -> {
            List<DropdownOption> opts = new ArrayList<>();
            for (FolderOption fo : getHierarchicalFolderOptions(null)) opts.add(new DropdownOption(fo.id, fo.label));
            showCustomDropdown(breadcrumb, opts, note.folderId, newFolderId -> {
                note.folderId = newFolderId;
                note.updatedAt = System.currentTimeMillis();
                FolderItem tf = findFolder(newFolderId);
                if (tf != null) tf.expanded = true;
                scheduleSave(true);
                renderFolderTree();
                renderCurrentPage();
                showToast("Anotação movida!", false);
            });
        });

        LinearLayout.LayoutParams bcp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bcp.leftMargin = dp(4);
        bcp.rightMargin = dp(4);
        topbar.addView(breadcrumb, bcp);

        topbar.addView(makeIconBtn("download", pal.textSecondary, 34, v -> startExportMarkdownSaf()));

        FrameLayout pinBtn = new FrameLayout(this);
        pinBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(34), dp(34)));
        pinBtn.setBackground(roundRect(note.pinned ? pal.bgSelectedNote : Color.TRANSPARENT, 0, 0, 6));
        pinBtnIcon = makeIcon("star", 17, note.pinned ? pal.mkYellow : pal.textSecondary, note.pinned);
        pinBtn.addView(pinBtnIcon, new FrameLayout.LayoutParams(dp(17), dp(17), Gravity.CENTER));
        applyPressAnim(pinBtn);
        pinBtn.setOnClickListener(v -> {
            note.pinned = !note.pinned;
            scheduleSave(false);
            renderFolderTree();
            renderCurrentPage();
        });
        topbar.addView(pinBtn);

        topbar.addView(makeIconBtn("trash", pal.mkPink, 34, v -> moveNoteToTrash(note.id)));
        activeEditorShell.addView(topbar);

        // View Mode Switch Bar (Inline | Dividido | Visualizar | Fonte)
        LinearLayout modeBarWrap = new LinearLayout(this);
        modeBarWrap.setOrientation(LinearLayout.HORIZONTAL);
        modeBarWrap.setPadding(dp(14), dp(2), dp(14), dp(8));
        LinearLayout modeSwitch = new LinearLayout(this);
        modeSwitch.setOrientation(LinearLayout.HORIZONTAL);
        modeSwitch.setBackground(roundRect(pal.bgInput, pal.borderSubtle, dp(1), 6));
        modeSwitch.setPadding(dp(2), dp(2), dp(2), dp(2));

        modeBtnInline = makeModeBtn("Inline", "inline", note);
        modeBtnSplit = makeModeBtn("Dividido", "split", note);
        modeBtnPreview = makeModeBtn("Visualizar", "preview", note);
        modeBtnRaw = makeModeBtn("Fonte", "raw", note);
        modeSwitch.addView(modeBtnInline, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        modeSwitch.addView(modeBtnSplit, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        modeSwitch.addView(modeBtnPreview, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        modeSwitch.addView(modeBtnRaw, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        modeBarWrap.addView(modeSwitch, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        activeEditorShell.addView(modeBarWrap);

        View topDiv = new View(this);
        topDiv.setBackgroundColor(pal.borderSubtle);
        activeEditorShell.addView(topDiv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // Note Title
        noteTitleEdit = new EditText(this);
        noteTitleEdit.setBackground(null);
        noteTitleEdit.setHint("Título da anotação...");
        noteTitleEdit.setHintTextColor(pal.textMuted);
        noteTitleEdit.setTextColor(pal.textPrimary);
        noteTitleEdit.setTextSize(21f);
        noteTitleEdit.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        noteTitleEdit.setPadding(dp(16), dp(12), dp(16), dp(4));
        noteTitleEdit.setSingleLine(true);
        boolean isPreview = "preview".equals(viewMode);
        noteTitleEdit.setEnabled(!isPreview);
        suppressTitleWatcher = true;
        noteTitleEdit.setText(note.title);
        suppressTitleWatcher = false;
        noteTitleEdit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (suppressTitleWatcher) return;
                note.title = s.toString();
                note.updatedAt = System.currentTimeMillis();
                scheduleSave(true);
                renderFolderTree();
            }
        });
        activeEditorShell.addView(noteTitleEdit);

        // Note Tags Bar
        HorizontalScrollView tagsScroll = new HorizontalScrollView(this);
        tagsScroll.setHorizontalScrollBarEnabled(false);
        noteTagsRow = new LinearLayout(this);
        noteTagsRow.setOrientation(LinearLayout.HORIZONTAL);
        noteTagsRow.setGravity(Gravity.CENTER_VERTICAL);
        noteTagsRow.setPadding(dp(16), dp(2), dp(16), dp(8));
        tagsScroll.addView(noteTagsRow);
        activeEditorShell.addView(tagsScroll);
        renderNoteTagsRow(note, isPreview);

        // Markdown Toolbar
        markdownToolbarScroll = new HorizontalScrollView(this);
        markdownToolbarScroll.setHorizontalScrollBarEnabled(false);
        markdownToolbarRow = new LinearLayout(this);
        markdownToolbarRow.setOrientation(LinearLayout.HORIZONTAL);
        markdownToolbarRow.setPadding(dp(14), dp(4), dp(14), dp(8));
        String[][] tbItems = {
            {"h1", "H1"}, {"h2", "H2"}, {"bold", "B"}, {"italic", "I"}, {"strike", "S"},
            {"highlight", "M"}, {"code", "</>"}, {"codeblock", "{ }"}, {"ul", "• Lista"},
            {"task", "[ ] Tarefa"}, {"quote", "❝"}, {"link", "Link"}
        };
        for (String[] item : tbItems) {
            TextView tb = new TextView(this);
            tb.setText(item[1]);
            tb.setTextColor("highlight".equals(item[0]) ? pal.mkYellow : pal.textSecondary);
            tb.setTextSize(12f);
            tb.setTypeface(Typeface.MONOSPACE, "bold".equals(item[0]) ? Typeface.BOLD : Typeface.NORMAL);
            tb.setBackground(roundRect("highlight".equals(item[0]) ? pal.markBg : pal.bgElevated, 0, 0, 5));
            tb.setPadding(dp(9), dp(5), dp(9), dp(5));
            applyPressAnim(tb);
            final String act = item[0];
            tb.setOnClickListener(v -> applyMarkdownAction(act));
            LinearLayout.LayoutParams tbp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            tbp.rightMargin = dp(5);
            markdownToolbarRow.addView(tb, tbp);
        }
        markdownToolbarScroll.addView(markdownToolbarRow);
        markdownToolbarScroll.setVisibility(isPreview ? View.GONE : View.VISIBLE);
        activeEditorShell.addView(markdownToolbarScroll);

        View tbDiv = new View(this);
        tbDiv.setBackgroundColor(pal.borderSubtle);
        activeEditorShell.addView(tbDiv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        // Editor Container
        editorContainer = new LinearLayout(this);
        editorContainer.setOrientation(LinearLayout.VERTICAL);
        activeEditorShell.addView(editorContainer, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // Statusbar
        View sbDiv = new View(this);
        sbDiv.setBackgroundColor(pal.borderSubtle);
        activeEditorShell.addView(sbDiv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

        LinearLayout statusbar = new LinearLayout(this);
        statusbar.setOrientation(LinearLayout.HORIZONTAL);
        statusbar.setBackgroundColor(pal.bgSidebar);
        statusbar.setPadding(dp(16), dp(6), dp(16), dp(6));
        statusWordCountView = new TextView(this);
        statusWordCountView.setTextColor(pal.textMuted);
        statusWordCountView.setTextSize(11.5f);
        statusWordCountView.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        statusbar.addView(statusWordCountView, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        statusSaveTimeView = new TextView(this);
        statusSaveTimeView.setText("Atualizado " + formatRelativeTime(note.updatedAt));
        statusSaveTimeView.setTextColor(pal.textMuted);
        statusSaveTimeView.setTextSize(11.5f);
        statusSaveTimeView.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        statusbar.addView(statusSaveTimeView);
        activeEditorShell.addView(statusbar);

        updateNoteStats(note);
        renderEditorBody();
        return activeEditorShell;
    }

    private TextView makeModeBtn(String label, String modeKey, NoteItem note) {
        boolean active = modeKey.equals(viewMode);
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(12f);
        tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        tv.setTextColor(active ? pal.mkYellow : pal.textMuted);
        tv.setBackground(roundRect(active ? pal.bgElevated : Color.TRANSPARENT, 0, 0, 4));
        tv.setPadding(dp(6), dp(6), dp(6), dp(6));
        applyPressAnim(tv);
        tv.setOnClickListener(v -> {
            viewMode = modeKey;
            editingBlockIndex = -1;
            scheduleSave(false);
            renderCurrentPage();
        });
        return tv;
    }

    private void renderNoteTagsRow(NoteItem note, boolean isPreview) {
        noteTagsRow.removeAllViews();
        for (String tag : note.tags) {
            LinearLayout chip = new LinearLayout(this);
            chip.setOrientation(LinearLayout.HORIZONTAL);
            chip.setGravity(Gravity.CENTER_VERTICAL);
            chip.setBackground(roundRect(pal.tagBg, pal.tagBorder, dp(1), 6));
            chip.setPadding(dp(8), dp(3), dp(isPreview ? 8 : 4), dp(3));

            TextView lbl = new TextView(this);
            lbl.setText("#" + tag);
            lbl.setTextColor(pal.mkPurple);
            lbl.setTextSize(11.5f);
            lbl.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            lbl.setOnClickListener(v -> {
                activeTagFilter = activeTagFilter.equalsIgnoreCase(tag) ? "" : tag;
                renderFolderTree();
                openDrawer();
            });
            chip.addView(lbl);

            if (!isPreview) {
                TextView rm = new TextView(this);
                rm.setText(" ×");
                rm.setTextColor(pal.mkPurple);
                rm.setTextSize(13f);
                rm.setPadding(dp(3), 0, dp(3), 0);
                rm.setOnClickListener(v -> {
                    String k = tag.toLowerCase(Locale.ROOT);
                    for (int i = note.tags.size() - 1; i >= 0; i--) {
                        if (note.tags.get(i).toLowerCase(Locale.ROOT).equals(k)) note.tags.remove(i);
                    }
                    note.updatedAt = System.currentTimeMillis();
                    scheduleSave(true);
                    renderNoteTagsRow(note, false);
                    renderFolderTree();
                });
                chip.addView(rm);
            }

            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.rightMargin = dp(6);
            noteTagsRow.addView(chip, clp);
        }

        if (!isPreview) {
            LinearLayout inputWrap = new LinearLayout(this);
            inputWrap.setOrientation(LinearLayout.HORIZONTAL);
            inputWrap.setGravity(Gravity.CENTER_VERTICAL);
            inputWrap.setBackground(roundRect(pal.bgInput, pal.borderSubtle, dp(1), 6));
            inputWrap.setPadding(dp(7), dp(2), dp(3), dp(2));

            TextView hash = new TextView(this);
            hash.setText("#");
            hash.setTextColor(pal.mkPurple);
            hash.setTextSize(12f);
            hash.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            inputWrap.addView(hash);

            noteTagEdit = new EditText(this);
            noteTagEdit.setBackground(null);
            noteTagEdit.setHint("Nova tag...");
            noteTagEdit.setHintTextColor(pal.textMuted);
            noteTagEdit.setTextColor(pal.textPrimary);
            noteTagEdit.setTextSize(11.5f);
            noteTagEdit.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            noteTagEdit.setSingleLine(true);
            noteTagEdit.setImeOptions(EditorInfo.IME_ACTION_DONE);
            noteTagEdit.setMinWidth(dp(76));
            noteTagEdit.setPadding(dp(4), dp(2), dp(4), dp(2));
            noteTagEdit.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                    commitTagInput(note);
                    return true;
                }
                return false;
            });
            inputWrap.addView(noteTagEdit);

            TextView addBtn = new TextView(this);
            addBtn.setText("+");
            addBtn.setTextColor(pal.textSecondary);
            addBtn.setTextSize(13f);
            addBtn.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            addBtn.setGravity(Gravity.CENTER);
            addBtn.setBackground(roundRect(pal.bgElevated, 0, 0, 4));
            addBtn.setPadding(dp(6), dp(1), dp(6), dp(1));
            addBtn.setOnClickListener(v -> commitTagInput(note));
            inputWrap.addView(addBtn);

            noteTagsRow.addView(inputWrap);
        }
    }

    private void commitTagInput(NoteItem note) {
        if (noteTagEdit == null) return;
        String raw = noteTagEdit.getText().toString();
        noteTagEdit.setText("");
        String[] parts = raw.split(",");
        boolean added = false;
        Set<String> keys = new HashSet<>();
        for (String t : note.tags) keys.add(t.toLowerCase(Locale.ROOT));
        for (String p : parts) {
            String c = normalizeTag(p);
            if (!c.isEmpty() && !keys.contains(c.toLowerCase(Locale.ROOT))) {
                note.tags.add(c);
                keys.add(c.toLowerCase(Locale.ROOT));
                added = true;
            }
        }
        if (added) {
            note.updatedAt = System.currentTimeMillis();
            scheduleSave(true);
            renderNoteTagsRow(note, false);
            renderFolderTree();
        }
    }

    private void updateNoteStats(NoteItem note) {
        if (statusWordCountView == null) return;
        String text = note != null && note.content != null ? note.content : "";
        String trimmed = text.trim();
        int words = trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
        statusWordCountView.setText(words + (words == 1 ? " palavra" : " palavras") + " · " + text.length() + " caracteres");
    }

    private void renderEditorBody() {
        NoteItem note = getActiveNote();
        if (note == null || editorContainer == null) return;
        editorContainer.removeAllViews();
        activeSplitSourceEdit = null;
        activeRawEdit = null;
        activeSplitPreviewContainer = null;

        if ("inline".equals(viewMode)) {
            ScrollView sv = new ScrollView(this);
            LinearLayout wrap = new LinearLayout(this);
            wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setPadding(dp(16), dp(14), dp(16), dp(48));

            List<MdBlock> blocks = parseMarkdownBlocks(note.content);
            for (int idx = 0; idx < blocks.size(); idx++) {
                final int blockIdx = idx;
                MdBlock block = blocks.get(idx);
                if (editingBlockIndex == idx) {
                    LinearLayout editWrap = new LinearLayout(this);
                    editWrap.setOrientation(LinearLayout.HORIZONTAL);
                    editWrap.setBackground(roundRect(pal.bgInlineEditing, 0, 0, 6));
                    View accent = new View(this);
                    accent.setBackgroundColor(pal.mkYellow);
                    editWrap.addView(accent, new LinearLayout.LayoutParams(dp(3), ViewGroup.LayoutParams.MATCH_PARENT));

                    EditText ta = new EditText(this);
                    ta.setBackground(null);
                    ta.setTextColor(pal.textPrimary);
                    ta.setTypeface(Typeface.MONOSPACE);
                    ta.setTextSize(14f);
                    ta.setPadding(dp(8), dp(6), dp(8), dp(6));
                    ta.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
                    ta.setText(block.raw);
                    ta.setSelection(ta.getText().length());
                    ta.addTextChangedListener(new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                        @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                        @Override public void afterTextChanged(Editable s) {
                            updateInlineBlockContent(blocks, blockIdx, s.toString());
                        }
                    });
                    ta.setOnFocusChangeListener((v, hasFocus) -> {
                        if (!hasFocus && editingBlockIndex == blockIdx) {
                            mainHandler.postDelayed(() -> {
                                if (editingBlockIndex == blockIdx && getCurrentFocus() != ta) {
                                    editingBlockIndex = -1;
                                    renderEditorBody();
                                }
                            }, 80);
                        }
                    });
                    editWrap.addView(ta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    wrap.addView(editWrap, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                    ta.post(() -> {
                        ta.requestFocus();
                        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (imm != null) imm.showSoftInput(ta, InputMethodManager.SHOW_IMPLICIT);
                    });
                } else {
                    View rendered = renderSingleBlockView(block, () -> {
                        editingBlockIndex = blockIdx;
                        renderEditorBody();
                    });
                    wrap.addView(rendered);
                }
            }

            View spacer = new View(this);
            spacer.setMinimumHeight(dp(110));
            spacer.setOnClickListener(v -> {
                List<MdBlock> cur = parseMarkdownBlocks(note.content);
                MdBlock last = cur.isEmpty() ? null : cur.get(cur.size() - 1);
                if (last != null && "line".equals(last.type) && last.raw.isEmpty()) {
                    editingBlockIndex = cur.size() - 1;
                } else {
                    note.content = TextUtils.isEmpty(note.content) ? "" : (note.content + "\n");
                    note.updatedAt = System.currentTimeMillis();
                    scheduleSave(true);
                    editingBlockIndex = parseMarkdownBlocks(note.content).size() - 1;
                }
                renderEditorBody();
            });
            wrap.addView(spacer);
            sv.addView(wrap);
            editorContainer.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        if ("split".equals(viewMode)) {
            LinearLayout split = new LinearLayout(this);
            split.setOrientation(isWideScreen() ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);

            ScrollView srcScroll = new ScrollView(this);
            srcScroll.setBackgroundColor(pal.bgSplitSource);
            activeSplitSourceEdit = new EditText(this);
            activeSplitSourceEdit.setBackground(null);
            activeSplitSourceEdit.setHint("Escreva em Markdown...");
            activeSplitSourceEdit.setHintTextColor(pal.textMuted);
            activeSplitSourceEdit.setTextColor(pal.textPrimary);
            activeSplitSourceEdit.setTypeface(Typeface.MONOSPACE);
            activeSplitSourceEdit.setTextSize(13.5f);
            activeSplitSourceEdit.setGravity(Gravity.TOP | Gravity.START);
            activeSplitSourceEdit.setPadding(dp(16), dp(14), dp(16), dp(24));
            activeSplitSourceEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            suppressRawWatcher = true;
            activeSplitSourceEdit.setText(note.content);
            suppressRawWatcher = false;
            srcScroll.addView(activeSplitSourceEdit);

            View splitDiv = new View(this);
            splitDiv.setBackgroundColor(pal.borderSubtle);

            ScrollView prevScroll = new ScrollView(this);
            activeSplitPreviewContainer = new LinearLayout(this);
            activeSplitPreviewContainer.setOrientation(LinearLayout.VERTICAL);
            activeSplitPreviewContainer.setPadding(dp(16), dp(14), dp(16), dp(48));
            renderFullMarkdownInto(activeSplitPreviewContainer, note.content);
            prevScroll.addView(activeSplitPreviewContainer);

            activeSplitSourceEdit.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                @Override public void afterTextChanged(Editable s) {
                    if (suppressRawWatcher) return;
                    note.content = s.toString();
                    note.updatedAt = System.currentTimeMillis();
                    renderFullMarkdownInto(activeSplitPreviewContainer, note.content);
                    scheduleSave(true);
                    updateNoteStats(note);
                    renderFolderTree();
                }
            });

            if (isWideScreen()) {
                split.addView(srcScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
                split.addView(splitDiv, new LinearLayout.LayoutParams(dp(1), ViewGroup.LayoutParams.MATCH_PARENT));
                split.addView(prevScroll, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            } else {
                split.addView(srcScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
                split.addView(splitDiv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
                split.addView(prevScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            }
            editorContainer.addView(split, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        if ("preview".equals(viewMode)) {
            ScrollView prevScroll = new ScrollView(this);
            LinearLayout pv = new LinearLayout(this);
            pv.setOrientation(LinearLayout.VERTICAL);
            pv.setPadding(dp(18), dp(16), dp(18), dp(60));
            renderFullMarkdownInto(pv, note.content);
            prevScroll.addView(pv);
            editorContainer.addView(prevScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            return;
        }

        // "raw" (Fonte)
        ScrollView rawScroll = new ScrollView(this);
        activeRawEdit = new EditText(this);
        activeRawEdit.setBackground(null);
        activeRawEdit.setHint("Escreva em Markdown...");
        activeRawEdit.setHintTextColor(pal.textMuted);
        activeRawEdit.setTextColor(pal.textPrimary);
        activeRawEdit.setTypeface(Typeface.MONOSPACE);
        activeRawEdit.setTextSize(14f);
        activeRawEdit.setGravity(Gravity.TOP | Gravity.START);
        activeRawEdit.setPadding(dp(16), dp(14), dp(16), dp(60));
        activeRawEdit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        suppressRawWatcher = true;
        activeRawEdit.setText(note.content);
        suppressRawWatcher = false;
        activeRawEdit.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override public void afterTextChanged(Editable s) {
                if (suppressRawWatcher) return;
                note.content = s.toString();
                note.updatedAt = System.currentTimeMillis();
                scheduleSave(true);
                updateNoteStats(note);
                renderFolderTree();
            }
        });
        rawScroll.addView(activeRawEdit);
        editorContainer.addView(rawScroll, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void updateInlineBlockContent(List<MdBlock> blocks, int blockIdx, String newValue) {
        NoteItem note = getActiveNote();
        if (note == null) return;
        List<String> lines = new ArrayList<>(Arrays.asList((note.content == null ? "" : note.content).split("\n", -1)));
        MdBlock target = blocks.get(blockIdx);
        String[] rep = newValue.split("\n", -1);
        for (int i = target.endLine; i >= target.startLine; i--) {
            if (i >= 0 && i < lines.size()) lines.remove(i);
        }
        int insertAt = Math.min(target.startLine, lines.size());
        for (int i = 0; i < rep.length; i++) lines.add(insertAt + i, rep[i]);
        note.content = TextUtils.join("\n", lines);
        note.updatedAt = System.currentTimeMillis();
        target.endLine = target.startLine + rep.length - 1;
        target.raw = newValue;
        scheduleSave(true);
        updateNoteStats(note);
        renderFolderTree();
    }

    private void toggleTaskAtLine(int lineIndex) {
        NoteItem note = getActiveNote();
        if (note == null) return;
        String[] lines = (note.content == null ? "" : note.content).split("\n", -1);
        if (lineIndex < 0 || lineIndex >= lines.length) return;
        Matcher m = Pattern.compile("^(\\s*[-*+]\\s+\\[)( |x|X)(\\]\\s+.*)$").matcher(lines[lineIndex]);
        if (m.find()) {
            String nextChar = "x".equalsIgnoreCase(m.group(2)) ? " " : "x";
            lines[lineIndex] = m.group(1) + nextChar + m.group(3);
            note.content = TextUtils.join("\n", lines);
            note.updatedAt = System.currentTimeMillis();
            scheduleSave(true);
            updateNoteStats(note);
            renderEditorBody();
            renderFolderTree();
        }
    }

    private void applyMarkdownAction(String action) {
        if ("preview".equals(viewMode)) return;
        NoteItem note = getActiveNote();
        if (note == null) return;

        View focused = getCurrentFocus();
        if (focused instanceof EditText && editorContainer != null && isDescendantView(focused, editorContainer)) {
            EditText et = (EditText) focused;
            int s = Math.max(0, et.getSelectionStart());
            int e = Math.max(s, et.getSelectionEnd());
            String sel = et.getText().subSequence(s, e).toString();
            String ins = "";
            switch (action) {
                case "h1": ins = "# " + (sel.isEmpty() ? "Título" : sel); break;
                case "h2": ins = "## " + (sel.isEmpty() ? "Subtítulo" : sel); break;
                case "bold": ins = "**" + (sel.isEmpty() ? "negrito" : sel) + "**"; break;
                case "italic": ins = "*" + (sel.isEmpty() ? "itálico" : sel) + "*"; break;
                case "strike": ins = "~~" + (sel.isEmpty() ? "tachado" : sel) + "~~"; break;
                case "highlight": ins = "==" + (sel.isEmpty() ? "destaque" : sel) + "=="; break;
                case "code": ins = "`" + (sel.isEmpty() ? "código" : sel) + "`"; break;
                case "codeblock": ins = "\n```\n" + (sel.isEmpty() ? "código aqui" : sel) + "\n```\n"; break;
                case "ul": ins = "- " + (sel.isEmpty() ? "Item" : sel); break;
                case "task": ins = "- [ ] " + (sel.isEmpty() ? "Nova tarefa" : sel); break;
                case "quote": ins = "> " + (sel.isEmpty() ? "Citação" : sel); break;
                case "link": ins = "[" + (sel.isEmpty() ? "Texto" : sel) + "](https://exemplo.com)"; break;
            }
            et.getText().replace(s, e, ins);
            et.setSelection(s, s + ins.length());
            return;
        }

        String add = "";
        switch (action) {
            case "h1": add = "# Novo Título"; break;
            case "h2": add = "## Novo Subtítulo"; break;
            case "bold": add = "**texto em negrito**"; break;
            case "italic": add = "*texto em itálico*"; break;
            case "strike": add = "~~texto tachado~~"; break;
            case "highlight": add = "==texto destacado=="; break;
            case "code": add = "`código`"; break;
            case "codeblock": add = "```\n// código\n```"; break;
            case "ul": add = "- Novo item"; break;
            case "task": add = "- [ ] Nova tarefa"; break;
            case "quote": add = "> Nova citação"; break;
            case "link": add = "[Link](https://exemplo.com)"; break;
        }
        note.content = TextUtils.isEmpty(note.content) ? add : (note.content + "\n" + add);
        note.updatedAt = System.currentTimeMillis();
        editingBlockIndex = parseMarkdownBlocks(note.content).size() - 1;
        scheduleSave(true);
        renderFolderTree();
        renderCurrentPage();
    }

    private boolean isDescendantView(View child, View parent) {
        View cur = child;
        while (cur != null) {
            if (cur == parent) return true;
            if (cur.getParent() instanceof View) cur = (View) cur.getParent();
            else break;
        }
        return false;
    }

    /* ---------------- TRASH PAGE ---------------- */
    private View buildTrashPage() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);

        LinearLayout rightActs = new LinearLayout(this);
        rightActs.setOrientation(LinearLayout.HORIZONTAL);
        TextView emptyBtn = makeBtn("Esvaziar", false, true, true, v -> requestEmptyTrash());
        if (trash.isEmpty()) emptyBtn.setAlpha(0.45f);
        rightActs.addView(emptyBtn);
        View sp = new View(this);
        rightActs.addView(sp, new LinearLayout.LayoutParams(dp(6), 1));
        rightActs.addView(makeBtn("Editor", false, false, true, v -> navigateToPage("editor", true)));

        wrap.addView(buildPageTopbar("Lixeira (" + trash.size() + ")", rightActs));

        ScrollView sv = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), dp(40));

        TextView desc = new TextView(this);
        desc.setText("Pastas e anotações excluídas ficam aqui até serem restauradas ou removidas permanentemente.");
        desc.setTextColor(pal.textSecondary);
        desc.setTextSize(13.5f);
        desc.setPadding(0, 0, 0, dp(14));
        body.addView(desc);

        if (trash.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("A lixeira está vazia.");
            empty.setTextColor(pal.textMuted);
            empty.setTextSize(14f);
            empty.setGravity(Gravity.CENTER);
            empty.setBackground(roundRect(pal.bgSidebar, pal.borderSubtle, dp(1), 10));
            empty.setPadding(dp(16), dp(32), dp(16), dp(32));
            body.addView(empty);
        } else {
            for (TrashEntry entry : trash) {
                LinearLayout item = new LinearLayout(this);
                item.setOrientation(LinearLayout.VERTICAL);
                item.setBackground(roundRect(pal.bgSidebar, pal.borderSubtle, dp(1), 8));
                item.setPadding(dp(14), dp(12), dp(14), dp(12));
                LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                ilp.bottomMargin = dp(8);

                LinearLayout titleRow = new LinearLayout(this);
                titleRow.setOrientation(LinearLayout.HORIZONTAL);
                titleRow.setGravity(Gravity.CENTER_VERTICAL);

                String titleTxt, badgeTxt, metaTxt;
                boolean isFolder = "folder".equals(entry.kind);
                if (isFolder) {
                    View dot = new View(this);
                    dot.setBackground(circleDrawable(parseHexColor(entry.folder.color, pal.mkYellow), 0, 0));
                    LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(9), dp(9));
                    dlp.rightMargin = dp(7);
                    titleRow.addView(dot, dlp);
                    titleTxt = entry.folder.name;
                    badgeTxt = "Pasta";
                    List<String> det = new ArrayList<>();
                    if (!entry.subfolders.isEmpty()) det.add(entry.subfolders.size() + " subpasta(s)");
                    if (!entry.notes.isEmpty()) det.add(entry.notes.size() + " nota(s)");
                    metaTxt = "Excluída " + formatRelativeTime(entry.deletedAt) + (det.isEmpty() ? "" : " · " + TextUtils.join(" · ", det));
                } else {
                    if (entry.note.pinned) {
                        TextView star = new TextView(this);
                        star.setText("★ ");
                        star.setTextColor(pal.mkOrange);
                        star.setTextSize(13f);
                        titleRow.addView(star);
                    }
                    titleTxt = TextUtils.isEmpty(entry.note.title) ? "Sem título" : entry.note.title;
                    badgeTxt = "Nota";
                    metaTxt = "Pasta: " + (entry.originalFolderName == null ? "Restauradas" : entry.originalFolderName) + " · Excluída " + formatRelativeTime(entry.deletedAt);
                }

                TextView ttv = new TextView(this);
                ttv.setText(titleTxt);
                ttv.setTextColor(pal.textPrimary);
                ttv.setTextSize(14.5f);
                ttv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                ttv.setMaxLines(1);
                ttv.setEllipsize(TextUtils.TruncateAt.END);
                titleRow.addView(ttv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView btv = new TextView(this);
                btv.setText(badgeTxt);
                btv.setTextColor(isFolder ? pal.mkYellow : pal.mkCyan);
                btv.setTextSize(11f);
                btv.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
                btv.setBackground(roundRect(pal.bgElevated, pal.borderSubtle, dp(1), 99));
                btv.setPadding(dp(7), dp(2), dp(7), dp(2));
                titleRow.addView(btv);
                item.addView(titleRow);

                TextView mtv = new TextView(this);
                mtv.setText(metaTxt);
                mtv.setTextColor(pal.textMuted);
                mtv.setTextSize(12f);
                mtv.setPadding(0, dp(4), 0, dp(10));
                item.addView(mtv);

                LinearLayout acts = new LinearLayout(this);
                acts.setOrientation(LinearLayout.HORIZONTAL);
                acts.setGravity(Gravity.END);
                acts.addView(makeBtn("Restaurar", false, false, true, v -> restoreTrashItem(entry.id)));
                View asp = new View(this);
                acts.addView(asp, new LinearLayout.LayoutParams(dp(8), 1));
                acts.addView(makeBtn("Excluir", false, true, true, v -> requestPurgeTrashItem(entry.id)));
                item.addView(acts);

                body.addView(item, ilp);
            }
        }

        sv.addView(body);
        wrap.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    /* ---------------- SETTINGS PAGE ---------------- */
    private View buildSettingsPage() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(buildPageTopbar("Configurações", makeBtn("Voltar ao Editor", false, false, true, v -> navigateToPage("editor", true))));

        ScrollView sv = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), dp(48));

        // 1. Aparência
        LinearLayout themeCard = makeSettingsCard("Aparência");
        TextView schemeTitle = new TextView(this);
        schemeTitle.setText("Tema do aplicativo");
        schemeTitle.setTextColor(pal.textPrimary);
        schemeTitle.setTextSize(14.5f);
        schemeTitle.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        themeCard.addView(schemeTitle);

        TextView schemeDesc = new TextView(this);
        schemeDesc.setText("Escolha a paleta de cores da interface e do editor Markdown");
        schemeDesc.setTextColor(pal.textMuted);
        schemeDesc.setTextSize(12.5f);
        schemeDesc.setPadding(0, dp(2), 0, dp(10));
        themeCard.addView(schemeDesc);

        LinearLayout schemeDrop = makeDropdownTrigger(getColorSchemeLabel(colorScheme));
        schemeDrop.setOnClickListener(v -> {
            List<DropdownOption> opts = new ArrayList<>();
            for (int i = 0; i < THEME_IDS.length; i++) {
                opts.add(new DropdownOption(THEME_IDS[i], THEME_LABELS[i]));
            }
            showCustomDropdown(schemeDrop, opts, colorScheme, val -> {
                colorScheme = val;
                pal = Palette.of(colorScheme, resolveIsLightTheme());
                updateSystemBarsAppearance();
                saveStateImmediate(false);
                rebuildFullUi();
            });
        });
        themeCard.addView(schemeDrop);

        View appDiv = new View(this);
        appDiv.setBackgroundColor(pal.borderSubtle);
        LinearLayout.LayoutParams appDivLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        appDivLp.setMargins(0, dp(14), 0, dp(14));
        themeCard.addView(appDiv, appDivLp);

        TextView themeTitle = new TextView(this);
        themeTitle.setText("Modo claro / escuro");
        themeTitle.setTextColor(pal.textPrimary);
        themeTitle.setTextSize(14.5f);
        themeTitle.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        themeCard.addView(themeTitle);

        boolean supportsLight = themeSupportsLight(colorScheme);
        boolean supportsDark = themeSupportsDark(colorScheme);
        String effectiveMode = resolveEffectiveMode();
        String schemeLabel = getColorSchemeLabel(colorScheme);

        TextView themeDesc = new TextView(this);
        if (!supportsDark) {
            themeDesc.setText(schemeLabel + " possui apenas tema claro (modo escuro indisponível)");
        } else if (!supportsLight) {
            themeDesc.setText(schemeLabel + " possui apenas tema escuro (modo claro indisponível)");
        } else if ("auto".equals(effectiveMode)) {
            themeDesc.setText("Seguindo o dispositivo (" + (pal.isLight ? "Claro" : "Escuro") + ")");
        } else if ("light".equals(effectiveMode)) {
            themeDesc.setText("Sempre claro (" + schemeLabel + ")");
        } else {
            themeDesc.setText("Sempre escuro (" + schemeLabel + ")");
        }
        themeDesc.setTextColor(pal.textMuted);
        themeDesc.setTextSize(12.5f);
        themeDesc.setPadding(0, dp(2), 0, dp(10));
        themeCard.addView(themeDesc);

        LinearLayout modeRow = new LinearLayout(this);
        modeRow.setOrientation(LinearLayout.HORIZONTAL);
        modeRow.setBackground(roundRect(pal.bgInput, pal.borderStrong, dp(1), 6));
        modeRow.setPadding(dp(4), dp(4), dp(4), dp(4));

        String[] modeIds = {"auto", "light", "dark"};
        String[] modeLabels = {"Automático", "Claro", "Escuro"};
        for (int i = 0; i < modeIds.length; i++) {
            final String mId = modeIds[i];
            boolean allowed = "light".equals(mId) ? supportsLight : ("dark".equals(mId) ? supportsDark : (supportsLight && supportsDark));
            boolean isActive = allowed && effectiveMode.equals(mId);

            TextView mb = new TextView(this);
            mb.setText(modeLabels[i]);
            mb.setTextSize(13f);
            mb.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            mb.setGravity(Gravity.CENTER);
            mb.setPadding(dp(8), dp(8), dp(8), dp(8));

            if (isActive) {
                mb.setBackground(roundRect(pal.btnPrimaryBg, 0, 0, 4));
                mb.setTextColor(pal.btnPrimaryFg);
            } else {
                mb.setBackgroundColor(Color.TRANSPARENT);
                mb.setTextColor(allowed ? pal.textSecondary : pal.textMuted);
            }

            if (allowed) {
                mb.setEnabled(true);
                mb.setClickable(true);
                mb.setAlpha(1f);
                applyPressAnim(mb);
                mb.setOnClickListener(v -> {
                    if (!mId.equals(themePref)) {
                        themePref = mId;
                        pal = Palette.of(colorScheme, resolveIsLightTheme());
                        updateSystemBarsAppearance();
                        saveStateImmediate(false);
                        rebuildFullUi();
                    }
                });
            } else {
                mb.setEnabled(false);
                mb.setClickable(false);
                mb.setAlpha(0.34f);
            }

            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) mlp.leftMargin = dp(4);
            modeRow.addView(mb, mlp);
        }
        themeCard.addView(modeRow);
        body.addView(themeCard);

        // 2. Backup e dados (JSON) - SOMENTE NA PÁGINA DE CONFIGURAÇÕES
        LinearLayout jsonCard = makeSettingsCard("Backup e dados (JSON)");
        TextView jsonDesc = new TextView(this);
        jsonDesc.setText("Exporte todas as suas pastas, subpastas e anotações para um arquivo .json compatível (v3/v4), ou importe um backup.");
        jsonDesc.setTextColor(pal.textSecondary);
        jsonDesc.setTextSize(13f);
        jsonDesc.setPadding(0, 0, 0, dp(12));
        jsonCard.addView(jsonDesc);

        LinearLayout exportRow = new LinearLayout(this);
        exportRow.setOrientation(LinearLayout.HORIZONTAL);
        exportRow.addView(makeBtn("Exportar .json", true, false, false, v -> startExportJsonSaf()), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        View esp = new View(this);
        exportRow.addView(esp, new LinearLayout.LayoutParams(dp(8), 1));
        exportRow.addView(makeBtn("Copiar JSON", false, false, false, v -> copyJsonToClipboard()), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        jsonCard.addView(exportRow);

        TextView modeLbl = new TextView(this);
        modeLbl.setText("Modo de importação");
        modeLbl.setTextColor(pal.textSecondary);
        modeLbl.setTextSize(12.5f);
        modeLbl.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        modeLbl.setPadding(0, dp(12), 0, dp(6));
        jsonCard.addView(modeLbl);

        String impLabel = "replace".equals(importMode) ? "Substituir tudo pelo arquivo importado" : "Mesclar com as pastas atuais";
        LinearLayout impDrop = makeDropdownTrigger(impLabel);
        impDrop.setOnClickListener(v -> {
            List<DropdownOption> opts = Arrays.asList(
                new DropdownOption("merge", "Mesclar com as pastas atuais"),
                new DropdownOption("replace", "Substituir tudo pelo arquivo importado")
            );
            showCustomDropdown(impDrop, opts, importMode, val -> {
                importMode = val;
                renderCurrentPage();
            });
        });
        jsonCard.addView(impDrop);

        TextView impBtn = new TextView(this);
        impBtn.setText("Selecionar arquivo .json de backup");
        impBtn.setTextColor(pal.textSecondary);
        impBtn.setTextSize(13.5f);
        impBtn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        impBtn.setGravity(Gravity.CENTER);
        impBtn.setBackground(roundRect(pal.bgInput, pal.borderStrong, dp(1), 10));
        impBtn.setPadding(dp(14), dp(16), dp(14), dp(16));
        applyPressAnim(impBtn);
        impBtn.setOnClickListener(v -> startImportJsonSaf());
        LinearLayout.LayoutParams ibp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ibp.topMargin = dp(10);
        jsonCard.addView(impBtn, ibp);

        if (!importFeedbackText.isEmpty()) {
            TextView fb = new TextView(this);
            fb.setText(importFeedbackText);
            fb.setTextColor(importFeedbackError ? pal.mkPink : pal.mkGreen);
            fb.setTextSize(12.5f);
            fb.setPadding(0, dp(10), 0, 0);
            jsonCard.addView(fb);
        }
        body.addView(jsonCard);

        // 3. Armazenamento e Nuvem (BackupAgent)
        LinearLayout storeCard = makeSettingsCard("Armazenamento e Nuvem");
        TextView sumTv = new TextView(this);
        sumTv.setText(folders.size() + " pasta(s) · " + notes.size() + " nota(s) · " + trash.size() + " na lixeira");
        sumTv.setTextColor(pal.textPrimary);
        sumTv.setTextSize(14f);
        sumTv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        storeCard.addView(sumTv);

        TextView cloudDesc = new TextView(this);
        cloudDesc.setText("Dados salvos localmente com sincronização automática na nuvem via Android BackupAgent e Auto Backup.");
        cloudDesc.setTextColor(pal.textMuted);
        cloudDesc.setTextSize(12.5f);
        cloudDesc.setPadding(0, dp(3), 0, dp(12));
        storeCard.addView(cloudDesc);

        storeCard.addView(makeBtn("Restaurar padrão", false, true, true, v -> openConfirmModal(
            "Restaurar dados iniciais", "",
            "Isso apagará todas as pastas, notas e itens da lixeira atuais e restaurará as notas de exemplo. Deseja continuar?",
            "Restaurar", () -> {
                createSeedData();
                editingBlockIndex = -1;
                searchQuery = "";
                activeTagFilter = "";
                pal = Palette.of(colorScheme, resolveIsLightTheme());
                updateSystemBarsAppearance();
                saveStateImmediate(false);
                rebuildFullUi();
                showToast("Dados iniciais restaurados!", false);
            }
        )));
        body.addView(storeCard);

        // 4. Sobre
        LinearLayout aboutCard = makeSettingsCard("Sobre o Anotações");
        TextView verTv = new TextView(this);
        verTv.setText("Versão 2.2.0");
        verTv.setTextColor(pal.textPrimary);
        verTv.setTextSize(14f);
        verTv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        aboutCard.addView(verTv);

        TextView verDesc = new TextView(this);
        verDesc.setText("Consulte o histórico completo de atualizações ou reveja a tela de boas-vindas.");
        verDesc.setTextColor(pal.textMuted);
        verDesc.setTextSize(12.5f);
        verDesc.setPadding(0, dp(3), 0, dp(12));
        aboutCard.addView(verDesc);

        LinearLayout aboutRow = new LinearLayout(this);
        aboutRow.setOrientation(LinearLayout.HORIZONTAL);
        aboutRow.addView(makeBtn("Ver Changelog", false, false, true, v -> navigateToPage("changelog", true)));
        View asp = new View(this);
        aboutRow.addView(asp, new LinearLayout.LayoutParams(dp(8), 1));
        aboutRow.addView(makeBtn("Boas-vindas", false, false, true, v -> navigateToPage("welcome", true)));
        aboutCard.addView(aboutRow);
        body.addView(aboutCard);

        sv.addView(body);
        wrap.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    private LinearLayout makeSettingsCard(String heading) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(roundRect(pal.bgSidebar, pal.borderSubtle, dp(1), 14));
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = dp(14);
        card.setLayoutParams(cp);

        TextView h = new TextView(this);
        h.setText(heading);
        h.setTextColor(pal.mkYellow);
        h.setTextSize(14.5f);
        h.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        h.setPadding(0, 0, 0, dp(8));
        card.addView(h);
        return card;
    }

    private LinearLayout makeDropdownTrigger(String label) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(Gravity.CENTER_VERTICAL);
        box.setBackground(roundRect(pal.bgInput, pal.borderStrong, dp(1), 6));
        box.setPadding(dp(12), dp(10), dp(12), dp(10));
        TextView tv = new TextView(this);
        tv.setText(label);
        tv.setTextColor(pal.textPrimary);
        tv.setTextSize(13.5f);
        tv.setMaxLines(1);
        tv.setEllipsize(TextUtils.TruncateAt.END);
        box.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        box.addView(makeIcon("chevron_down", 14, pal.textMuted, false));
        applyPressAnim(box);
        return box;
    }

    /* ---------------- WELCOME PAGE ---------------- */
    private View buildWelcomePage() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(buildPageTopbar("Boas-vindas", makeBtn("Começar a usar", true, false, true, v -> {
            welcomeSeen = true; saveStateImmediate(false); navigateToPage("editor", true);
        })));

        ScrollView sv = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), dp(48));

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setBackground(roundRect(pal.bgSidebar, pal.borderStrong, dp(1), 14));
        hero.setPadding(dp(18), dp(20), dp(18), dp(20));

        LinearLayout heroTop = new LinearLayout(this);
        heroTop.setOrientation(LinearLayout.HORIZONTAL);
        heroTop.setGravity(Gravity.CENTER_VERTICAL);
        heroTop.addView(makeIcon("logo", 42, pal.mkYellow, false));
        LinearLayout heroTitles = new LinearLayout(this);
        heroTitles.setOrientation(LinearLayout.VERTICAL);
        heroTitles.setPadding(dp(12), 0, 0, 0);
        TextView ht = new TextView(this);
        ht.setText("Bem-vindo ao Anotações");
        ht.setTextColor(pal.textStrong);
        ht.setTextSize(18f);
        ht.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        heroTitles.addView(ht);
        TextView hb = new TextView(this);
        hb.setText("Anotações Markdown · v2.2.0");
        hb.setTextColor(pal.mkPurple);
        hb.setTextSize(11.5f);
        hb.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
        heroTitles.addView(hb);
        heroTop.addView(heroTitles);
        hero.addView(heroTop);

        TextView hp = new TextView(this);
        hp.setText("Organize ideias, estudos e códigos em Markdown com pastas e subpastas coloridas, busca por #tags, lixeira segura e 9 temas personalizáveis (Monokai Pro, Nord, Tokyo Night, Modus, Everforest, Gruvbox, Srcery, Gotham e Sakura).");
        hp.setTextColor(pal.textSecondary);
        hp.setTextSize(13.5f);
        hp.setPadding(0, dp(12), 0, dp(14));
        hero.addView(hp);

        LinearLayout hActs = new LinearLayout(this);
        hActs.setOrientation(LinearLayout.HORIZONTAL);
        hActs.addView(makeBtn("Começar a escrever", true, false, false, v -> {
            welcomeSeen = true; saveStateImmediate(false); navigateToPage("editor", true);
        }));
        View hsp = new View(this);
        hActs.addView(hsp, new LinearLayout.LayoutParams(dp(8), 1));
        hActs.addView(makeBtn("Changelog", false, false, false, v -> {
            welcomeSeen = true; saveStateImmediate(false); navigateToPage("changelog", true);
        }));
        hero.addView(hActs);

        LinearLayout.LayoutParams hpLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hpLp.bottomMargin = dp(12);
        body.addView(hero, hpLp);

        String[][] feats = {
            {"Editor em 4 Modos", "Alterne entre Inline (linha a linha ao vivo), Dividido, Visualizar e Fonte com barra de atalhos e destaque de sintaxe (HTML, CSS, JS e C)."},
            {"Pastas, Subpastas & DnD", "Crie hierarquias coloridas, fixe notas importantes (★) e arraste pela alça ⋮⋮ para reorganizar, promover à raiz ou mover para a lixeira."},
            {"Tags & Busca Instantânea", "Adicione #tags abaixo do título e filtre toda a barra lateral por texto ou tag com um toque."},
            {"Lixeira, Nuvem & JSON", "Restaure itens da Lixeira, exporte notas em .md, sincronize automaticamente via Android BackupAgent e exporte/importe backups .json nas Configurações."}
        };
        for (String[] f : feats) {
            LinearLayout fc = new LinearLayout(this);
            fc.setOrientation(LinearLayout.VERTICAL);
            fc.setBackground(roundRect(pal.bgSidebar, pal.borderSubtle, dp(1), 10));
            fc.setPadding(dp(14), dp(14), dp(14), dp(14));
            TextView ft = new TextView(this);
            ft.setText(f[0]);
            ft.setTextColor(pal.mkCyan);
            ft.setTextSize(14f);
            ft.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            fc.addView(ft);
            TextView fd = new TextView(this);
            fd.setText(f[1]);
            fd.setTextColor(pal.textSecondary);
            fd.setTextSize(13f);
            fd.setPadding(0, dp(4), 0, 0);
            fc.addView(fd);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            flp.bottomMargin = dp(10);
            body.addView(fc, flp);
        }

        sv.addView(body);
        wrap.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    /* ---------------- CHANGELOG PAGE ---------------- */
    private View buildChangelogPage() {
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        wrap.addView(buildPageTopbar("Changelog · v2.2.0", makeBtn("Voltar ao Editor", false, false, true, v -> navigateToPage("editor", true))));

        ScrollView sv = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(16), dp(16), dp(48));

        LinearLayout docCard = new LinearLayout(this);
        docCard.setOrientation(LinearLayout.VERTICAL);
        docCard.setBackground(roundRect(pal.bgSidebar, pal.borderSubtle, dp(1), 14));
        docCard.setPadding(dp(16), dp(16), dp(16), dp(16));

        for (String line : CHANGELOG_MD.split("\n")) {
            if (line.startsWith("# ")) {
                TextView h1 = new TextView(this);
                h1.setText(parseInlineSpannable(line.substring(2)));
                h1.setTextColor(pal.mkPink);
                h1.setTextSize(20f);
                h1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                h1.setPadding(0, dp(4), 0, dp(8));
                docCard.addView(h1);
            } else if (line.startsWith("## ")) {
                TextView h2 = new TextView(this);
                h2.setText(parseInlineSpannable(line.substring(3)));
                h2.setTextColor(pal.mkOrange);
                h2.setTextSize(16f);
                h2.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                h2.setPadding(0, dp(12), 0, dp(6));
                docCard.addView(h2);
            } else if (line.startsWith("  - ")) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(dp(22), dp(2), 0, dp(2));
                TextView b = new TextView(this);
                b.setText("◦ ");
                b.setTextColor(pal.mkCyan);
                b.setTextSize(13f);
                row.addView(b);
                TextView tv = new TextView(this);
                tv.setText(parseInlineSpannable(line.substring(4)));
                tv.setTextColor(pal.textSecondary);
                tv.setTextSize(13f);
                row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                docCard.addView(row);
            } else if (line.startsWith("- ")) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setPadding(dp(6), dp(3), 0, dp(3));
                TextView b = new TextView(this);
                b.setText("• ");
                b.setTextColor(pal.mkPink);
                b.setTextSize(14f);
                b.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                row.addView(b);
                TextView tv = new TextView(this);
                tv.setText(parseInlineSpannable(line.substring(2)));
                tv.setTextColor(pal.textPrimary);
                tv.setTextSize(13.5f);
                row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                docCard.addView(row);
            }
        }
        body.addView(docCard);
        sv.addView(body);
        wrap.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return wrap;
    }

    /* =========================================================
       CRUD PASTAS, NOTAS, LIXEIRA & MODAIS
       ========================================================= */
    private void createNewNote(String folderId) {
        if (folders.isEmpty()) {
            FolderItem df = new FolderItem();
            df.id = uid("fld"); df.parentId = null; df.name = "Geral"; df.color = "#FFD866"; df.expanded = true; df.createdAt = System.currentTimeMillis();
            folders.add(df);
            folderId = df.id;
        }
        NoteItem active = getActiveNote();
        String targetId = folderId != null ? folderId : (active != null ? active.folderId : folders.get(0).id);
        FolderItem tf = findFolder(targetId);
        if (tf == null) tf = folders.get(0);
        tf.expanded = true;

        long now = System.currentTimeMillis();
        NoteItem nn = new NoteItem();
        nn.id = uid("nte"); nn.folderId = tf.id; nn.title = ""; nn.content = "";
        if (!activeTagFilter.isEmpty()) nn.tags.add(activeTagFilter);
        nn.pinned = false; nn.createdAt = now; nn.updatedAt = now;
        notes.add(0, nn);
        activeNoteId = nn.id;
        editingBlockIndex = 0;
        scheduleSave(false);
        renderFolderTree();
        navigateToPage("editor", true);
    }

    private void openFolderModal(String mode, FolderItem folder, String defaultParentId) {
        final String[] selectedParent = { "edit".equals(mode) && folder != null ? folder.parentId : defaultParentId };
        final String[] selectedColor = { "edit".equals(mode) && folder != null ? folder.color : "#FFD866" };
        final String excludeId = "edit".equals(mode) && folder != null ? folder.id : null;

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));

        TextView title = new TextView(this);
        title.setText("edit".equals(mode) ? "Editar Pasta" : (selectedParent[0] != null ? "Nova Subpasta" : "Nova Pasta"));
        title.setTextColor(pal.textPrimary);
        title.setTextSize(17f);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(12));
        card.addView(title);

        TextView l1 = new TextView(this);
        l1.setText("Nome da pasta");
        l1.setTextColor(pal.textSecondary);
        l1.setTextSize(12.5f);
        l1.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        card.addView(l1);

        EditText nameEt = new EditText(this);
        nameEt.setBackground(roundRect(pal.bgInput, pal.borderStrong, dp(1), 6));
        nameEt.setTextColor(pal.textPrimary);
        nameEt.setHintTextColor(pal.textMuted);
        nameEt.setHint("Ex: Trabalho, Estudos, Ideias...");
        nameEt.setSingleLine(true);
        nameEt.setText(folder != null ? folder.name : "");
        nameEt.setPadding(dp(11), dp(9), dp(11), dp(9));
        LinearLayout.LayoutParams nep = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nep.topMargin = dp(6); nep.bottomMargin = dp(12);
        card.addView(nameEt, nep);

        TextView l2 = new TextView(this);
        l2.setText("Localização (Pasta pai)");
        l2.setTextColor(pal.textSecondary);
        l2.setTextSize(12.5f);
        l2.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        l2.setPadding(0, 0, 0, dp(6));
        card.addView(l2);

        final List<DropdownOption> parentOpts = new ArrayList<>();
        parentOpts.add(new DropdownOption("", "Raiz (nível principal)"));
        for (FolderOption fo : getHierarchicalFolderOptions(excludeId)) parentOpts.add(new DropdownOption(fo.id, fo.label));

        String initialParentLabel = "Raiz (nível principal)";
        if (selectedParent[0] != null) {
            for (DropdownOption o : parentOpts) if (o.value.equals(selectedParent[0])) { initialParentLabel = o.label; break; }
        }
        LinearLayout parentDrop = makeDropdownTrigger(initialParentLabel);
        TextView parentDropTv = (TextView) parentDrop.getChildAt(0);
        parentDrop.setOnClickListener(v -> showCustomDropdown(parentDrop, parentOpts, selectedParent[0] == null ? "" : selectedParent[0], val -> {
            selectedParent[0] = val.isEmpty() ? null : val;
            for (DropdownOption o : parentOpts) if (o.value.equals(val)) { parentDropTv.setText(o.label); break; }
        }));
        card.addView(parentDrop);

        TextView l3 = new TextView(this);
        l3.setText("Cor da pasta");
        l3.setTextColor(pal.textSecondary);
        l3.setTextSize(12.5f);
        l3.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        l3.setPadding(0, dp(14), 0, dp(8));
        card.addView(l3);

        LinearLayout colorRow = new LinearLayout(this);
        colorRow.setOrientation(LinearLayout.HORIZONTAL);
        List<View> swatches = new ArrayList<>();
        for (String hex : FOLDER_COLORS) {
            View sw = new View(this);
            boolean sel = hex.equalsIgnoreCase(selectedColor[0]);
            sw.setBackground(circleDrawable(Color.parseColor(hex), sel ? pal.textPrimary : Color.TRANSPARENT, dp(2)));
            LinearLayout.LayoutParams swp = new LinearLayout.LayoutParams(dp(28), dp(28));
            swp.rightMargin = dp(10);
            sw.setLayoutParams(swp);
            sw.setScaleX(sel ? 1.12f : 1f);
            sw.setScaleY(sel ? 1.12f : 1f);
            sw.setOnClickListener(v -> {
                selectedColor[0] = hex;
                for (int i = 0; i < swatches.size(); i++) {
                    boolean s = FOLDER_COLORS[i].equalsIgnoreCase(hex);
                    swatches.get(i).setBackground(circleDrawable(Color.parseColor(FOLDER_COLORS[i]), s ? pal.textPrimary : Color.TRANSPARENT, dp(2)));
                    swatches.get(i).animate().scaleX(s ? 1.12f : 1f).scaleY(s ? 1.12f : 1f).setDuration(120).start();
                }
            });
            swatches.add(sw);
            colorRow.addView(sw);
        }
        card.addView(colorRow);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END);
        footer.setPadding(0, dp(18), 0, 0);
        footer.addView(makeBtn("Cancelar", false, false, false, v -> closeModal()));
        View sp = new View(this);
        footer.addView(sp, new LinearLayout.LayoutParams(dp(8), 1));
        footer.addView(makeBtn("Salvar", true, false, false, v -> {
            String name = nameEt.getText().toString().trim();
            if (name.isEmpty()) { showToast("Digite um nome para a pasta.", true); return; }
            String pid = selectedParent[0];
            if ("edit".equals(mode) && folder != null) {
                if (pid != null && (pid.equals(folder.id) || isDescendantFolder(pid, folder.id))) {
                    showToast("Não é possível mover uma pasta para dentro dela mesma.", true);
                    return;
                }
                folder.name = name; folder.parentId = pid; folder.color = selectedColor[0];
                if (pid != null) { FolderItem p = findFolder(pid); if (p != null) p.expanded = true; }
                showToast("Pasta atualizada!", false);
            } else {
                FolderItem nf = new FolderItem();
                nf.id = uid("fld"); nf.parentId = pid; nf.name = name; nf.color = selectedColor[0]; nf.expanded = true; nf.createdAt = System.currentTimeMillis();
                folders.add(nf);
                if (pid != null) { FolderItem p = findFolder(pid); if (p != null) p.expanded = true; }
                showToast(pid != null ? "Subpasta criada!" : "Pasta criada!", false);
            }
            scheduleSave(false);
            closeModal();
            renderFolderTree();
            if ("editor".equals(currentPage)) renderCurrentPage();
        }));
        card.addView(footer);
        showModalCard(card, 400);
    }

    private void openConfirmModal(String titleTxt, String warningTxt, String msgTxt, String confirmLabel, ConfirmCallback cb) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(16), dp(18), dp(16));

        TextView title = new TextView(this);
        title.setText(titleTxt);
        title.setTextColor(pal.textPrimary);
        title.setTextSize(17f);
        title.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
        title.setPadding(0, 0, 0, dp(10));
        card.addView(title);

        if (warningTxt != null && !warningTxt.isEmpty()) {
            TextView warn = new TextView(this);
            warn.setText("★  " + warningTxt);
            warn.setTextColor(pal.mkOrange);
            warn.setTextSize(13f);
            warn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            warn.setBackground(roundRect(pal.orangeSoft, pal.mkOrange, dp(1), 6));
            warn.setPadding(dp(12), dp(10), dp(12), dp(10));
            LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            wp.bottomMargin = dp(10);
            card.addView(warn, wp);
        }

        TextView msg = new TextView(this);
        msg.setText(msgTxt);
        msg.setTextColor(pal.textSecondary);
        msg.setTextSize(14f);
        card.addView(msg);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setGravity(Gravity.END);
        footer.setPadding(0, dp(16), 0, 0);
        footer.addView(makeBtn("Cancelar", false, false, false, v -> closeModal()));
        View sp = new View(this);
        footer.addView(sp, new LinearLayout.LayoutParams(dp(8), 1));
        footer.addView(makeBtn(confirmLabel, false, true, false, v -> { closeModal(); cb.onConfirm(); }));
        card.addView(footer);
        showModalCard(card, 400);
    }

    private void requestDeleteFolder(String folderId) {
        FolderItem folder = findFolder(folderId);
        if (folder == null) return;
        Set<String> ids = new HashSet<>(getDescendantFolderIds(folderId));
        int pinnedCount = 0, totalNotes = 0;
        for (NoteItem n : notes) {
            if (ids.contains(n.folderId)) {
                totalNotes++;
                if (n.pinned) pinnedCount++;
            }
        }
        if (pinnedCount > 0) {
            int subCount = ids.size() - 1;
            List<String> ex = new ArrayList<>();
            if (subCount > 0) ex.add(subCount + " subpasta(s)");
            if (totalNotes > 0) ex.add(totalNotes + " anotação(ões)");
            openConfirmModal(
                "Pasta com anotação fixada",
                "Esta pasta contém " + pinnedCount + (pinnedCount == 1 ? " anotação fixada (★)." : " anotações fixadas (★)."),
                "Tem certeza de que deseja prosseguir e mover \"" + folder.name + "\"" + (ex.isEmpty() ? "" : " (com " + TextUtils.join(" e ", ex) + ")") + " para a lixeira?",
                "Sim, mover para lixeira",
                () -> moveFolderToTrash(folderId)
            );
            return;
        }
        moveFolderToTrash(folderId);
    }

    private void moveFolderToTrash(String folderId) {
        FolderItem folder = findFolder(folderId);
        if (folder == null) return;
        Set<String> ids = new HashSet<>(getDescendantFolderIds(folderId));
        TrashEntry entry = new TrashEntry();
        entry.id = uid("tr"); entry.kind = "folder"; entry.deletedAt = System.currentTimeMillis();
        FolderItem parent = folder.parentId != null ? findFolder(folder.parentId) : null;
        entry.originalParentName = parent != null ? parent.name : null;
        entry.folder = folder.copy();

        for (int i = folders.size() - 1; i >= 0; i--) {
            FolderItem f = folders.get(i);
            if (ids.contains(f.id)) {
                if (!f.id.equals(folderId)) entry.subfolders.add(0, f.copy());
                folders.remove(i);
            }
        }
        for (int i = notes.size() - 1; i >= 0; i--) {
            NoteItem n = notes.get(i);
            if (ids.contains(n.folderId)) {
                entry.notes.add(0, n.copy());
                notes.remove(i);
            }
        }
        trash.add(0, entry);
        if (getActiveNote() == null) {
            activeNoteId = notes.isEmpty() ? null : notes.get(0).id;
            editingBlockIndex = -1;
        }
        scheduleSave(false);
        renderFolderTree();
        if ("editor".equals(currentPage)) renderCurrentPage();
        showToast("Pasta \"" + folder.name + "\" movida para a lixeira.", false);
    }

    private void moveNoteToTrash(String noteId) {
        NoteItem target = null;
        for (NoteItem n : notes) if (n.id.equals(noteId)) { target = n; break; }
        if (target == null) return;
        FolderItem f = findFolder(target.folderId);
        TrashEntry entry = new TrashEntry();
        entry.id = uid("tr"); entry.kind = "note"; entry.deletedAt = System.currentTimeMillis();
        entry.originalFolderName = f != null ? f.name : "Restauradas";
        entry.note = target.copy();
        trash.add(0, entry);
        notes.remove(target);
        if (TextUtils.equals(activeNoteId, noteId)) {
            activeNoteId = notes.isEmpty() ? null : notes.get(0).id;
            editingBlockIndex = -1;
        }
        scheduleSave(false);
        renderFolderTree();
        if ("editor".equals(currentPage)) renderCurrentPage();
        showToast("Anotação movida para a lixeira.", false);
    }

    private void restoreTrashItem(String trashId) {
        TrashEntry entry = null;
        for (TrashEntry t : trash) if (t.id.equals(trashId)) { entry = t; break; }
        if (entry == null) return;
        trash.remove(entry);

        if ("folder".equals(entry.kind)) {
            Set<String> ef = new HashSet<>(); for (FolderItem f : folders) ef.add(f.id);
            Set<String> en = new HashSet<>(); for (NoteItem n : notes) en.add(n.id);
            Map<String, String> idMap = new HashMap<>();
            List<FolderItem> all = new ArrayList<>();
            all.add(entry.folder); all.addAll(entry.subfolders);
            for (FolderItem f : all) {
                String nid = ef.contains(f.id) ? uid("fld") : f.id;
                idMap.put(f.id, nid); ef.add(nid);
            }
            boolean rootParentExists = entry.folder.parentId != null && findFolder(entry.folder.parentId) != null;
            for (int i = 0; i < all.size(); i++) {
                FolderItem f = all.get(i).copy();
                f.id = idMap.get(f.id);
                f.parentId = i == 0 ? (rootParentExists ? entry.folder.parentId : null) : (idMap.get(f.parentId) != null ? idMap.get(f.parentId) : idMap.get(entry.folder.id));
                f.expanded = true;
                folders.add(f);
            }
            for (NoteItem n : entry.notes) {
                NoteItem nc = n.copy();
                String nid = en.contains(nc.id) ? uid("nte") : nc.id; en.add(nid);
                nc.id = nid;
                String mf = idMap.get(nc.folderId);
                nc.folderId = mf != null ? mf : idMap.get(entry.folder.id);
                notes.add(0, nc);
            }
            if (activeNoteId == null && !notes.isEmpty()) activeNoteId = notes.get(0).id;
            showToast("Pasta \"" + entry.folder.name + "\" restaurada!", false);
        } else {
            NoteItem note = entry.note.copy();
            FolderItem tf = findFolder(note.folderId);
            if (tf == null) {
                tf = new FolderItem();
                tf.id = (note.folderId != null && !note.folderId.isEmpty() && findFolder(note.folderId) == null) ? note.folderId : uid("fld");
                tf.parentId = null; tf.name = entry.originalFolderName == null ? "Restauradas" : entry.originalFolderName;
                tf.color = "#FFD866"; tf.expanded = true; tf.createdAt = System.currentTimeMillis();
                folders.add(tf);
            } else tf.expanded = true;
            boolean dup = false;
            for (NoteItem n : notes) if (n.id.equals(note.id)) { dup = true; break; }
            if (dup) note.id = uid("nte");
            note.folderId = tf.id;
            notes.add(0, note);
            activeNoteId = note.id;
            showToast("Anotação restaurada!", false);
        }
        scheduleSave(false);
        renderFolderTree();
        renderCurrentPage();
    }

    private void requestPurgeTrashItem(String trashId) {
        TrashEntry entry = null;
        for (TrashEntry t : trash) if (t.id.equals(trashId)) { entry = t; break; }
        if (entry == null) return;
        String label = "folder".equals(entry.kind)
            ? "a pasta \"" + entry.folder.name + "\""
            : "a anotação \"" + (TextUtils.isEmpty(entry.note.title) ? "Sem título" : entry.note.title) + "\"";
        openConfirmModal("Excluir definitivamente", "", "Remover " + label + " permanentemente? Essa ação não pode ser desfeita.", "Excluir", () -> {
            trash.removeIf(t -> t.id.equals(trashId));
            scheduleSave(false);
            renderFolderTree();
            renderCurrentPage();
            showToast("Item excluído definitivamente.", false);
        });
    }

    private void requestEmptyTrash() {
        if (trash.isEmpty()) return;
        openConfirmModal("Esvaziar lixeira", "", "Remover permanentemente todos os " + trash.size() + " item(ns) da lixeira? Essa ação não pode ser desfeita.", "Esvaziar", () -> {
            trash.clear();
            scheduleSave(false);
            renderFolderTree();
            renderCurrentPage();
            showToast("Lixeira esvaziada.", false);
        });
    }

    /* =========================================================
       MARKDOWN PARSER, RENDERER & SYNTAX HIGHLIGHTER NATIVO
       ========================================================= */
    private List<MdBlock> parseMarkdownBlocks(String markdown) {
        String safe = markdown == null ? "" : markdown;
        String[] lines = safe.split("\n", -1);
        List<MdBlock> blocks = new ArrayList<>();
        Pattern fenceRe = Pattern.compile("^```(.*)$");
        Pattern fenceEndRe = Pattern.compile("^```\\s*$");
        Pattern tableRowRe = Pattern.compile("^\\|.+\\|\\s*$");
        Pattern tableSepRe = Pattern.compile("^\\|[\\s:|-]+\\|\\s*$");

        int i = 0;
        while (i < lines.length) {
            String line = lines[i];
            Matcher fm = fenceRe.matcher(line);
            if (fm.matches()) {
                int start = i;
                String lang = fm.group(1) != null ? fm.group(1).trim() : "";
                i++;
                StringBuilder codeSb = new StringBuilder();
                StringBuilder rawSb = new StringBuilder(line);
                while (i < lines.length && !fenceEndRe.matcher(lines[i]).matches()) {
                    if (codeSb.length() > 0) codeSb.append('\n');
                    codeSb.append(lines[i]);
                    rawSb.append('\n').append(lines[i]);
                    i++;
                }
                int end = i < lines.length ? i : lines.length - 1;
                if (i < lines.length) {
                    rawSb.append('\n').append(lines[i]);
                    i++;
                }
                MdBlock b = new MdBlock();
                b.type = "code";
                b.startLine = start;
                b.endLine = end;
                b.lang = lang;
                b.raw = rawSb.toString();
                b.code = codeSb.toString();
                blocks.add(b);
                continue;
            }
            if (tableRowRe.matcher(line).matches() && i + 1 < lines.length && tableSepRe.matcher(lines[i + 1]).matches()) {
                int start = i;
                StringBuilder rawSb = new StringBuilder();
                while (i < lines.length && tableRowRe.matcher(lines[i]).matches()) {
                    if (rawSb.length() > 0) rawSb.append('\n');
                    rawSb.append(lines[i]);
                    i++;
                }
                MdBlock b = new MdBlock();
                b.type = "table";
                b.startLine = start;
                b.endLine = i - 1;
                b.raw = rawSb.toString();
                blocks.add(b);
                continue;
            }
            MdBlock b = new MdBlock();
            b.type = "line";
            b.startLine = i;
            b.endLine = i;
            b.raw = line;
            blocks.add(b);
            i++;
        }
        return blocks;
    }

    private void renderFullMarkdownInto(LinearLayout container, String markdown) {
        if (container == null) return;
        container.removeAllViews();
        List<MdBlock> blocks = parseMarkdownBlocks(markdown);
        for (MdBlock b : blocks) {
            container.addView(renderSingleBlockView(b, null));
        }
    }

    private View renderSingleBlockView(MdBlock block, Runnable onEditRequest) {
        if ("code".equals(block.type)) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(roundRect(pal.bgInput, pal.borderSubtle, dp(1), 8));
            LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = dp(4);
            clp.bottomMargin = dp(6);
            card.setLayoutParams(clp);

            LinearLayout header = new LinearLayout(this);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setBackgroundColor(pal.bgCodeHeader);
            header.setPadding(dp(12), dp(6), dp(8), dp(6));

            String nl = normalizeCodeLang(block.lang);
            String lbl = !nl.isEmpty() ? nl : (!block.lang.isEmpty() ? block.lang : "código");
            TextView langTv = new TextView(this);
            langTv.setText(lbl.toUpperCase(Locale.ROOT));
            langTv.setTextColor(pal.textMuted);
            langTv.setTextSize(11f);
            langTv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            header.addView(langTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView copyBtn = new TextView(this);
            copyBtn.setText("Copiar");
            copyBtn.setTextColor(pal.textSecondary);
            copyBtn.setTextSize(11f);
            copyBtn.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            copyBtn.setBackground(roundRect(pal.bgElevated, pal.borderSubtle, dp(1), 4));
            copyBtn.setPadding(dp(8), dp(3), dp(8), dp(3));
            applyPressAnim(copyBtn);
            copyBtn.setOnClickListener(v -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cm != null) {
                    cm.setPrimaryClip(ClipData.newPlainText("Código", block.code == null ? "" : block.code));
                    showToast("Código copiado!", false);
                }
            });
            header.addView(copyBtn);
            card.addView(header);

            View div = new View(this);
            div.setBackgroundColor(pal.borderSubtle);
            card.addView(div, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

            HorizontalScrollView hsv = new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(true);
            TextView codeTv = new TextView(this);
            codeTv.setTypeface(Typeface.MONOSPACE, Typeface.NORMAL);
            codeTv.setTextSize(13f);
            codeTv.setTextColor(pal.textPrimary);
            codeTv.setLineSpacing(dp(2), 1.15f);
            codeTv.setPadding(dp(12), dp(10), dp(12), dp(12));
            String codeTxt = block.code == null || block.code.isEmpty() ? " " : block.code;
            codeTv.setText(highlightCode(codeTxt, block.lang));
            if (onEditRequest != null) {
                codeTv.setOnClickListener(v -> onEditRequest.run());
                header.setOnClickListener(v -> onEditRequest.run());
            }
            hsv.addView(codeTv);
            card.addView(hsv);
            return card;
        }

        if ("table".equals(block.type)) {
            String[] rawRows = block.raw.split("\n");
            List<List<String>> parsedRows = new ArrayList<>();
            for (String r : rawRows) {
                String t = r.trim();
                if (t.startsWith("|")) t = t.substring(1);
                if (t.endsWith("|")) t = t.substring(0, t.length() - 1);
                String[] cells = t.split("\\|", -1);
                List<String> rowList = new ArrayList<>();
                for (String c : cells) rowList.add(c.trim());
                parsedRows.add(rowList);
            }
            HorizontalScrollView hsv = new HorizontalScrollView(this);
            hsv.setBackground(roundRect(pal.bgApp, pal.borderSubtle, dp(1), 6));
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            hlp.topMargin = dp(4);
            hlp.bottomMargin = dp(6);
            hsv.setLayoutParams(hlp);

            TableLayout table = new TableLayout(this);
            if (!parsedRows.isEmpty()) {
                TableRow hRow = new TableRow(this);
                hRow.setBackgroundColor(pal.bgElevated);
                for (String hCell : parsedRows.get(0)) {
                    TextView th = new TextView(this);
                    th.setText(parseInlineSpannable(hCell));
                    th.setTextColor(pal.mkYellow);
                    th.setTextSize(13f);
                    th.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
                    th.setPadding(dp(10), dp(7), dp(10), dp(7));
                    hRow.addView(th);
                }
                table.addView(hRow);
            }
            for (int r = 2; r < parsedRows.size(); r++) {
                View rDiv = new View(this);
                rDiv.setBackgroundColor(pal.borderSubtle);
                table.addView(rDiv, new TableLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
                TableRow bRow = new TableRow(this);
                for (String cell : parsedRows.get(r)) {
                    TextView td = new TextView(this);
                    td.setText(parseInlineSpannable(cell));
                    td.setTextColor(pal.textPrimary);
                    td.setTextSize(13f);
                    td.setPadding(dp(10), dp(7), dp(10), dp(7));
                    bRow.addView(td);
                }
                table.addView(bRow);
            }
            hsv.addView(table);
            if (onEditRequest != null) {
                table.setOnClickListener(v -> onEditRequest.run());
                hsv.setOnClickListener(v -> onEditRequest.run());
            }
            return hsv;
        }

        String line = block.raw == null ? "" : block.raw;
        if (line.trim().isEmpty()) {
            View empty = new View(this);
            empty.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(12)));
            if (onEditRequest != null) empty.setOnClickListener(v -> onEditRequest.run());
            return empty;
        }

        if (Pattern.compile("^(-{3,}|\\*{3,}|_{3,})\\s*$").matcher(line).matches()) {
            FrameLayout hrWrap = new FrameLayout(this);
            hrWrap.setPadding(0, dp(8), 0, dp(8));
            View hr = new View(this);
            hr.setBackgroundColor(pal.borderStrong);
            hrWrap.addView(hr, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            if (onEditRequest != null) hrWrap.setOnClickListener(v -> onEditRequest.run());
            return hrWrap;
        }

        Matcher hm = Pattern.compile("^(#{1,6})\\s+(.*)$").matcher(line);
        if (hm.matches()) {
            int level = hm.group(1).length();
            float[] sizes = {23f, 19.5f, 17f, 15.5f, 14f, 13f};
            int[] colors = {pal.mkPink, pal.mkOrange, pal.mkYellow, pal.mkGreen, pal.mkCyan, pal.mkPurple};
            TextView tv = new TextView(this);
            tv.setText(parseInlineSpannable(hm.group(2)));
            tv.setTextColor(colors[level - 1]);
            tv.setTextSize(sizes[level - 1]);
            tv.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            tv.setPadding(0, dp(level <= 2 ? 8 : 5), 0, dp(4));
            if (onEditRequest != null) tv.setOnClickListener(v -> onEditRequest.run());
            else tv.setMovementMethod(LinkMovementMethod.getInstance());
            return tv;
        }

        Matcher qm = Pattern.compile("^>\\s?(.*)$").matcher(line);
        if (qm.matches()) {
            LinearLayout qWrap = new LinearLayout(this);
            qWrap.setOrientation(LinearLayout.HORIZONTAL);
            qWrap.setBackground(roundRect(pal.quoteBg, 0, 0, 4));
            LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            qlp.topMargin = dp(3);
            qlp.bottomMargin = dp(3);
            qWrap.setLayoutParams(qlp);

            View bar = new View(this);
            bar.setBackgroundColor(pal.mkOrange);
            qWrap.addView(bar, new LinearLayout.LayoutParams(dp(3), ViewGroup.LayoutParams.MATCH_PARENT));

            TextView qTv = new TextView(this);
            qTv.setText(parseInlineSpannable(qm.group(1)));
            qTv.setTextColor(pal.textSecondary);
            qTv.setTextSize(14.5f);
            qTv.setTypeface(Typeface.SANS_SERIF, Typeface.ITALIC);
            qTv.setPadding(dp(11), dp(6), dp(10), dp(6));
            qWrap.addView(qTv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (onEditRequest != null) qWrap.setOnClickListener(v -> onEditRequest.run());
            else qTv.setMovementMethod(LinkMovementMethod.getInstance());
            return qWrap;
        }

        Matcher tm = Pattern.compile("^(\\s*)[-*+]\\s+\\[( |x|X)\\]\\s+(.*)$").matcher(line);
        if (tm.matches()) {
            int indent = Math.min(tm.group(1).length() * 10, 40);
            boolean checked = "x".equalsIgnoreCase(tm.group(2));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(indent), dp(3), 0, dp(3));

            CustomCheckboxView cb = new CustomCheckboxView(this, checked, pal);
            LinearLayout.LayoutParams cbp = new LinearLayout.LayoutParams(dp(18), dp(18));
            cbp.rightMargin = dp(9);
            row.addView(cb, cbp);
            applyPressAnim(cb);
            final int targetLine = block.startLine;
            cb.setOnClickListener(v -> toggleTaskAtLine(targetLine));

            TextView tv = new TextView(this);
            SpannableStringBuilder sb = parseInlineSpannable(tm.group(3));
            if (checked) {
                sb.setSpan(new StrikethroughSpan(), 0, sb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                tv.setTextColor(pal.textMuted);
            } else {
                tv.setTextColor(pal.textPrimary);
            }
            tv.setText(sb);
            tv.setTextSize(14.5f);
            tv.setLineSpacing(dp(2), 1.15f);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (onEditRequest != null) {
                tv.setOnClickListener(v -> onEditRequest.run());
                row.setOnClickListener(v -> onEditRequest.run());
            } else {
                tv.setMovementMethod(LinkMovementMethod.getInstance());
            }
            return row;
        }

        Matcher ulm = Pattern.compile("^(\\s*)[-*+]\\s+(.*)$").matcher(line);
        if (ulm.matches()) {
            int indent = Math.min(ulm.group(1).length() * 10, 40);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);
            row.setPadding(dp(indent), dp(2), 0, dp(2));

            TextView bullet = new TextView(this);
            bullet.setText("•");
            bullet.setTextColor(pal.mkPink);
            bullet.setTextSize(15f);
            bullet.setTypeface(Typeface.SANS_SERIF, Typeface.BOLD);
            bullet.setPadding(0, 0, dp(8), 0);
            row.addView(bullet);

            TextView tv = new TextView(this);
            tv.setText(parseInlineSpannable(ulm.group(2)));
            tv.setTextColor(pal.textPrimary);
            tv.setTextSize(14.5f);
            tv.setLineSpacing(dp(2), 1.15f);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (onEditRequest != null) {
                tv.setOnClickListener(v -> onEditRequest.run());
                row.setOnClickListener(v -> onEditRequest.run());
            } else {
                tv.setMovementMethod(LinkMovementMethod.getInstance());
            }
            return row;
        }

        Matcher olm = Pattern.compile("^(\\s*)(\\d+\\.)\\s+(.*)$").matcher(line);
        if (olm.matches()) {
            int indent = Math.min(olm.group(1).length() * 10, 40);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.TOP);
            row.setPadding(dp(indent), dp(2), 0, dp(2));

            TextView num = new TextView(this);
            num.setText(olm.group(2));
            num.setTextColor(pal.mkCyan);
            num.setTextSize(13.5f);
            num.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            num.setPadding(0, dp(1), dp(8), 0);
            row.addView(num);

            TextView tv = new TextView(this);
            tv.setText(parseInlineSpannable(olm.group(3)));
            tv.setTextColor(pal.textPrimary);
            tv.setTextSize(14.5f);
            tv.setLineSpacing(dp(2), 1.15f);
            row.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            if (onEditRequest != null) {
                tv.setOnClickListener(v -> onEditRequest.run());
                row.setOnClickListener(v -> onEditRequest.run());
            } else {
                tv.setMovementMethod(LinkMovementMethod.getInstance());
            }
            return row;
        }

        TextView pTv = new TextView(this);
        pTv.setText(parseInlineSpannable(line));
        pTv.setTextColor(pal.textPrimary);
        pTv.setTextSize(14.5f);
        pTv.setLineSpacing(dp(2), 1.2f);
        pTv.setPadding(0, dp(2), 0, dp(4));
        if (onEditRequest != null) pTv.setOnClickListener(v -> onEditRequest.run());
        else pTv.setMovementMethod(LinkMovementMethod.getInstance());
        return pTv;
    }

    private static String sanitizeUrl(String url) {
        if (url == null) return "#";
        String trimmed = url.trim();
        if (trimmed.startsWith("#")) return trimmed;
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("mailto:")) return trimmed;
        return "#";
    }

    private SpannableStringBuilder parseInlineSpannable(String rawText) {
        if (rawText == null || rawText.isEmpty()) return new SpannableStringBuilder("");
        final List<SpannableStringBuilder> tokens = new ArrayList<>();
        StringBuilder extracted = new StringBuilder();
        int i = 0;
        while (i < rawText.length()) {
            if (rawText.charAt(i) == '`') {
                int tc = 0;
                while (i + tc < rawText.length() && rawText.charAt(i + tc) == '`') tc++;
                int sp = i + tc, cp = -1;
                while (sp < rawText.length()) {
                    if (rawText.charAt(sp) == '`') {
                        int cc = 0;
                        while (sp + cc < rawText.length() && rawText.charAt(sp + cc) == '`') cc++;
                        if (cc == tc) { cp = sp; break; }
                        sp += cc;
                    } else sp++;
                }
                if (cp != -1) {
                    String code = rawText.substring(i + tc, cp);
                    if (code.length() >= 2 && code.startsWith(" ") && code.endsWith(" ") && !code.trim().isEmpty()) {
                        code = code.substring(1, code.length() - 1);
                    }
                    SpannableStringBuilder csb = new SpannableStringBuilder(" " + code + " ");
                    csb.setSpan(new TypefaceSpan("monospace"), 0, csb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    csb.setSpan(new BackgroundColorSpan(pal.bgInput), 0, csb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    csb.setSpan(new ForegroundColorSpan(pal.mkPurple), 0, csb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    csb.setSpan(new RelativeSizeSpan(0.90f), 0, csb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    int idx = tokens.size();
                    tokens.add(csb);
                    extracted.append("\uE000TK").append(idx).append("\uE001");
                    i = cp + tc;
                    continue;
                }
                extracted.append(rawText, i, i + tc);
                i += tc;
                continue;
            }
            extracted.append(rawText.charAt(i));
            i++;
        }

        String text = extracted.toString();

        // Images ![alt](url)
        StringBuffer imgBuf = new StringBuffer();
        Matcher imgM = Pattern.compile("!\\[([^\\]]*)\\]\\(([^)]+)\\)").matcher(text);
        while (imgM.find()) {
            String alt = imgM.group(1) == null || imgM.group(1).isEmpty() ? "imagem" : imgM.group(1);
            String url = sanitizeUrl(imgM.group(2));
            SpannableStringBuilder isb = new SpannableStringBuilder("[Imagem: " + alt + "]");
            if (!"#".equals(url)) isb.setSpan(new URLSpan(url), 0, isb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            isb.setSpan(new ForegroundColorSpan(pal.mkCyan), 0, isb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            int idx = tokens.size();
            tokens.add(isb);
            imgM.appendReplacement(imgBuf, Matcher.quoteReplacement("\uE000TK" + idx + "\uE001"));
        }
        imgM.appendTail(imgBuf);
        text = imgBuf.toString();

        // Links [label](url)
        StringBuffer linkBuf = new StringBuffer();
        Matcher linkM = Pattern.compile("\\[([^\\]]+)\\]\\(([^)]+)\\)").matcher(text);
        while (linkM.find()) {
            SpannableStringBuilder lsb = applyInlineEmphasisSpans(new SpannableStringBuilder(linkM.group(1)));
            String url = sanitizeUrl(linkM.group(2));
            if (!"#".equals(url)) lsb.setSpan(new URLSpan(url), 0, lsb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            lsb.setSpan(new ForegroundColorSpan(pal.mkCyan), 0, lsb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            lsb.setSpan(new UnderlineSpan(), 0, lsb.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            int idx = tokens.size();
            tokens.add(lsb);
            linkM.appendReplacement(linkBuf, Matcher.quoteReplacement("\uE000TK" + idx + "\uE001"));
        }
        linkM.appendTail(linkBuf);

        SpannableStringBuilder out = applyInlineEmphasisSpans(new SpannableStringBuilder(linkBuf.toString()));

        Pattern tkPat = Pattern.compile("\uE000TK(\\d+)\uE001");
        for (int pass = 0; pass < 2; pass++) {
            Matcher tm = tkPat.matcher(out);
            if (!tm.find()) break;
            List<int[]> matches = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();
            do {
                matches.add(new int[]{tm.start(), tm.end()});
                ids.add(Integer.parseInt(tm.group(1)));
            } while (tm.find());
            for (int k = matches.size() - 1; k >= 0; k--) {
                int[] mPos = matches.get(k);
                int id = ids.get(k);
                SpannableStringBuilder rep = (id >= 0 && id < tokens.size()) ? tokens.get(id) : new SpannableStringBuilder("");
                out.replace(mPos[0], mPos[1], rep);
            }
        }
        return out;
    }

    private SpannableStringBuilder applyInlineEmphasisSpans(SpannableStringBuilder sb) {
        applySpanPattern(sb, Pattern.compile("\\*\\*\\*([^*\n]+)\\*\\*\\*"), 3, 3, "bi");
        applySpanPattern(sb, Pattern.compile("\\*\\*([^*\n]+)\\*\\*"), 2, 2, "b");
        applySpanPattern(sb, Pattern.compile("(?<![\\w])__([^_\n]+?)__(?![\\w])"), 2, 2, "b");
        applySpanPattern(sb, Pattern.compile("\\*([^*\n]+)\\*"), 1, 1, "i");
        applySpanPattern(sb, Pattern.compile("(?<![\\w])_([^_\n]+?)_(?![\\w])"), 1, 1, "i");
        applySpanPattern(sb, Pattern.compile("~~([^~\n]+)~~"), 2, 2, "del");
        applySpanPattern(sb, Pattern.compile("==([^=\n]+)=="), 2, 2, "mark");
        return sb;
    }

    private void applySpanPattern(SpannableStringBuilder sb, Pattern pat, int openLen, int closeLen, String kind) {
        Matcher m = pat.matcher(sb);
        List<int[]> ranges = new ArrayList<>();
        while (m.find()) ranges.add(new int[]{m.start(), m.end()});
        for (int i = ranges.size() - 1; i >= 0; i--) {
            int s = ranges.get(i)[0], e = ranges.get(i)[1];
            sb.delete(e - closeLen, e);
            sb.delete(s, s + openLen);
            int spanEnd = e - openLen - closeLen;
            if (spanEnd <= s) continue;
            if ("bi".equals(kind)) sb.setSpan(new StyleSpan(Typeface.BOLD_ITALIC), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            else if ("b".equals(kind)) sb.setSpan(new StyleSpan(Typeface.BOLD), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            else if ("i".equals(kind)) sb.setSpan(new StyleSpan(Typeface.ITALIC), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            else if ("del".equals(kind)) {
                sb.setSpan(new StrikethroughSpan(), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new ForegroundColorSpan(pal.textMuted), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else if ("mark".equals(kind)) {
                sb.setSpan(new BackgroundColorSpan(pal.markBg), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                sb.setSpan(new ForegroundColorSpan(pal.textStrong), s, spanEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
    }

    /* ---------------- SYNTAX HIGHLIGHTER NATIVO ---------------- */
    private static String normalizeCodeLang(String raw) {
        if (raw == null) return "";
        String first = raw.trim().toLowerCase(Locale.ROOT).split("[\\s{]")[0];
        switch (first) {
            case "html": case "htm": case "xhtml": case "svg": return "html";
            case "css": return "css";
            case "javascript": case "js": case "mjs": case "cjs": case "ecmascript": return "javascript";
            case "c": case "h": return "c";
            default: return "";
        }
    }

    private void appendTok(SpannableStringBuilder out, String cls, String text) {
        if (text == null || text.isEmpty()) return;
        int start = out.length();
        out.append(text);
        int end = out.length();
        int color = pal.textPrimary;
        boolean italic = false;
        switch (cls) {
            case "comment": color = pal.textMuted; italic = true; break;
            case "keyword": case "operator": case "tag": color = pal.mkPink; break;
            case "type": color = pal.mkCyan; italic = true; break;
            case "builtin": case "property": color = pal.mkCyan; break;
            case "string": case "regex": color = pal.mkYellow; break;
            case "number": case "literal": color = pal.mkPurple; break;
            case "function": case "selector": color = pal.mkGreen; break;
            case "attr": case "escape": case "meta": color = pal.mkOrange; break;
            case "punctuation": color = pal.textSecondary; break;
            default: return;
        }
        out.setSpan(new ForegroundColorSpan(color), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (italic) out.setSpan(new StyleSpan(Typeface.ITALIC), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }

    private void highlightStringWithEscapes(SpannableStringBuilder out, String str, boolean fmt) {
        StringBuilder buf = new StringBuilder();
        int i = 0;
        while (i < str.length()) {
            if (str.charAt(i) == '\\' && i + 1 < str.length()) {
                if (buf.length() > 0) { appendTok(out, "string", buf.toString()); buf.setLength(0); }
                int len = 2;
                char next = str.charAt(i + 1);
                String tail = str.substring(i + 2);
                if (next == 'x' && tail.matches("^[0-9a-fA-F]{2}.*")) len = 4;
                else if (next == 'u' && i + 2 < str.length() && str.charAt(i + 2) == '{') {
                    int e = str.indexOf('}', i + 3);
                    if (e != -1 && e - i <= 10) len = e - i + 1;
                } else if (next == 'u' && tail.matches("^[0-9a-fA-F]{4}.*")) len = 6;
                else if (next >= '0' && next <= '7') {
                    Matcher om = Pattern.compile("^[0-7]{1,3}").matcher(str.substring(i + 1));
                    if (om.find()) len = 1 + om.group().length();
                }
                appendTok(out, "escape", str.substring(i, Math.min(str.length(), i + len)));
                i += len;
                continue;
            }
            if (fmt && str.charAt(i) == '%') {
                Matcher pm = Pattern.compile("^%(?:%|[-+0 #]*(?:\\d+|\\*)?(?:\\.(?:\\d+|\\*))?(?:hh|h|ll|l|j|z|t|L)?[diuoxXfFeEgGaAcspn])").matcher(str.substring(i));
                if (pm.find()) {
                    if (buf.length() > 0) { appendTok(out, "string", buf.toString()); buf.setLength(0); }
                    appendTok(out, "escape", pm.group());
                    i += pm.group().length();
                    continue;
                }
            }
            buf.append(str.charAt(i));
            i++;
        }
        if (buf.length() > 0) appendTok(out, "string", buf.toString());
    }

    private static final Set<String> JS_KW = new HashSet<>(Arrays.asList(
        "if","else","for","while","do","switch","case","default","break","continue","return",
        "try","catch","finally","throw","new","delete","typeof","instanceof","in","of","void",
        "yield","await","async","import","export","from","as","extends","super","with","debugger"
    ));
    private static final Set<String> JS_TY = new HashSet<>(Arrays.asList(
        "const","let","var","function","class","static","get","set"
    ));
    private static final Set<String> JS_LIT = new HashSet<>(Arrays.asList(
        "true","false","null","undefined","NaN","Infinity","this","globalThis"
    ));
    private static final Set<String> JS_BI = new HashSet<>(Arrays.asList(
        "console","window","document","Math","JSON","Array","Object","String","Number","Boolean",
        "Promise","Map","Set","WeakMap","WeakSet","Error","TypeError","RangeError","SyntaxError",
        "Date","RegExp","Symbol","BigInt","URL","URLSearchParams","fetch","parseInt","parseFloat",
        "isNaN","isFinite","setTimeout","clearTimeout","setInterval","clearInterval",
        "requestAnimationFrame","navigator","localStorage","sessionStorage"
    ));
    private static final Set<String> JS_RX_KW = new HashSet<>(Arrays.asList(
        "return","throw","case","delete","void","typeof","instanceof","in","of","new","yield","await","else","do"
    ));

    private int highlightJs(SpannableStringBuilder out, String code, int start, boolean stopBrace) {
        int i = start, braceDepth = 0;
        boolean canRegex = true, afterDot = false;
        Pattern numPat = Pattern.compile("^(?:0[xX][0-9a-fA-F_]+n?|0[bB][01_]+n?|0[oO][0-7_]+n?|(?:\\d[\\d_]*\\.?[\\d_]*|\\.\\d[\\d_]*)(?:[eE][+-]?[\\d_]+)?n?)");
        while (i < code.length()) {
            char ch = code.charAt(i);
            char next = i + 1 < code.length() ? code.charAt(i + 1) : '\0';
            if (stopBrace && ch == '}' && braceDepth == 0) return i + 1;
            if (Character.isWhitespace(ch)) {
                int j = i;
                while (j < code.length() && Character.isWhitespace(code.charAt(j))) j++;
                out.append(code, i, j);
                i = j;
                continue;
            }
            if (ch == '/' && next == '/') {
                int j = i + 2;
                while (j < code.length() && code.charAt(j) != '\n') j++;
                appendTok(out, "comment", code.substring(i, j));
                i = j;
                continue;
            }
            if (ch == '/' && next == '*') {
                int e = code.indexOf("*/", i + 2);
                int j = e == -1 ? code.length() : e + 2;
                appendTok(out, "comment", code.substring(i, j));
                i = j;
                continue;
            }
            if (ch == '`') {
                appendTok(out, "string", "`");
                i++;
                int seg = i;
                while (i < code.length()) {
                    if (code.charAt(i) == '\\' && i + 1 < code.length()) { i += 2; continue; }
                    if (code.charAt(i) == '$' && i + 1 < code.length() && code.charAt(i + 1) == '{') {
                        if (i > seg) highlightStringWithEscapes(out, code.substring(seg, i), false);
                        appendTok(out, "escape", "${");
                        i = highlightJs(out, code, i + 2, true);
                        appendTok(out, "escape", "}");
                        seg = i;
                        continue;
                    }
                    if (code.charAt(i) == '`') {
                        if (i > seg) highlightStringWithEscapes(out, code.substring(seg, i), false);
                        appendTok(out, "string", "`");
                        i++;
                        seg = i;
                        break;
                    }
                    i++;
                }
                if (i > seg) highlightStringWithEscapes(out, code.substring(seg, i), false);
                canRegex = false; afterDot = false;
                continue;
            }
            if (ch == '"' || ch == '\'') {
                int j = i + 1;
                while (j < code.length()) {
                    if (code.charAt(j) == '\\' && j + 1 < code.length()) { j += 2; continue; }
                    if (code.charAt(j) == ch) { j++; break; }
                    if (code.charAt(j) == '\n') break;
                    j++;
                }
                highlightStringWithEscapes(out, code.substring(i, j), false);
                i = j; canRegex = false; afterDot = false;
                continue;
            }
            if (ch == '/' && canRegex) {
                int j = i + 1;
                boolean inCls = false, closed = false;
                while (j < code.length() && code.charAt(j) != '\n') {
                    char rc = code.charAt(j);
                    if (rc == '\\' && j + 1 < code.length()) { j += 2; continue; }
                    if (rc == '[') inCls = true;
                    else if (rc == ']') inCls = false;
                    else if (rc == '/' && !inCls) {
                        j++;
                        while (j < code.length() && "dgimsuvy".indexOf(code.charAt(j)) != -1) j++;
                        closed = true;
                        break;
                    }
                    j++;
                }
                if (closed) {
                    appendTok(out, "regex", code.substring(i, j));
                    i = j; canRegex = false; afterDot = false;
                    continue;
                }
            }
            if ((ch >= '0' && ch <= '9') || (ch == '.' && next >= '0' && next <= '9')) {
                Matcher nm = numPat.matcher(code.substring(i));
                if (nm.find()) {
                    appendTok(out, "number", nm.group());
                    i += nm.group().length();
                    canRegex = false; afterDot = false;
                    continue;
                }
            }
            if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || ch == '_' || ch == '$') {
                int j = i + 1;
                while (j < code.length()) {
                    char c2 = code.charAt(j);
                    if ((c2 >= 'A' && c2 <= 'Z') || (c2 >= 'a' && c2 <= 'z') || (c2 >= '0' && c2 <= '9') || c2 == '_' || c2 == '$') j++;
                    else break;
                }
                String w = code.substring(i, j);
                int k = j;
                while (k < code.length() && (code.charAt(k) == ' ' || code.charAt(k) == '\t')) k++;
                boolean isCall = k < code.length() && code.charAt(k) == '(';
                if (!afterDot && JS_KW.contains(w)) { appendTok(out, "keyword", w); canRegex = JS_RX_KW.contains(w); }
                else if (!afterDot && JS_TY.contains(w)) { appendTok(out, "type", w); canRegex = false; }
                else if (!afterDot && JS_LIT.contains(w)) { appendTok(out, "literal", w); canRegex = false; }
                else if (isCall) { appendTok(out, "function", w); canRegex = false; }
                else if (!afterDot && JS_BI.contains(w)) { appendTok(out, "builtin", w); canRegex = false; }
                else if (afterDot) { appendTok(out, "property", w); canRegex = false; }
                else { out.append(w); canRegex = false; }
                i = j; afterDot = false;
                continue;
            }
            if (ch == '{') braceDepth++;
            else if (ch == '}' && braceDepth > 0) braceDepth--;
            String op3 = i + 3 <= code.length() ? code.substring(i, i + 3) : "";
            String op2 = i + 2 <= code.length() ? code.substring(i, i + 2) : "";
            if ("===".equals(op3) || "!==".equals(op3) || ">>>".equals(op3) || "<<=".equals(op3) || ">>=".equals(op3) || "&&=".equals(op3) || "||=".equals(op3) || "??=".equals(op3) || "...".equals(op3)) {
                appendTok(out, "operator", op3);
                i += 3; canRegex = !"...".equals(op3); afterDot = false;
                continue;
            }
            if ("==".equals(op2) || "!=".equals(op2) || "<=".equals(op2) || ">=".equals(op2) || "&&".equals(op2) || "||".equals(op2) || "??".equals(op2) || "=>".equals(op2) || "++".equals(op2) || "--".equals(op2) || "<<".equals(op2) || ">>".equals(op2) || "+=".equals(op2) || "-=".equals(op2) || "*=".equals(op2) || "/=".equals(op2) || "%=".equals(op2) || "**".equals(op2) || "?.".equals(op2)) {
                appendTok(out, "operator", op2);
                i += 2; canRegex = !"++".equals(op2) && !"--".equals(op2) && !"?.".equals(op2); afterDot = "?.".equals(op2);
                continue;
            }
            if ("+-*/%=&|^~<>!?".indexOf(ch) != -1) {
                appendTok(out, "operator", String.valueOf(ch)); canRegex = true; afterDot = false;
            } else if (ch == '.') {
                appendTok(out, "punctuation", "."); canRegex = false; afterDot = true;
            } else if ("()[]{},;:".indexOf(ch) != -1) {
                appendTok(out, "punctuation", String.valueOf(ch)); canRegex = ch != ')' && ch != ']'; afterDot = false;
            } else {
                out.append(ch); afterDot = false;
            }
            i++;
        }
        return i;
    }

    private static final Set<String> C_KW = new HashSet<>(Arrays.asList(
        "if","else","for","while","do","switch","case","default","break","continue","return",
        "goto","sizeof","_Alignof","_Generic","_Static_assert"
    ));
    private static final Set<String> C_TY = new HashSet<>(Arrays.asList(
        "void","char","short","int","long","float","double","signed","unsigned","const","volatile",
        "restrict","static","extern","auto","register","inline","typedef","struct","union","enum",
        "bool","_Bool","size_t","ssize_t","ptrdiff_t","int8_t","int16_t","int32_t","int64_t",
        "uint8_t","uint16_t","uint32_t","uint64_t","intptr_t","uintptr_t","FILE"
    ));
    private static final Set<String> C_LIT = new HashSet<>(Arrays.asList(
        "NULL","true","false","EOF","stdin","stdout","stderr","EXIT_SUCCESS","EXIT_FAILURE"
    ));

    private void highlightC(SpannableStringBuilder out, String code) {
        int i = 0;
        boolean atStart = true;
        Pattern numPat = Pattern.compile("^(?:0[xX][0-9a-fA-F]+|0[bB][01]+|(?:\\d+\\.?\\d*|\\.\\d+)(?:[eE][+-]?\\d+)?)[uUlLfF]*");
        while (i < code.length()) {
            char ch = code.charAt(i);
            char next = i + 1 < code.length() ? code.charAt(i + 1) : '\0';
            if (ch == '\n') { out.append('\n'); i++; atStart = true; continue; }
            if (ch == ' ' || ch == '\t' || ch == '\r') {
                int j = i;
                while (j < code.length() && (code.charAt(j) == ' ' || code.charAt(j) == '\t' || code.charAt(j) == '\r')) j++;
                out.append(code, i, j); i = j; continue;
            }
            if (atStart && ch == '#') {
                int j = i;
                while (j < code.length()) {
                    if (code.charAt(j) == '\n') { if (j > 0 && code.charAt(j - 1) == '\\') { j++; continue; } break; }
                    j++;
                }
                String line = code.substring(i, j);
                Matcher pm = Pattern.compile("^(\\s*)(#\\s*[A-Za-z_]\\w*)(.*)$", Pattern.DOTALL).matcher(line);
                if (!pm.matches()) appendTok(out, "meta", line);
                else {
                    out.append(pm.group(1));
                    appendTok(out, "keyword", pm.group(2));
                    appendTok(out, "meta", pm.group(3));
                }
                i = j; atStart = false; continue;
            }
            atStart = false;
            if (ch == '/' && next == '/') {
                int j = i + 2;
                while (j < code.length() && code.charAt(j) != '\n') j++;
                appendTok(out, "comment", code.substring(i, j)); i = j; continue;
            }
            if (ch == '/' && next == '*') {
                int e = code.indexOf("*/", i + 2);
                int j = e == -1 ? code.length() : e + 2;
                appendTok(out, "comment", code.substring(i, j)); i = j; continue;
            }
            if (ch == '"' || ch == '\'') {
                int j = i + 1;
                while (j < code.length()) {
                    if (code.charAt(j) == '\\' && j + 1 < code.length()) { j += 2; continue; }
                    if (code.charAt(j) == ch) { j++; break; }
                    if (code.charAt(j) == '\n') break;
                    j++;
                }
                highlightStringWithEscapes(out, code.substring(i, j), ch == '"');
                i = j; continue;
            }
            if ((ch >= '0' && ch <= '9') || (ch == '.' && next >= '0' && next <= '9')) {
                Matcher nm = numPat.matcher(code.substring(i));
                if (nm.find()) { appendTok(out, "number", nm.group()); i += nm.group().length(); continue; }
            }
            if ((ch >= 'A' && ch <= 'Z') || (ch >= 'a' && ch <= 'z') || ch == '_') {
                int j = i + 1;
                while (j < code.length()) {
                    char c2 = code.charAt(j);
                    if ((c2 >= 'A' && c2 <= 'Z') || (c2 >= 'a' && c2 <= 'z') || (c2 >= '0' && c2 <= '9') || c2 == '_') j++;
                    else break;
                }
                String w = code.substring(i, j);
                int k = j;
                while (k < code.length() && (code.charAt(k) == ' ' || code.charAt(k) == '\t')) k++;
                if (C_KW.contains(w)) appendTok(out, "keyword", w);
                else if (C_TY.contains(w)) appendTok(out, "type", w);
                else if (C_LIT.contains(w)) appendTok(out, "literal", w);
                else if (k < code.length() && code.charAt(k) == '(') appendTok(out, "function", w);
                else out.append(w);
                i = j; continue;
            }
            String op3 = i + 3 <= code.length() ? code.substring(i, i + 3) : "";
            String op2 = i + 2 <= code.length() ? code.substring(i, i + 2) : "";
            if ("<<=".equals(op3) || ">>=".equals(op3) || "...".equals(op3)) { appendTok(out, "operator", op3); i += 3; continue; }
            if ("->".equals(op2) || "==".equals(op2) || "!=".equals(op2) || "<=".equals(op2) || ">=".equals(op2) || "&&".equals(op2) || "||".equals(op2) || "++".equals(op2) || "--".equals(op2) || "<<".equals(op2) || ">>".equals(op2) || "+=".equals(op2) || "-=".equals(op2) || "*=".equals(op2) || "/=".equals(op2) || "%=".equals(op2) || "&=".equals(op2) || "|=".equals(op2) || "^=".equals(op2)) {
                appendTok(out, "operator", op2); i += 2; continue;
            }
            if ("+-*/%=&|^~<>!?".indexOf(ch) != -1) appendTok(out, "operator", String.valueOf(ch));
            else if ("()[]{},;:.".indexOf(ch) != -1) appendTok(out, "punctuation", String.valueOf(ch));
            else out.append(ch);
            i++;
        }
    }

    private boolean cssHasNested(String code, int idx) {
        int d = 1, p = idx + 1;
        while (p < code.length() && d > 0) {
            if (code.charAt(p) == '/' && p + 1 < code.length() && code.charAt(p + 1) == '*') {
                int e = code.indexOf("*/", p + 2);
                p = e == -1 ? code.length() : e + 2;
                continue;
            }
            if (code.charAt(p) == '{') return true;
            if (code.charAt(p) == '}') d--;
            p++;
        }
        return false;
    }

    private void highlightCss(SpannableStringBuilder out, String code) {
        int i = 0;
        List<String> ctx = new ArrayList<>();
        ctx.add("rules");
        boolean inVal = false;
        Pattern propPat = Pattern.compile("^(--[A-Za-z0-9_-]+|-?[A-Za-z_][A-Za-z0-9_-]*)");
        Pattern impPat = Pattern.compile("^!\\s*important\\b", Pattern.CASE_INSENSITIVE);
        Pattern hexPat = Pattern.compile("^#[0-9a-fA-F]{3,8}\\b");
        Pattern numPat = Pattern.compile("^[+-]?(?:\\d+\\.?\\d*|\\.\\d+)(?:%|px|rem|em|vw|vh|vmin|vmax|ch|ex|s|ms|deg|rad|fr)?\\b");
        Pattern atPat = Pattern.compile("^@[A-Za-z_-]+");
        Pattern selPat = Pattern.compile("^[.#][A-Za-z_-][A-Za-z0-9_-]*");
        Pattern psPat = Pattern.compile("^::?[A-Za-z_-][A-Za-z0-9_-]*");
        Pattern tagPat = Pattern.compile("^[A-Za-z_][A-Za-z0-9_-]*");

        while (i < code.length()) {
            char ch = code.charAt(i);
            String cur = ctx.isEmpty() ? "rules" : ctx.get(ctx.size() - 1);
            if (Character.isWhitespace(ch)) {
                int j = i;
                while (j < code.length() && Character.isWhitespace(code.charAt(j))) j++;
                out.append(code, i, j); i = j; continue;
            }
            if (ch == '/' && i + 1 < code.length() && code.charAt(i + 1) == '*') {
                int e = code.indexOf("*/", i + 2);
                int j = e == -1 ? code.length() : e + 2;
                appendTok(out, "comment", code.substring(i, j)); i = j; continue;
            }
            if (ch == '"' || ch == '\'') {
                int j = i + 1;
                while (j < code.length()) {
                    if (code.charAt(j) == '\\' && j + 1 < code.length()) { j += 2; continue; }
                    if (code.charAt(j) == ch) { j++; break; }
                    if (code.charAt(j) == '\n') break;
                    j++;
                }
                highlightStringWithEscapes(out, code.substring(i, j), false);
                i = j; continue;
            }
            if (ch == '{') { ctx.add(cssHasNested(code, i) ? "rules" : "decls"); inVal = false; appendTok(out, "punctuation", "{"); i++; continue; }
            if (ch == '}') { if (ctx.size() > 1) ctx.remove(ctx.size() - 1); inVal = false; appendTok(out, "punctuation", "}"); i++; continue; }
            if (ch == ';') { inVal = false; appendTok(out, "punctuation", ";"); i++; continue; }

            String slice = code.substring(i);
            if ("decls".equals(cur)) {
                if (ch == ':' && !inVal) { inVal = true; appendTok(out, "punctuation", ":"); i++; continue; }
                if (!inVal) {
                    Matcher pm = propPat.matcher(slice);
                    if (pm.find()) { appendTok(out, pm.group().startsWith("--") ? "attr" : "property", pm.group()); i += pm.group().length(); continue; }
                } else {
                    Matcher im = impPat.matcher(slice);
                    if (im.find()) { appendTok(out, "keyword", im.group()); i += im.group().length(); continue; }
                    Matcher hm = hexPat.matcher(slice);
                    if (hm.find()) { appendTok(out, "number", hm.group()); i += hm.group().length(); continue; }
                    char n1 = i + 1 < code.length() ? code.charAt(i + 1) : '\0';
                    boolean numStart = (ch >= '0' && ch <= '9') || (ch == '.' && n1 >= '0' && n1 <= '9') || ((ch == '-' || ch == '+') && ((n1 >= '0' && n1 <= '9') || n1 == '.'));
                    if (numStart) {
                        Matcher nm = numPat.matcher(slice);
                        if (nm.find()) { appendTok(out, "number", nm.group()); i += nm.group().length(); continue; }
                    }
                    Matcher idm = propPat.matcher(slice);
                    if (idm.find()) {
                        String id = idm.group();
                        char after = i + id.length() < code.length() ? code.charAt(i + id.length()) : '\0';
                        if (after == '(') appendTok(out, "function", id);
                        else if (id.startsWith("--")) appendTok(out, "attr", id);
                        else out.append(id);
                        i += id.length(); continue;
                    }
                }
            } else {
                if (ch == '@') { Matcher am = atPat.matcher(slice); if (am.find()) { appendTok(out, "keyword", am.group()); i += am.group().length(); continue; } }
                if (ch == '.' || ch == '#') { Matcher sm = selPat.matcher(slice); if (sm.find()) { appendTok(out, "selector", sm.group()); i += sm.group().length(); continue; } }
                if (ch == ':') { Matcher psm = psPat.matcher(slice); if (psm.find()) { appendTok(out, "attr", psm.group()); i += psm.group().length(); continue; } }
                Matcher tm = tagPat.matcher(slice);
                if (tm.find()) { appendTok(out, "tag", tm.group()); i += tm.group().length(); continue; }
            }
            if ("()[],:>".indexOf(ch) != -1) appendTok(out, "punctuation", String.valueOf(ch));
            else if ("+*~=^$|".indexOf(ch) != -1) appendTok(out, "operator", String.valueOf(ch));
            else out.append(ch);
            i++;
        }
    }

    private void highlightHtml(SpannableStringBuilder out, String code) {
        int i = 0;
        Pattern tagNamePat = Pattern.compile("^(</?)([A-Za-z][A-Za-z0-9:._-]*)");
        Pattern attrPat = Pattern.compile("^[^\\s=\"'<>\\/]+");
        Pattern entPat = Pattern.compile("^&(?:#\\d+|#x[0-9a-fA-F]+|[A-Za-z][A-Za-z0-9]+);");
        while (i < code.length()) {
            if (code.startsWith("<!--", i)) {
                int e = code.indexOf("-->", i + 4);
                int j = e == -1 ? code.length() : e + 3;
                appendTok(out, "comment", code.substring(i, j)); i = j; continue;
            }
            if (i + 1 < code.length() && code.charAt(i) == '<' && code.charAt(i + 1) == '!') {
                int e = code.indexOf('>', i + 2);
                int j = e == -1 ? code.length() : e + 1;
                appendTok(out, "meta", code.substring(i, j)); i = j; continue;
            }
            if (code.charAt(i) == '<' && Pattern.compile("^</?[A-Za-z]").matcher(code.substring(i, Math.min(code.length(), i + 3))).find()) {
                int j = i + 1;
                char q = '\0';
                while (j < code.length()) {
                    char c = code.charAt(j);
                    if (q != '\0') { if (c == q) q = '\0'; }
                    else if (c == '"' || c == '\'') q = c;
                    else if (c == '>') { j++; break; }
                    j++;
                }
                String rawTag = code.substring(i, j);
                Matcher tm = tagNamePat.matcher(rawTag);
                if (!tm.find()) { out.append(rawTag); i = j; continue; }
                appendTok(out, "punctuation", tm.group(1));
                appendTok(out, "tag", tm.group(2));
                int p = tm.end();
                while (p < rawTag.length()) {
                    char c = rawTag.charAt(p);
                    if (Character.isWhitespace(c)) {
                        int k = p; while (k < rawTag.length() && Character.isWhitespace(rawTag.charAt(k))) k++;
                        out.append(rawTag, p, k); p = k; continue;
                    }
                    if (c == '/' && p + 1 < rawTag.length() && rawTag.charAt(p + 1) == '>') { appendTok(out, "punctuation", "/>"); p += 2; continue; }
                    if (c == '>') { appendTok(out, "punctuation", ">"); p++; continue; }
                    if (c == '=') { appendTok(out, "operator", "="); p++; continue; }
                    if (c == '"' || c == '\'') {
                        int k = p + 1;
                        while (k < rawTag.length() && rawTag.charAt(k) != c) k++;
                        if (k < rawTag.length()) k++;
                        appendTok(out, "string", rawTag.substring(p, k)); p = k; continue;
                    }
                    Matcher am = attrPat.matcher(rawTag.substring(p));
                    if (am.find()) { appendTok(out, "attr", am.group()); p += am.group().length(); continue; }
                    out.append(c); p++;
                }
                i = j;
                String tn = tm.group(2).toLowerCase(Locale.ROOT);
                boolean isClosing = "</".equals(tm.group(1));
                if (!isClosing && !rawTag.trim().endsWith("/>")) {
                    if ("style".equals(tn)) {
                        Matcher sm = Pattern.compile("</style\\s*>", Pattern.CASE_INSENSITIVE).matcher(code);
                        if (sm.find(i)) { highlightCss(out, code.substring(i, sm.start())); i = sm.start(); }
                    } else if ("script".equals(tn)) {
                        Matcher sm = Pattern.compile("</script\\s*>", Pattern.CASE_INSENSITIVE).matcher(code);
                        if (sm.find(i)) { highlightJs(out, code.substring(i, sm.start()), 0, false); i = sm.start(); }
                    }
                }
                continue;
            }
            if (code.charAt(i) == '&') {
                Matcher em = entPat.matcher(code.substring(i));
                if (em.find()) { appendTok(out, "literal", em.group()); i += em.group().length(); continue; }
            }
            int j = i + 1;
            while (j < code.length() && code.charAt(j) != '<' && code.charAt(j) != '&') j++;
            out.append(code, i, j);
            i = j;
        }
    }

    private SpannableStringBuilder highlightCode(String code, String rawLang) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        if (code == null || code.isEmpty()) {
            out.append(' ');
            return out;
        }
        String lang = normalizeCodeLang(rawLang);
        if ("html".equals(lang)) highlightHtml(out, code);
        else if ("css".equals(lang)) highlightCss(out, code);
        else if ("javascript".equals(lang)) highlightJs(out, code, 0, false);
        else if ("c".equals(lang)) highlightC(out, code);
        else out.append(code);
        return out;
    }
}
