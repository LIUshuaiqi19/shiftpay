plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.shuaiqi.shiftpay"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.shuaiqi.shiftpay"
        minSdk = 26
        targetSdk = 34
        versionCode = 133
        versionName = "3.22read"
    }

    signingConfigs {
        // 复用 debug 那把 keystore（AGP 默认生成在同一位置）：
        // 和现在的 debug 包同一个签名，release 也能直接覆盖安装，数据不丢
        create("release") {
            storeFile = file("${System.getProperty("user.home")}/.config/.android/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            // R8：主要是把 material-icons-extended 里没用到的上千个矢量图标裁掉，
            // 顺带内联、去反射；我们的类都 keep 住，崩溃堆栈还是可读的类名 + 行号
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
}

dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.4")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    testImplementation("junit:junit:4.13.2")
}
