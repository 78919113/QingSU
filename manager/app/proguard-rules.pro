# Protobuf
-shrinkunusedprotofields

# Commons-compress
-dontwarn com.github.luben.zstd.**

# mochi 主题：mochi 0.7.0 是按 material-color-utilities 4.1.1 编译的，
# 它的配色生成函数引用了 com.materialkolor.scheme.DynamicScheme，
# 但项目用的是 6.1.0，6.0 大改版时这个类搬到了
# com.materialkolor.dynamiccolor 包，旧包名里已经没有它了，R8 会报缺失类。
# 不能把依赖钉回 4.1.1：咱们自己的主题代码（ThemeExt 等）用的正是 6.1.0
# 的 dynamiccolor.DynamicScheme，降级会把自家代码编译搞坏。
# 好在 MochiIosTheme 走的 iosColorScheme 是直接用 iOS 系统色构造配色，
# 根本不走那条生成路径，这个类运行时不会被用到，所以让 R8 忽略它即可。
-dontwarn com.materialkolor.scheme.DynamicScheme
-dontwarn com.materialkolor.scheme.DynamicScheme$*
