# 自己的代码全留：包体的大头是没用到的图标，不是这几千行业务代码，
# keep 住以后崩溃堆栈还是「类名 + 行号」，真机排障才有意义
-keep class com.shuaiqi.shiftpay.** { *; }
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Compose / Kotlin 运行时由 AGP 与自带规则处理，这里不重复声明
-dontwarn org.jetbrains.annotations.**
