package com.doow.rubbish;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 垃圾代码生成器 v2 — 增强版
 * 相比 v1，增加了以下差异化策略以对抗模式识别：
 *   1. 组件类型多样化：Activity / Fragment / Service / BroadcastReceiver / ContentProvider
 *   2. 基类多样化：Activity / AppCompatActivity / FragmentActivity / 自定义基类
 *   3. 代码结构模板多样化：5种以上不同代码组织方式
 *   4. import 顺序与子集随机化
 *   5. 操作类型从 6 种扩充至 15+ 种
 *   6. 布局类型多样化：LinearLayout / RelativeLayout / FrameLayout / ConstraintLayout / 嵌套布局
 *   7. 命名风格多样化：不同长度、混合大小写、数字下划线
 *   8. 资源类型多样化：colors / dimens / styles / attrs / menus / anim
 *   9. 代码格式多样化：随机空行、随机注释、随机缩进
 */
public class RubbishCode {
    // ===== 可配置参数 =====
    static String packageBase = "com.kefawogjergjskafkakfeaf.minefortune";

    static int packageCount = 20;
    static int classCountPerPackage = 20; // 每个包下生成的总类数量（含各种组件混合）

    // ===== 命名素材 =====
    static char[] lowerChars = "abcdefghijklmnopqrstuvwxyz".toCharArray();
    static char[] upperChars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();
    static char[] digits = "0123456789".toCharArray();
    static char[] hexChars = "0123456789abcdef".toCharArray();
    static char[] allAlphaNum = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
    static String[] commonWordStems = {
        "util", "helper", "manager", "handler", "data", "model", "view", "core",
        "base", "impl", "proxy", "adapter", "holder", "config", "cache", "loader",
        "parser", "render", "filter", "observer", "factory", "builder", "strategy"
    };
    static String[] bizDomains = {"media","net","db","io","ui","task","sync","async","event","log","http","json",
            "xml","rpc","push","pull","stream","buffer","crypto","hash","graph","chart","layout","anim","transition"};

    // ===== 组件类型 =====
    static String[] componentTypes = {"ACT","ACT","ACT","ACT","FRAG","SVC","RECV","PROV"}; // Activity占多数,Fragment/Service/BroadcastReceiver/ContentProvider各占一定比例
    static String[] activityBases = {"android.app.Activity","android.app.Activity","android.app.Activity","androidx.appcompat.app.AppCompatActivity","androidx.fragment.app.FragmentActivity"};
    static String[] fragmentBases = {"androidx.fragment.app.Fragment","androidx.fragment.app.Fragment","androidx.fragment.app.Fragment"};

    // ===== 布局类型 =====
    static String[] layoutTypes = {"LinearLayout","LinearLayout","RelativeLayout","RelativeLayout","FrameLayout","FrameLayout","androidx.constraintlayout.widget.ConstraintLayout","GridLayout","TableLayout"};
    static String[] layoutOrientation = {"vertical","horizontal"};

    // ===== Widget 集合（扩充）=====
    static String[] views = {"TextView","EditText","Button","ImageView","ProgressBar","SeekBar",
            "CheckBox","RadioButton","ToggleButton","Spinner","ListView","GridView","ScrollView",
            "DatePicker","TimePicker","RatingBar","Switch","TableLayout","FrameLayout","LinearLayout",
            "RelativeLayout","ViewFlipper","ImageButton","AutoCompleteTextView","MultiAutoCompleteTextView",
            "CheckedTextView","Chronometer","DigitalClock","AnalogClock","TextSwitcher","ImageSwitcher",
            "ViewSwitcher","ExpandableListView","HorizontalScrollView","SearchView",
            "VideoView","NumberPicker","CalendarView","StackView","AdapterViewFlipper",
            "Space","ZoomButton","ZoomControls"};

    // ===== 颜色素材 =====
    static String[] colorNames = {"red","blue","green","yellow","purple","orange","teal","cyan","pink","indigo",
            "lime","amber","brown","grey","blue_grey","deep_orange","deep_purple","light_blue","light_green",
            "white","black","transparent","primary","accent"};

    static Random random = new Random();
    static String rootpath;
    static List<String> manifestEntries = new ArrayList<>();
    static Set<String> generatedStringNames = new LinkedHashSet<>();
    static Set<String> generatedColorNames = new LinkedHashSet<>();

    static public void main(String[] args) throws IOException {
        initpath();
        manifestEntries.clear();
        generatedStringNames.clear();
        generatedColorNames.clear();

        generateClasses();
        generateStringsFile();
        generateColorsFile();
        generateDimensFile();
        generateStylesFile();
        generateManifest();
        generateProguardKeepFile();
    }

    static void initpath() {
        String basepath = new String(packageBase);
        rootpath = basepath + "/" + basepath.replace(".", "/");
        File file = new File(basepath);
        if (file.exists()) {
            deleteRecursive(file);
        }
    }

    static void deleteRecursive(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteRecursive(c);
        }
        f.delete();
    }

    // ==================== 主生成逻辑 ====================

    static void generateClasses() throws IOException {
        for (int i = 0; i < packageCount; i++) {
            String subpkg = generatePackageName();
            String pkgPath = rootpath + "/" + subpkg;

            for (int j = 0; j < classCountPerPackage; j++) {
                String compType = componentTypes[random.nextInt(componentTypes.length)];
                switch (compType) {
                    case "ACT":
                        generateActivity(pkgPath, generateClassName(1), subpkg);
                        break;
                    case "FRAG":
                        generateFragment(pkgPath, generateClassName(2), subpkg);
                        break;
                    case "SVC":
                        generateService(pkgPath, generateClassName(3), subpkg);
                        break;
                    case "RECV":
                        generateReceiver(pkgPath, generateClassName(4), subpkg);
                        break;
                    case "PROV":
                        generateProvider(pkgPath, generateClassName(5), subpkg);
                        break;
                }
            }
        }
    }

    // ==================== 命名生成（多样化）====================

    static String generatePackageName() {
        // 随机3种风格：纯小写长名 / 短名单词组合 / 带数字
        int style = random.nextInt(3);
        if (style == 0) {
            return randomName(12, 25, false, false);
        } else if (style == 1) {
            String w1 = commonWordStems[random.nextInt(commonWordStems.length)];
            String w2 = commonWordStems[random.nextInt(commonWordStems.length)];
            return w1 + "_" + w2;
        } else {
            String w = bizDomains[random.nextInt(bizDomains.length)];
            return w + random.nextInt(100);
        }
    }

    static String generateClassName(int type) {
        // 多种命名风格
        int style = random.nextInt(5);
        String base;
        switch (style) {
            case 0: base = randomName(8, 18, false, false); break; // 纯小写长名
            case 1: base = randomName(6, 12, true, false); break;  // 首字母大写混合
            case 2: base = commonWordStems[random.nextInt(commonWordStems.length)] + randomName(4, 8, false, false); break; // 词根+随机
            case 3: base = randomName(3, 6, false, false) + random.nextInt(1000); break; // 短名+数字
            default: base = randomName(8, 20, false, true); break; // 可含数字和大小写
        }

        switch (type) {
            case 1: return capitalize(base) + "Activity";
            case 2: return capitalize(base) + "Fragment";
            case 3: return capitalize(base) + "Service";
            case 4: return capitalize(base) + "Receiver";
            case 5: return capitalize(base) + "Provider";
            default: return capitalize(base);
        }
    }

    static String generateMethodName() {
        int style = random.nextInt(4);
        switch (style) {
            case 0: return randomName(6, 15, false, false);
            case 1: return "do" + capitalize(randomName(4, 10, false, false));
            case 2: return "on" + capitalize(randomName(4, 10, false, false));
            default: return "m" + capitalize(randomName(5, 12, false, true));
        }
    }

    static String generateFieldName() {
        int style = random.nextInt(3);
        switch (style) {
            case 0: return "m" + capitalize(randomName(5, 12, false, false));
            case 1: return randomName(5, 14, false, false);
            default: return "f" + random.nextInt(100) + "_" + randomName(3, 8, false, false);
        }
    }

    static String generateVarName() {
        int style = random.nextInt(3);
        switch (style) {
            case 0: return randomName(4, 12, false, false);
            case 1: return randomName(2, 6, false, false) + random.nextInt(100);
            default: return randomName(4, 10, false, true); // 纯字母+数字混合，避免 varNNN 命名空间过小导致冲突
        }
    }

    static String randomName(int minLen, int maxLen, boolean upperFirst, boolean allowDigits) {
        StringBuilder sb = new StringBuilder();
        int length = random.nextInt(maxLen - minLen + 1) + minLen;
        for (int i = 0; i < length; i++) {
            // 首字符不能是数字（Java标识符规则）
            if (allowDigits && i > 0 && random.nextInt(10) < 3) {
                sb.append(digits[random.nextInt(digits.length)]);
            } else {
                char c = lowerChars[random.nextInt(lowerChars.length)];
                if (upperFirst && i == 0) c = Character.toUpperCase(c);
                if (!upperFirst && random.nextInt(5) == 0) c = Character.toUpperCase(c);
                sb.append(c);
            }
        }
        return sb.toString();
    }

    static String capitalize(String s) {
        if (s == null || s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    static String generateBigValue() {
        int length = random.nextInt(171) + 30; // 30~200，确保所有 substring 安全
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < length; i++) {
            sb.append(allAlphaNum[random.nextInt(allAlphaNum.length)]);
        }
        return sb.toString();
    }

    static String generateColorHex() {
        StringBuilder sb = new StringBuilder("#");
        // 随机决定是否用8位hex（含alpha）
        int len = random.nextInt(3) < 2 ? 6 : 8;
        for (int i = 0; i < len; i++) sb.append(hexChars[random.nextInt(hexChars.length)]);
        return sb.toString();
    }

    // ==================== 随机注释生成 ====================

    static String randomComment() {
        int style = random.nextInt(8);
        switch (style) {
            case 0: return "// TODO: " + randomName(5,15,true,false) + " " + randomName(3,10,false,false) + "\n";
            case 1: return "// FIXME: check " + randomName(4,12,false,false) + "\n";
            case 2: return "// " + randomName(8,30,true,true) + "\n";
            case 3: return "/* " + randomName(10,40,true,true) + " */\n";
            case 4: return "/** @" + randomName(3,8,false,false) + " " + randomName(5,15,true,false) + " */\n";
            case 5: return ""; // 无注释
            case 6: return ""; // 无注释
            default: return ""; // 大部分无注释，更自然
        }
    }

    // ==================== Import 生成（随机化）====================

    static String generateImports(String componentType, String subpkg, boolean includeR) {
        // 所有可能的import（根据不同组件类型）
        List<String> allImports = new ArrayList<>();

        // 基础
        allImports.add("android.os.Bundle");
        allImports.add("android.os.Handler");
        allImports.add("android.os.Looper");
        allImports.add("android.os.SystemClock");
        allImports.add("android.content.Context");
        allImports.add("android.content.Intent");
        allImports.add("android.content.IntentFilter");

        // 数据库
        allImports.add("android.database.sqlite.SQLiteDatabase");
        allImports.add("android.database.sqlite.SQLiteOpenHelper");
        allImports.add("android.database.Cursor");
        allImports.add("android.content.ContentValues");

        // IO
        allImports.add("java.io.File");
        allImports.add("java.io.FileWriter");
        allImports.add("java.io.FileReader");
        allImports.add("java.io.BufferedReader");
        allImports.add("java.io.InputStreamReader");
        allImports.add("java.io.IOException");

        // 网络
        allImports.add("java.net.HttpURLConnection");
        allImports.add("java.net.URL");
        allImports.add("java.net.URLConnection");
        allImports.add("javax.net.ssl.HttpsURLConnection");
        allImports.add("javax.net.ssl.SSLContext");

        // 线程
        allImports.add("java.util.concurrent.Executors");
        allImports.add("java.util.concurrent.ScheduledExecutorService");
        allImports.add("java.util.concurrent.TimeUnit");
        allImports.add("java.util.concurrent.ExecutorService");
        allImports.add("java.util.concurrent.ThreadPoolExecutor");
        allImports.add("java.util.concurrent.LinkedBlockingQueue");

        // 集合/工具
        allImports.add("java.util.ArrayList");
        allImports.add("java.util.HashMap");
        allImports.add("java.util.List");
        allImports.add("java.util.Map");
        allImports.add("java.util.Collections");
        allImports.add("java.util.Date");
        allImports.add("java.util.Random");
        allImports.add("java.util.UUID");
        allImports.add("java.util.regex.Pattern");
        allImports.add("java.util.regex.Matcher");
        allImports.add("java.text.SimpleDateFormat");
        allImports.add("java.util.Locale");

        // 加密
        allImports.add("java.security.MessageDigest");
        allImports.add("java.security.NoSuchAlgorithmException");
        allImports.add("javax.crypto.Cipher");
        allImports.add("javax.crypto.spec.SecretKeySpec");

        // JSON
        allImports.add("org.json.JSONObject");
        allImports.add("org.json.JSONArray");
        allImports.add("org.json.JSONException");

        // 反射
        allImports.add("java.lang.reflect.Field");
        allImports.add("java.lang.reflect.Method");
        allImports.add("java.lang.reflect.Constructor");

        // UI
        allImports.add("android.view.View");
        allImports.add("android.view.ViewGroup");
        allImports.add("android.view.LayoutInflater");
        allImports.add("android.view.animation.Animation");
        allImports.add("android.view.animation.AnimationUtils");
        allImports.add("android.view.animation.AlphaAnimation");
        allImports.add("android.view.animation.ScaleAnimation");
        allImports.add("android.view.animation.TranslateAnimation");
        allImports.add("android.view.animation.RotateAnimation");

        // 多媒体
        allImports.add("android.media.MediaPlayer");
        allImports.add("android.media.AudioManager");
        allImports.add("android.media.SoundPool");
        allImports.add("android.graphics.Bitmap");
        allImports.add("android.graphics.BitmapFactory");
        allImports.add("android.graphics.Color");
        allImports.add("android.graphics.Paint");
        allImports.add("android.graphics.Canvas");
        allImports.add("android.graphics.drawable.Drawable");
        allImports.add("android.graphics.drawable.GradientDrawable");
        allImports.add("android.graphics.drawable.ColorDrawable");

        // 传感器
        allImports.add("android.hardware.Sensor");
        allImports.add("android.hardware.SensorManager");
        allImports.add("android.hardware.SensorEvent");
        allImports.add("android.hardware.SensorEventListener");

        // 通知
        allImports.add("android.app.Notification");
        allImports.add("android.app.NotificationManager");
        allImports.add("android.app.NotificationChannel");
        allImports.add("android.app.PendingIntent");

        // SharedPreferences
        allImports.add("android.content.SharedPreferences");

        // 组件特定
        allImports.add("android.widget.Toast");

        // java标准库
        allImports.add("java.lang.Exception");
        allImports.add("java.lang.Override");
        allImports.add("java.lang.String");
        allImports.add("java.lang.System");
        allImports.add("java.lang.RuntimeException");

        // 组件相关基类
        // ACT/FRAG 始终需要 R（getString/Toast 等引用 R.string.xxx）
        if (includeR || "ACT".equals(componentType) || "FRAG".equals(componentType)) {
            allImports.add(packageBase + ".R");
        }

        switch (componentType) {
            case "ACT":
                allImports.add("android.app.Activity");
                allImports.add("androidx.appcompat.app.AppCompatActivity");
                allImports.add("androidx.fragment.app.FragmentActivity");
                // 程序化布局始终使用 LinearLayout，必须导入
                allImports.add("android.widget.LinearLayout");
                break;
            case "FRAG":
                allImports.add("androidx.fragment.app.Fragment");
                break;
            case "SVC":
                allImports.add("android.app.Service");
                allImports.add("android.os.IBinder");
                break;
            case "RECV":
                allImports.add("android.content.BroadcastReceiver");
                break;
            case "PROV":
                allImports.add("android.content.ContentProvider");
                allImports.add("android.database.Cursor");
                allImports.add("android.content.ContentValues");
                allImports.add("android.net.Uri");
                break;
        }

        // 随机Widget导入 — ACT 需要程序化布局，导入所有 widget 避免缺失
        int widgetCount;
        if ("ACT".equals(componentType)) {
            for (String w : views) allImports.add("android.widget." + w);
        } else {
            widgetCount = random.nextInt(3) + 1;
            for (int i = 0; i < widgetCount; i++) {
                String w = views[random.nextInt(views.length)];
                allImports.add("android.widget." + w);
            }
        }

        // 去重并随机打乱顺序（差异性来自顺序而非子集）
        Set<String> unique = new LinkedHashSet<>(allImports);
        List<String> selected = new ArrayList<>(unique);
        Collections.shuffle(selected, random);

        StringBuilder sb = new StringBuilder();
        for (String imp : selected) {
            sb.append("import ").append(imp).append(";\n");
        }
        return sb.toString();
    }

    // ==================== 生成布局（多样化）====================

    static LayoutResult generateLayout(String layoutName, String subpkg) throws IOException {
        LayoutResult result = new LayoutResult();
        String drawableName = generateClassName(0).toLowerCase() + "_bg";
        generateDrawable(drawableName);
        result.drawableRefs.add(drawableName);

        String rootLayout = layoutTypes[random.nextInt(layoutTypes.length)];
        String orient = layoutOrientation[random.nextInt(layoutOrientation.length)];

        // 决定是否嵌套布局
        boolean hasNested = random.nextInt(5) < 2;
        int nestedDepth = hasNested ? (random.nextInt(3) + 1) : 0;

        StringBuilder content = new StringBuilder();
        content.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        content.append(generateLayoutXml(rootLayout, orient, nestedDepth, drawableName, result));

        File layoutFile = new File(packageBase + "/res/layout/" + layoutName + ".xml");
        writeStringToFile(layoutFile, content.toString());
        return result;
    }

    static String generateLayoutXml(String layoutType, String orientation, int depth, String bgDrawable, LayoutResult result) {
        StringBuilder sb = new StringBuilder();
        String indent = repeat("    ", 1 + (3 - depth));
        String childIndent = indent + "    ";

        sb.append(indent).append("<").append(layoutType).append("\n");
        sb.append(indent).append("    xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");

        if (layoutType.contains("ConstraintLayout")) {
            sb.append(indent).append("    xmlns:app=\"http://schemas.android.com/apk/res-auto\"\n");
        }

        sb.append(indent).append("    android:layout_width=\"").append(random.nextInt(2) == 0 ? "match_parent" : (random.nextInt(800) + 200 + "dp")).append("\"\n");
        sb.append(indent).append("    android:layout_height=\"").append(random.nextInt(2) == 0 ? "match_parent" : (random.nextInt(800) + 200 + "dp")).append("\"\n");

        if (layoutType.equals("LinearLayout")) {
            sb.append(indent).append("    android:orientation=\"").append(orientation).append("\"\n");
        }

        // 随机背景
        if (random.nextInt(3) < 2) {
            sb.append(indent).append("    android:background=\"@drawable/").append(bgDrawable).append("\"\n");
        }

        // 随机padding
        if (random.nextBoolean()) {
            int p = random.nextInt(32);
            sb.append(indent).append("    android:padding=\"").append(p).append("dp\"\n");
        }

        sb.append(indent).append("    >\n");

        int childCount = random.nextInt(3) + 2; // 2~4 widgets/level，避免 data binding 构造函数参数超限 (Java 方法描述符 ≤255)
        String prevWidgetId = null;
        for (int i = 0; i < childCount; i++) {
            String id = "id_" + generateClassName(0).toLowerCase() + "_" + i;

            if (depth > 0 && random.nextInt(4) == 0) {
                // 嵌套布局 — 不写入本层 @+id/，避免 viewIds 中出现"幽灵ID"
                String nestedType = layoutTypes[random.nextInt(Math.min(layoutTypes.length, 4))];
                String nestedOrient = layoutOrientation[random.nextInt(layoutOrientation.length)];
                sb.append(generateLayoutXml(nestedType, nestedOrient, depth - 1, bgDrawable, result));
            } else {
                // 只有实际写入 XML 的 widget 才记录ID
                result.viewIds.add(id);
                String widget = views[random.nextInt(views.length)];
                sb.append(childIndent).append("<").append(widget).append("\n");
                sb.append(childIndent).append("    android:id=\"@+id/").append(id).append("\"\n");
                sb.append(childIndent).append("    android:layout_width=\"").append(random.nextInt(2) == 0 ? "wrap_content" : (random.nextInt(500) + 50 + "dp")).append("\"\n");
                sb.append(childIndent).append("    android:layout_height=\"").append(random.nextInt(2) == 0 ? "wrap_content" : (random.nextInt(500) + 50 + "dp")).append("\"\n");

                // 随机属性
                if (random.nextBoolean()) {
                    sb.append(childIndent).append("    android:text=\"").append(generateBigValue().substring(0, Math.min(20, random.nextInt(19) + 1))).append("\"\n");
                }
                if (random.nextBoolean()) {
                    sb.append(childIndent).append("    android:visibility=\"").append(random.nextInt(3) == 0 ? "gone" : "visible").append("\"\n");
                }
                if (random.nextBoolean()) {
                    sb.append(childIndent).append("    android:enabled=\"").append(random.nextBoolean()).append("\"\n");
                }
                if (random.nextBoolean() && !widget.equals("ViewStub")) {
                    sb.append(childIndent).append("    android:src=\"@drawable/").append(bgDrawable).append("\"\n");
                }

                // ConstraintLayout 约束
                if (layoutType.contains("ConstraintLayout") && random.nextBoolean()) {
                    if (prevWidgetId == null) {
                        sb.append(childIndent).append("    app:layout_constraintTop_toTopOf=\"parent\"\n");
                        sb.append(childIndent).append("    app:layout_constraintStart_toStartOf=\"parent\"\n");
                    } else {
                        sb.append(childIndent).append("    app:layout_constraintTop_toBottomOf=\"@+id/").append(prevWidgetId).append("\"\n");
                    }
                }

                sb.append(childIndent).append("    />\n");
                prevWidgetId = id;
            }
        }

        sb.append(indent).append("</").append(layoutType).append(">\n");
        return sb.toString();
    }

    static class LayoutResult {
        List<String> viewIds = new ArrayList<>();
        List<String> drawableRefs = new ArrayList<>();
    }

    // ==================== 生成 Activity ====================

    static void generateActivity(String pkgPath, String className, String subpkg) throws IOException {
        boolean useXml = random.nextBoolean(); // 随机选择XML布局 or 纯代码布局
        String baseClass = activityBases[random.nextInt(activityBases.length)];

        String layoutName = "lyt_" + className.toLowerCase() + "_" + random.nextInt(1000);
        LayoutResult layoutResult = null;
        if (useXml) {
            layoutResult = generateLayout(layoutName, subpkg);
        }

        String stringKey = "str_" + className.toLowerCase() + "_" + randomName(3, 8, false, false);
        generatedStringNames.add(stringKey);

        // 选择代码组织模板
        int template = random.nextInt(5);

        StringBuilder code = new StringBuilder();
        code.append("package ").append(packageBase).append(".").append(subpkg).append(";\n\n");
        code.append(generateImports("ACT", subpkg, useXml));
        code.append(randomComment());

        code.append("public class ").append(className).append(" extends ").append(shortClassName(baseClass)).append(" {\n");

        // ===== 成员变量 =====
        int fieldCount = random.nextInt(15) + 3;
        List<String> fields = new ArrayList<>();
        for (int i = 0; i < fieldCount; i++) {
            String fName = generateFieldName();
            fields.add(fName);
            String fType = randomFieldType();
            if (random.nextInt(5) < 2) code.append(randomComment());
            code.append("    private ").append(fType).append(" ").append(fName);
            // 有时初始化
            if (random.nextInt(4) == 0) {
                code.append(" = ").append(randomDefaultValue(fType));
            }
            code.append(";\n");
        }

        // ===== 模板0: onCreate 主结构 =====
        switch (template) {
            case 0: generateActivityTemplate0(code, className, layoutName, layoutResult, fields, useXml); break;
            case 1: generateActivityTemplate1(code, className, layoutName, layoutResult, fields, useXml); break;
            case 2: generateActivityTemplate2(code, className, layoutName, layoutResult, fields, useXml); break;
            case 3: generateActivityTemplate3(code, className, layoutName, layoutResult, fields, useXml); break;
            default: generateActivityTemplate4(code, className, layoutName, layoutResult, fields, useXml); break;
        }

        code.append("}\n");

        File javaFile = new File(pkgPath + "/" + className + ".java");
        writeStringToFile(javaFile, code.toString());
        manifestEntries.add("        <activity android:name=\"" + packageBase + "." + subpkg + "." + className + "\" android:exported=\"false\"/>\n");
    }

    // 模板0：onCreate + 逐个findViewById + setOnClickListener（类似原版但操作类型扩充）
    static void generateActivityTemplate0(StringBuilder code, String className, String layoutName,
                                          LayoutResult layoutResult, List<String> fields, boolean useXml) {
        code.append(randomComment());
        code.append("    @Override\n");
        code.append("    protected void onCreate(Bundle savedInstanceState) {\n");
        code.append("        super.onCreate(savedInstanceState);\n");
        if (useXml) {
            code.append("        setContentView(R.layout.").append(layoutName).append(");\n");
        } else {
            code.append("        ").append(generateProgrammaticLayout(className)).append("\n");
        }

        if (layoutResult != null && !layoutResult.viewIds.isEmpty()) {
            int bindCount = Math.min(layoutResult.viewIds.size(), random.nextInt(12) + 3);
            for (int i = 0; i < bindCount; i++) {
                String vid = layoutResult.viewIds.get(i);
                String vName = generateVarName();
                code.append("        final View ").append(vName).append(" = findViewById(R.id.").append(vid).append(");\n");
                code.append("        ").append(vName).append(".setOnClickListener(new View.OnClickListener() {\n");
                code.append("            @Override\n");
                code.append("            public void onClick(View v) {\n");
                // OnClickListener 内部 this 不是 Activity，改用 NONE 避免 Context 依赖操作
                generateRandomOperations(code, "                ", className, fields, "NONE");
                code.append("            }\n");
                code.append("        });\n");
            }
        }

        // 调用类方法
        String m1 = generateMethodName();
        code.append("        ").append(m1).append("();\n");
        code.append("    }\n");

        // 生成方法链
        generateMethodChain(code, className, fields, m1, random.nextInt(6) + 2);
    }

    // 模板1：onCreate + 工厂方法模式初始化
    static void generateActivityTemplate1(StringBuilder code, String className, String layoutName,
                                          LayoutResult layoutResult, List<String> fields, boolean useXml) {
        String bundleParam = generateVarName();
        code.append(randomComment());
        code.append("    @Override\n");
        code.append("    protected void onCreate(Bundle ").append(bundleParam).append(") {\n");
        code.append("        super.onCreate(").append(bundleParam).append(");\n");
        if (useXml && layoutResult != null) {
            code.append("        setContentView(R.layout.").append(layoutName).append(");\n");
        } else {
            code.append("        ").append(generateProgrammaticLayout(className)).append("\n");
        }
        code.append("        initComponents();\n");
        code.append("        loadDataAsync();\n");
        code.append("    }\n");

        // initComponents 方法
        code.append(randomComment());
        code.append("    private void initComponents() {\n");
        if (layoutResult != null && !layoutResult.viewIds.isEmpty()) {
            int cnt = Math.min(layoutResult.viewIds.size(), 8);
            for (int i = 0; i < cnt; i++) {
                String vid = layoutResult.viewIds.get(i);
                String vn = generateVarName();
                code.append("        View ").append(vn).append(" = findViewById(R.id.").append(vid).append(");\n");
                code.append("        ").append(vn).append(".setOnClickListener(").append(generateVarName()).append(" -> { ");
                generateInlineOperations(code, className, fields, 2);
                code.append(" });\n");
            }
        }
        code.append("    }\n");

        // loadDataAsync 方法
        code.append("    private void loadDataAsync() {\n");
        generateRandomOperations(code, "        ", className, fields, "ACT");
        code.append("    }\n");

        generateMethodChain(code, className, fields, generateMethodName(), random.nextInt(4) + 1);
    }

    // 模板2：onCreate + 内部类Handler模式
    static void generateActivityTemplate2(StringBuilder code, String className, String layoutName,
                                          LayoutResult layoutResult, List<String> fields, boolean useXml) {
        String handlerName = capitalize(generateClassName(0).replace("Activity",""));
        code.append(randomComment());
        code.append("    private final ").append(handlerName).append("Handler ").append(generateFieldName()).append(" = new ").append(handlerName).append("Handler();\n\n");

        String bundleParam2 = generateVarName();
        code.append("    @Override\n");
        code.append("    protected void onCreate(Bundle ").append(bundleParam2).append(") {\n");
        code.append("        super.onCreate(").append(bundleParam2).append(");\n");
        if (useXml && layoutResult != null) {
            code.append("        setContentView(R.layout.").append(layoutName).append(");\n");
        } else {
            code.append("        ").append(generateProgrammaticLayout(className)).append("\n");
        }
        String t2EntryMethod = generateMethodName();
        code.append("        ").append(t2EntryMethod).append("();\n");
        code.append("    }\n");

        generateMethodChain(code, className, fields, t2EntryMethod, random.nextInt(3) + 1);

        // 内部Handler类 — 非static以访问外部Activity的members
        code.append("    class ").append(handlerName).append("Handler extends Handler {\n");
        code.append("        @Override\n");
        code.append("        public void handleMessage(android.os.Message ").append(generateVarName()).append(") {\n");
        // Handler 内部 this 不是 Activity，改用 NONE 避免 Context 依赖操作
        generateRandomOperations(code, "            ", className, fields, "NONE");
        code.append("        }\n");
        code.append("    }\n");
    }

    // 模板3：onCreate + Runnable + 多线程
    static void generateActivityTemplate3(StringBuilder code, String className, String layoutName,
                                          LayoutResult layoutResult, List<String> fields, boolean useXml) {
        String bundleParam3 = generateVarName();
        String t3EntryMethod = generateMethodName();
        code.append("    @Override\n");
        code.append("    protected void onCreate(Bundle ").append(bundleParam3).append(") {\n");
        code.append("        super.onCreate(").append(bundleParam3).append(");\n");
        if (useXml && layoutResult != null) {
            code.append("        setContentView(R.layout.").append(layoutName).append(");\n");
        } else {
            code.append("        ").append(generateProgrammaticLayout(className)).append("\n");
        }
        // 使用线程池
        String poolName = generateVarName();
        code.append("        ExecutorService ").append(poolName).append(" = Executors.newFixedThreadPool(").append(random.nextInt(4) + 1).append(");\n");
        int taskCount = random.nextInt(4) + 1;
        for (int i = 0; i < taskCount; i++) {
            code.append("        ").append(poolName).append(".execute(() -> {\n");
            generateRandomOperations(code, "            ", className, fields, "ACT");
            code.append("        });\n");
        }
        code.append("        ").append(poolName).append(".shutdown();\n");
        code.append("        ").append(t3EntryMethod).append("();\n");
        code.append("    }\n");

        generateMethodChain(code, className, fields, t3EntryMethod, random.nextInt(5) + 2);
    }

    // 模板4：onCreate + 回调接口模式
    static void generateActivityTemplate4(StringBuilder code, String className, String layoutName,
                                          LayoutResult layoutResult, List<String> fields, boolean useXml) {
        String ifaceName = "I" + capitalize(generateClassName(0).replace("Activity",""));
        String ifaceMethod1 = generateMethodName();
        String ifaceParam1 = generateVarName();
        String ifaceMethod2 = generateMethodName();
        String ifaceParam2 = generateVarName();
        // 接口定义
        code.append("    interface ").append(ifaceName).append(" {\n");
        code.append("        void ").append(ifaceMethod1).append("(String ").append(ifaceParam1).append(");\n");
        code.append("        int ").append(ifaceMethod2).append("(boolean ").append(ifaceParam2).append(");\n");
        code.append("    }\n\n");

        String bundleParam4 = generateVarName();
        String t4EntryMethod = generateMethodName();
        code.append("    @Override\n");
        code.append("    protected void onCreate(Bundle ").append(bundleParam4).append(") {\n");
        code.append("        super.onCreate(").append(bundleParam4).append(");\n");
        if (useXml && layoutResult != null) {
            code.append("        setContentView(R.layout.").append(layoutName).append(");\n");
        } else {
            code.append("        ").append(generateProgrammaticLayout(className)).append("\n");
        }

        String implName = "o_" + randomName(4, 8, false, false);
        code.append("        ").append(ifaceName).append(" ").append(implName).append(" = new ").append(ifaceName).append("() {\n");
        code.append("            @Override\n");
        code.append("            public void ").append(ifaceMethod1).append("(String s) { ");
        generateInlineOperations(code, className, fields, 2);
        code.append(" }\n");
        code.append("            @Override\n");
        code.append("            public int ").append(ifaceMethod2).append("(boolean b) { return b ? 1 : 0; }\n");
        code.append("        };\n");
        code.append("        ").append(t4EntryMethod).append("();\n");
        code.append("    }\n");

        generateMethodChain(code, className, fields, t4EntryMethod, random.nextInt(4) + 1);
    }

    static String generateProgrammaticLayout(String className) {
        // 程序化布局统一使用 LinearLayout（避免 RelativeLayout/FrameLayout 不支持 setOrientation）
        String rootLayout = "LinearLayout";
        String rootName = generateVarName();
        StringBuilder sb = new StringBuilder();
        sb.append(rootLayout).append(" ").append(rootName).append(" = new ").append(rootLayout).append("(").append(className).append(".this);\n");
        sb.append("        setContentView(").append(rootName).append(");\n");
        sb.append("        ").append(rootName).append(".setOrientation(LinearLayout.").append(layoutOrientation[random.nextInt(layoutOrientation.length)].toUpperCase()).append(");\n");

        int childCnt = random.nextInt(8) + 2;
        for (int i = 0; i < childCnt; i++) {
            String widget = views[random.nextInt(views.length)];
            String name = generateVarName();
            sb.append("        ").append(widget).append(" ").append(name).append(" = new ").append(widget).append("(").append(className).append(".this);\n");
            sb.append("        ").append(rootName).append(".addView(").append(name).append(");\n");
        }
        return sb.toString();
    }

    // ==================== 随机操作生成（核心：15+ 种操作类型）====================

    static void generateRandomOperations(StringBuilder code, String indent, String className, List<String> fields, String compType) {
        int opCount = random.nextInt(8) + 3;
        int lastOp = -1;
        for (int i = 0; i < opCount; i++) {
            int opType;
            do { opType = random.nextInt(16); } while (opType == lastOp && opCount > 2);
            lastOp = opType;

            // 根据组件类型过滤不兼容的操作：runOnUiThread仅Activity，getSystemService需要Context
            boolean isActivity = "ACT".equals(compType);
            boolean hasContext = "ACT".equals(compType) || "SVC".equals(compType);

            switch (opType) {
                case 0: if (hasContext) generateDBOperation(code, indent); else generateFieldAssignment(code, indent, fields); break;
                case 1: if (hasContext) generateFileOperation(code, indent); else generateUtilOperation(code, indent); break;
                case 2: if (hasContext) generateThreadOperation(code, indent, isActivity); else generateUtilOperation(code, indent); break;
                case 3: generateUtilOperation(code, indent); break;
                case 4: generateNetworkOperation(code, indent); break;
                case 5: if (hasContext) generateAnimationOperation(code, indent); else generateUtilOperation(code, indent); break;
                case 6: if (hasContext) generateSharedPrefsOperation(code, indent); else generateFieldAssignment(code, indent, fields); break;
                case 7: generateReflectionOperation(code, indent); break;
                case 8: generateCryptoOperation(code, indent); break;
                case 9: generateJSONOperation(code, indent); break;
                case 10: generateRegexOperation(code, indent); break;
                case 11: generateBitmapOperation(code, indent); break;
                case 12: if (hasContext) generateSensorOperation(code, indent); else generateRegexOperation(code, indent); break;
                case 13: if (hasContext) generateNotificationOperation(code, indent, className); else generateCryptoOperation(code, indent); break;
                case 14: if (hasContext) generateMediaOperation(code, indent); else generateJSONOperation(code, indent); break;
                case 15: generateFieldAssignment(code, indent, fields); break;
            }
        }
    }

    static void generateInlineOperations(StringBuilder code, String className, List<String> fields, int count) {
        StringBuilder inline = new StringBuilder();
        for (int i = 0; i < count; i++) {
            int op = random.nextInt(5);
            switch (op) {
                case 0: inline.append("System.out.println(\"").append(generateBigValue().substring(0, 15)).append("\"); "); break;
                case 1: inline.append("long ").append(generateVarName()).append(" = new Date().getTime(); "); break;
                case 2: inline.append("double ").append(generateVarName()).append(" = Math.random(); "); break;
                case 3: inline.append("String ").append(generateVarName()).append(" = String.valueOf(").append(random.nextInt(1000)).append("); "); break;
                case 4: if (!fields.isEmpty()) {
                    inline.append(fields.get(random.nextInt(fields.size()))).append(" = \"\"; ");
                } break;
            }
        }
        code.append(inline.toString());
    }

    static void generateDBOperation(StringBuilder code, String indent) {
        String dbHelper = generateVarName();
        String tbl = generateVarName();
        String db = generateVarName();
        code.append(indent).append("SQLiteOpenHelper ").append(dbHelper).append(" = new SQLiteOpenHelper(this, \"")
                .append(generateClassName(1).toLowerCase()).append(".db\", null, ")
                .append(random.nextInt(5) + 1).append(") {\n");
        code.append(indent).append("    @Override\n");
        code.append(indent).append("    public void onCreate(SQLiteDatabase d) {\n");
        code.append(indent).append("        d.execSQL(\"CREATE TABLE IF NOT EXISTS ").append(tbl)
                .append(" (").append(randomName(3,6,false,false))
                .append(" TEXT, ").append(randomName(3,6,false,false))
                .append(" INTEGER)\");\n");
        code.append(indent).append("    }\n");
        code.append(indent).append("    @Override public void onUpgrade(SQLiteDatabase d, int o, int n) {}\n");
        code.append(indent).append("};\n");
        code.append(indent).append("SQLiteDatabase ").append(db).append(" = ").append(dbHelper).append(".getWritableDatabase();\n");

        int dbOp = random.nextInt(4);
        if (dbOp == 0) {
            String cv = generateVarName();
            code.append(indent).append("ContentValues ").append(cv).append(" = new ContentValues();\n");
            code.append(indent).append(cv).append(".put(\"").append(randomName(3,6,false,false)).append("\", \"")
                    .append(generateBigValue().substring(0, 10)).append("\");\n");
            code.append(indent).append(db).append(".insert(\"").append(tbl).append("\", null, ").append(cv).append(");\n");
        } else if (dbOp == 1) {
            String cur = generateVarName(); String val = generateVarName();
            code.append(indent).append("Cursor ").append(cur).append(" = ").append(db).append(".query(\"").append(tbl)
                    .append("\", null, null, null, null, null, null);\n");
            code.append(indent).append("if (").append(cur).append(" != null && ").append(cur).append(".moveToFirst()) {\n");
            code.append(indent).append("    String ").append(val).append(" = ").append(cur).append(".getString(0);\n");
            code.append(indent).append("    ").append(cur).append(".close();\n");
            code.append(indent).append("}\n");
        } else if (dbOp == 2) {
            String cv = generateVarName();
            code.append(indent).append("ContentValues ").append(cv).append(" = new ContentValues();\n");
            code.append(indent).append(cv).append(".put(\"").append(randomName(3,6,false,false)).append("\", ")
                    .append(random.nextInt(1000)).append(");\n");
            code.append(indent).append(db).append(".update(\"").append(tbl).append("\", ").append(cv).append(", null, null);\n");
        } else {
            code.append(indent).append(db).append(".delete(\"").append(tbl).append("\", null, null);\n");
        }
        code.append(indent).append(db).append(".close();\n");
        code.append(indent).append(dbHelper).append(".close();\n");
    }

    static void generateFileOperation(StringBuilder code, String indent) {
        String fileName = generateVarName();
        int op = random.nextInt(5);
        switch (op) {
            case 0: {
                String fw = generateVarName(); String ex = generateVarName();
                code.append(indent).append("File ").append(fileName).append(" = new File(getFilesDir(), \"")
                        .append(generateClassName(1).toLowerCase()).append("_").append(random.nextInt(100)).append(".dat\");\n");
                code.append(indent).append("FileWriter ").append(fw).append(" = null;\n");
                code.append(indent).append("try {\n");
                code.append(indent).append("    ").append(fw).append(" = new FileWriter(").append(fileName).append(");\n");
                code.append(indent).append("    ").append(fw).append(".write(\"").append(generateBigValue().substring(0, 30)).append("\");\n");
                code.append(indent).append("} catch (IOException ").append(ex).append(") {\n");
                code.append(indent).append("    ").append(ex).append(".printStackTrace();\n");
                code.append(indent).append("} finally {\n");
                code.append(indent).append("    try { if (").append(fw).append(" != null) ").append(fw).append(".close(); } catch (IOException ").append(ex).append(") {}\n");
                code.append(indent).append("}\n");
                break;
            }
            case 1: {
                String br = generateVarName(); String line = generateVarName(); String ex = generateVarName();
                code.append(indent).append("File ").append(fileName).append(" = new File(getCacheDir(), \"")
                        .append(generateClassName(1).toLowerCase()).append("_").append(random.nextInt(100)).append(".cache\");\n");
                code.append(indent).append("if (").append(fileName).append(".exists()) {\n");
                code.append(indent).append("    BufferedReader ").append(br).append(" = null;\n");
                code.append(indent).append("    try {\n");
                code.append(indent).append("        ").append(br).append(" = new BufferedReader(new FileReader(").append(fileName).append("));\n");
                code.append(indent).append("        String ").append(line).append(" = ").append(br).append(".readLine();\n");
                code.append(indent).append("    } catch (IOException ").append(ex).append(") {\n");
                code.append(indent).append("    } finally {\n");
                code.append(indent).append("        try { if (").append(br).append(" != null) ").append(br).append(".close(); } catch (IOException ").append(ex).append(") {}\n");
                code.append(indent).append("    }\n");
                code.append(indent).append("}\n");
                break;
            }
            case 2:
                code.append(indent).append("File ").append(fileName).append(" = new File(getFilesDir(), \"")
                        .append(generateClassName(1).toLowerCase()).append(random.nextInt(100)).append(".tmp\");\n");
                code.append(indent).append("if (").append(fileName).append(".exists()) ").append(fileName).append(".delete();\n");
                break;
            case 3:
                code.append(indent).append("File ").append(fileName).append(" = new File(getFilesDir(), \"temp_").
                        append(random.nextInt(1000)).append("\");\n");
                code.append(indent).append("if (!").append(fileName).append(".exists()) ").append(fileName).append(".mkdirs();\n");
                break;
            default:
                code.append(indent).append("File ").append(fileName).append(" = new File(getFilesDir(), \"r_")
                        .append(random.nextInt(1000)).append(".log\");\n");
                code.append(indent).append("String ").append(generateVarName()).append(" = ").append(fileName).append(".getAbsolutePath();\n");
                break;
        }
    }

    static void generateThreadOperation(StringBuilder code, String indent, boolean isActivity) {
        int op = random.nextInt(isActivity ? 5 : 2); // 非Activity跳过 runOnUiThread(case2)
        switch (op) {
            case 0:
                code.append(indent).append("new Thread(() -> {\n");
                code.append(indent).append("    SystemClock.sleep(").append(random.nextInt(500) + 50).append(");\n");
                code.append(indent).append("    System.out.println(\"").append(generateBigValue().substring(0, 15)).append("\");\n");
                code.append(indent).append("}).start();\n");
                break;
            case 1: {
                String h = generateVarName();
                code.append(indent).append("Handler ").append(h).append(" = new Handler(Looper.getMainLooper());\n");
                code.append(indent).append(h).append(".postDelayed(() -> {\n");
                code.append(indent).append("    Toast.makeText(this, \"").append(generateBigValue().substring(0, 20)).append("\", Toast.LENGTH_SHORT).show();\n");
                code.append(indent).append("}, ").append(random.nextInt(2000) + 100).append(");\n");
                break;
            }
            case 2:
                if (!generatedStringNames.isEmpty()) {
                    code.append(indent).append("runOnUiThread(() -> {\n");
                    code.append(indent).append("    Toast.makeText(this, getString(R.string.").append(new ArrayList<>(generatedStringNames).get(random.nextInt(generatedStringNames.size()))).append("), Toast.LENGTH_SHORT).show();\n");
                    code.append(indent).append("});\n");
                } else {
                    code.append(indent).append("new Thread(() -> {\n");
                    code.append(indent).append("    SystemClock.sleep(").append(random.nextInt(500) + 50).append(");\n");
                    code.append(indent).append("}).start();\n");
                }
                break;
            case 3: {
                String ses = generateVarName();
                code.append(indent).append("ScheduledExecutorService ").append(ses)
                        .append(" = Executors.newScheduledThreadPool(").append(random.nextInt(3) + 1).append(");\n");
                code.append(indent).append(ses).append(".scheduleAtFixedRate(() -> {\n");
                code.append(indent).append("    SystemClock.sleep(").append(random.nextInt(100)).append(");\n");
                code.append(indent).append("}, 0, ").append(random.nextInt(60) + 5).append(", TimeUnit.SECONDS);\n");
                break;
            }
            default: {
                String tpe = generateVarName();
                code.append(indent).append("ThreadPoolExecutor ").append(tpe)
                        .append(" = new ThreadPoolExecutor(1, ").append(random.nextInt(3) + 2)
                        .append(", 60L, TimeUnit.SECONDS, new LinkedBlockingQueue<>());\n");
                code.append(indent).append(tpe).append(".execute(() -> {\n");
                code.append(indent).append("    String ").append(generateVarName()).append(" = UUID.randomUUID().toString();\n");
                code.append(indent).append("});\n");
                code.append(indent).append(tpe).append(".shutdown();\n");
                break;
            }
        }
    }

    static void generateUtilOperation(StringBuilder code, String indent) {
        int op = random.nextInt(5);
        switch (op) {
            case 0: {
                String d = generateVarName(); String sdf = generateVarName(); String r = generateVarName();
                code.append(indent).append("Date ").append(d).append(" = new Date();\n");
                code.append(indent).append("SimpleDateFormat ").append(sdf)
                        .append(" = new SimpleDateFormat(\"").append(random.nextInt(2) == 0 ? "yyyy-MM-dd HH:mm:ss" : "dd/MM/yyyy").append("\", Locale.getDefault());\n");
                code.append(indent).append("String ").append(r).append(" = ").append(sdf).append(".format(").append(d).append(");\n");
                break;
            }
            case 1: {
                String s = generateVarName();
                code.append(indent).append("String ").append(s).append(" = \"")
                        .append(generateBigValue().substring(0, 30)).append("\";\n");
                code.append(indent).append(s).append(" = ").append(s).append(".substring(")
                        .append(random.nextInt(5)).append(");\n");
                code.append(indent).append(s).append(" = ").append(s).append(".to").append(random.nextBoolean() ? "UpperCase()" : "LowerCase()").append(";\n");
                code.append(indent).append(s).append(" = ").append(s).append(".replace('")
                        .append(lowerChars[random.nextInt(lowerChars.length)]).append("', '")
                        .append(lowerChars[random.nextInt(lowerChars.length)]).append("');\n");
                break;
            }
            case 2: {
                String i = generateVarName(); String dbl = generateVarName(); String rd = generateVarName();
                code.append(indent).append("int ").append(i).append(" = ").append(random.nextInt(10000)).append(";\n");
                code.append(indent).append("double ").append(dbl).append(" = Math.sqrt(").append(i).append(");\n");
                code.append(indent).append("double ").append(rd).append(" = Math.round(").append(dbl).append(" * 100.0) / 100.0;\n");
                code.append(indent).append("String ").append(generateVarName()).append(" = String.valueOf(").append(i).append(");\n");
                break;
            }
            case 3: {
                String lst = generateVarName();
                code.append(indent).append("List<String> ").append(lst).append(" = new ArrayList<>();\n");
                int itemCnt = random.nextInt(8) + 2;
                for (int i = 0; i < itemCnt; i++) {
                    code.append(indent).append(lst).append(".add(\"").append(generateBigValue().substring(0, 8)).append("\");\n");
                }
                code.append(indent).append("Collections.sort(").append(lst).append(");\n");
                break;
            }
            default: {
                String map = generateVarName();
                code.append(indent).append("Map<String, Object> ").append(map).append(" = new HashMap<>();\n");
                code.append(indent).append(map).append(".put(\"").append(generateBigValue().substring(0, 6))
                        .append("\", ").append(random.nextInt(1000)).append(");\n");
                code.append(indent).append(map).append(".put(\"").append(generateBigValue().substring(0, 6))
                        .append("\", \"").append(generateBigValue().substring(0, 8)).append("\");\n");
                code.append(indent).append("int ").append(generateVarName()).append(" = ").append(map).append(".size();\n");
                break;
            }
        }
    }

    static void generateNetworkOperation(StringBuilder code, String indent) {
        String url = generateVarName(); String conn = generateVarName(); String codeV = generateVarName(); String ex = generateVarName();
        code.append(indent).append("new Thread(() -> {\n");
        code.append(indent).append("    try {\n");
        code.append(indent).append("        URL ").append(url).append(" = new URL(\"https://www.")
                .append(generateClassName(1).toLowerCase()).append(".com/api/v").append(random.nextInt(3) + 1)
                .append("/").append(generateClassName(2).toLowerCase()).append("\");\n");
        code.append(indent).append("        HttpURLConnection ").append(conn)
                .append(" = (HttpURLConnection) ").append(url).append(".openConnection();\n");
        code.append(indent).append("        ").append(conn).append(".setRequestMethod(\"")
                .append(random.nextInt(2) == 0 ? "GET" : "POST").append("\");\n");
        code.append(indent).append("        ").append(conn).append(".setConnectTimeout(").append(random.nextInt(5000) + 1000).append(");\n");
        code.append(indent).append("        ").append(conn).append(".setReadTimeout(").append(random.nextInt(5000) + 1000).append(");\n");
        code.append(indent).append("        int ").append(codeV).append(" = ").append(conn).append(".getResponseCode();\n");
        code.append(indent).append("        ").append(conn).append(".disconnect();\n");
        code.append(indent).append("    } catch (Exception ").append(ex).append(") {\n");
        code.append(indent).append("        ").append(ex).append(".printStackTrace();\n");
        code.append(indent).append("    }\n");
        code.append(indent).append("}).start();\n");
    }

    static void generateAnimationOperation(StringBuilder code, String indent) {
        String vn = generateVarName();
        code.append(indent).append("View ").append(vn).append(" = new View(this);\n");
        int anim = random.nextInt(6);
        switch (anim) {
            case 0:
                code.append(indent).append(vn).append(".animate().alpha(").append(random.nextFloat()).append("f).setDuration(")
                        .append(random.nextInt(1000) + 200).append(").start();\n");
                break;
            case 1:
                code.append(indent).append(vn).append(".animate().scaleX(").append(random.nextFloat() * 2)
                        .append("f).scaleY(").append(random.nextFloat() * 2).append("f).start();\n");
                break;
            case 2:
                code.append(indent).append(vn).append(".animate().translationX(").append(random.nextInt(500))
                        .append("f).translationY(").append(random.nextInt(500)).append("f).start();\n");
                break;
            case 3:
                code.append(indent).append(vn).append(".animate().rotation(").append(random.nextInt(360))
                        .append("f).setDuration(").append(random.nextInt(1500)).append(").start();\n");
                break;
            case 4: {
                String animVar = generateVarName();
                code.append(indent).append("Animation ").append(animVar)
                        .append(" = new AlphaAnimation(").append(random.nextFloat()).append("f, ").append(random.nextFloat()).append("f);\n");
                code.append(indent).append(animVar).append(".setDuration(").append(random.nextInt(1000)).append(");\n");
                code.append(indent).append(vn).append(".startAnimation(").append(animVar).append(");\n");
                break;
            }
            default:
                code.append(indent).append(vn).append(".animate().rotationX(").append(random.nextInt(180))
                        .append("f).rotationY(").append(random.nextInt(180)).append("f).setDuration(")
                        .append(random.nextInt(2000)).append(").start();\n");
                break;
        }
    }

    static void generateSharedPrefsOperation(StringBuilder code, String indent) {
        String sp = generateVarName();
        code.append(indent).append("SharedPreferences ").append(sp).append(" = getSharedPreferences(\"")
                .append(generateClassName(1).toLowerCase()).append("_prefs\", MODE_PRIVATE);\n");
        int op = random.nextInt(3);
        if (op == 0) {
            code.append(indent).append(sp).append(".edit().putString(\"").append(randomName(4, 8, false, false))
                    .append("\", \"").append(generateBigValue().substring(0, 15)).append("\").apply();\n");
        } else if (op == 1) {
            code.append(indent).append(sp).append(".edit().putInt(\"").append(randomName(4, 8, false, false))
                    .append("\", ").append(random.nextInt(10000)).append(").apply();\n");
        } else {
            String val = generateVarName();
            code.append(indent).append("String ").append(val).append(" = ").append(sp)
                    .append(".getString(\"").append(randomName(4, 8, false, false)).append("\", \"\");\n");
        }
    }

    static void generateReflectionOperation(StringBuilder code, String indent) {
        String clz = generateVarName(); String fls = generateVarName(); String f = generateVarName(); String ex = generateVarName();
        code.append(indent).append("try {\n");
        code.append(indent).append("    Class<?> ").append(clz).append(" = Class.forName(\"")
                .append(packageBase).append(".").append(generatePackageName()).append(".").append(generateClassName(1)).append("\");\n");
        code.append(indent).append("    Field[] ").append(fls).append(" = ").append(clz).append(".getDeclaredFields();\n");
        code.append(indent).append("    for (Field ").append(f).append(" : ").append(fls).append(") {\n");
        code.append(indent).append("        ").append(f).append(".setAccessible(true);\n");
        code.append(indent).append("    }\n");
        code.append(indent).append("} catch (Exception ").append(ex).append(") {}\n");
    }

    static void generateCryptoOperation(StringBuilder code, String indent) {
        String md = generateVarName(); String ba = generateVarName(); String sb = generateVarName(); String result = generateVarName(); String ex = generateVarName();
        code.append(indent).append("try {\n");
        code.append(indent).append("    MessageDigest ").append(md).append(" = MessageDigest.getInstance(\"MD")
                .append(random.nextInt(2) == 0 ? "5" : "5").append("\");\n");
        code.append(indent).append("    ").append(md).append(".update(\"").append(generateBigValue().substring(0, 20)).append("\".getBytes());\n");
        code.append(indent).append("    byte[] ").append(ba).append(" = ").append(md).append(".digest();\n");
        code.append(indent).append("    StringBuilder ").append(sb).append(" = new StringBuilder();\n");
        code.append(indent).append("    for (byte b : ").append(ba).append(") ").append(sb).append(".append(String.format(\"%02x\", b));\n");
        code.append(indent).append("    String ").append(result).append(" = ").append(sb).append(".toString();\n");
        code.append(indent).append("} catch (NoSuchAlgorithmException ").append(ex).append(") {}\n");
    }

    static void generateJSONOperation(StringBuilder code, String indent) {
        String jo = generateVarName(); String ja = generateVarName(); String result = generateVarName(); String ex = generateVarName();
        code.append(indent).append("try {\n");
        code.append(indent).append("    JSONObject ").append(jo).append(" = new JSONObject();\n");
        code.append(indent).append("    ").append(jo).append(".put(\"").append(randomName(3, 8, false, false))
                .append("\", \"").append(generateBigValue().substring(0, 10)).append("\");\n");
        code.append(indent).append("    ").append(jo).append(".put(\"").append(randomName(3, 8, false, false))
                .append("\", ").append(random.nextInt(10000)).append(");\n");
        code.append(indent).append("    JSONArray ").append(ja).append(" = new JSONArray();\n");
        int arrSize = random.nextInt(5) + 2;
        for (int i = 0; i < arrSize; i++) {
            code.append(indent).append("    ").append(ja).append(".put(").append(random.nextInt(1000)).append(");\n");
        }
        code.append(indent).append("    ").append(jo).append(".put(\"").append(randomName(3, 8, false, false))
                .append("\", ").append(ja).append(");\n");
        code.append(indent).append("    String ").append(result).append(" = ").append(jo).append(".toString();\n");
        code.append(indent).append("} catch (JSONException ").append(ex).append(") {}\n");
    }

    static void generateRegexOperation(StringBuilder code, String indent) {
        String pt = generateVarName(); String mt = generateVarName(); String bv = generateVarName();
        code.append(indent).append("Pattern ").append(pt).append(" = Pattern.compile(\"")
                .append("[a-zA-Z").append(random.nextInt(2) == 0 ? "0-9" : "").append("]{")
                .append(random.nextInt(5) + 3).append(",").append(random.nextInt(10) + 10).append("}\");\n");
        code.append(indent).append("Matcher ").append(mt).append(" = ").append(pt)
                .append(".matcher(\"").append(generateBigValue().substring(0, 25)).append("\");\n");
        code.append(indent).append("boolean ").append(bv).append(" = ").append(mt).append(".matches();\n");
    }

    static void generateBitmapOperation(StringBuilder code, String indent) {
        String bm = generateVarName(); String ca = generateVarName(); String pt = generateVarName();
        code.append(indent).append("Bitmap ").append(bm).append(" = Bitmap.createBitmap(")
                .append(random.nextInt(200) + 50).append(", ").append(random.nextInt(200) + 50)
                .append(", Bitmap.Config.").append(random.nextInt(2) == 0 ? "ARGB_8888" : "RGB_565").append(");\n");
        code.append(indent).append("Canvas ").append(ca).append(" = new Canvas(").append(bm).append(");\n");
        code.append(indent).append("Paint ").append(pt).append(" = new Paint();\n");
        code.append(indent).append(pt).append(".setColor(Color.parseColor(\"")
                .append(generateColorHex()).append("\"));\n");
        code.append(indent).append(ca).append(".drawCircle(").append(random.nextInt(100))
                .append(", ").append(random.nextInt(100)).append(", ").append(random.nextInt(50) + 10)
                .append(", ").append(pt).append(");\n");
    }

    static void generateSensorOperation(StringBuilder code, String indent) {
        String sm = generateVarName(); String sn = generateVarName(); String ev = generateVarName(); String fv = generateVarName();
        code.append(indent).append("SensorManager ").append(sm)
                .append(" = (SensorManager) getSystemService(Context.SENSOR_SERVICE);\n");
        code.append(indent).append("if (").append(sm).append(" != null) {\n");
        code.append(indent).append("    Sensor ").append(sn).append(" = ").append(sm)
                .append(".getDefaultSensor(Sensor.").append(random.nextInt(2) == 0 ? "TYPE_ACCELEROMETER" : "TYPE_GYROSCOPE").append(");\n");
        code.append(indent).append("    ").append(sm).append(".registerListener(new SensorEventListener() {\n");
        code.append(indent).append("        @Override\n");
        code.append(indent).append("        public void onSensorChanged(SensorEvent ").append(ev).append(") {\n");
        code.append(indent).append("            float ").append(fv).append(" = ").append(ev).append(".values[0];\n");
        code.append(indent).append("        }\n");
        code.append(indent).append("        @Override\n");
        code.append(indent).append("        public void onAccuracyChanged(Sensor s, int a) {}\n");
        code.append(indent).append("    }, ").append(sn).append(", SensorManager.SENSOR_DELAY_NORMAL);\n");
        code.append(indent).append("}\n");
    }

    static void generateNotificationOperation(StringBuilder code, String indent, String className) {
        String chId = "ch_" + generateClassName(1).toLowerCase();
        String notifId = generateVarName(); String chVar = generateVarName(); String nfVar = generateVarName();
        code.append(indent).append("NotificationManager ").append(notifId).append(" = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);\n");
        code.append(indent).append("if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {\n");
        code.append(indent).append("    NotificationChannel ").append(chVar).append(" = new NotificationChannel(\"").append(chId)
                .append("\", \"").append(generateBigValue().substring(0, 10)).append("\", NotificationManager.IMPORTANCE_LOW);\n");
        code.append(indent).append("    ").append(notifId).append(".createNotificationChannel(").append(chVar).append(");\n");
        code.append(indent).append("}\n");
        code.append(indent).append("Notification ").append(nfVar).append(" = new Notification.Builder(this, \"").append(chId).append("\")\n");
        code.append(indent).append("    .setContentTitle(\"").append(generateBigValue().substring(0, 15)).append("\")\n");
        code.append(indent).append("    .setContentText(\"").append(generateBigValue().substring(0, 20)).append("\")\n");
        code.append(indent).append("    .setSmallIcon(android.R.drawable.ic_dialog_info)\n");
        code.append(indent).append("    .build();\n");
        code.append(indent).append(notifId).append(".notify(").append(random.nextInt(10000)).append(", ").append(nfVar).append(");\n");
    }

    static void generateMediaOperation(StringBuilder code, String indent) {
        int op = random.nextInt(3);
        switch (op) {
            case 0: {
                String mp = generateVarName(); String ex = generateVarName();
                code.append(indent).append("MediaPlayer ").append(mp).append(" = new MediaPlayer();\n");
                code.append(indent).append("try {\n");
                code.append(indent).append("    ").append(mp).append(".setDataSource(\"/sdcard/")
                        .append(generateClassName(1).toLowerCase()).append("_").append(random.nextInt(100)).append(".mp3\");\n");
                code.append(indent).append("    ").append(mp).append(".prepareAsync();\n");
                code.append(indent).append("} catch (IOException ").append(ex).append(") {}\n");
                break;
            }
            case 1: {
                String sp = generateVarName(); String sid = generateVarName();
                code.append(indent).append("SoundPool ").append(sp).append(" = new SoundPool.Builder()\n");
                code.append(indent).append("    .setMaxStreams(").append(random.nextInt(5) + 1).append(")\n");
                code.append(indent).append("    .build();\n");
                code.append(indent).append("int ").append(sid).append(" = ").append(sp)
                        .append(".load(\"/sdcard/effect_").append(random.nextInt(100)).append(".wav\", 1);\n");
                code.append(indent).append(sp).append(".play(").append(sid)
                        .append(", 1.0f, 1.0f, 0, 0, 1.0f);\n");
                break;
            }
            default: {
                String am = generateVarName(); String vol = generateVarName();
                code.append(indent).append("AudioManager ").append(am)
                        .append(" = (AudioManager) getSystemService(Context.AUDIO_SERVICE);\n");
                code.append(indent).append("int ").append(vol).append(" = ").append(am)
                        .append(".getStreamVolume(AudioManager.STREAM_MUSIC);\n");
                break;
            }
        }
    }

    static void generateFieldAssignment(StringBuilder code, String indent, List<String> fields) {
        if (fields.isEmpty()) return;
        String f = fields.get(random.nextInt(fields.size()));
        // 所有字段类型为 String，仅赋 String 值
        code.append(indent).append(f).append(" = \"").append(generateBigValue().substring(0, 15)).append("\";\n");
    }

    static String randomFieldType() {
        return "String";   // 统一 String 类型，避免 int/boolean/double 等字段被赋 String 值导致类型不匹配
    }

    static String randomDefaultValue(String type) {
        switch (type) {
            case "String": return "\"" + generateBigValue().substring(0, 10) + "\"";
            case "int": case "long": return String.valueOf(random.nextInt(10000));
            case "double": case "float": return String.valueOf(random.nextDouble() * 1000);
            case "boolean": return random.nextBoolean() ? "true" : "false";
            default: return "null";
        }
    }

    // ==================== 方法链生成 ====================

    static void generateMethodChain(StringBuilder code, String className, List<String> fields, String firstMethod, int count) {
        List<String> methodNames = new ArrayList<>();
        methodNames.add(firstMethod);
        String current = firstMethod;

        for (int j = 0; j < count; j++) {
            String next = generateMethodName();
            methodNames.add(next);
            String vn = generateVarName();

            // 随机决定返回类型和访问修饰符
            String returnType = random.nextInt(4) == 0 ? "String" : (random.nextInt(4) == 0 ? "int" : "void");
            String access = random.nextInt(3) == 0 ? "public" : (random.nextInt(3) == 0 ? "protected" : "private");

            code.append(randomComment());
            code.append("    ").append(access).append(" ").append(returnType).append(" ").append(current).append("() {\n");

            int opType = random.nextInt(7);
            switch (opType) {
                case 0:
                    code.append("        String ").append(vn).append(" = \"")
                            .append(generateBigValue().substring(0, 30)).append("\";\n");
                    code.append("        ").append(vn).append(" = ").append(vn).append(".substring(")
                            .append(random.nextInt(5)).append(");\n");
                    code.append("        ").append(vn).append(" = ").append(vn).append(".to")
                            .append(random.nextBoolean() ? "UpperCase()" : "LowerCase()").append(";\n");
                    break;
                case 1: {
                String pwVar = generateVarName();
                code.append("        int ").append(vn).append(" = ").append(random.nextInt(10000)).append(";\n");
                code.append("        double ").append(generateVarName()).append(" = Math.sqrt(").append(vn).append(");\n");
                code.append("        double ").append(pwVar).append(" = Math.pow(").append(vn).append(", 2);\n");
                break;
            }
                case 2:
                    code.append("        long ").append(vn).append(" = System.currentTimeMillis();\n");
                    code.append("        Date ").append(generateVarName()).append(" = new Date(").append(vn).append(");\n");
                    break;
                case 3:
                    code.append("        List<String> ").append(vn).append(" = new ArrayList<>();\n");
                    int sz = random.nextInt(5) + 2;
                    for (int k = 0; k < sz; k++) {
                        code.append("        ").append(vn).append(".add(\"").append(generateBigValue().substring(0, 8)).append("\");\n");
                    }
                    break;
                case 4:
                    code.append("        Map<String, Object> ").append(vn).append(" = new HashMap<>();\n");
                    code.append("        ").append(vn).append(".put(\"").append(randomName(4,8,false,false))
                            .append("\", ").append(random.nextInt(1000)).append(");\n");
                    break;
                case 5:
                    if (!fields.isEmpty()) {
                        code.append("        ").append(fields.get(random.nextInt(fields.size())))
                                .append(" = \"").append(generateBigValue().substring(0, 12)).append("\";\n");
                    }
                    break;
                case 6:
                    code.append("        System.out.println(\"").append(generateBigValue().substring(0, 20)).append("\");\n");
                    break;
            }

            // next()必须在return之前调用（避免unreachable code）
            if (j < count - 1) {
                code.append("        ").append(next).append("();\n");
            }

            if (returnType.equals("String")) {
                code.append("        return \"").append(generateBigValue().substring(0, 12)).append("\";\n");
            } else if (returnType.equals("int")) {
                code.append("        return ").append(random.nextInt(1000)).append(";\n");
            }

            code.append("    }\n\n");
            current = next;
        }
    }

    static String shortClassName(String fullClassName) {
        int idx = fullClassName.lastIndexOf('.');
        return idx >= 0 ? fullClassName.substring(idx + 1) : fullClassName;
    }

    // ==================== Fragment 生成 ====================

    static void generateFragment(String pkgPath, String className, String subpkg) throws IOException {
        String baseClass = fragmentBases[random.nextInt(fragmentBases.length)];
        // 生成与Fragment匹配的layout文件
        String fragLayoutName = "lyt_" + className.toLowerCase() + "_" + random.nextInt(1000);
        generateLayout(fragLayoutName, subpkg);

        StringBuilder code = new StringBuilder();
        code.append("package ").append(packageBase).append(".").append(subpkg).append(";\n\n");
        code.append(generateImports("FRAG", subpkg, true));
        code.append(randomComment());

        code.append("public class ").append(className).append(" extends ").append(shortClassName(baseClass)).append(" {\n");

        // 成员变量
        List<String> fields = new ArrayList<>();
        int fc = random.nextInt(8) + 2;
        for (int i = 0; i < fc; i++) {
            String fn = generateFieldName();
            fields.add(fn);
            code.append("    private ").append(randomFieldType()).append(" ").append(fn);
            if (random.nextInt(3) == 0) code.append(" = ").append(randomDefaultValue("String"));
            code.append(";\n");
        }

        code.append(randomComment());
        code.append("    @Override\n");
        String fragInflater = generateVarName();
        String fragContainer = generateVarName();
        String fragSavedState = generateVarName();
        code.append("    public View onCreateView(LayoutInflater ").append(fragInflater)
                .append(", ViewGroup ").append(fragContainer).append(", Bundle ").append(fragSavedState).append(") {\n");
        String fragView = generateVarName();
        code.append("        View ").append(fragView).append(" = ").append(fragInflater)
                .append(".inflate(R.layout.").append(fragLayoutName).append(", ").append(fragContainer).append(", false);\n");
        String fragEntryMethod = generateMethodName();
        code.append("        ").append(fragEntryMethod).append("();\n");
        code.append("        return ").append(fragView).append(";\n");
        code.append("    }\n");

        generateMethodChain(code, className, fields, fragEntryMethod, random.nextInt(4) + 1);
        code.append("}\n");

        File javaFile = new File(pkgPath + "/" + className + ".java");
        writeStringToFile(javaFile, code.toString());
    }

    // ==================== Service 生成 ====================

    static void generateService(String pkgPath, String className, String subpkg) throws IOException {
        StringBuilder code = new StringBuilder();
        code.append("package ").append(packageBase).append(".").append(subpkg).append(";\n\n");
        code.append(generateImports("SVC", subpkg, false));
        code.append(randomComment());

        code.append("public class ").append(className).append(" extends Service {\n");

        List<String> fields = new ArrayList<>();
        int fc = random.nextInt(5) + 1;
        for (int i = 0; i < fc; i++) {
            String fn = generateFieldName();
            fields.add(fn);
            code.append("    private ").append(randomFieldType()).append(" ").append(fn).append(";\n");
        }

        code.append("    @Override\n");
        code.append("    public IBinder onBind(Intent ").append(generateVarName()).append(") {\n");
        String svcEntryMethod = generateMethodName();
        code.append("        ").append(svcEntryMethod).append("();\n");
        code.append("        return null;\n");
        code.append("    }\n\n");

        code.append("    @Override\n");
        code.append("    public int onStartCommand(Intent ").append(generateVarName()).append(", int ").append(generateVarName())
                .append(", int ").append(generateVarName()).append(") {\n");
        generateRandomOperations(code, "        ", className, fields, "SVC");
        code.append("        return START_STICKY;\n");
        code.append("    }\n");

        generateMethodChain(code, className, fields, svcEntryMethod, random.nextInt(3) + 1);
        code.append("}\n");

        File javaFile = new File(pkgPath + "/" + className + ".java");
        writeStringToFile(javaFile, code.toString());
        manifestEntries.add("        <service android:name=\"" + packageBase + "." + subpkg + "." + className + "\" android:exported=\"false\"/>\n");
    }

    // ==================== BroadcastReceiver 生成 ====================

    static void generateReceiver(String pkgPath, String className, String subpkg) throws IOException {
        StringBuilder code = new StringBuilder();
        code.append("package ").append(packageBase).append(".").append(subpkg).append(";\n\n");
        code.append(generateImports("RECV", subpkg, false));
        code.append(randomComment());

        code.append("public class ").append(className).append(" extends BroadcastReceiver {\n");

        List<String> fields = new ArrayList<>();
        int fc = random.nextInt(5) + 1;
        for (int i = 0; i < fc; i++) {
            String fn = generateFieldName();
            fields.add(fn);
            code.append("    private ").append(randomFieldType()).append(" ").append(fn);
            if (random.nextInt(3) == 0) code.append(" = \"").append(generateBigValue().substring(0, 10)).append("\"");
            code.append(";\n");
        }

        code.append("    @Override\n");
        code.append("    public void onReceive(Context ").append(generateVarName()).append(", Intent ").append(generateVarName()).append(") {\n");
        generateRandomOperations(code, "        ", className, fields, "RECV");
        code.append("    }\n");

        generateMethodChain(code, className, fields, generateMethodName(), random.nextInt(3) + 1);
        code.append("}\n");

        File javaFile = new File(pkgPath + "/" + className + ".java");
        writeStringToFile(javaFile, code.toString());
        manifestEntries.add("        <receiver android:name=\"" + packageBase + "." + subpkg + "." + className + "\" android:exported=\"false\"/>\n");
    }

    // ==================== ContentProvider 生成 ====================

    static void generateProvider(String pkgPath, String className, String subpkg) throws IOException {
        StringBuilder code = new StringBuilder();
        code.append("package ").append(packageBase).append(".").append(subpkg).append(";\n\n");
        code.append(generateImports("PROV", subpkg, false));
        code.append(randomComment());

        String authority = packageBase + "." + subpkg + "." + className.toLowerCase();
        code.append("public class ").append(className).append(" extends ContentProvider {\n");

        List<String> fields = new ArrayList<>();
        int fc = random.nextInt(4) + 1;
        for (int i = 0; i < fc; i++) {
            String fn = generateFieldName();
            fields.add(fn);
            code.append("    private ").append(randomFieldType()).append(" ").append(fn).append(";\n");
        }

        code.append("    @Override\n");
        code.append("    public boolean onCreate() {\n");
        String provEntryMethod = generateMethodName();
        code.append("        ").append(provEntryMethod).append("();\n");
        code.append("        return true;\n");
        code.append("    }\n\n");

        code.append("    @Override\n");
        code.append("    public Cursor query(Uri ").append(generateVarName()).append(", String[] ").append(generateVarName())
                .append(", String ").append(generateVarName()).append(", String[] ").append(generateVarName())
                .append(", String ").append(generateVarName()).append(") {\n");
        generateRandomOperations(code, "        ", className, fields, "PROV");
        code.append("        return null;\n");
        code.append("    }\n\n");

        code.append("    @Override\n");
        code.append("    public String getType(Uri ").append(generateVarName()).append(") {\n");
        code.append("        return \"vnd.android.cursor.item/" + generateClassName(1).toLowerCase() + "\";\n");
        code.append("    }\n\n");

        code.append("    @Override\n");
        code.append("    public Uri insert(Uri ").append(generateVarName()).append(", ContentValues ").append(generateVarName()).append(") {\n");
        code.append("        return null;\n");
        code.append("    }\n\n");

        code.append("    @Override\n");
        code.append("    public int delete(Uri ").append(generateVarName()).append(", String ").append(generateVarName())
                .append(", String[] ").append(generateVarName()).append(") { return 0; }\n\n");

        code.append("    @Override\n");
        code.append("    public int update(Uri ").append(generateVarName()).append(", ContentValues ").append(generateVarName())
                .append(", String ").append(generateVarName()).append(", String[] ").append(generateVarName()).append(") { return 0; }\n");

        generateMethodChain(code, className, fields, provEntryMethod, random.nextInt(3) + 1);
        code.append("}\n");

        File javaFile = new File(pkgPath + "/" + className + ".java");
        writeStringToFile(javaFile, code.toString());
        manifestEntries.add("        <provider android:name=\"" + packageBase + "." + subpkg + "." + className
                + "\" android:authorities=\"" + authority + "\" android:exported=\"false\"/>\n");
    }

    // ==================== 资源文件生成 ====================

    static void generateStringsFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n");
        int i = 0;
        for (String name : generatedStringNames) {
            sb.append("    <string name=\"").append(name).append("\">").append(generateBigValue()).append("</string>\n");
        }
        sb.append("</resources>\n");
        File f = new File(packageBase + "/res/values/strings.xml");
        writeStringToFile(f, sb.toString());
    }

    static void generateColorsFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n");
        int count = random.nextInt(30) + 10;
        for (int i = 0; i < count; i++) {
            String name = "color_" + randomName(4, 12, false, true);
            if (generatedColorNames.add(name)) {
                sb.append("    <color name=\"").append(name).append("\">").append(generateColorHex()).append("</color>\n");
            }
        }
        sb.append("</resources>\n");
        File f = new File(packageBase + "/res/values/colors.xml");
        writeStringToFile(f, sb.toString());
    }

    static void generateDimensFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n");
        int count = random.nextInt(20) + 10;
        for (int i = 0; i < count; i++) {
            String name = "dimen_" + randomName(3, 10, false, true);
            sb.append("    <dimen name=\"").append(name).append("\">").append(random.nextInt(200) + 1).append("dp</dimen>\n");
        }
        sb.append("</resources>\n");
        File f = new File(packageBase + "/res/values/dimens.xml");
        writeStringToFile(f, sb.toString());
    }

    static void generateStylesFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n<resources>\n");
        int count = random.nextInt(15) + 5;
        for (int i = 0; i < count; i++) {
            String name = capitalize(generateClassName(0).replace("Activity",""));
            String parent = random.nextInt(2) == 0 ? "Theme.AppCompat.Light" : "Theme.AppCompat";
            sb.append("    <style name=\"").append(name).append("Style\" parent=\"").append(parent).append("\">\n");
            int itemCount = random.nextInt(5) + 2;
            for (int j = 0; j < itemCount; j++) {
                // 属性 → 值类型映射：每种属性使用正确的值格式
                String[] attrs = {"android:textColor", "android:textSize", "android:background", "android:padding", "android:layout_margin"};
                String attr = attrs[random.nextInt(attrs.length)];
                String val;
                if (attr.equals("android:textColor")) {
                    val = generateColorHex();
                } else if (attr.equals("android:textSize")) {
                    val = (random.nextInt(20) + 10) + "sp";
                } else if (attr.equals("android:background")) {
                    // background 必须是颜色值 或 @drawable/@color 引用，不能是 dp
                    if (generatedColorNames.isEmpty()) {
                        val = generateColorHex();
                    } else {
                        val = random.nextInt(2) == 0 ? generateColorHex() : ("@color/" + generatedColorNames.toArray(new String[0])[random.nextInt(generatedColorNames.size())]);
                    }
                } else {
                    // padding, layout_margin 用 dp
                    val = (random.nextInt(32) + 1) + "dp";
                }
                sb.append("        <item name=\"").append(attr).append("\">").append(val).append("</item>\n");
            }
            sb.append("    </style>\n");
        }
        sb.append("</resources>\n");
        File f = new File(packageBase + "/res/values/styles.xml");
        writeStringToFile(f, sb.toString());
    }

    // ==================== Manifest 生成 ====================

    static void generateManifest() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"utf-8\"?>\n");
        sb.append("<manifest xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
        sb.append("    package=\"").append(packageBase).append("\">\n\n");
        sb.append("    <application>\n");
        for (String entry : manifestEntries) {
            sb.append(entry);
        }
        sb.append("    </application>\n");
        sb.append("</manifest>\n");
        File f = new File(packageBase + "/AndroidManifest.xml");
        writeStringToFile(f, sb.toString());
    }

    static void generateProguardKeepFile() throws IOException {
        StringBuilder sb = new StringBuilder();
        sb.append("# Auto-generated keep rules\n");
        sb.append("-keep class ").append(packageBase).append(".** { *; }\n");
        sb.append("-keepclassmembers class ").append(packageBase).append(".** { *; }\n");
        File f = new File(packageBase + "/proguard-rules-generated.pro");
        writeStringToFile(f, sb.toString());
    }

    // ==================== Drawable 生成 ====================

    static void generateDrawable(String drawableName) throws IOException {
        int style = random.nextInt(5);
        String content;
        switch (style) {
            case 0: content = generateVectorDrawable(); break;
            case 1: content = generateShapeDrawable(); break;
            case 2: content = generateLayerListDrawable(); break;
            case 3: content = generateSelectorDrawable(); break;
            default: content = generateVectorDrawable(); break;
        }
        File df = new File(packageBase + "/res/drawable/" + drawableName + ".xml");
        writeStringToFile(df, content);
    }

    static String generateVectorDrawable() {
        StringBuilder sb = new StringBuilder();
        sb.append("<vector xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
        sb.append("    android:width=\"").append(random.nextInt(100) + 20).append("dp\"\n");
        sb.append("    android:height=\"").append(random.nextInt(100) + 20).append("dp\"\n");
        sb.append("    android:viewportWidth=\"").append(random.nextInt(100) + 20).append("\"\n");
        sb.append("    android:viewportHeight=\"").append(random.nextInt(100) + 20).append("\">\n");
        int pathCount = random.nextInt(4) + 1;
        for (int i = 0; i < pathCount; i++) {
            sb.append("    <path\n");
            sb.append("        android:fillColor=\"").append(generateColorHex()).append("\"\n");
            sb.append("        android:pathData=\"M");
            int pts = random.nextInt(40) + 5;
            for (int j = 0; j < pts; j++) {
                sb.append(random.nextInt(100));
                if (j < pts - 1) sb.append(",");
            }
            sb.append("z\" />\n");
        }
        sb.append("</vector>\n");
        return sb.toString();
    }

    static String generateShapeDrawable() {
        int shape = random.nextInt(4);
        String[] shapes = {"rectangle", "oval", "line", "ring"};
        StringBuilder sb = new StringBuilder();
        sb.append("<shape xmlns:android=\"http://schemas.android.com/apk/res/android\"\n");
        sb.append("    android:shape=\"").append(shapes[shape]).append("\">\n");
        if (shape == 0) {
            if (random.nextBoolean()) {
                sb.append("    <corners android:radius=\"").append(random.nextInt(20) + 2).append("dp\" />\n");
            }
        }
        sb.append("    <solid android:color=\"").append(generateColorHex()).append("\" />\n");
        if (random.nextBoolean()) {
            sb.append("    <stroke android:width=\"").append(random.nextInt(4) + 1).append("dp\" android:color=\"").append(generateColorHex()).append("\" />\n");
        }
        sb.append("</shape>\n");
        return sb.toString();
    }

    static String generateLayerListDrawable() {
        StringBuilder sb = new StringBuilder();
        sb.append("<layer-list xmlns:android=\"http://schemas.android.com/apk/res/android\">\n");
        int layers = random.nextInt(4) + 2;
        for (int i = 0; i < layers; i++) {
            sb.append("    <item>\n");
            sb.append("        <shape android:shape=\"").append(random.nextInt(2) == 0 ? "rectangle" : "oval").append("\">\n");
            sb.append("            <solid android:color=\"").append(generateColorHex()).append("\" />\n");
            sb.append("            <size android:width=\"").append(random.nextInt(50) + 20).append("dp\" android:height=\"").append(random.nextInt(50) + 20).append("dp\" />\n");
            sb.append("        </shape>\n");
            sb.append("    </item>\n");
        }
        sb.append("</layer-list>\n");
        return sb.toString();
    }

    static String generateSelectorDrawable() {
        StringBuilder sb = new StringBuilder();
        sb.append("<selector xmlns:android=\"http://schemas.android.com/apk/res/android\">\n");
        sb.append("    <item android:state_pressed=\"true\">\n");
        sb.append("        <shape android:shape=\"rectangle\">\n");
        sb.append("            <solid android:color=\"").append(generateColorHex()).append("\" />\n");
        sb.append("            <corners android:radius=\"").append(random.nextInt(10) + 2).append("dp\" />\n");
        sb.append("        </shape>\n");
        sb.append("    </item>\n");
        sb.append("    <item>\n");
        sb.append("        <shape android:shape=\"rectangle\">\n");
        sb.append("            <solid android:color=\"").append(generateColorHex()).append("\" />\n");
        sb.append("            <corners android:radius=\"").append(random.nextInt(10) + 2).append("dp\" />\n");
        sb.append("        </shape>\n");
        sb.append("    </item>\n");
        sb.append("</selector>\n");
        return sb.toString();
    }

    // ==================== 工具方法 ====================

    static void writeStringToFile(File file, String data) throws IOException {
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        FileWriter writer = null;
        try {
            writer = new FileWriter(file);
            writer.write(data);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    static String repeat(String s, int count) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) sb.append(s);
        return sb.toString();
    }
}