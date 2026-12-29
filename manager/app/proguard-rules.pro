# Protobuf
-shrinkunusedprotofields

# Commons-compress
-dontwarn com.github.luben.zstd.**

# QingSU v4 component libraries (Mochi / MeowUI / KomoUI).
# These libraries ship their own consumer rules where needed (Mochi and
# MeowUI do; KomoUI ships none and needs none for its own classes).
# The rules below only silence references to classes that are absent from
# the runtime classpath and never loaded by the code paths QingSU uses,
# so R8 does not abort with "Missing class" errors. They intentionally
# do not keep any library classes, to avoid APK bloat.

# Compiled against an older Compose runtime: these internal annotation /
# lambda helper classes were removed or renamed in the Compose runtime
# version QingSU builds with. They are compile-time markers only.
-dontwarn androidx.compose.runtime.internal.ComposableLambda
-dontwarn androidx.compose.runtime.internal.ComposableLambda**
-dontwarn androidx.compose.runtime.internal.FunctionKeyMeta
-dontwarn androidx.compose.runtime.internal.StabilityInferred

# kyant m3color classes are not on the runtime classpath; no code path
# QingSU uses loads them.
-dontwarn com.example.kyant.m3color.**

# KomoUI's Avatar/calendar components reference Coil, Ktor and
# kotlinx-datetime, which QingSU deliberately excludes from the
# dependency graph (see app/build.gradle.kts) and never calls.
-dontwarn coil3.**
-dontwarn io.ktor.**
-dontwarn kotlinx.datetime.**

# JetBrains nullability annotations are compile-time only.
-dontwarn org.jetbrains.annotations.**

# kyant backdrop/capsule are now explicit dependencies (v5 crash fix);
# this stays as a safety net for shapes' references into backdrop.
-dontwarn com.kyant.**

# Refine references java.lang.foreign (Panama) classes that do not exist
# on Android; those code paths are never taken on device (run #60).
-dontwarn java.lang.foreign.**

# MMKV / MethodHandles$Lookup referenced by component libraries, absent
# from the runtime classpath and never loaded by QingSU code paths
# (run #62).
-dontwarn com.tencent.mmkv.**
-dontwarn java.lang.invoke.**

# Exact missing classes from run #64 (wildcard rules above did not cover
# these java.* references in R8).
-dontwarn sun.misc.Unsafe
-dontwarn java.lang.invoke.MethodHandles
-dontwarn java.lang.invoke.MethodHandles$Lookup
-dontwarn java.lang.invoke.VarHandle
-dontwarn java.lang.foreign.Arena
-dontwarn java.lang.foreign.Linker
-dontwarn java.lang.foreign.MemoryLayout
-dontwarn java.lang.foreign.MemorySegment
-dontwarn java.lang.foreign.SegmentAllocator
-dontwarn java.lang.foreign.SymbolLookup
-dontwarn java.lang.foreign.ValueLayout

# Exact missing classes from run #66. These are the material-color-
# utilities 5.x classes Mochi/Meow seed-color generation was compiled
# against; QingSU ships 6.1.0 (via miuix) where they moved/were removed.
# QingSU never calls seed generation anymore (explicit Mochi scheme,
# Meow Miuix branch), so they are referenced but never loaded.
-dontwarn com.materialkolor.palettes.CorePalette
-dontwarn com.materialkolor.palettes.CorePalette$Companion
-dontwarn com.materialkolor.scheme.DynamicScheme
-dontwarn com.materialkolor.scheme.DynamicScheme$Platform
-dontwarn com.materialkolor.scheme.DynamicScheme$Platform$Companion
-dontwarn com.materialkolor.scheme.Variant
-dontwarn top.yukonga.miuix.kmp.blur.RuntimeShaderKt
-dontwarn com.materialkolor.**
-dontwarn top.yukonga.miuix.kmp.blur.**
