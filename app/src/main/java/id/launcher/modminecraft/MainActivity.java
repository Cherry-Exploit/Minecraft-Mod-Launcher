package id.launcher.modminecraft;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Locale;

public class MainActivity extends Activity {
    private static final int PICK_MOD_REQUEST = 41;
    private static final int PICK_SHADER_REQUEST = 42;
    private static final String STATE_MOD_URI = "selected_mod_uri";
    private static final String STATE_MOD_NAME = "selected_mod_name";
    private static final String STATE_TARGET = "selected_target";
    private static final String MINECRAFT_PACKAGE = "com.mojang.minecraftpe";
    private static final int TARGET_BEDROCK = 1001;
    private static final int TARGET_MCPE = 1002;
    private static final int TARGET_JAVA = 1003;

    private Uri selectedModUri;
    private String selectedModName;
    private int selectedTarget = TARGET_BEDROCK;
    private TextView selectedFileText;
    private TextView detectedFormatText;
    private Button launchButton;
    private Uri selectedShaderUri;
    private String selectedShaderName;
    private TextView selectedShaderText;
    private Button importShaderButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            String savedUri = savedInstanceState.getString(STATE_MOD_URI);
            selectedModUri = savedUri == null ? null : Uri.parse(savedUri);
            selectedModName = savedInstanceState.getString(STATE_MOD_NAME);
            selectedTarget = savedInstanceState.getInt(STATE_TARGET, TARGET_BEDROCK);
            String savedShaderUri = savedInstanceState.getString("selected_shader_uri");
            selectedShaderUri = savedShaderUri == null ? null : Uri.parse(savedShaderUri);
            selectedShaderName = savedInstanceState.getString("selected_shader_name");
        }
        setContentView(createScreen());
        updateSelection();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (selectedModUri != null) {
            outState.putString(STATE_MOD_URI, selectedModUri.toString());
            outState.putString(STATE_MOD_NAME, selectedModName);
        }
        outState.putInt(STATE_TARGET, selectedTarget);
        if (selectedShaderUri != null) {
            outState.putString("selected_shader_uri", selectedShaderUri.toString());
            outState.putString("selected_shader_name", selectedShaderName);
        }
    }

    private View createScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(12, 20, 17));

        ScrollView scrollView = new ScrollView(this);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(24), dp(30), dp(24), dp(20));
        scrollView.addView(content);
        root.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        TextView eyebrow = text("BEDROCK • MOD IMPORTER", 12, 0xFF8FBE83, true);
        content.addView(eyebrow);

        TextView title = text("Mod Minecraft", 30, Color.WHITE, true);
        LinearLayout.LayoutParams titleParams = margin(0, 8, 0, 8);
        content.addView(title, titleParams);

        TextView subtitle = text(
                "Pilih file, tentukan tujuan, lalu luncurkan format yang didukung.",
                15, 0xFFB7C4BD, false);
        content.addView(subtitle);

        LinearLayout fileCard = card();
        LinearLayout.LayoutParams cardParams = margin(0, 28, 0, 0);
        content.addView(fileCard, cardParams);
        fileCard.addView(text("FILE MOD", 12, 0xFF8FBE83, true));

        selectedFileText = text("Belum ada file dipilih", 16, Color.WHITE, true);
        selectedFileText.setMaxLines(2);
        fileCard.addView(selectedFileText, margin(0, 10, 0, 0));

        detectedFormatText = text("", 13, 0xFFB7C4BD, false);
        fileCard.addView(detectedFormatText, margin(0, 6, 0, 0));

        Button chooseButton = new Button(this);
        chooseButton.setText("Pilih file mod");
        chooseButton.setAllCaps(false);
        chooseButton.setTextColor(Color.WHITE);
        chooseButton.setBackground(tintedBackground(0xFF315E3A, 10));
        fileCard.addView(chooseButton, margin(0, 18, 0, 0));
        chooseButton.setOnClickListener(view -> openFilePicker());

        LinearLayout settingsCard = card();
        content.addView(settingsCard, margin(0, 16, 0, 0));
        settingsCard.addView(text("PILIH TUJUAN MINECRAFT", 12, 0xFF8FBE83, true));
        RadioGroup targetGroup = new RadioGroup(this);
        targetGroup.setOrientation(RadioGroup.HORIZONTAL);
        addTargetOption(targetGroup, "Bedrock", TARGET_BEDROCK);
        addTargetOption(targetGroup, "MCPE", TARGET_MCPE);
        addTargetOption(targetGroup, "Java", TARGET_JAVA);
        targetGroup.check(selectedTarget);
        targetGroup.setOnCheckedChangeListener((group, checkedId) -> selectedTarget = checkedId);
        settingsCard.addView(targetGroup, margin(-8, 8, -8, 0));
        settingsCard.addView(text(
                "Bedrock dan MCPE memakai impor yang sama. Mod Java tidak bisa "
                        + "otomatis dikonversi menjadi mod Bedrock.",
                13, 0xFFB7C4BD, false), margin(0, 8, 0, 0));

        LinearLayout shaderCard = card();
        content.addView(shaderCard, margin(0, 16, 0, 0));
        shaderCard.addView(text("SHADER & EFEK VISUAL", 12, 0xFF8FBE83, true));
        shaderCard.addView(text(
                "Vibrant Visuals dan Ray Tracing (RTX) adalah fitur berbeda. "
                        + "Ketersediaannya tergantung versi Minecraft, perangkat, dan platform.",
                13, 0xFFB7C4BD, false), margin(0, 8, 0, 0));

        Button shaderGuideButton = new Button(this);
        shaderGuideButton.setText("Panduan aktifkan semua shader");
        shaderGuideButton.setAllCaps(false);
        shaderGuideButton.setTextColor(Color.WHITE);
        shaderGuideButton.setBackground(tintedBackground(0xFF315E3A, 10));
        shaderCard.addView(shaderGuideButton, margin(0, 12, 0, 0));
        shaderGuideButton.setOnClickListener(view -> showShaderGuide());

        selectedShaderText = text(
                selectedShaderName == null
                        ? "Belum ada shader pack (.mcpack) dipilih"
                        : selectedShaderName,
                14, Color.WHITE, true);
        selectedShaderText.setMaxLines(2);
        shaderCard.addView(selectedShaderText, margin(0, 12, 0, 0));

        Button chooseShaderButton = new Button(this);
        chooseShaderButton.setText("Pilih shader pack .mcpack");
        chooseShaderButton.setAllCaps(false);
        chooseShaderButton.setTextColor(Color.WHITE);
        chooseShaderButton.setBackground(tintedBackground(0xFF315E3A, 10));
        shaderCard.addView(chooseShaderButton, margin(0, 8, 0, 0));
        chooseShaderButton.setOnClickListener(view -> openShaderPicker());

        importShaderButton = new Button(this);
        importShaderButton.setText("Impor shader pack ke Minecraft");
        importShaderButton.setAllCaps(false);
        importShaderButton.setTextColor(0xFF102015);
        importShaderButton.setBackground(tintedBackground(0xFF8FBE83, 10));
        importShaderButton.setEnabled(selectedShaderUri != null);
        importShaderButton.setAlpha(selectedShaderUri == null ? 0.48f : 1f);
        shaderCard.addView(importShaderButton, margin(0, 8, 0, 0));
        importShaderButton.setOnClickListener(view -> importShaderPack());

        shaderCard.addView(text(
                "Aplikasi tidak melakukan root atau inject dan tidak bisa membuka fitur "
                        + "yang tidak didukung perangkat. Pack yang dipilih hanya diteruskan "
                        + "ke Minecraft; aktifkan sendiri di pengaturan resource pack.",
                12, 0xFF91A097, false), margin(0, 10, 0, 0));

        TextView privacyNote = text(
                "File Minecraft tidak disalin, diubah, atau dihapus. "
                        + "Aplikasi hanya meneruskan file yang kamu pilih.",
                13, 0xFF91A097, false);
        content.addView(privacyNote, margin(0, 20, 0, 0));

        launchButton = new Button(this);
        launchButton.setText("Luncurkan ke Minecraft");
        launchButton.setAllCaps(false);
        launchButton.setTextSize(16);
        launchButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        launchButton.setTextColor(0xFF102015);
        launchButton.setBackground(tintedBackground(0xFF8FBE83, 12));
        launchButton.setEnabled(false);
        launchButton.setOnClickListener(view -> launchMinecraft());

        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setPadding(dp(24), dp(12), dp(24), dp(18));
        bottomBar.setBackgroundColor(0xFF101A15);
        bottomBar.addView(launchButton, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(54)));
        root.addView(bottomBar);
        return root;
    }

    private void openFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/octet-stream",
                "application/zip",
                "application/java-archive",
                "application/x-mcpack",
                "application/x-mcaddon",
                "application/x-mcworld"
        });
        startActivityForResult(intent, PICK_MOD_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }

        if (requestCode == PICK_SHADER_REQUEST) {
            handleShaderSelection(data);
            return;
        }

        if (requestCode != PICK_MOD_REQUEST || resultCode != RESULT_OK
                || data.getData() == null) {
            return;
        }

        Uri uri = data.getData();
        String displayName = getDisplayName(uri);
        if (!isSupportedMod(displayName)) {
            Toast.makeText(this,
                    "Pilih file .mcpack, .mcaddon, .mcworld, .jar, atau .zip.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        selectedModUri = uri;
        selectedModName = displayName;
        updateSelection();
    }

    private void openShaderPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "application/octet-stream",
                "application/x-mcpack"
        });
        startActivityForResult(intent, PICK_SHADER_REQUEST);
    }

    private void handleShaderSelection(Intent data) {
        Uri uri = data.getData();
        String displayName = getDisplayName(uri);
        if (!".mcpack".equals(getFileExtension(displayName == null ? "" : displayName))) {
            Toast.makeText(this, "Pilih shader/resource pack Bedrock berformat .mcpack.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        selectedShaderUri = uri;
        selectedShaderName = displayName;
        selectedShaderText.setText(displayName);
        importShaderButton.setEnabled(true);
        importShaderButton.setAlpha(1f);
    }

    private void importShaderPack() {
        if (selectedShaderUri == null || selectedShaderName == null) {
            return;
        }
        if (selectedTarget == TARGET_JAVA) {
            showUnsupported("Shader pack .mcpack hanya bisa dicoba di Minecraft Bedrock/MCPE, "
                    + "bukan Minecraft Java.");
            return;
        }
        openContentInMinecraft(selectedShaderUri, selectedShaderName);
    }

    private void showShaderGuide() {
        new AlertDialog.Builder(this)
                .setTitle("Vibrant Visuals & Ray Tracing")
                .setMessage("Nama yang kamu cari adalah Vibrant Visuals dan Ray Tracing (RTX). "
                        + "Aplikasi tidak bisa mengaktifkan atau membuka keduanya dengan root/"
                        + "inject. Cek Vibrant Visuals di pengaturan Video Minecraft jika "
                        + "versi dan perangkatmu mendukungnya. Ray Tracing/RTX memerlukan "
                        + "dukungan platform dan perangkat yang kompatibel; opsi ini tidak "
                        + "tersedia di banyak perangkat Android. Shader pack .mcpack bisa "
                        + "diimpor di sini, lalu diaktifkan manual melalui pengaturan "
                        + "Resource Packs Minecraft.")
                .setPositiveButton("Buka Minecraft", (dialog, which) -> openMinecraft())
                .setNegativeButton("Tutup", null)
                .show();
    }

    private void openMinecraft() {
        Intent intent = getPackageManager().getLaunchIntentForPackage(MINECRAFT_PACKAGE);
        if (intent == null) {
            Toast.makeText(this, "Minecraft Bedrock tidak ditemukan di perangkat ini.",
                    Toast.LENGTH_LONG).show();
            return;
        }
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, "Minecraft tidak dapat dibuka.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private String getDisplayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(
                uri, new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameColumn >= 0) {
                    return cursor.getString(nameColumn);
                }
            }
        }
        return null;
    }

    private boolean isSupportedMod(String name) {
        if (name == null) {
            return false;
        }
        String extension = getFileExtension(name);
        return ".mcpack".equals(extension)
                || ".mcaddon".equals(extension)
                || ".mcworld".equals(extension)
                || ".jar".equals(extension)
                || ".zip".equals(extension);
    }

    private String getFileExtension(String name) {
        String normalized = name.toLowerCase(Locale.ROOT);
        int dot = normalized.lastIndexOf('.');
        return dot < 0 ? "" : normalized.substring(dot);
    }

    private void updateSelection() {
        if (selectedFileText == null || launchButton == null) {
            return;
        }
        boolean hasSelection = selectedModUri != null && selectedModName != null;
        selectedFileText.setText(hasSelection ? selectedModName : "Belum ada file dipilih");
        detectedFormatText.setText(hasSelection
                ? "Format terdeteksi: " + getFileExtension(selectedModName)
                : "Format yang diterima: .mcpack, .mcaddon, .mcworld, .jar, .zip");
        launchButton.setEnabled(hasSelection);
        launchButton.setAlpha(hasSelection ? 1f : 0.48f);
    }

    private void launchMinecraft() {
        if (selectedModUri == null) {
            return;
        }

        String extension = getFileExtension(selectedModName);
        if (selectedTarget == TARGET_JAVA) {
            showUnsupported("Tujuan Minecraft Java belum didukung. Aplikasi ini belum "
                    + "terhubung ke launcher Java dan tidak dapat memasang mod Java.");
            return;
        }
        if (".jar".equals(extension)) {
            showUnsupported("File .jar adalah mod Java dan tidak bisa diimpor ke "
                    + "Minecraft Bedrock/MCPE atau dikonversi otomatis.");
            return;
        }
        if (".zip".equals(extension)) {
            showUnsupported("File .zip belum didukung untuk impor langsung. "
                    + "Pilih file .mcpack, .mcaddon, atau .mcworld.");
            return;
        }

        openContentInMinecraft(selectedModUri, selectedModName);
    }

    private void openContentInMinecraft(Uri uri, String name) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setPackage(MINECRAFT_PACKAGE);
        intent.setDataAndType(uri, "application/octet-stream");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        intent.setClipData(ClipData.newRawUri(name, uri));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this,
                    "Minecraft Bedrock tidak ditemukan di perangkat ini.",
                    Toast.LENGTH_LONG).show();
        } catch (SecurityException exception) {
            Toast.makeText(this,
                    "Minecraft tidak dapat membaca file yang dipilih. Coba pilih file lagi.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void showUnsupported(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Format belum didukung")
                .setMessage(message)
                .setPositiveButton("Mengerti", null)
                .show();
    }

    private void addTargetOption(RadioGroup group, String label, int targetId) {
        RadioButton option = new RadioButton(this);
        option.setId(targetId);
        option.setText(label);
        option.setTextColor(Color.WHITE);
        option.setTextSize(13);
        option.setButtonTintList(ColorStateList.valueOf(0xFF8FBE83));
        group.addView(option, new RadioGroup.LayoutParams(0,
                RadioGroup.LayoutParams.WRAP_CONTENT, 1));
    }

    private LinearLayout card() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(18), dp(18), dp(18), dp(18));
        card.setBackground(tintedBackground(0xFF1B2921, 14));
        return card;
    }

    private TextView text(String value, int sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        }
        return view;
    }

    private GradientDrawable tintedBackground(int color, int radiusDp) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radiusDp));
        return background;
    }

    private LinearLayout.LayoutParams margin(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return params;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
