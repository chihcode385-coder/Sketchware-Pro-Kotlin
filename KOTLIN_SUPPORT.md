# دعم Kotlin في Sketchware Pro

تمت إضافة دعم اختيار اللغة البرمجية (Java / Kotlin) عند إنشاء مشروع أندرويد، مع دمج
**قالب Kotlin جديد** يحل محل قالب Java الأساسي للـ framework.

## التغييرات

### 1. واجهة Project Manager (إنشاء المشروع)
- **`app/src/main/res/layout/myproject_setting.xml`**
  - أضيف `Spinner` (`spinner_language`) تحت حقل **Project Name**، مغلف بـ
    `TextInputLayout` (`til_language`) ليطابق تصميم حقول الإدخال المجاورة، مع أيقونة
    `ic_mtrl_language`.
- **`app/src/main/res/values/strings.xml`**
  - أضيف النصوص: `myprojects_settings_hint_select_language`،
    `myprojects_settings_language_java`، `myprojects_settings_language_kotlin`.

### 2. حفظ/استعادة اللغة
- **`MyProjectSettingActivity.java`**
  - تهيئة الـ Spinner بخيارَي Java/Kotlin، وتخزين القيمة الحالية في `projectLanguage`.
  - عند **إنشاء** مشروع: يُكتب `my_sc_language` في بيانات المشروع.
  - عند **تعديل** مشروع موجود: يُستعاد الاختيار من `my_sc_language`.
- **`lC.java`**
  - أُضيف المفتاح `my_sc_language` ليكون ضمن القيم اللي بتتحفظ عند تحديث بيانات المشروع.

### 3. القالب الجديد (Kotlin framework template)
- **`app/src/main/assets/debug/DebugActivity.kt`**
- **`app/src/main/assets/debug/SketchApplication.kt`**
- **`app/src/main/assets/debug/SketchLogger.kt`**

نسخ Kotlin من قوالب الـ debug الأساسية. بتولَّد بدل النسخ الـ Java عند اختيار Kotlin،
مع الحفاظ على نفس السلوك (معالجة الأخطاء، مثبّت الـ exception handler، الـ logcat).

### 4. توليد الكود (codegen)
- **`yq.java`** (ProjectMetadata)
  - يُقرأ `my_sc_language` من بيانات المشروع → حقل جديد `isKotlinEnabled`.
  - `generateDebugFiles` يتفرع إلى **`generateKotlinDebugFiles`** عند Kotlin، واللي بيولّد
    ملفات `.kt` (مع تطبيق تعديلات multidex / logcat / DynamicColors / custom Application
    class بنسخ منطقية مخصصة لـ Kotlin).
  - طريقة كتابة ملفات المشروع تدعم الآن امتداد `.kt`.
- **`jq.java`**
  - أُضيف حقل `isKotlinEnabled` لحامل معلومات المشروع.

### 4.5 صفحة Show source code تعرض Kotlin
- **`yq.java`** — أُضيف طريقة **`addKotlinDebugFilesToSrcCodeBeans`**، وبيُستدعى في
  `a(hC, eC, BuiltInLibraryManager)` **فقط في وضع `SOURCE_CODE_VIEWING`** (يعني صفحة عرض
  الكود). بقتطف ملفات `DebugActivity.kt` و`SketchApplication.kt` (و`SketchLogger.kt` لو logging
  مفعل) من مجلد الـ sources بتاع المشروع وتدخلها في قائمة الملفات، فبتظهر كوتلن في
  صفحة **Show source code** عند اختيار Kotlin.
- التعطيل بيكون بشرط `exportingType == SOURCE_CODE_VIEWING` عشان طريق الـ build الحقيقي
  (اللي بيكتب الملفات) مايتحرّش، و الملفات أصلاً بيتكتّبوا بواسطة `generateKotlinDebugFiles`.

### 5. Gradle
- **`Lx.java`**
  - `getBuildGradleString`: عند Kotlin يُضيف `id 'kotlin-android'`، وكتلة
    `compileOptions`/`kotlinOptions` (jvmTarget 17)، و`implementation
    'org.jetbrains.kotlin:kotlin-stdlib:2.3.21'`.
  - `c(...)` (build.gradle العلوي): أُضيف overload بيضيف classpath
    `kotlin-gradle-plugin:2.3.21` عند Kotlin.
- **`yq.generateGradleFiles`** يمرّر `isKotlinEnabled` لـ `Lx.c`.

## ملاحظات على النطاق
- القالب الجديد يحوّل **ملفات الـ framework الأساسية** (DebugActivity،
  SketchApplication، SketchLogger) إلى Kotlin، وهي القالب اللي بيُنسخ في كل مشروع —
  وده هو «قالب Kotlin مكان جافا الأساسي» المطلوب.
- الـ Activities اللي بيولّدها المستخدم (من مولّد الكود `Jx`) والـ helper utilities
  (FileUtil، SketchwareUtil، RequestNetwork…) لسة بتولَّد كـ Java. المشروع المولَّد بيكون
  **مشروع مختلط Java + Kotlin**، وهو مدعوم بالكامل من Gradle/AGP، والـ Java بيقدر يستدعي
  طرق Kotlin (تم استخدام `@JvmStatic` عشان كده).
- تم التحقق من صحة قوالب Kotlin ومخرجات الـ codegen بالترجمة ب成功 مع stubs لـ Android.

## 6. More Blocks بتولّد كوتلن (Logic > Design > More Block)
الهدف: دالة More Block تتولَّد **بكوتلن** لو المشروع كوتلن، و**جافا** عادي لو مش كوتلن.

### 6.1 سلسلة التوليد
`Jx.addMoreBlockCodes()` → `Lx.getMoreBlockCode(name, spec, logic, isKotlin)`
→ الـ signature بيكون `fun _<name>(...)` (كوتلن) أو `public _<name>(...)` (جافا)
→ الـ body بتتولَّد بواسطة `Fx` من شجرة الـ blocks.

### 6.2 `Fx.java` (توليد الـ body)
- أُضيف حقل `public boolean isKotlin = false` وconstructor خماسي
  `Fx(activityName, buildConfig, eventBlocks, isViewBindingEnabled, isKotlin)`؛
  الـ constructor الثلاثي/أربعي القديم بيمرّر `false` عشان الـ Java يفضل زي ما هو.
- **محول Java→Kotlin** `toKotlinCode(String)` بيتحكّم في الـ expressions/statements:
  - `new X(` → `X(` (الـ constructors).
  - `HashMap<>()` → `HashMap()` (الـ diamond، النوع بيتستنتج).
  - `Object` → `Any` (كوتلن مايعنيش `Object`).
  - `Double.valueOf(x)`/`Double.parseDouble(x)` → `x.toDouble()`.
  - `String.valueOf(x)` → `x.toString()`.
  - `.size()`/`.length()` → `.size`/`.length`.
  - `x++;`/`x--;` → `x += 1`/`x -= 1` (كوتلن مايعنيش `++`).
  - الـ casts `(int)(x)`/`(double)(x)`… → `(x).toInt()`/`(x).toDouble()`.
  - الـ double literals `5d`/`0.5d` → `5.0`/`0.5`.
  - المحول **idempotent**، فبيُطبّق عند `generateBlock` و`getBlockCode` من غير مشكلة.
- **الـ control flow**: `if`/`ifElse`/`while(true)`/`break`/`!`/العمليات متماثلة في كوتلن.
  الـ `repeat` بيتولَّد كـ `for (_repeat in 0 until (n).toInt()) { … }`.
- **8 opcodes هيكلية** بتتولَّد صرّاح بكوتلن (بدل المحول الـ regex اللي مايعرفش الـ
  anonymous classes) — كلها بتتحول لـ `object :`:
  `viewOnClick`، `timerAfter`، `timerEvery`، `firebaseGetChildren`،
  `dialogOkButton`، `dialogCancelButton`، `dialogNeutralButton`،
  `firebasestorageUploadFile`.

### 6.3 `Lx.java` (الـ signature)
- `getMoreBlockCode(name, spec, logic)` (ثلاثي) بيبقى Java زي ما هو (بيمرّر `false`).
- `getMoreBlockCode(name, spec, logic, isKotlin)` (أربعي): لو كوتلن بيعيط
  `getMoreBlockCodeKotlin`.
- `getMoreBlockCodeKotlin` بيُصدر `fun _<name>(_x: Boolean, _y: Double, _z: String, _m: Type) { … }`
  مع تحويل الأنواع (`boolean→Boolean`، `double→Double`، …) وإدراج نوع الإرجاع
  `: Type` للدالة غير الـ void.
- `toKotlinType(String)`: يحوّل الـ primitives لأنواع كوتلن المقابلة.

### 6.4 `Jx.java`
- `addMoreBlockCodes()` بياخد `buildConfig.isKotlinEnabled` ويمرّرها لـ `Fx` (الـ body)
  و`Lx.getMoreBlockCode` (الـ signature).

### 6.5 التحقق
- مخرجات الـ More Block (body بأنواع متعددة من الـ opcodes + signature) اتترجمت بكوتلن
  واتcompile ضد stubs لـ Android/Kotlin بنجاح (exit 0).
- `Fx.java`/`Lx.java`/`Jx.java` متعدّين فحص قواعد Java (javac 21) — مافيها أخطاء نحوية.

### 6.6 التحقق النهائي
الدالة المولَّد كوتلن بتظهر **ضمن Activity مصاغة كوتلن** وتcompile بنجاح (المرحلة
7 أدناه تنفيذها).

## 7. Event Activity بكوتلين

عند اختيار الكوتلن، الـ Activity (`Jx.generateCode`) بيتولد كـ Kotlin بدل Java.

### 7.1 المحول `Lx.toKotlinActivity(String)`
- محول Java→Kotlin شامل للـ Activity، منضمّن في `Lx.java` (طرق static).
- بيتعامل مع:
  - `class X extends Y` → `class X : Y()`، و`super` → `superCls`.
  - إعلانات الـ fields/locals: `private val`/`var`، `lateinit var` للمراجع اللي بلا
    تهيئة، `IntArray`/`DoubleArray`/... للمصفوفات، الـ primitives بلا تهيئة →
    `var x: Int = 0`.
  - signatures: `fun name(params): Ret {`، `override`، الـ params non-null (إلا
    `initialize`/`initializeLogic` اللي params nullable عشان بيتcalled بـ null).
    الـ methods الفاضية `{}` (مثل `beforeTextChanged`/`afterTextChanged` جوه
    listeners) بيتconvert لـ `override fun … {}` كمان.
  - `for` loops (3-جزء → `for (i in start until cond)` / `..=` / `downTo`)،
    `for-each` → `for (x in ...)`.
  - `switch` → `when` (`case X:` → `X ->`، `default:` → `else -> {}`، `break;` محذوف).
  - الفئات المجهولة `new X() {` → `object : X {`.
  - الـ expressions: `.size()`→`.size`، `String.valueOf(x)`→`x.toString()`،
    `Double.parseDouble(x)`→`x.toDouble()`، `++`→`+= 1`، `(int)x`→`(x).toInt()`،
    `new Type(...)`→`Type(...)`، الـ reference casts `(Type) x`→`(x) as Type`.
  - الـ raw generics → `<*>` (بس للأنواع generic فعلاً: AdapterView/List/Map/…).
- خطوط الكوتلن الجاية (More Blocks `fun ...`) بيتسابوا من غير ما يلمسها.

### 7.2 الـ Adapters كملفات منفصلة
- الـ Adapter classes (ListView/RecyclerView/ViewPager) بتنتج `class XAdapter extends
  …` top-level، ففي مشروع كوتلن بيتفصّلوا من الـ Activity ويتكتبوا **ملفات Java
  منفصلة** (`<Activity>_Adapter1.java`…) عشان .kt مايقدر يضمّن فئات Java.
- `Jx` بياخدهم في `adapterFiles` (getter `getAdapterFiles()`) بعد ما بيضيف الـ
  imports اللي محتاجلهم.

### 7.3 التوصيل `Jx.java` + `yq.java`
- `Jx.generateCode`: بعد بناء الكود، لو `buildConfig.isKotlinEnabled` بيطبّق
  `Lx.toKotlinActivity(code)`؛ وإلا بيتركه Java عادي.
- `yq.java`: في مرحلة توليد الـ Activities، لو الكوتلن بيكتب الـ Activity كـ
  `.kt` ويفصل الـ Adapters لـ `SrcCodeBean`s منفصلة `.java`.
- `yq.a(fileName, fileContent)` بيوجّه `.kt` و`.java` للـ java directory.
- `yq.getFileSrc(...)` بيرجع محتوى الـ Activity كـ Kotlin (لصفحة عرض الكود).

### 7.4 التحقق
- المحول اتطبّق على Activity واقعي (fields، `onCreate`، `initializeLogic`،
  listeners، events، `onActivityResult`، if/for) واتcompile بكوتلن ضد stubs
  لـ Android بنجاح (exit 0).

### 7.5 قسم Logic — كل Event الويدجت
- widget events اللي بتتولّد من `Hx` (`generateViewEvents`/`generateComponentEvents`/
  `generateDrawerEvents`/`generateAuthEvents`) و`Lx` (`getEventCode`/
  `getListenerCode`) بيتضيفوا **جوه الـ Activity** (في `Jx`)، فكلّهم بيتحولوا
  لكوتلن مع الـ Activity:
  - view initializers: `final Button _button = _view.findViewById(...)` →
    `val _button: Button = _view.findViewById(...) as Button`
  - listeners: `_button.setOnClickListener(new View.OnClickListener() {…})` →
    `_button.setOnClickListener(object : View.OnClickListener { override fun … })`
  - event methods: `@Override public void onClick(View _v)` → `override fun onClick(_v: View)`
  - lifecycle events: `onStart`/`onBackPressed`/… → `override fun …`
- الـ `@Override` على الـ methods الفاضية `{}` (مثل `beforeTextChanged`/
  `afterTextChanged` جوه TextWatcher) بيتconvert لـ `override fun … {}` كمان.
- التحقق: مجموعة منوّعة من widget events (onClick، TextWatcher، lifecycle) اتحفظت
  كوتلن واتcompile بنجاح (exit 0).
- `Lx.java`/`Jx.java`/`yq.java` متعدّين فحص قواعد Java (javac 21) — مافيها أخطاء
  نحوية.
- التحقق النهائي على جهاز/محاكي قائم (مفيش Android SDK في الـ sandbox).

## 8. Components بكوتلين

الـ Components (المكونات الوظيفية: Firebase، Intent، SharedPreferences، Calendar،
MediaPlayer، Dialog، …) مفيشها ملفات منفصلة — إعلانات الـ variables بتاعتها
(من `Lx.a`) وevents بتاعتها (من `Hx`/`ComponentExtraCode`) بيتضيفوا **جوه
الـ Activity**، فكلّهم بيتحولوا لكوتلن مع الـ Activity.

### 8.1 إعلانات الـ Components (fields)
- الـ fields مثل `private FirebaseAuth _firebaseAuth;` و
  `private OnCompleteListener<AuthResult> _firebaseAuth_create_user_listener;`
  بيتconvert لـ `lateinit var …: <Type>`.
- الـ **raw generic types** (مثل `OnSuccessListener`/`OnProgressListener` اللي
  generic في Firebase) بيتadd ليها `<*>` (فضلت أنواع generic حقيقية في
  `GENERIC_TYPES` فقط).
- الـ collection variables (`Map`/`List`/`Set` المولّدين بـ `new HashMap<>()`/
  `new ArrayList<>()`) بيتconvert لـ **أنواع Mutable** + **factories Kotlin**:
  `private Map<String, Object> _map = new HashMap<>();` →
  `private var _map: MutableMap<String, Any> = mutableMapOf<String, Any>()`
  (لازم Mutable عشان `.put()`/`.add()` تشتغل، و `mutableMapOf()` عشان
  java.util.HashMap() مش بيعرف يستنتج الـ type args لما java.util متimport).

### 8.2 events الـ Components
- listener assignments: `_x_listener = new OnCompleteListener<T>() {…}` →
  `_x_listener = object : OnCompleteListener<T> { override fun … }`.
- كل الـ anonymous listeners وcomponent event methods بيتحولوا زي widget events.

### 8.3 التحقق
- مجموعة Components (FirebaseAuth بـ listeners، FirebaseStorage بـ listeners،
  Intent، Calendar، Map/List، File + listener assignments) اتحولت كوتلن
  واتcompile بنجاح (exit 0).
- المحول محسّن بـ `fixCollectionField` لمعالجة الـ collection initializers.
- `Lx.java`/`Jx.java`/`yq.java` متعدّين فحص قواعد Java (javac 21).

## 9. البلوكات الأساسية بكوتلين

البلوكات الأساسية في سكتشوير (Variable، List، Control، Operation، Math،
File، View) اللي بتتحصل عليها الـ logic (جوه More Blocks وevent logic) بتتولّد
من `Fx.getBlockCode`، والكود Java الناتج بيتمر على `Fx.toKotlinCode` عشان
يتحول لكوتلن.

### 9.1 آلية التحويل
- `Fx.a()` بياخد الكود Java وبيمرره لـ `toKotlinCode` لو `isKotlin`.
- `toKotlinCode` بيتعامل مع: `new X(`→`X(`، `Object`→`Any`،
  `String.valueOf`→`.toString()`، `Double.parseDouble`→`.toDouble()`،
  `.size()`→`.size`، `++`→`+= 1`، double literals `5d`→`5.0`، casts،
  `.doubleValue()`/`.floatValue()` (تم حذفها — غير محتاجة في الكوتلن)،
  `.remove((int)`→`.removeAt((int)`، `.concat(b)`→`+ b`.
- الـ blocks البنائية (Control/View) ليها branches كوتلن مباشرة:
  - `repeat` → `for (_repeatX in 0 until (n).toInt()) { … }`
  - `viewOnClick` → `x.setOnClickListener(object : View.OnClickListener { override fun onClick(_view: View) { … } })`
  - `forever` → `while (true) { … }`، `if`/`ifElse`/`break` بيتتركوا زي ما هم.

### 9.2 الإصلاحات الخاصة بالفئات
- **List**:
  - `mapCreateNew` → `_map = mutableMapOf()` (بدل `new HashMap<>()` عشان inference).
  - `addListMap`/`insertListMap` → `run { val _item: MutableMap<String, Any> = mutableMapOf() … }` (الـ `{…}` البلا val مش valid في الكوتلن).
  - أنواع params للمجموعات في الـ More Block signature: `toKotlinCollectionType`
    بيحول `HashMap<String,Object>`→`MutableMap<String,Any>` و
    `ArrayList<HashMap<String,Object>>`→`ArrayList<MutableMap<String,Any>>`
    (عشان `.put()`/`.add()`/`mutableMapOf()` تشتغل).
- **toKotlinType**: `Object`→`Any` (في signature الإرجاع).

### 9.3 التحقق
- More Block كوتلن بيضمّ عبارات من كل الفئات السبع (Variable، List،
  Control، Operation، Math، File، View) اتحفظت كوتلن واتcompile بنجاح
  (exit 0) ضد stubs.
- كل الاختبارات (Activity، widget events، Components، Blocks) 0 أخطاء —
  مفيش regressions.
- `Fx.java`/`Lx.java`/`Jx.java`/`yq.java`/`Hx.java` متعدّين فحص قواعد Java.
