if [ "YES" = "$OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED" ]; then
  echo "Skipping Gradle build task invocation due to OVERRIDE_KOTLIN_BUILD_IDE_SUPPORTED environment variable set to \"YES\""
  exit 0
fi

cd "$SRCROOT/.."

TARGET="IosArm64"
if [[ "$SDK_NAME" == *simulator* ]]; then
  TARGET="IosSimulatorArm64"
fi

./gradlew ":shared:networking:link${CONFIGURATION}Framework${TARGET}"
