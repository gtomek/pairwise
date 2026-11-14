# WorkManager instantiates workers by class name through WorkerFactory, so the
# R8-obfuscated constructor must stay reachable.
-keep class uk.org.tomek.pairwise.widget.WidgetUpdateWorker { <init>(...); }

# Keep stack traces readable in release crash reports.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
