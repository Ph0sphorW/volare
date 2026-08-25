plugins {
  id("mod.base-conventions")
}

dependencies {
  paperweight.paperDevBundle(libs.versions.paper)

  compileOnly(libs.ignite)
  compileOnly(libs.mixin)
  compileOnly(libs.mixinExtras)

  compileOnly(libs.lombok)
  implementation(libs.configlib.yaml)
  annotationProcessor(libs.lombok)
  annotationProcessor(libs.mixinExtras)
}
