# Community signing key

`vitreo-island.jks` is a public keystore generated for the Vitreo Island
community builds (`jini5098/vitreo-island`). Its password and alias are
`vitreo-island` (see `app/build.gradle.kts`). It is **not** the upstream Vitreo
signing key; the package ID stays `dev.vitreo.launcher` so this APK can be set
as the default Home app.

The same key is used for every GitHub Actions release so later APKs update the
installed app in place. If you build with the four `VITREO_*` environment
variables, the private release configuration takes precedence.
