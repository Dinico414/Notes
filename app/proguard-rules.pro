# Preserve line numbers for better crash reporting
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Firestore keep rules
-keepattributes Signature
-keepattributes *Annotation*
-keepattributes InnerClasses
#noinspection ExpensiveKeepRuleInspection
-keep class com.google.firebase.firestore.** { *; }

# Keep data classes used with Firestore.
#
# `-keep` is what actually protects this: Firestore maps documents to objects
# by reflecting on FIELD NAMES, so R8 renaming `title` -> `b` makes stored
# documents unreadable. The previous rules kept the class but relied on
# `-keepclassmembers ... public <fields>` to protect the names, which does not
# cover non-public or synthetic members. `-keep class ... { *; }` covers the
# whole class including its fields, and is what Todo was missing entirely.
-keep class com.xenonware.notes.viewmodel.classes.** { *; }
-keepclassmembers class com.xenonware.notes.viewmodel.classes.** {
    <init>(...);
    <fields>;
    <methods>;
}

# Keep enums used with Firestore/Serialization
-keepclassmembers enum com.xenonware.notes.viewmodel.classes.** {
    *;
}

# Kotlinx Serialization keep rules
-keepattributes *Annotation*, InnerClasses
-keep class kotlinx.serialization.json.** { *; }
-keepclassmembers class com.xenonware.notes.viewmodel.classes.** {
    *** Companion;
}
-keep @kotlinx.serialization.Serializable class com.xenonware.notes.viewmodel.classes.** { *; }
