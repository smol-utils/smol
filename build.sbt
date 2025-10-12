ThisBuild / scalaVersion := "3.7.2"

lazy val root = (project in file("."))
  .settings(
    name := "smol",
    organization := "org.smol-utils",
    version := "0.2.0-SNAPSHOT",

    // Publishing metadata
    licenses := Seq("MIT" -> url("https://opensource.org/licenses/MIT")),
    homepage := Some(url("https://github.com/smol-utils/smol")),
    scmInfo := Some(
      ScmInfo(
        url("https://github.com/smol-utils/smol"),
        "scm:git@github.com:smol-utils/smol.git"
      )
    ),
    developers := List(
      Developer(
        id = "ravjot",
        name = "rav",
        email = "",
        url = url("https://github.com/smol-utils")
      )
    ),

    // Publishing configuration
    publishTo := sonatypePublishToBundle.value,
    sonatypeCredentialHost := "central.sonatype.com",
    sonatypeRepository := "https://central.sonatype.com/api/v1/publisher",

    Test / fork := true,
    Test / javaOptions += "--add-modules=jdk.httpserver",
    libraryDependencies ++= Seq(
      "org.scalatest" %% "scalatest" % "3.2.19" % Test
    )
  )

lazy val generateDemo = taskKey[Unit]("Create a tiny demo site in out/")

generateDemo := {
  import java.nio.file.{Files, Paths}
  def write(p: String, s: String) = Files.writeString(Paths.get(p), s)

  val dir = "out"
  Files.createDirectories(Paths.get(s"$dir/css"))
  Files.createDirectories(Paths.get(s"$dir/js"))
  Files.createDirectories(Paths.get(s"$dir/img"))

  write(s"$dir/index.html", """<!doctype html>
<meta charset=utf-8>
<link rel=stylesheet href=/css/site.css>
<h1>smol demo</h1>
<img src="/img/logo.svg" alt="smol logo" width="100" height="100">
<p>A minimal static file server for Scala 3</p>
<nav>
  <a href="/about">About (extensionless)</a>
  <a href="/about.html">About (with .html)</a>
</nav>
<script src=/js/site.js></script>
""")

  write(s"$dir/about.html", """<!doctype html>
<meta charset=utf-8>
<link rel=stylesheet href=/css/site.css>
<h1>About smol</h1>
<p>This page works at <code>/about</code> (extensionless) and <code>/about.html</code></p>
<a href="/">← Home</a>
""")

  write(s"$dir/css/site.css", "body{font:16px system-ui;max-width:40rem;margin:2rem auto;padding:0 1rem}nav{display:flex;gap:1rem}code{background:#f0f0f0;padding:0.2em 0.4em}")
  write(s"$dir/js/site.js", "console.log('smol server running')")

  write(s"$dir/img/logo.svg", """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100">
  <circle cx="50" cy="50" r="45" fill="#4a9eff"/>
  <text x="50" y="60" font-family="system-ui" font-size="30" font-weight="bold" fill="white" text-anchor="middle">smol</text>
</svg>""")

  streams.value.log.info("Wrote demo site to ./out")
  streams.value.log.info("  - index.html")
  streams.value.log.info("  - about.html (accessible at /about)")
  streams.value.log.info("  - css/site.css")
  streams.value.log.info("  - js/site.js")
  streams.value.log.info("  - img/logo.svg")
}
