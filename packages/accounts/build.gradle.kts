plugins {
  alias(libs.plugins.android.library)
}

android {
  namespace = "com.risinghq.accounts"
  compileSdk {
    version = release(37) { minorApiLevel = 2 }
  }
  defaultConfig { minSdk = 24 }
}

dependencies {
  api("androidx.credentials:credentials:1.6.0")
  implementation("androidx.credentials:credentials-play-services-auth:1.6.0")
  implementation("com.google.android.libraries.identity.googleid:googleid:1.2.1")
}
