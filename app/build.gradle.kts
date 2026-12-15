plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.ksp)
    alias(libs.plugins.baselineprofile)
}

val ksPath: String? = System.getenv("KEYSTORE_PATH") 
    ?: project.findProperty("KEYSTORE_PATH")?.toString()
val ksPass: String? = System.getenv("KEYSTORE_PASSWORD") 
    ?: project.findProperty("KEYSTORE_PASSWORD")?.toString()
val kAlias: String? = System.getenv("KEY_ALIAS") 
    ?: project.findProperty("KEY_ALIAS")?.toString()
val kPass: String? = System.getenv("KEY_PASSWORD") 
    ?: project.findProperty("KEY_PASSWORD")?.toString()

val isSigningReady = !ksPath.isNullOrBlank() && !ksPass.isNullOrBlank() 
    && !kAlias.isNullOrBlank() && !kPass.isNullOrBlank()

val githubToken: String = project.findProperty("GITHUB_TOKEN")?.toString() ?: ""
val compileSdkApi = providers.gradleProperty("animetrack.compileSdk").get()

android {
    namespace = "com.aiexile.animetrack"
    compileSdk {
        version = release(compileSdkApi.substringBefore('.').toInt()) {
            minorApiLevel = compileSdkApi.substringAfter('.', "0").toInt()
        }
    }

    defaultConfig {
        applicationId = "com.aiexile.animetrack"
        minSdk = 26
        targetSdk = 34
        versionCode = 49
        versionName = "v1.1.1-preview"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "GITHUB_TOKEN", "\"$githubToken\"")
        // 采集变体专用：跳过首启/隐私弹窗并自动准备测试数据，正式包始终为 false。
        buildConfigField("boolean", "BENCHMARK_MODE", "false")

        manifestPlaceholders["JPUSH_PKGNAME"] = applicationId!!
        manifestPlaceholders["JPUSH_APPKEY"] = "b9ce1be738b374cd17feed0c"
        manifestPlaceholders["JPUSH_CHANNEL"] = "developer-default"
        // 采集变体置 false：推送进程会被厂商通道自动拉起，导致 Profile 采集等待进程退出时永久阻塞。
        manifestPlaceholders["JPUSH_ENABLED"] = "true"
        manifestPlaceholders["MEIZU_APPKEY"] = ""
        manifestPlaceholders["MEIZU_APPID"] = ""
        manifestPlaceholders["OPPO_APPKEY"] = ""
        manifestPlaceholders["OPPO_APPID"] = ""
        manifestPlaceholders["OPPO_APPSECRET"] = ""
        manifestPlaceholders["VIVO_APPKEY"] = ""
        manifestPlaceholders["VIVO_APPID"] = ""
        manifestPlaceholders["HONOR_APPID"] = ""
        manifestPlaceholders["NIO_APPID"] = ""
    }

    signingConfigs {
        if (isSigningReady) {
            create("release") {
                storeFile = project.rootProject.file(ksPath!!)
                storePassword = ksPass
                keyAlias = kAlias
                keyPassword = kPass
            }
        }
    }

    buildTypes {
        // debug 包名加 .debug 后缀：与正式版共存于同一设备，避免 Android Studio 运行时
        // 覆盖安装/卸载正式版导致数据丢失（Room/DataStore 均按包名隔离，互不影响）
        getByName("debug") {
            // 真机首启检查不用清除日常调试包的数据，保留真实隐私弹窗和空库。
            val startupCheck = providers.gradleProperty("animetrack.startupCheck").orNull == "true"
            applicationIdSuffix = if (startupCheck) ".startupcheck" else ".debug"
            versionNameSuffix = "-debug"
            // 极光 AAR（jcore/push-internal）用 JPUSH_PKGNAME 生成 signature 级权限与 provider
            // authority；defaultConfig 赋的值不含 debug 后缀，会与正式版同名冲突（签名不同），
            // 触发"存在不兼容，无法同时安装"。此处让 placeholder 跟随 debug 包名。
            manifestPlaceholders["JPUSH_PKGNAME"] = defaultConfig.applicationId + applicationIdSuffix
        }
        getByName("release") {
            // 故障对照使用 -Panimetrack.r8=false，默认正式包与测量包均启用 R8。
            isMinifyEnabled = providers.gradleProperty("animetrack.r8").orNull?.toBooleanStrict() ?: true
            isShrinkResources = isMinifyEnabled
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // 不再回落 debug 签名，避免把 debug 签名混进同包名的正式产物
            if (isSigningReady) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
        create("benchmark") {
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
            proguardFiles("benchmark-rules.pro")
        }
    }
    compileOptions {
        // jsoup 在 Android 上需要带 NIO 的 Java 标准库 desugaring。
        isCoreLibraryDesugaringEnabled = true
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    sourceSets.getByName("androidTest").assets.directories.add("schemas")

    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    // ABI 分包：assembleRelease 时同时产出 arm64-v8a / armeabi-v7a 单架构包与 universal 全包含包
    // （替代原 ndk.abiFilters：abiFilters 会限制所有产物的 ABI，与 splits 冲突）
    splits {
        abi {
            isEnable = true
            reset()
            include("armeabi-v7a", "arm64-v8a")
            isUniversalApk = true
        }
    }
}

// Profile 插件会另外生成 benchmarkRelease / nonMinifiedRelease；不能只隔离手写的
// benchmark，否则 generateReleaseBaselineProfile 仍可能安装与正式版同名的采集 APK。
androidComponents {
    // 手写 benchmark 可单独验证真实首启流程，插件的性能采集包始终维持隔离。
    val smokeTest = providers.gradleProperty("animetrack.r8Smoke").orNull?.toBooleanStrict() ?: false
    finalizeDsl { extension ->
        extension.buildTypes.matching {
            it.name.startsWith("benchmark") || it.name.startsWith("nonMinified")
        }.configureEach {
            val smoke = smokeTest && name == "benchmark"
            applicationIdSuffix = if (smoke) ".r8check" else ".benchmark"
            versionNameSuffix = "-benchmark"
            signingConfig = extension.signingConfigs.getByName("debug")
            manifestPlaceholders["JPUSH_PKGNAME"] = extension.defaultConfig.applicationId + applicationIdSuffix
            manifestPlaceholders["JPUSH_ENABLED"] = smoke.toString()
            // 仅采集包：跳过首启/隐私流程、预置测试数据，避免 UIAutomation 依赖系统弹窗。
            buildConfigField("boolean", "BENCHMARK_MODE", (!smoke).toString())
        }
    }
}

// Room 迁移 schema 基线：开启 exportSchema 后把每个版本的建表结构导出到这里，
// 后续补迁移测试时作为对比基准（当前版本 28）。
ksp {
    arg("room.schemaLocation", "${projectDir}/schemas")
}

dependencies {
    coreLibraryDesugaring(libs.desugar.jdk.libs.nio)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material3.windowsizeclass)
    implementation(libs.compose.ratingbar)
    implementation(libs.compose.pickers)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    implementation("androidx.compose.animation:animation")
    implementation(libs.coil.compose)
    implementation(libs.graphics.shapes)
    implementation(libs.haze)
    implementation(libs.backdrop)
    implementation(libs.kyant.shapes)
    implementation(libs.liquify)
    // LazyGrid 拖拽排序（主界面手动排序模式）
    implementation(libs.reorderable)
    // 桌面组件：Glance 提供 Compose 风格的 AppWidget DSL（系统由 RemoteViews 渲染）。
    // 项目无任何现成组件实现，传统 RemoteViews 会与 Compose 单栈割裂，故引入该依赖。
    implementation(libs.androidx.glance.appwidget)
    // ProfileInstaller：安装时将打包的 baseline-prof.txt 写入系统，触发热路径 AOT 预编译。
    implementation(libs.androidx.profileinstaller)
    
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.protobuf.java)
    
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    implementation(libs.room.paging)
    implementation(libs.androidx.paging.compose)
    ksp(libs.room.compiler)
    
    implementation(libs.datastore.preferences)
    implementation(libs.material)
    implementation(libs.sardine) {
        // Sardine 传递依赖 xpp3 / kxml2，其内部打包的 org.xmlpull.v1.XmlPullParser
        // 与 Android 平台库 android.content.res.XmlResourceParser（实现该接口）冲突，
        // 导致 R8 报 "Library class implements program class" 错误。
        // Android SDK 已自带 org.xmlpull.v1 实现，故排除这两个传递依赖。
        exclude(group = "xpp3", module = "xpp3")
        exclude(group = "net.sf.kxml", module = "kxml2")
        exclude(group = "xmlpull", module = "xmlpull")
    }
    implementation(libs.splashscreen)
    implementation(libs.zxing.core)
    implementation(libs.work.runtime.ktx)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation(libs.media3.datasource.okhttp)
    implementation(libs.media3.exoplayer.hls)
    implementation(libs.media3.exoplayer.dash)
    implementation(libs.media3.session)
    // libass 特效字幕引擎（native 渲染，绕开 Java 堆限制；ass-media 为其 media3 桥接库）
    implementation(libs.ass.media)
    // 设置搜索：中文转拼音，支持拼音全拼/首字母模糊匹配
    // （Maven Central 上的 pinyin4j，无传递依赖；TinyPinyin 在 JitPack 上构建已失效不可用）
    implementation(libs.pinyin4j)
    // 网页数据源：把站点 HTML 解析为 W3C DOM，供 Kazumi 兼容的 XPath 规则提取条目与剧集
    implementation(libs.jsoup)
    implementation(libs.kotlin.anitomy)
    // xCrash：崩溃捕获（Java + Native + ANR），tombstone 落盘后下次启动静默上报自建服务器
    implementation(libs.xcrash.android.lib)
    implementation(project(":jiguang"))
    implementation(files("../jiguang/libs/jcore-android-5.5.0.aar"))
    implementation(files("../jiguang/libs/com.heytap.msp_V3.9.8.aar"))
    implementation(files("../jiguang/libs/HiPushSDK-10.0.13.305.aar"))
    implementation(files("../jiguang/libs/push-internal-5.0.5.aar"))
    
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
    // baselineProfile 依赖：让 :baselineprofile 模块产出的 profile 被本模块消费。
    baselineProfile(project(":baselineprofile"))
}
