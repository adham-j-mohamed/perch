package io.github.adhamjmohamed.perch

/**
 * Decide whether a package can be closed.
 * False for system apps, for our own package and for the launcher.
 */
fun canClose(pkg: String, isSystem: Boolean, ownPackage: String, launcherPackage: String?): Boolean {
    if (isSystem) return false
    if (pkg == ownPackage) return false
    if (launcherPackage != null && pkg == launcherPackage) return false
    return true
}
